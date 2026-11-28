package com.helpdeskpro.backend.demo;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PublicDemoHealthTest {
 @Test void notReadyBeforeTheBootstrapTransactionCommits(){var jdbc=mock(JdbcTemplate.class);var settings=PublicDemoSettings.from(PublicDemoSettingsTest.valid());assertEquals(503,new PublicDemoHealth(jdbc,settings).ready().getStatusCode().value());}
 @Test void notReadyWhenDatabaseIsUnavailable(){var jdbc=mock(JdbcTemplate.class);var settings=PublicDemoSettings.from(PublicDemoSettingsTest.valid());when(jdbc.queryForObject(anyString(),eq(Integer.class),eq(settings.deploymentId()))).thenThrow(new org.springframework.dao.DataAccessResourceFailureException("private detail"));var result=new PublicDemoHealth(jdbc,settings).ready();assertEquals(503,result.getStatusCode().value());assertEquals(java.util.Map.of("status","DOWN"),result.getBody());}
}
