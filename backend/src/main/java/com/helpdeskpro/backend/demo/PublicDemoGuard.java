package com.helpdeskpro.backend.demo;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import javax.sql.DataSource;
import java.io.IOException;
import java.sql.*;

/** One small demonstration, not commercial quotas. A database lock also covers overlapping deployments. */
@Component @Profile("public-demo")
public class PublicDemoGuard extends OncePerRequestFilter {
 private final DataSource dataSource;private final Object mutations=new Object();
 public PublicDemoGuard(DataSource dataSource){this.dataSource=dataSource;}
 @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{
  if(!java.util.Set.of("POST","PUT","PATCH","DELETE").contains(request.getMethod())||request.getRequestURI().startsWith("/auth/")){chain.doFilter(request,response);return;}
  synchronized(mutations){
   try(Connection c=dataSource.getConnection();Statement statement=c.createStatement()){
    statement.setQueryTimeout(5);boolean locked;try(var r=statement.executeQuery("SELECT pg_try_advisory_lock(1501001)")){r.next();locked=r.getBoolean(1);}
    if(!locked){refuse(response,429,"Demonstração ocupada. Tente novamente em instantes.");return;}
    try{
     String path=request.getRequestURI();String query=null;long limit=0;
     if(request.getMethod().equals("POST")){
      if(path.equals("/users")){query="SELECT count(*) FROM users";limit=30;}
      else if(path.equals("/assets")){query="SELECT count(*) FROM assets";limit=30;}
      else if(path.equals("/tickets")){query="SELECT count(*) FROM tickets";limit=100;}
      else if(path.matches("/tickets/[0-9]+/comments")){query="SELECT count(*) FROM ticket_comments";limit=300;}
      else if(path.matches("/tickets/[0-9]+/attachment")){query="SELECT COALESCE(sum(octet_length(attachment_data)),0) FROM tickets";limit=18L*1024*1024+1;}
     }
     if(query!=null){try(var rows=statement.executeQuery(query)){rows.next();if(rows.getLong(1)>=limit){refuse(response,429,"Limite do ambiente de demonstração atingido. Procure o responsável pela demonstração.");return;}}}
     chain.doFilter(request,response);
    }finally{try{statement.execute("SELECT pg_advisory_unlock(1501001)");}catch(SQLException failed){c.abort(Runnable::run);}}
   }catch(SQLException unavailable){if(!response.isCommitted())refuse(response,503,"Demonstração temporariamente indisponível.");}
  }
 }
 private static void refuse(HttpServletResponse response,int status,String message)throws IOException{response.setStatus(status);response.setCharacterEncoding("UTF-8");response.setContentType("application/json");response.setHeader("Cache-Control","no-store");response.setHeader("Retry-After","2");response.getWriter().write("{\"status\":"+status+",\"message\":\""+message+"\"}");}
}
