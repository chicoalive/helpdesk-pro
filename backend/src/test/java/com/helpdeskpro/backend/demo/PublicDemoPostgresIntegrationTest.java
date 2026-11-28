package com.helpdeskpro.backend.demo;

import com.helpdeskpro.backend.repositories.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.web.context.WebApplicationContext;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest
@ActiveProfiles({"prod","public-demo"})
@EnabledIfEnvironmentVariable(named="HELPDESK_DISPOSABLE_TEST_PG_URL",matches=".+")
class PublicDemoPostgresIntegrationTest {
    static final Map<String,String> VALUES=PublicDemoSettingsTest.valid();
    static String databaseUrl;
    static String newDatabase() throws Exception {
        String base=System.getenv("HELPDESK_DISPOSABLE_TEST_PG_URL"),name="mati_demo_"+UUID.randomUUID().toString().replace("-","");
        try(var c=DriverManager.getConnection(base,System.getenv("HELPDESK_DISPOSABLE_TEST_PG_USER"),System.getenv("HELPDESK_DISPOSABLE_TEST_PG_PASSWORD"));var s=c.createStatement()){s.execute("CREATE DATABASE "+name);}
        return base.substring(0,base.lastIndexOf('/')+1)+name;
    }
    @DynamicPropertySource static void database(DynamicPropertyRegistry r)throws Exception {
        databaseUrl=newDatabase();VALUES.put("PUBLIC_DEMO_DB_URL",databaseUrl);VALUES.put("PUBLIC_DEMO_DB_USER",System.getenv("HELPDESK_DISPOSABLE_TEST_PG_USER"));VALUES.put("PUBLIC_DEMO_DB_PASSWORD",System.getenv("HELPDESK_DISPOSABLE_TEST_PG_PASSWORD"));VALUES.put("PUBLIC_DEMO_ORIGIN","http://127.0.0.1:4300");VALUES.put("PUBLIC_DEMO_ALLOW_LOCAL_HTTP","true");
        VALUES.forEach((key,value)->r.add(key,()->value));
        r.add("spring.datasource.driverClassName",()->"org.postgresql.Driver");r.add("spring.jpa.database-platform",()->"org.hibernate.dialect.PostgreSQLDialect");r.add("spring.jpa.hibernate.ddl-auto",()->"validate");r.add("spring.flyway.enabled",()->true);r.add("spring.flyway.locations",()->"classpath:db/migration,classpath:db/public-demo");
    }
    @Autowired PublicDemoBootstrap bootstrap;@Autowired JdbcTemplate jdbc;@Autowired UserRepository users;@Autowired PasswordEncoder encoder;@Autowired WebApplicationContext web;
    MockMvc mvc;final ObjectMapper json=new ObjectMapper();
    @BeforeEach void setup(){mvc=MockMvcBuilders.webAppContextSetup(web).apply(SecurityMockMvcConfigurers.springSecurity()).build();}
    String login(String email,String password)throws Exception {var r=mvc.perform(post("/auth/login").contentType("application/json").content(json.writeValueAsBytes(Map.of("email",email,"password",password)))).andReturn().getResponse();assertEquals(200,r.getStatus());return json.readTree(r.getContentAsString()).get("token").asText();}
    @Test void createsOnlyThreeFictitiousActiveProfilesAndSyntheticData(){assertEquals(3,users.count());assertEquals(3,jdbc.queryForObject("SELECT count(*) FROM assets",Integer.class));assertEquals(3,jdbc.queryForObject("SELECT count(*) FROM tickets",Integer.class));assertEquals(2,jdbc.queryForObject("SELECT count(*) FROM ticket_comments",Integer.class));assertEquals(1,jdbc.queryForObject("SELECT count(*) FROM tickets WHERE attachment_data IS NOT NULL",Integer.class));assertEquals(12,jdbc.queryForObject("SELECT count(*) FROM flyway_schema_history WHERE success",Integer.class));assertTrue(users.findAll().stream().allMatch(u->u.isEnabled()&&u.getSessionVersion()==0&&u.getEmail().endsWith("@demo.example")));}
    @Test void restartingBootstrapNeverResetsPasswordsOrBusinessData(){var before=jdbc.queryForList("SELECT to_jsonb(u)::text AS data FROM users u ORDER BY id");var tickets=jdbc.queryForList("SELECT to_jsonb(t)::text AS data FROM tickets t ORDER BY id");bootstrap.run();assertEquals(before,jdbc.queryForList("SELECT to_jsonb(u)::text AS data FROM users u ORDER BY id"));assertEquals(tickets,jdbc.queryForList("SELECT to_jsonb(t)::text AS data FROM tickets t ORDER BY id"));}
    @Test void allThreeProfilesAuthenticateAndKeepTheirPermissions()throws Exception{for(var account:List.of(new String[]{"administrador@demo.example","PUBLIC_DEMO_ADMIN_PASSWORD"},new String[]{"tecnico@demo.example","PUBLIC_DEMO_TECHNICIAN_PASSWORD"},new String[]{"solicitante@demo.example","PUBLIC_DEMO_REQUESTER_PASSWORD"})){String token=login(account[0],VALUES.get(account[1]));assertEquals(200,mvc.perform(get("/tickets").header("Authorization","Bearer "+token)).andReturn().getResponse().getStatus());var response=mvc.perform(get("/users").header("Authorization","Bearer "+token)).andReturn().getResponse();assertEquals(account[0].startsWith("administrador")?200:403,response.getStatus());assertFalse(response.getContentAsString().contains("password"));}}
    @Test void readyProbeIsMinimalAndUnauthenticated()throws Exception{var response=mvc.perform(get("/healthz")).andReturn().getResponse();assertEquals(200,response.getStatus());assertEquals(Map.of("status","UP"),json.readValue(response.getContentAsString(),Map.class));}
    @Test void corsAllowsOnlyTheChosenOrigin()throws Exception{var allowed=mvc.perform(options("/users").header("Origin",VALUES.get("PUBLIC_DEMO_ORIGIN")).header("Access-Control-Request-Method","GET")).andReturn().getResponse();assertEquals(VALUES.get("PUBLIC_DEMO_ORIGIN"),allowed.getHeader("Access-Control-Allow-Origin"));assertEquals(403,mvc.perform(options("/users").header("Origin","https://other.example").header("Access-Control-Request-Method","GET")).andReturn().getResponse().getStatus());}
    @Test void storageQuotaRejectsExcessTickets()throws Exception{var guard=new PublicDemoGuard(jdbc.getDataSource());var request=new org.springframework.mock.web.MockHttpServletRequest("POST","/tickets");var response=new org.springframework.mock.web.MockHttpServletResponse();jdbc.update("INSERT INTO tickets(title,description,category,priority,status,requester_id,created_at) SELECT '[DEMONSTRAÇÃO] Quota','Fictício','DUVIDA','BAIXA','CRIADO',(SELECT id FROM users WHERE role='REQUESTER'),now() FROM generate_series(1,97)");try{guard.doFilter(request,response,(a,b)->fail("Quota exceeded but chain executed"));assertEquals(429,response.getStatus());}finally{jdbc.update("DELETE FROM tickets WHERE title='[DEMONSTRAÇÃO] Quota'");}}
    @Test void overlappingDeploymentMutationsFailQuicklyInsteadOfExceedingLimits()throws Exception{try(var c=jdbc.getDataSource().getConnection();var s=c.createStatement()){s.execute("SELECT pg_advisory_lock(1501001)");try{var response=new org.springframework.mock.web.MockHttpServletResponse();new PublicDemoGuard(jdbc.getDataSource()).doFilter(new org.springframework.mock.web.MockHttpServletRequest("POST","/tickets"),response,(a,b)->fail("Concurrent lock bypassed"));assertEquals(429,response.getStatus());}finally{s.execute("SELECT pg_advisory_unlock(1501001)");}}}
    @Test void refusesExistingUnmarkedInstallationBeforeAnyMigration()throws Exception{String url=newDatabase();try(var c=DriverManager.getConnection(url,VALUES.get("PUBLIC_DEMO_DB_USER"),VALUES.get("PUBLIC_DEMO_DB_PASSWORD"));var s=c.createStatement()){s.execute("CREATE TABLE users(id bigint); INSERT INTO users VALUES(42)");}var v=new HashMap<>(VALUES);v.put("PUBLIC_DEMO_DB_URL",url);var flyway=Flyway.configure().dataSource(url,v.get("PUBLIC_DEMO_DB_USER"),v.get("PUBLIC_DEMO_DB_PASSWORD")).locations("classpath:db/migration","classpath:db/public-demo").load();assertThrows(IllegalStateException.class,()->new PublicDemoConfiguration().publicDemoMigrationStrategy(PublicDemoSettings.from(v)).migrate(flyway));try(var c=DriverManager.getConnection(url,v.get("PUBLIC_DEMO_DB_USER"),v.get("PUBLIC_DEMO_DB_PASSWORD"));var s=c.createStatement();var r=s.executeQuery("SELECT id,to_regclass('public.flyway_schema_history') IS NULL FROM users")){assertTrue(r.next());assertEquals(42,r.getLong(1));assertTrue(r.getBoolean(2));}}
    @Test void refusesDifferentDeploymentIdentityWithoutChangingData(){var v=new HashMap<>(VALUES);v.put("PUBLIC_DEMO_DEPLOYMENT_ID",UUID.randomUUID().toString());var flyway=Flyway.configure().dataSource(databaseUrl,v.get("PUBLIC_DEMO_DB_USER"),v.get("PUBLIC_DEMO_DB_PASSWORD")).locations("classpath:db/migration","classpath:db/public-demo").load();assertThrows(IllegalStateException.class,()->new PublicDemoConfiguration().publicDemoMigrationStrategy(PublicDemoSettings.from(v)).migrate(flyway));assertEquals(3,users.count());}
    @Test void migrationsNeedDatabaseOwnershipButNoSuperuserOrServerMaintenancePrivileges()throws Exception{
        String url=newDatabase(),role="demo_owner_"+UUID.randomUUID().toString().replace("-","");
        String name=url.substring(url.lastIndexOf('/')+1);
        try(var c=DriverManager.getConnection(url,VALUES.get("PUBLIC_DEMO_DB_USER"),VALUES.get("PUBLIC_DEMO_DB_PASSWORD"));var s=c.createStatement()){
            s.execute("CREATE ROLE "+role+" NOLOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE");
            s.execute("ALTER DATABASE "+name+" OWNER TO "+role);s.execute("SET ROLE "+role);
            var ds=new org.springframework.jdbc.datasource.SingleConnectionDataSource(c,true);
            var flyway=Flyway.configure().dataSource(ds).locations("classpath:db/migration","classpath:db/public-demo").load();
            assertEquals(12,flyway.migrate().migrationsExecuted);
            try(var r=s.executeQuery("SELECT rolsuper FROM pg_roles WHERE rolname=current_user")){r.next();assertFalse(r.getBoolean(1));}
        }
    }
}
