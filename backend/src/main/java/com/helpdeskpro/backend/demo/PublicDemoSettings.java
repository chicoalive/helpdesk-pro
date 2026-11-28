package com.helpdeskpro.backend.demo;

import org.springframework.core.env.Environment;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Only dedicated values are accepted; the local installation's DB_URL/JWT_SECRET are never used. */
public record PublicDemoSettings(String url,String user,String databasePassword,String jwt,String origin,UUID deploymentId,
                                 String adminPassword,String technicianPassword,String requesterPassword) {
    public static PublicDemoSettings from(Environment environment) {
        if(environment.getProperty("app.seed.demo-enabled",Boolean.class,false))throw new IllegalArgumentException("Seed legado incompatível com a demonstração pública.");
        var values=new HashMap<String,String>();
        for(String key:List.of("APP_PUBLIC_DEMO_ENABLED","APP_SEED_DEMO_ENABLED","PUBLIC_DEMO_DB_URL","PUBLIC_DEMO_DB_USER","PUBLIC_DEMO_DB_PASSWORD","PUBLIC_DEMO_JWT_SECRET","PUBLIC_DEMO_ORIGIN","PUBLIC_DEMO_DEPLOYMENT_ID","PUBLIC_DEMO_ADMIN_PASSWORD","PUBLIC_DEMO_TECHNICIAN_PASSWORD","PUBLIC_DEMO_REQUESTER_PASSWORD","PUBLIC_DEMO_ALLOW_LOCAL_HTTP"))values.put(key,environment.getProperty(key,""));
        values.put("profiles",String.join(",",environment.getActiveProfiles()));return from(values);
    }
    public static PublicDemoSettings from(Map<String,String> values) {
        try {
            if(!"true".equals(values.get("APP_PUBLIC_DEMO_ENABLED"))||!Arrays.asList(values.getOrDefault("profiles","").split(",")).contains("prod")
                ||Boolean.parseBoolean(values.get("APP_SEED_DEMO_ENABLED")))throw new IllegalArgumentException();
            String url=required(values,"PUBLIC_DEMO_DB_URL"),origin=required(values,"PUBLIC_DEMO_ORIGIN");
            boolean local="true".equals(values.get("PUBLIC_DEMO_ALLOW_LOCAL_HTTP"));
            if(local){
                if(!url.matches("jdbc:postgresql://(?:127\\.0\\.0\\.1|localhost|demo-db):[0-9]{1,5}/mati_demo_[a-z0-9_]{1,48}"))throw new IllegalArgumentException();
                if(!origin.matches("http://(?:127\\.0\\.0\\.1|localhost):[0-9]{1,5}"))throw new IllegalArgumentException();
            }else{
                if(!url.matches("jdbc:postgresql://(?:[a-z0-9-]+\\.)+neon\\.tech(?::5432)?/mati_demo_[a-z0-9_]{1,48}\\?sslmode=verify-full&sslfactory=org\\.postgresql\\.ssl\\.DefaultJavaSSLFactory"))throw new IllegalArgumentException();
                // Session-level advisory locks require the direct endpoint, not PgBouncer transaction pooling.
                if(url.contains("-pooler."))throw new IllegalArgumentException();
                URI target=URI.create(origin);if(!"https".equals(target.getScheme())||target.getHost()==null||target.getUserInfo()!=null||target.getQuery()!=null||target.getFragment()!=null||!target.getPath().isEmpty())throw new IllegalArgumentException();
            }
            String user=required(values,"PUBLIC_DEMO_DB_USER"),dbPassword=required(values,"PUBLIC_DEMO_DB_PASSWORD"),jwt=required(values,"PUBLIC_DEMO_JWT_SECRET");
            String admin=required(values,"PUBLIC_DEMO_ADMIN_PASSWORD"),technician=required(values,"PUBLIC_DEMO_TECHNICIAN_PASSWORD"),requester=required(values,"PUBLIC_DEMO_REQUESTER_PASSWORD");
            for(String password:List.of(admin,technician,requester))if(!strong(password))throw new IllegalArgumentException();
            if(dbPassword.length()<12||jwt.length()<32||new HashSet<>(List.of(admin,technician,requester,dbPassword,jwt)).size()!=5)throw new IllegalArgumentException();
            return new PublicDemoSettings(url,user,dbPassword,jwt,origin,UUID.fromString(required(values,"PUBLIC_DEMO_DEPLOYMENT_ID")),admin,technician,requester);
        }catch(Exception invalid){throw new IllegalArgumentException("Configuração de demonstração inválida: use banco mati_demo_ exclusivo, TLS verificado, origem exata e segredos fortes distintos.");}
    }
    private static String required(Map<String,String> values,String key){String value=values.get(key);if(value==null||value.isBlank())throw new IllegalArgumentException();return value;}
    public static boolean strong(String value){return value.codePointCount(0,value.length())>=12&&value.getBytes(StandardCharsets.UTF_8).length<=72&&value.codePoints().anyMatch(Character::isLetter)&&value.codePoints().anyMatch(Character::isDigit);}
    @Override public String toString(){return "PublicDemoSettings[protected]";}
}
