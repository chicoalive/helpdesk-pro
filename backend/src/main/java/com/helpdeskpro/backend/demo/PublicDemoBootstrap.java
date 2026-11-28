package com.helpdeskpro.backend.demo;

import com.helpdeskpro.backend.domain.*;
import com.helpdeskpro.backend.domain.entities.*;
import com.helpdeskpro.backend.domain.enums.*;
import com.helpdeskpro.backend.repositories.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;

@Component @Profile("public-demo") @Order(3)
public class PublicDemoBootstrap implements CommandLineRunner {
    private final PublicDemoSettings settings;private final JdbcTemplate jdbc;private final UserRepository users;private final AssetRepository assets;
    private final TicketRepository tickets;private final TicketCommentRepository comments;private final PasswordEncoder encoder;
    public PublicDemoBootstrap(PublicDemoSettings settings,JdbcTemplate jdbc,UserRepository users,AssetRepository assets,TicketRepository tickets,TicketCommentRepository comments,PasswordEncoder encoder){this.settings=settings;this.jdbc=jdbc;this.users=users;this.assets=assets;this.tickets=tickets;this.comments=comments;this.encoder=encoder;}
    @Override @Transactional public void run(String... args){
        jdbc.execute("LOCK TABLE users IN SHARE ROW EXCLUSIVE MODE");
        var ids=jdbc.queryForList("SELECT deployment_id::text FROM public_demo_installation WHERE id=1",String.class);
        if(!ids.isEmpty()){if(!ids.getFirst().equals(settings.deploymentId().toString()))throw new IllegalStateException("Identidade da demonstração divergente.");return;}
        if(users.count()!=0||assets.count()!=0||tickets.count()!=0)throw new IllegalStateException("Instalação não vazia: bootstrap de demonstração recusado.");
        var admin=users.saveAndFlush(new User("Administrador — Demonstração","administrador@demo.example",encoder.encode(settings.adminPassword()),UserRole.ADMIN));
        var tech=users.saveAndFlush(new User("Carla Técnica — Demonstração","tecnico@demo.example",encoder.encode(settings.technicianPassword()),UserRole.TECHNICIAN));
        var requester=users.saveAndFlush(new User("João Solicitante — Demonstração","solicitante@demo.example",encoder.encode(settings.requesterPassword()),UserRole.REQUESTER));
        var notebook=assets.saveAndFlush(new Asset("DEMO-NB-001","Notebook","Equipamento inteiramente fictício — Demonstração",AssetStatus.IN_USE));
        assets.saveAndFlush(new Asset("DEMO-MON-002","Monitor","Equipamento inteiramente fictício — Demonstração",AssetStatus.IN_USE));
        assets.saveAndFlush(new Asset("DEMO-IMP-003","Impressora","Equipamento inteiramente fictício — Demonstração",AssetStatus.UNDER_MAINTENANCE));
        var active=new Ticket("[DEMONSTRAÇÃO] Notebook sem conexão","Dados fictícios: diagnóstico de rede em andamento.",TicketCategory.INCIDENTE_EQUIPAMENTO,TicketPriority.MEDIA,requester,notebook);active.setTechnician(tech);active.setStatus(TicketStatus.EM_ATENDIMENTO);active.setCreatedAt(Instant.now().minusSeconds(3600));active.setAttachmentData(image());active.setAttachmentName("demonstracao.png");active.setAttachmentContentType("image/png");active=tickets.saveAndFlush(active);
        comments.saveAndFlush(new TicketComment("[DEMONSTRAÇÃO] A falha ocorre também na conexão por cabo.",active,requester));
        comments.saveAndFlush(new TicketComment("[DEMONSTRAÇÃO] Diagnóstico iniciado pela equipe fictícia.",active,tech));
        tickets.saveAndFlush(new Ticket("[DEMONSTRAÇÃO] Dúvida sobre o portal","Dados fictícios para acompanhar a fila de atendimento.",TicketCategory.DUVIDA,TicketPriority.BAIXA,requester,null));
        var resolved=new Ticket("[DEMONSTRAÇÃO] Permissão de acesso","Dados fictícios: acesso validado e concluído.",TicketCategory.SOLICITACAO_ACESSO,TicketPriority.MEDIA,requester,null);resolved.setCreatedAt(Instant.now().minusSeconds(7200));resolved.setStatus(TicketStatus.RESOLVIDO);resolved.setTechnician(tech);resolved.setSolution("[DEMONSTRAÇÃO] Permissão fictícia concedida após verificação.");resolved.recordSlaResolution(Instant.now().minusSeconds(600),resolved.getCreatedAt().plusSeconds(86400));tickets.saveAndFlush(resolved);
        jdbc.update("INSERT INTO public_demo_installation(id,deployment_id,created_at) VALUES(1,?,?)",settings.deploymentId(),java.sql.Timestamp.from(Instant.now()));
    }
    private static byte[] image(){try{var image=new java.awt.image.BufferedImage(180,80,java.awt.image.BufferedImage.TYPE_INT_RGB);var graphics=image.createGraphics();graphics.setColor(new java.awt.Color(24,49,83));graphics.fillRect(0,0,180,80);graphics.setColor(new java.awt.Color(22,131,216));graphics.fillRect(15,15,150,50);graphics.setColor(java.awt.Color.WHITE);graphics.fillRect(30,30,120,20);graphics.dispose();var bytes=new java.io.ByteArrayOutputStream();javax.imageio.ImageIO.write(image,"png",bytes);image.flush();return bytes.toByteArray();}catch(Exception failed){throw new IllegalStateException("Não foi possível preparar a imagem fictícia.");}}
}
