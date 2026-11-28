package com.helpdeskpro.backend.demo;

import com.zaxxer.hikari.*;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import java.sql.*;

@Configuration @Profile("public-demo")
public class PublicDemoConfiguration {
    @Bean PublicDemoSettings publicDemoSettings(Environment environment){return PublicDemoSettings.from(environment);}
    @Bean HikariDataSource publicDemoDataSource(PublicDemoSettings settings){
        HikariConfig config=new HikariConfig();config.setJdbcUrl(settings.url());config.setUsername(settings.user());config.setPassword(settings.databasePassword());
        config.setMaximumPoolSize(3);config.setMinimumIdle(0);config.setIdleTimeout(30000);config.setKeepaliveTime(0);config.setMaxLifetime(240000);config.setConnectionTimeout(15000);config.setValidationTimeout(5000);config.setInitializationFailTimeout(60000);return new HikariDataSource(config);
    }
    @Bean FlywayMigrationStrategy publicDemoMigrationStrategy(PublicDemoSettings settings){return flyway->{
        // Inspect before any migration: a preexisting unmarked installation must not be adopted.
        try(Connection c=flyway.getConfiguration().getDataSource().getConnection();Statement s=c.createStatement()){
            s.setQueryTimeout(15);
            boolean marker;try(var r=s.executeQuery("SELECT to_regclass('public.public_demo_installation') IS NOT NULL")){r.next();marker=r.getBoolean(1);}
            boolean users;try(var r=s.executeQuery("SELECT to_regclass('public.users') IS NOT NULL")){r.next();users=r.getBoolean(1);}
            if(marker){try(var r=s.executeQuery("SELECT deployment_id::text FROM public_demo_installation WHERE id=1")){if(r.next()){if(!settings.deploymentId().toString().equals(r.getString(1)))throw new IllegalStateException();}else if(users&&count(s)>0)throw new IllegalStateException();}}
            else if(users&&count(s)>0)throw new IllegalStateException();
        }catch(Exception denied){throw new IllegalStateException("Banco não reconhecido como esta demonstração. Migração recusada antes de alterar o esquema.");}
        flyway.migrate();
    };}
    private static long count(Statement statement)throws SQLException{try(var r=statement.executeQuery("SELECT count(*) FROM users")){r.next();return r.getLong(1);}}
    @Bean FilterRegistrationBean<PublicDemoGuard> preventDuplicateDemoFilter(PublicDemoGuard guard){var registration=new FilterRegistrationBean<>(guard);registration.setEnabled(false);return registration;}
}
