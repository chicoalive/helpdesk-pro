# Etapa 15.1 — Publicação e homologação da demonstração

Preparação: **28/11/2026**, a partir de e68b331. Publicação autorizada e homologação externa: **30/11/2026**, com a versão **c18ae39**. A demonstração está disponível em **[meu-assistente-ti-demo.onrender.com](https://meu-assistente-ti-demo.onrender.com)**, separada da instalação principal. Nenhum cartão, plano pago ou domínio pago foi cadastrado. Vídeo, LinkedIn e chatbot não iniciados. Os resultados locais anteriores permanecem registrados abaixo.

## Publicação real e homologação externa — 30/11/2026

### Recursos efetivamente criados

| Recurso | Configuração conferida no provedor |
| --- | --- |
| Render | Um Web Service `meu-assistente-ti-demo`, Docker, **Free: US$ 0/mês, 0,1 CPU, 512 MB**, Virginia, uma instância. Workspace Hobby, sem cartão. Nenhum PostgreSQL Render, disco persistente, réplica, preview ou recurso pago. |
| Origem pública | `https://meu-assistente-ti-demo.onrender.com`, confirmada pelo Render; Angular e `/api` na mesma origem. Health check `/healthz`. Certificado aceito pelo cliente padrão, sem desabilitar validação TLS; HTTP redireciona para HTTPS. |
| Neon | Projeto `meu-assistente-ti-demo`, **Free**, PostgreSQL 15 em AWS US East 1/N. Virginia; banco exclusivo `mati_demo_7daa1ffc`, um compute fixo de **0,25 CU**, suspensão após inatividade. Banco vazio confirmado antes do deploy; nenhuma importação do principal. |
| Conexão | Endpoint direto Neon, sem pooler. `sslmode=verify-full`, truststore da JVM e `DefaultJavaSSLFactory`. Verificação independente com libpq confirmou TLS 1.3 e certificado/hostname verificados. A consulta `pg_stat_ssl` retornou false; por isso a comprovação do TLS foi feita no cliente, sem extrapolar o resultado para os enlaces internos do provedor. |
| Atualizações | `Auto-Deploy = Off`; imediatamente após criar o Blueprint, `Auto Sync = No`, com `Sync paused` confirmado. Repositório importado pela URL pública; nenhuma instalação adicional do GitHub App ou autorização de outros repositórios foi necessária. |
| Segredos | Novos valores exclusivos para esta instalação, gerados criptograficamente e protegidos com DPAPI/ACL do usuário Windows fora do Git. Conexão Neon também protegida. Valores privados conferidos no Render sem impressão, argumentos, arquivos de texto ou inclusão no frontend. |

A ativação ocorreu somente após aprovação final do proprietário para clicar em **Deploy Blueprint**. O Blueprint criou o serviço e atualizou a referência `PUBLIC_DEMO_ORIGIN` em duas operações: a primeira tentativa foi recusada pela validação de configuração; a segunda ficou **Live**, sem alterar código ou reduzir controles. A sequência é compatível com a referência ainda não resolvida no primeiro início, mas a mensagem genérica de proteção não identifica qual campo estava inválido naquela tentativa. A origem HTTPS exata e todos os demais valores efetivos foram conferidos posteriormente. O painel registrou **2 min 49 s** para o deploy bem-sucedido; esse valor não é uma medição de despertar após inatividade.

### Testes pelo endereço HTTPS real

**33 verificações funcionais passaram**, seguidas de **19 verificações após reinício**. As chamadas usaram somente contas e dados fictícios no Neon, com respostas/corpos sensíveis mantidos em memória. Resultados observados:

| Verificação | Resultado real |
| --- | --- |
| Prontidão, TLS e proxy | `/healthz` retorna 200/UP após bootstrap; tela de login 200; HTTP→HTTPS; CSP, HSTS, nosniff, DENY e Permissions-Policy presentes. |
| Três perfis | ADMIN, TECHNICIAN e REQUESTER autenticam pela API pública e pela interface. Novas contas dos três perfis também autenticam e respeitam suas permissões. |
| Gestão administrativa | ADMIN cadastrou os três perfis; Técnico/Solicitante recebem 403 ao listar/criar usuários, inclusive tentativa de criar ADMIN. Sem autenticação, listagem retorna 401. Respostas não incluem senha/hash ou versão interna de sessão. |
| Equipamentos | ADMIN cadastrou um ativo fictício; Técnico não cadastra; Solicitante não acessa listagem administrativa e pode consultar os equipamentos disponíveis. |
| Chamados | Solicitante abriu chamado de equipamento; ADMIN atribuiu Técnico; tentativa de atribuição pelo Solicitante recebeu 403. Técnico iniciou e resolveu com solução; data de resolução, prazo e situação de SLA presentes. |
| Comentários e imagens | Comentário persistido; upload de PNG sintético e download 200, com SHA-256 dos bytes iguais. Imagem de 180×80 carregada na interface. |
| Auditoria | Cinco eventos do chamado; auditoria transacional dos quatro cadastros com ator, destino e perfil corretos; eventos de solicitação, aprovação, emissão de autorização e redefinição de senha. |
| Recuperação | Resposta genérica 202 para conta existente/inexistente; ADMIN autorizou a conta fictícia de teste; redefinição 200; reutilização do código 400; JWT anterior 401; nova senha permite login. Sem serviço de e-mail. |
| Superfície pública | Swagger/OpenAPI, Actuator, manutenção, recuperação emergencial, provisionamento, `.env` e `.git/config` retornam 404 nas rotas verificadas. CORS não concede acesso à origem externa não autorizada. |
| Reinício real no Render | Reiniciado somente o serviço demonstrativo. Três perfis continuam autenticando; solução, comentário e bytes do anexo preservados. Comparação das impressões canônicas de oito tabelas confirmou usuários, chamados, ativos, comentários, auditorias e migrações idênticos. |
| Arquivos e identidade | HTML, JavaScript e CSS de entrada comparados em memória com os sete valores protegidos da demonstração: nenhuma correspondência. Foto `capa4.jpg` e `logo-principal.svg` baixadas do HTTPS têm os mesmos bytes dos originais locais. |
| Logs e inspeção visual | Segredos conhecidos/JWT não encontrados nos logs de aplicação visíveis inspecionados. Login desktop 1366×768 e celular 390×844, usuários, fila/detalhe/anexo do Técnico e abertura do Solicitante inspecionados; nenhum erro/aviso no console observado. |

O roteiro de homologação inicialmente enviou `AVAILABLE`, que não é um estado válido de ativo, e recebeu 400. O roteiro foi corrigido para `IN_USE`, preservando os usuários já criados e sem duplicações. Não foi necessária mudança na aplicação.

<!-- PUBLIC_COLD_START_RESULT -->
**Partida após suspensão natural:** nenhuma requisição do agente à aplicação entre 19h38min24s e 19h54min31s (Brasília), total de **967 s, ou 16 min 7 s**, com a aba de teste fechada e sem keep-alive artificial. A primeira sondagem HTTPS começou às 19h54min31s; `/healthz` retornou **200/UP, com `X-Environment: public-demo`, após 159,6 s (aproximadamente 2 min 40 s)**, às 19h57min11s. Os logs confirmaram nova instância e novo início do Spring Boot. Sete tentativas tiveram timeout de 20 s enquanto o serviço despertava; a oitava obteve a prontidão, sem desabilitar TLS. Essa é a medição externa deste teste, não uma garantia de tempo máximo para outras partidas.
<!-- /PUBLIC_COLD_START_RESULT -->

Após o despertar, as 19 verificações de leitura/autenticação foram repetidas com sucesso: três logins válidos, permissões preservadas, solução/comentário/anexo acessíveis e impressões canônicas das oito tabelas iguais ao estado anterior ao reinício. Nenhum cadastro ou redefinição adicional foi realizado nessa repetição.

A [CI da versão implantada c18ae39](https://github.com/chicoalive/helpdesk-pro/actions/runs/46154924833) foi reconferida: `build-and-test`, `operations-windows` e `public-demo-isolated` concluídos com sucesso, mantendo a referência de **544 testes backend, 250 frontend e 11 verificações Windows**. O build real no Render também passou. A publicação não exigiu alteração de código, migração adicional ou redesenho; nesta homologação foram atualizados somente README, este relatório, guia de implantação e ROADMAP.

### Persistência e isolamento

Estado fictício após os testes e reinício: **7 usuários ativos (2 ADMIN), 4 chamados, 4 ativos de TI, 3 comentários, 2 anexos (1.006 bytes), 5 auditorias de chamados, 8 auditorias de usuários e 1 auditoria de ativo**. Os quatro usuários adicionais são identificados como homologação/recuperação fictícia; nenhum foi criado no principal. Todos os e-mails do Neon terminam em `@demo.example`. Marcador da instalação coincide com o DeploymentId protegido; V1–V11 e V11.1 aplicadas com sucesso.

Oito impressões canônicas antes/depois do reinício coincidem. A consulta de auditoria confirmou quatro operações `USER_CREATED`, com administrador responsável e perfis corretos. As outras quatro são `PASSWORD_RECOVERY_REQUESTED`, `PASSWORD_RECOVERY_APPROVED`, `PASSWORD_RESET_AUTHORIZATION_ISSUED` e `PASSWORD_RESET_COMPLETED`. Nenhuma senha, hash, JWT ou autorização foi incluída neste relatório.

A verificação do principal após os testes confirmou **5 usuários (4 ativos, 2 registros ADMIN/1 ativo), 7 chamados, 4 ativos, 21 auditorias de chamados, 1 auditoria administrativa, 0 comentários e 1 anexo de 185 bytes**, com registros históricos idênticos. Administrador Principal autentica (200), administrador antigo inativo é recusado (401), V1–V11 e volume/contêiner PostgreSQL preservados. Seed false; aplicação somente em localhost; backups e DPAPI principal iguais e recuperáveis. Não houve atualização de imagem, migração, alteração de conta ou reinício do principal durante a publicação.

A comparação adicional dos bundles públicos com novas leituras de segredos reais foi **bloqueada pela revisão automática de segurança**, respeitada sem contorno. A inspeção de arquivos públicos utilizou somente segredos da demonstração. O isolamento também foi verificado no manifesto, valores de runtime e lista permitida do `.dockerignore`; não foram fornecidos segredos/configurações/backup do principal ao Render ou ao Neon. Essa inspeção não equivale a uma auditoria dos sistemas internos dos provedores.

### Custos e limites observados

Render: plano Free selecionado, uma instância; **No card on file**, total acumulado e projetado **US$ 0,00**. Na consulta após os testes, o painel indicava 0,25 h/750 h, 1 min/500 min de pipeline e tráfego ainda arredondado em 0 MB/5 GB. Contadores podem ter atraso. Neon confirmou **Free Plan / Current plan / US$ 0/mês**; adicional de US$ 5 não ativado, nenhum cartão ou crédito de AI Gateway adicionado. Não foram selecionados upgrades, discos, domínios ou outros recursos pagos.

Não há SLA comercial. Manter as cotas monitoradas e jamais adicionar cartão/upgrade para contorná-las sem nova autorização. O endpoint Neon exige senha/TLS; rede privada/IP allowlist não foi contratada. A superfície pública da aplicação não contém função de recuperação emergencial.

### Limitações registradas

- Em 390 px, o cabeçalho de usuários com o nome fictício longo produziu documento de 404 px; abertura do Solicitante, 391 px. Login sem excesso horizontal. Formulários e fluxos foram acessíveis, mas há pequeno acabamento responsivo pendente; a identidade aprovada não foi redesenhada.
- Nginx em usuário sem privilégios emite aviso ao tentar abrir o log padrão antes de ler a configuração; durante o boot Java ocorrem erros transitórios de upstream no health check. O serviço só foi considerado pronto após 200/UP. Não foi observado segredo nesses logs. Nenhum controle foi desabilitado para remover os avisos.
- O Free pode suspender, limitar recursos ou ficar indisponível. Não usar para dados reais; conservar os meios protegidos de acesso. Encerramento/suspensão e recuperação das credenciais estão no guia de implantação.

## Hospedagem escolhida

**Render Hobby/Free para Angular + Nginx + Java 21, com PostgreSQL Neon Free dedicado.** A mesma origem HTTPS atende o Angular e /api; anexos permanecem no banco. A seleção, alternativas descartadas, condições de cartão/cobrança e roteiro exato estão no [guia de implantação](IMPLANTACAO-DEMONSTRACAO.md).

Os limites oficiais atuais incluem 512 MB/0,1 CPU e suspensão após 15 minutos no [Render Free](https://render.com/docs/free), e banco permanente gratuito com 1 GB/projeto e 100 CU-h/mês no [Neon Free](https://neon.com/pricing). Não é ambiente de produção comercial nem promessa de disponibilidade. Sem cartão/upgrade: atingir cotas interrompe funcionamento/gravações em vez de autorizar cobrança. Reconfirmar condições no painel antes de criar recursos.

## Arquivos e comportamento implementados

| Componente | Arquivos e resultado |
| --- | --- |
| Backend exclusivo de demonstração | demo/PublicDemoSettings, PublicDemoConfiguration, PublicDemoBootstrap, PublicDemoGuard e PublicDemoHealth: validação antes do pool/migração, identidade de instalação, bootstrap transacional, limites e prontidão sem informações internas. |
| Integração com segurança existente | SecurityConfig adiciona o filtro/prontidão somente quando o perfil está ativo. BackendApplication recusa manutenção na demonstração. Regras normais de conta ativa, perfil, versão de sessão, propriedade e recuperação são preservadas. |
| Configuração e migração | application-public-demo.properties e db/public-demo/V11_1__public_demo_installation.sql. **V1–V11 não alteradas.** A migração 11.1 só é descoberta no perfil demonstrativo; sua numeração permite futuras V12+ sem bloquear a evolução. |
| Imagem e proxy | deployment/public-demo/Dockerfile, start.sh, nginx.conf.template; .dockerignore com lista permitida de fontes e .gitattributes para o entrypoint Linux. Build de produção Angular/Java, usuário 10001, memória JVM limitada e apenas Nginx exposto. |
| Deploy manual | render.blueprint.yaml, sem segredo ou banco embutido, plano free e auto deploy off. Não existe manifesto automático na raiz nem job de publicação. |
| Operação de demonstração | Test-PublicDemo.ps1 cria laboratório independente; New-PublicDemoSecrets.ps1 gera segredos da futura nuvem em DPAPI; Copy-PublicDemoSecret.ps1 transfere um valor sem imprimi-lo e recusa histórico/sincronização da área de transferência habilitados. |
| Dependências | package.json e package-lock.json: Angular runtime/compiler 22.2.7, CLI/build 22.2.8 e Zod 4.6.6, com resolução consistente e auditoria sem avisos. Nenhuma mudança em frontend/src ou frontend/public. |
| Testes e documentação | Três classes PublicDemo*Test, novo job public-demo-isolated no CI, README, ROADMAP e guia de implantação. Rotinas Windows anteriores preservadas. |

Todos os arquivos Java ficam em backend/src/main/java/com/helpdeskpro/backend, testes em backend/src/test/java/com/helpdeskpro/backend/demo e recursos em backend/src/main/resources. A identidade Meu Assistente TI, login, logo e fotografia capa4 foram preservados; hashes da fotografia e da logo na imagem correspondem aos originais.

## Isolamento e segurança

- Banco/volume/rede novos com prefixo mati-demo-, sem restauração do principal, porta PostgreSQL publicada ou ligação à rede principal. Aplicação local somente em 127.0.0.1 e porta livre. Fonte de dados exige PUBLIC_DEMO_*; não usa DB_URL/JWT_SECRET privados do principal.
- Na nuvem, exige banco mati_demo_ dedicado no Neon, conexão direta (pooler transacional recusado), certificado/hostname verificados e origem HTTPS exata. HTTP local só funciona com opção explícita de laboratório, que recusa URL Neon. Banco existente sem marcador correspondente é recusado antes de migração; o teste de recusa mantém seu registro preexistente intacto.
- O seed antigo permanece desabilitado. O bootstrap novo exige ativação explícita e senhas fortes distintas fornecidas pelo responsável. Cria apenas três perfis, três equipamentos, três chamados, dois comentários e uma imagem sintética identificados como fictícios. Não modifica senhas/perfis/dados ao reiniciar. O teste funcional cria uma quarta conta fictícia exclusivamente para recuperação.
- Senhas e JWT gerados criptograficamente, específicos de cada laboratório; valores futuros da nuvem gerados separadamente em DPAPI. Arquivos protegidos fora do repositório. Nenhum segredo nos argumentos, relatórios ou imagem de build. Acesso ao daemon/provedor é acesso privilegiado às variáveis de runtime.
- Limites de contas/ativos/chamados/comentários/anexos, JSON e requisições reduzem consumo. Mutação serializada com advisory lock de banco também entre instâncias. Autorização por perfil antecede o filtro de limites; não há cadastro administrativo público.
- Swagger/OpenAPI desativados; arquivos ocultos, Actuator e rotas de manutenção bloqueados. CLI da imagem recusa recover-admin/provision-admin; nenhuma função emergencial HTTP adicionada. Logs sem acesso HTTP, corpos ou parâmetros SQL. Prontidão somente UP/DOWN depois do bootstrap confirmado.
- Recuperação normal sem e-mail: solicitação genérica, verificação humana por ADMIN autenticado, autorização temporária e individual, consumo único e revogação do JWT. Não inventado serviço SMTP. Perda do único ADMIN e dos meios protegidos continua sem recuperação anônima pública; ver guia.

## Resultados efetivamente obtidos

| Verificação | Resultado |
| --- | --- |
| Backend completo, H2 e PostgreSQL real isolado | **544 aprovados, 0 falhos, 0 pulados**. Inclui recusa de banco não marcado, reinicialização idempotente, TLS/configuração, três perfis, CORS, quotas e bloqueio concorrente. |
| Migrações sem superusuário | V1–V11 e V11.1 executadas por proprietário de banco sem SUPERUSER, CREATEDB ou CREATEROLE. Principal continua com onze migrações. |
| Frontend | **250 aprovados em 24 arquivos**, após as atualizações de dependências. |
| Windows operacional | **11 verificações aprovadas, 0 falhas**; nenhuma recuperação real executada. |
| Builds | bootJar Java 21 e Angular production aprovados; imagem completa construída. Permanecem dois avisos anteriores de orçamento CSS, sem erro de build. |
| Auditoria de dependências npm | **0 vulnerabilidades**, incluindo desenvolvimento, na nova resolução. Antes: avisos altos em Router/Zod. Os avisos Router eram específicos de SSR; esta aplicação é SPA, conforme os [avisos do projeto Angular](https://github.com/angular/angular/security/advisories/GHSA-62vg-58rm-qff7). A correção foi aplicada mesmo assim. |
| Jornada HTTP por Nginx real | Três logins; ADMIN lista/cadastra, Técnico/Solicitante recebem 403 na administração; chamado com equipamento, atribuição, atendimento, SLA, comentário, upload/leitura de PNG e auditoria. |
| Recuperação HTTP | Respostas iguais para e-mail existente/ausente; aprovação autenticada; nova senha funciona; código reutilizado recebe 400; JWT anterior recebe 401. Nenhuma conta real usada. |
| Reinício e persistência | Aplicação e PostgreSQL reiniciados; registros de contas e chamados, incluindo os bytes dos anexos, comparados integralmente e iguais. Três logins novamente aprovados; bootstrap não redefine credenciais. |
| Recursos do contêiner | 512 MiB e 0,1 CPU impostos pelo Docker; partida fria final **166,3 s**, reinício **174,9 s**; consumo observado ao final **279,2 MiB/512 MiB**, sem OOM. Estes números locais não medem a infraestrutura real do Render. |
| Segurança HTTP/CLI e logs | Swagger/Actuator/rotas internas/arquivo oculto recebem 404; manutenção CLI recebe 64; logs de aplicação e PostgreSQL comparados em memória com senhas/JWT/código temporário, sem correspondências. |
| Inspeção visual real | Desktop 1440×900 e celular 390×844: login, usuários/ativos para ADMIN, fila/detalhe/anexo para Técnico e abertura para Solicitante. PNG carregado com 180×80 pixels; nomes acentuados corretos; nenhum erro no console observado. Sem redesenho. |
| Limite visual observado | Nome fictício longo pode produzir pequeno excesso horizontal no cabeçalho do formulário em 390 px (documento 391 px). Acabamento anterior preservado; não realizada alteração de layout nesta etapa. |
| Publicação/CI | CI inclui regressões, auditoria npm, verificações Windows e jornada da imagem em PostgreSQL isolado. Resultado da execução publicada: [workflow CI](https://github.com/chicoalive/helpdesk-pro/actions/workflows/ci.yml). Não existe job de deploy público. |

As primeiras execuções identificaram e corrigiram associação transiente de comentário no bootstrap e prontidão anterior ao commit da instalação. O teste de jornada também passou a selecionar equipamento em uso sem chamado duplicado e a reutilizar PNG sintético válido, em vez de fixture inválida. Uma reaplicação redundante de ACL em diretório privado existente exigiu privilégio de auditoria do Windows; a rotina agora valida a proteção existente e salva DPAPI antes de iniciar contêineres. Repetição e leitura protegida validadas sem reduzir permissões. Os resultados acima consideram as execuções corrigidas. Não houve teste destrutivo no principal.

## Integridade da instalação principal

Reutilizados os contêineres, volume e imagens homologadas da 14.2.5. PostgreSQL saudável; backend em localhost:8080, frontend em localhost:4200; banco sem porta publicada; seed false. Não foram aplicados código, imagem ou migração 15.1 no principal.

Comparação canônica dos registros históricos e verificações de backup/credencial:

- **5 usuários**, 4 ativos; **2 registros ADMIN, 1 ativo**. Administrador Principal autentica com HTTP 200; conta administrativa antiga inativa recebe 401. Senhas, perfis e estados reais não alterados.
- **7 chamados, 4 ativos de TI, 21 auditorias de chamados, 1 auditoria administrativa, 0 comentários e 1 anexo de 185 bytes**, preservados. Relações e campos históricos comparados, não apenas contagens.
- Flyway V1–V11 e checksums existentes preservados; nenhum evento de manutenção real acrescentado. Contêiner/volume PostgreSQL originais mantidos.
- Backups validados continuam disponíveis com hashes iguais; arquivo DPAPI principal permanece igual e recuperável. Nenhuma credencial, backup ou configuração privada copiados para a demonstração/Git.
- Revisão de arquivos candidatos ao Git e comparação em memória com segredos reais locais não encontraram correspondências. .gitignore já protege os formatos privados; .dockerignore impede sua entrada no contexto da imagem.

## Checklist histórico da preparação para publicação

Os itens 1–3 abaixo foram executados na publicação autorizada de 30/11/2026, conforme os resultados externos no início deste relatório. O item 4 é uma obrigação operacional contínua. O texto registra o estado da preparação de 28/11/2026, anterior à criação das contas e recursos.

1. **Autorização explícita recebida**, incluindo aprovação final antes de clicar em Deploy Blueprint. Nenhum cartão/plano pago ou permissão adicional contratado.
2. **Banco Neon independente criado e verificado vazio**, segredos protegidos e configurados no runtime; nenhuma importação do principal. Reimplantações do mesmo banco mantêm seu DeploymentId; novo UUID é para nova instalação, não para redefinir contas existentes.
3. **Deploy manual executado**, com resultados reais de TLS/HTTPS, CORS, regiões, cotas, três perfis, funcionalidades, reinício e persistência registrados no início deste relatório. A medição de partida fria possui registro próprio, separado dos tempos locais/CI e do deploy.
4. Conservar meios protegidos de acesso à demo e acompanhar cotas. O Free pode suspender e não substitui infraestrutura comercial ou backup independente. Não aumentar plano, adicionar cartão, abrir túnel para o principal ou habilitar seed legado para contornar limitações.

Publicar código e documentação no GitHub faz parte desta entrega; a autorização pública foi concedida somente à demonstração descrita. Novos deploys/recursos exigem autorização e as etapas seguintes permanecem fora do escopo.
