package com.helpdeskpro.backend.demo;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class PublicDemoSettingsTest {
    static Map<String,String> valid() {
        return new HashMap<>(Map.ofEntries(
            Map.entry("profiles","prod,public-demo"), Map.entry("APP_PUBLIC_DEMO_ENABLED","true"),
            Map.entry("APP_SEED_DEMO_ENABLED","false"), Map.entry("PUBLIC_DEMO_DEPLOYMENT_ID",UUID.randomUUID().toString()),
            Map.entry("PUBLIC_DEMO_DB_URL","jdbc:postgresql://ep-example.us-east-2.aws.neon.tech/mati_demo_review?sslmode=verify-full&sslfactory=org.postgresql.ssl.DefaultJavaSSLFactory"),
            Map.entry("PUBLIC_DEMO_DB_USER","isolated-demo"), Map.entry("PUBLIC_DEMO_DB_PASSWORD","Only-A-Test-Database-42!"),
            Map.entry("PUBLIC_DEMO_JWT_SECRET","Only-A-Test-JWT-Secret-With-32-Characters-42!"),
            Map.entry("PUBLIC_DEMO_ORIGIN","https://demo.example"), Map.entry("PUBLIC_DEMO_ADMIN_PASSWORD","Only-A-Test-Admin-42!"),
            Map.entry("PUBLIC_DEMO_TECHNICIAN_PASSWORD","Only-A-Test-Tech-42!"), Map.entry("PUBLIC_DEMO_REQUESTER_PASSWORD","Only-A-Test-Requester-42!")));
    }
    void denied(String key,String value) {var values=valid();values.put(key,value);assertThrows(IllegalArgumentException.class,()->PublicDemoSettings.from(values));}
    @Test void acceptsDedicatedNeonTlsAndMasksItsRepresentation(){var s=PublicDemoSettings.from(valid());assertEquals("PublicDemoSettings[protected]",s.toString());}
    @Test void refusesMainDatabaseEvenWithLocalTestSwitch(){var v=valid();v.put("PUBLIC_DEMO_ALLOW_LOCAL_HTTP","true");v.put("PUBLIC_DEMO_ORIGIN","http://127.0.0.1:4300");v.put("PUBLIC_DEMO_DB_URL","jdbc:postgresql://localhost:5432/helpdesk");assertThrows(IllegalArgumentException.class,()->PublicDemoSettings.from(v));}
    @Test void refusesLocalDatabaseWithoutExplicitTestSwitch(){denied("PUBLIC_DEMO_DB_URL","jdbc:postgresql://localhost:5432/mati_demo_test");}
    @Test void refusesNonNeonCloudHost(){denied("PUBLIC_DEMO_DB_URL",valid().get("PUBLIC_DEMO_DB_URL").replace("neon.tech","attacker.test"));}
    @Test void refusesTransactionalPoolerBecauseMutationLocksNeedADirectConnection(){denied("PUBLIC_DEMO_DB_URL",valid().get("PUBLIC_DEMO_DB_URL").replace("ep-example.","ep-example-pooler."));}
    @Test void refusesUnverifiedTls(){denied("PUBLIC_DEMO_DB_URL",valid().get("PUBLIC_DEMO_DB_URL").replace("verify-full","require"));}
    @Test void refusesEmbeddedCredentialsOrExtraJdbcProperties(){denied("PUBLIC_DEMO_DB_URL",valid().get("PUBLIC_DEMO_DB_URL")+"&password=private");}
    @Test void requiresExplicitDemoAndProductionProfiles(){denied("APP_PUBLIC_DEMO_ENABLED","false");denied("profiles","public-demo");}
    @Test void refusesLegacySeed(){denied("APP_SEED_DEMO_ENABLED","true");}
    @Test void refusesEffectiveLegacySeedEvenIfUppercaseEnvironmentFlagIsFalse(){var environment=new org.springframework.mock.env.MockEnvironment().withProperty("app.seed.demo-enabled","true").withProperty("APP_SEED_DEMO_ENABLED","false");assertThrows(IllegalArgumentException.class,()->PublicDemoSettings.from(environment));}
    @Test void refusesWeakAndOversizedBootstrapPasswords(){denied("PUBLIC_DEMO_ADMIN_PASSWORD","123");denied("PUBLIC_DEMO_ADMIN_PASSWORD","á".repeat(36)+"1");}
    @Test void refusesReusedSecrets(){denied("PUBLIC_DEMO_ADMIN_PASSWORD",valid().get("PUBLIC_DEMO_TECHNICIAN_PASSWORD"));}
    @Test void refusesWeakJwt(){denied("PUBLIC_DEMO_JWT_SECRET","short");}
    @Test void refusesPlainHttpCloudOriginAndPaths(){denied("PUBLIC_DEMO_ORIGIN","http://demo.example");denied("PUBLIC_DEMO_ORIGIN","https://demo.example/path");denied("PUBLIC_DEMO_ORIGIN","https://user@demo.example");}
    @Test void acceptsOnlyLoopbackBrowserAndDedicatedLocalDatabaseInTestMode(){var v=valid();v.put("PUBLIC_DEMO_ALLOW_LOCAL_HTTP","true");v.put("PUBLIC_DEMO_ORIGIN","http://127.0.0.1:4300");v.put("PUBLIC_DEMO_DB_URL","jdbc:postgresql://demo-db:5432/mati_demo_test");assertNotNull(PublicDemoSettings.from(v));v.put("PUBLIC_DEMO_ORIGIN","http://192.168.0.2:4300");assertThrows(IllegalArgumentException.class,()->PublicDemoSettings.from(v));}
    @Test void exceptionsNeverIncludeProvidedSecrets(){var v=valid();v.put("PUBLIC_DEMO_DB_URL","invalid-secret-url");var e=assertThrows(IllegalArgumentException.class,()->PublicDemoSettings.from(v));assertFalse(e.getMessage().contains("invalid-secret-url"));assertNull(e.getCause());}
}
