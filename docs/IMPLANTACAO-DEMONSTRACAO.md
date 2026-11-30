# Demonstração independente — Etapa 15.1

Consulta inicial de preços e limites: **28/11/2026**. **Publicação real autorizada em 30/11/2026:** [Meu Assistente TI · Demonstração](https://meu-assistente-ti-demo.onrender.com), Render Web Free + Neon Free, sem cartão. Condições gratuitas e valores efetivos conferidos nos painéis. Resultados e limites em [HOMOLOGACAO-15.1.md](HOMOLOGACAO-15.1.md). A instalação principal continua independente. Não usar dados reais, backups ou credenciais da instalação principal. Novos recursos, permissões, planos ou futuras publicações continuam exigindo autorização.

## Operação da demonstração publicada

- Render: serviço `meu-assistente-ti-demo`, Docker Free, Virginia, uma instância de 0,1 CPU/512 MB; mesma origem HTTPS para Angular e `/api`; health check `/healthz`.
- Neon: projeto `meu-assistente-ti-demo`, PostgreSQL 15 Free, AWS N. Virginia, banco exclusivo `mati_demo_7daa1ffc`, conexão direta com TLS verificado, compute fixo de 0,25 CU. Nenhum backup do principal foi importado.
- **Auto-Deploy Off** no serviço e **Auto Sync No** no Blueprint, verificados após a criação. O código implantado é `c18ae39`; commits posteriores de documentação não autorizam nem provocam atualização pública.
- Seed antigo false; `prod,public-demo` e `APP_PUBLIC_DEMO_ENABLED=true` explícitos. Segredos somente em variáveis privadas de runtime. Não substituir o DeploymentId, banco ou senhas para reiniciar/reimplantar a mesma instalação.
- A importação usou a URL pública deste repositório, sem conceder acesso adicional a outros repositórios. Não é necessário instalar o GitHub App para repetir esse fluxo manual.

### Acesso e credenciais fictícias

Contas iniciais: `administrador@demo.example` (ADMIN), `tecnico@demo.example` (TECHNICIAN), `solicitante@demo.example` (REQUESTER). Senhas distintas e exclusivas não são publicadas. A homologação acrescentou quatro contas fictícias identificadas como teste e cujas credenciais também permanecem protegidas.

No mesmo usuário Windows utilizado na instalação, o arquivo da nuvem fica em `$env:LOCALAPPDATA\MeuAssistenteTI\public-demo-cloud\public-demo-ID.clixml`. Use o caminho registrado pelo instalador para **esta** demonstração; não use o DPAPI da instalação principal nem um arquivo de outro laboratório. Para copiar a senha sem imprimi-la:

```powershell
$arquivoDemo = Join-Path $env:LOCALAPPDATA 'MeuAssistenteTI\public-demo-cloud\public-demo-ID.clixml'
pwsh -File deployment/public-demo/Copy-PublicDemoSecret.ps1 -ProtectedFile $arquivoDemo -Key PUBLIC_DEMO_ADMIN_PASSWORD
# Cole exclusivamente no login HTTPS autorizado; depois:
Set-Clipboard -Value $null
```

Substitua `ID` pelo identificador do arquivo protegido registrado na implantação. Para Técnico/Solicitante, troque a chave por `PUBLIC_DEMO_TECHNICIAN_PASSWORD`/`PUBLIC_DEMO_REQUESTER_PASSWORD`. O utilitário recusa histórico/sincronização de clipboard habilitados. Não imprimir valores, enviar ao chat, registrar transcrição ou salvar texto sem proteção. DPAPI depende do usuário Windows; perda do arquivo/perfil não é resolvida pelo bootstrap e não habilita manutenção HTTP pública.

### Consumo, suspensão e encerramento

1. **Render → Workspace → Billing:** acompanhar Free Instance Hours (750 h), Included Bandwidth (5 GB), Pipeline Minutes (500 min), cartão ausente e total em US$ 0. **Serviço → Compute:** manter Free e uma instância; não selecionar upgrade/autoscaling. **Serviço → Settings:** conferir Auto-Deploy Off. **Blueprint → Settings:** conferir Auto Sync No.
2. **Neon → projeto → Usage e Billing:** manter Free e compute 0,25 CU; acompanhar compute, armazenamento e transferência. Contadores podem ter atraso. Não ativar o adicional pago, créditos, upgrade ou método de pagamento. O banco permanece enquanto o compute suspende; guardar somente dados fictícios.
3. Para pausar, **Render → serviço → Settings → Suspend Web Service**. Isso não apaga o banco Neon. Confirmar o serviço certo; não usar scripts/Compose do principal para controlar a nuvem. O Neon suspende compute após inatividade.
4. Para encerrar definitivamente, revisar/exportar apenas os dados fictícios que deseja conservar e, mediante autorização específica, desconectar o Blueprint e excluir o serviço Render e o projeto Neon **da demonstração**. Exclusão do projeto remove o banco e exige confirmação; não realizar como rotina de manutenção. Nunca selecionar projetos/volumes/backups principais. Remover segredos privados da demonstração somente após confirmar que não serão mais necessários.

Não utilizar pings para impedir a suspensão gratuita. Uma partida fria pode demorar minutos; a medição externa e as limitações visuais estão no relatório. Recuperação normal continua manual, com verificação de identidade e autorização temporária por ADMIN; não há integração de e-mail.

## Escolha e alternativas

| Opção | Limites relevantes e persistência | HTTPS, cartão e cobrança | Decisão |
| --- | --- | --- | --- |
| Render Free (Docker) | 0,1 CPU, 512 MB; 750 h/mês compartilhadas; dorme após 15 min. Disco efêmero, sem volume persistente gratuito. | Subdomínio onrender.com e TLS gerenciados. Usar Hobby/Free **sem método de pagamento**: esgotamento suspende serviço/builds. | Angular/Nginx e Java no mesmo contêiner. [Recursos](https://render.com/docs/compute-plans), [limitações](https://render.com/docs/free), [TLS](https://render.com/docs/tls). |
| Neon Free (PostgreSQL) | 100 CU-h/projeto/mês, 1 GB/projeto, 20 GB totais, 5 GB de transferência/projeto. Compute dorme após 5 min; dados permanecem. | US$ 0, sem cartão e sem prazo de trial. Cotas suspendem compute ou impedem novas gravações; não apagam os dados. | Banco exclusivo da demonstração. [Preço e consequências das cotas](https://neon.com/pricing), [plano](https://neon.com/docs/introduction/plans). |
| Render PostgreSQL Free | 1 GB; expira em 30 dias e pode ser excluído após a carência. | Gratuidade temporária, sem backups gerenciados. | Descartado para demonstração duradoura. [Fonte](https://render.com/docs/free). |
| Railway Free | US$ 1 de recursos/mês; até 0,5 GB RAM/serviço, volume de 0,5 GB. Dorme após 5–10 min; interrompe ao esgotar crédito. | Sem cartão; domínio railway.app. Trial inicial é diferente do Free permanente. | Alternativa, mas CPU/RAM/banco disputam orçamento muito pequeno. [Fonte](https://docs.railway.com/pricing/free-plan). |
| Koyeb | Instância gratuita pequena; PostgreSQL gratuito com tempo ativo limitado. | Exige cartão, pré-autorização de US$ 29 e pode cobrar plano selecionado no cadastro. | Descartado por exigir cartão e trazer risco de cobrança. [Fonte](https://www.koyeb.com/docs/faqs/pricing). |
| Cloudflare Pages | Frontend estático: 500 builds/mês, 20 mil arquivos e 25 MiB/arquivo. Não hospeda esta JVM/PostgreSQL. | Domínio pages.dev/TLS; necessidade de cartão nesta combinação não validada. | Viável para Angular, mas exigiria API separada e outra origem. [Limites](https://developers.cloudflare.com/pages/platform/limits/). |

Render Hobby inclui **5 GB de saída** e **500 minutos de build/mês**, compartilhados pelo workspace. Não cadastrar cartão nem selecionar recursos pagos; o limite de gasto de build não limita todos os tipos de cobrança. Se o cadastro exigir cartão, interromper. Monitorar o painel antes/depois de cada demonstração. [Tráfego](https://render.com/docs/outbound-bandwidth), [builds](https://render.com/docs/build-pipeline).

A escolha é uma inferência técnica a partir desses limites, validada em contêiner local limitado, não uma garantia de disponibilidade dos provedores. Planos podem mudar. Sem SLA; partidas frias do Java podem demorar mais que o tempo típico anunciado pelo Render. Tráfego elevado para banco externo pode causar suspensão. Não usar pings para contornar suspensão.

## Arquitetura

```mermaid
flowchart LR
    B[Navegador] -->|HTTPS, mesma origem| R[Render Free: Nginx + Angular]
    R -->|/api, loopback interno| J[Spring Boot Java 21]
    J -->|JDBC com verificação TLS| N[(Neon Free: mati_demo_ exclusivo)]
    L[Instalação principal local] --- X[Sem conexão, cópia ou túnel para a demo]
```

Um único serviço HTTP, sem build de segredos no Angular. A API Java escuta apenas em 127.0.0.1:8081 dentro do contêiner; Nginx usa a porta atribuída pelo Render. Anexos PNG/JPEG permanecem em bytea no PostgreSQL, não no disco efêmero. Não há serviço de e-mail, storage externo, chatbot ou endpoint público de manutenção.

## Homologação local reproduzível

PowerShell 7.4+, Docker Linux local. Execute na raiz do repositório:

```powershell
docker build -f deployment/public-demo/Dockerfile -t meu-assistente-ti:15.1-demo .
pwsh -File deployment/public-demo/Test-PublicDemo.ps1 -KeepRunning
```

O script gera segredos em memória com gerador criptográfico e cria rede, volume e banco novos, todos com prefixo aleatório mati-demo-. O PostgreSQL não publica porta; a aplicação publica somente 127.0.0.1 em porta livre. O Docker recebe **nomes** das variáveis, sem valores em argumentos. Não lê .env, credenciais administrativas ou backups do principal. Recusa contexto Docker remoto. Sem KeepRunning, para somente os dois contêineres criados; não apaga volumes. Falhas também param somente o laboratório.

KeepRunning salva as credenciais fictícias em arquivo DPAPI do usuário Windows, com ACL restrita, fora do repositório. A saída informa endereço, nomes e caminho protegido, nunca senhas/tokens. Não execute com transcrição, depuração ou captura de variáveis. Quem controla o daemon Docker/provedor controla as variáveis do contêiner; não conceder esse acesso a avaliadores.

## Preparar segredos da hospedagem

Gerar **novos valores**, sem reutilizar nem os da homologação local:

```powershell
pwsh -File deployment/public-demo/New-PublicDemoSecrets.ps1
```

O utilitário informa DeploymentId e ProtectedFile. Só o mesmo usuário Windows pode recuperar os valores; conservar cópia protegida de contingência fora do Git. Para transferir um valor ao painel autorizado, desabilitar histórico/sincronização da área de transferência e executar:

```powershell
pwsh -File deployment/public-demo/Copy-PublicDemoSecret.ps1 -ProtectedFile C:\caminho\privado\public-demo-ID.clixml -Key PUBLIC_DEMO_ADMIN_PASSWORD
# Após colar no destino autorizado:
Set-Clipboard -Value $null
```

Nunca usar Write-Output para segredos, arquivos .env de demonstração no Git, senha em URL JDBC, argumentos --env CHAVE=valor, dumps ou tokens em relatórios. Segredos são somente variáveis protegidas de runtime, não build args.

## Publicação — somente após autorização

1. Proprietário autoriza expressamente criação/uso de contas **Neon Free + Render Hobby/Free**, integração GitHub limitada a este repositório e publicação no subdomínio gratuito. Não adicionar cartão, assinatura, domínio pago ou DNS. Se alguma plataforma exigir isso, parar essa ação.
2. No Neon, criar projeto PostgreSQL 15 exclusivo, na região mais próxima de Virginia, com banco vazio chamado mati_demo_ seguido de identificador minúsculo. Usar endpoint **direto** para migrações e advisory locks (não pooler transacional), usuário proprietário desse banco, senha exclusiva do provedor e autoscaling máximo de 0,25 CU quando disponível. Não importar dumps. Revisar Free e cotas no painel.
3. No Render, iniciar a importação manual de um Blueprint a partir de main deste repositório e informar o caminho deployment/public-demo/render.blueprint.yaml. Revisar antes de aplicar: contexto raiz; Dockerfile deployment/public-demo/Dockerfile; Free; Virginia; health check /healthz; auto deploy **Off**. Não existe render.yaml automático na raiz. Nenhum PostgreSQL Render ou disco pago é necessário.
4. Preencher as variáveis sync:false no painel, sem enviá-las ao Git/relatório. PUBLIC_DEMO_ORIGIN é preenchida pela referência ao RENDER_EXTERNAL_URL do próprio serviço, já com a origem HTTPS exata atribuída pelo Render; não exige adivinhar o subdomínio antes do primeiro deploy. O manifesto não contém valores secretos. Não definir PUBLIC_DEMO_ALLOW_LOCAL_HTTP na nuvem. [Variáveis do Render](https://render.com/docs/environment-variables), [referências no Blueprint](https://render.com/docs/blueprint-spec).
5. Aplicar o Blueprint somente com a autorização de publicação: essa confirmação cria o serviço e inicia o primeiro deploy. Em seguida, em Settings do Blueprint, definir **Auto Sync = No**; essa opção é independente do Auto Deploy Off do serviço e impede que futuras alterações do manifesto sejam aplicadas automaticamente. A imagem rejeita argumentos/perfil incompatíveis. Prontidão exige migrações e bootstrap transacional concluídos; o Render admite até 15 minutos para o novo deploy. [Prontidão](https://render.com/docs/health-checks), [controle de sincronização](https://render.com/docs/infrastructure-as-code#disabling-automatic-sync).
6. Homologar **o endereço público real**: TLS válido, redirecionamento HTTP→HTTPS, nenhuma chamada mista, CORS, três logins, permissões, chamado/atribuição/SLA/comentário/imagem/ativo, recuperação manual, código não reutilizável, logout/revogação, reinício e persistência. Conferir quotas e logs redigidos. Registrar URL e resultados em HOMOLOGACAO-15.1.md antes de chamar o deploy de validado.

| Variável | Valor/origem |
| --- | --- |
| SPRING_PROFILES_ACTIVE | prod,public-demo |
| APP_PUBLIC_DEMO_ENABLED | true |
| APP_SEED_DEMO_ENABLED | false, obrigatório |
| PUBLIC_DEMO_DEPLOYMENT_ID | UUID gerado exclusivamente para esta instalação |
| PUBLIC_DEMO_ORIGIN | Referência automática ao RENDER_EXTERNAL_URL do próprio serviço (HTTPS, sem barra final) |
| PUBLIC_DEMO_DB_URL | jdbc:postgresql://HOST.neon.tech/mati_demo_IDENTIFICADOR?sslmode=verify-full&sslfactory=org.postgresql.ssl.DefaultJavaSSLFactory |
| PUBLIC_DEMO_DB_USER / PUBLIC_DEMO_DB_PASSWORD | Credencial exclusiva do projeto Neon |
| PUBLIC_DEMO_JWT_SECRET | Novo segredo criptográfico protegido |
| PUBLIC_DEMO_ADMIN_PASSWORD | Senha exclusiva do administrador fictício |
| PUBLIC_DEMO_TECHNICIAN_PASSWORD | Senha exclusiva do técnico fictício |
| PUBLIC_DEMO_REQUESTER_PASSWORD | Senha exclusiva do solicitante fictício |

A URL usa verificação de certificado **e hostname** com truststore da JVM; não usar sslmode=require nem NonValidatingFactory. [JDBC PostgreSQL](https://jdbc.postgresql.org/documentation/ssl/). O valor HOST representa o hostname completo, por exemplo incluindo região e provedor. Não copiar a URL de conexão com usuário/senha embutidos.

## Segurança e operação da demonstração

- O perfil recusa banco local habitual, origem HTTP pública, segredos fracos/repetidos, seed antigo habilitado e instalações não vazias sem marcador correspondente. Só permite HTTP local por opção explícita usada pelo laboratório, incompatível com URL Neon. Variáveis DB_URL/JWT_SECRET do principal não são usadas.
- V1–V11 permanecem iguais. **V11.1 fica em localização exclusiva public-demo** e só cria o marcador de identidade. No principal não existe migração nova a aplicar. O bootstrap grava três perfis, três equipamentos, três chamados, dois comentários e uma imagem sintética, todos identificados como demonstração; reinícios não redefinem senhas/perfis nem repõem dados alterados.
- Compartilhar credenciais de Solicitante/Técnico apenas com avaliadores autorizados. ADMIN fica com o responsável e avaliadores de confiança: ele pode alterar o conteúdo fictício. Não divulgar senha administrativa em README/login. Não coletar dados pessoais ou anexos reais.
- Limites da demonstração: 30 usuários, 30 equipamentos, 100 chamados, 300 comentários; anexos até aproximadamente 20 MiB agregados, além do limite existente de 2 MiB por imagem. Gravações serializadas e advisory lock entre instâncias; excesso responde 429. JSON até 32 KiB no proxy; login/recuperação até 4 KiB; rate limits no proxy. Não representam proteção completa contra abuso distribuído.
- Swagger/OpenAPI desabilitados; proxy bloqueia ferramentas internas, arquivos ocultos e rotas de manutenção. Não registra acesso HTTP/corpos, SQL ou parâmetros. /healthz retorna apenas UP/DOWN. API usa os mesmos controles de atividade, versão de sessão, propriedade e perfis já homologados.
- Recuperação normal: solicitação genérica; ADMIN verifica identidade por canal confiável e entrega autorização temporária individualmente; usuário escolhe senha. Sem envio automático de e-mail. Redefinição revoga JWT e consome código. Guardar segredos fora do navegador e não publicar autorizações em links.
- A contingência local da 14.2.5 não é executável pela imagem pública e não possui endpoint HTTP. Se o único ADMIN perder acesso e nenhum meio protegido recuperar sua credencial, **não há recuperação pública emergencial**: interromper a demonstração e planejar intervenção autorizada no ambiente fictício, preservando/exportando seus dados se necessário. O bootstrap não é backdoor de redefinição.
- Reinícios e suspensão mantêm o banco Neon; arquivos locais do Render são descartáveis. Antes de mudança de versão, exportar somente dados fictícios para armazenamento protegido externo; nunca sincronizar com backups principais. Não tratar o Free como backup de empresa.
- Não cadastrar cartão para contornar quotas nem aumentar plano automaticamente. Manter **Auto Deploy Off** no serviço e **Auto Sync No** no Blueprint; publicação de código no GitHub não autoriza atualização da aplicação pública.

## Estado real e autorizações futuras

Resultados locais e externos em [HOMOLOGACAO-15.1.md](HOMOLOGACAO-15.1.md). A publicação acima foi autorizada e executada nos provedores reais; testes locais não substituem os testes externos. O roteiro de nova instalação continua válido e exige autorização própria para criar/publicar novos recursos. Publicar documentação no GitHub não autoriza deploy automático nem recursos pagos.
