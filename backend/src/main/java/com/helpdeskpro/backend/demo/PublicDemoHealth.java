package com.helpdeskpro.backend.demo;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.Map;
@RestController @Profile("public-demo")
public class PublicDemoHealth {
 private final JdbcTemplate jdbc;
 private final PublicDemoSettings settings;
 public PublicDemoHealth(JdbcTemplate jdbc,PublicDemoSettings settings){this.jdbc=jdbc;this.settings=settings;}
 @GetMapping("/healthz") public ResponseEntity<Map<String,String>> ready(){
  try{
   Integer installed=jdbc.queryForObject("SELECT count(*) FROM public_demo_installation WHERE id=1 AND deployment_id=?",Integer.class,settings.deploymentId());
   if(!Integer.valueOf(1).equals(installed))return ResponseEntity.status(503).body(Map.of("status","DOWN"));
   return ResponseEntity.ok(Map.of("status","UP"));
  }catch(Exception failed){return ResponseEntity.status(503).body(Map.of("status","DOWN"));}
 }
}
