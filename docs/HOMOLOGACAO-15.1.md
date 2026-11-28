# Etapa 15.1 — Preparação da demonstração na internet

Data: **28/11/2026**. Base publicada: e68b331. Escopo: preparação, isolamento e homologação local/CI. **Aplicação pública ainda não criada nem validada**; nenhuma conta externa, método de pagamento ou domínio foi contratado. Vídeo, LinkedIn e chatbot não iniciados.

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

## Pendências para publicação real

1. **Autorização explícita** para usar/criar contas Neon Free e Render Hobby/Free, conectar apenas este repositório e publicar a demonstração fictícia no subdomínio gratuito. Se houver pedido de cartão, plano pago ou permissão adicional, parar essa ação.
2. Criar banco Neon vazio e independente e configurar os segredos de runtime no painel protegido; não importar .env, backup, conta ou DPAPI principal. Reimplantações do mesmo banco mantêm seu DeploymentId; gerar novo UUID é para nova instalação, não para redefinir contas existentes.
3. Executar deploy manual e validar no endereço externo **TLS/HTTPS real, CORS, regiões, cold start, cotas, três perfis, funcionalidades e persistência**. Ainda não há evidência de deploy público ou disponibilidade dos provedores para esta conta.
4. Conservar meios protegidos de acesso à demo e acompanhar cotas. O Free pode suspender e não substitui infraestrutura comercial ou backup independente. Não aumentar plano, adicionar cartão, abrir túnel para o principal ou habilitar seed legado para contornar limitações.

Publicar código e documentação no GitHub faz parte desta entrega; publicar a aplicação exige a autorização acima. As etapas seguintes permanecem fora do escopo.
