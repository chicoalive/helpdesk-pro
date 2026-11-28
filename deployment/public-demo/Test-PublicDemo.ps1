#Requires -Version 7.4
param(
 [string]$Image='meu-assistente-ti:15.1-demo',
 [switch]$KeepRunning,
 [string]$PrivateDirectory=''
)
$ErrorActionPreference='Stop'
$repo=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
if($KeepRunning -and !$IsWindows){throw 'A prévia persistente exige DPAPI no Windows.'}
if($KeepRunning -and !$PrivateDirectory){$PrivateDirectory=Join-Path $env:LOCALAPPDATA 'MeuAssistenteTI\public-demo'}
function Native([string[]]$Arguments){
 $output=& docker @Arguments 2>&1
 if($LASTEXITCODE -ne 0){throw "Operação Docker de demonstração falhou ($($Arguments[0])). Saída omitida para proteger segredos."}
 return ($output|Out-String).Trim()
}
function Secret {return 'D7!'+[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(30))}
$context=(Native @('context','inspect')|ConvertFrom-Json)[0]
if($context.Endpoints.docker.Host -notmatch '^(npipe|unix)://' -or ($env:DOCKER_HOST -and $env:DOCKER_HOST -notmatch '^(npipe|unix)://')){throw 'Use somente o Docker local; contexto remoto recusado.'}
$id=[guid]::NewGuid().ToString('N').Substring(0,12);$name="mati-demo-$id";$network="$name-network";$volume="$name-pgdata"
$values=@{
 POSTGRES_DB="mati_demo_$id";POSTGRES_USER='demo_owner';POSTGRES_PASSWORD=(Secret)
 APP_PUBLIC_DEMO_ENABLED='true';APP_SEED_DEMO_ENABLED='false';SPRING_PROFILES_ACTIVE='prod,public-demo'
 PUBLIC_DEMO_ALLOW_LOCAL_HTTP='true';PUBLIC_DEMO_DB_USER='demo_owner';PUBLIC_DEMO_JWT_SECRET=(Secret)
 PUBLIC_DEMO_DEPLOYMENT_ID=[guid]::NewGuid().ToString();PUBLIC_DEMO_ADMIN_PASSWORD=(Secret)
 PUBLIC_DEMO_TECHNICIAN_PASSWORD=(Secret);PUBLIC_DEMO_REQUESTER_PASSWORD=(Secret)
}
$values.PUBLIC_DEMO_DB_PASSWORD=$values.POSTGRES_PASSWORD
$values.PUBLIC_DEMO_DB_URL="jdbc:postgresql://demo-db:5432/$($values.POSTGRES_DB)"
$server=[Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback,0);$server.Start();$port=$server.LocalEndpoint.Port;$server.Stop()
$origin="http://127.0.0.1:$port";$values.PUBLIC_DEMO_ORIGIN=$origin
$previous=@{};foreach($key in $values.Keys){$previous[$key]=[Environment]::GetEnvironmentVariable($key);[Environment]::SetEnvironmentVariable($key,$values[$key])}
$checks=[Collections.Generic.List[string]]::new();$issued=$null;$tokens=@{};$client=[Net.Http.HttpClient]::new();$client.Timeout=[TimeSpan]::FromSeconds(60);$completed=$false
function Call([string]$Method,[string]$Path,$Body=$null,[string]$Token='', [int]$Expected=200){
 $req=[Net.Http.HttpRequestMessage]::new([Net.Http.HttpMethod]::new($Method),"$origin$Path")
 if($Token){$req.Headers.Authorization=[Net.Http.Headers.AuthenticationHeaderValue]::new('Bearer',$Token)}
 if($null -ne $Body){$req.Content=[Net.Http.StringContent]::new(($Body|ConvertTo-Json -Compress -Depth 10),[Text.Encoding]::UTF8,'application/json')}
 try{$res=$client.Send($req);$text=$res.Content.ReadAsStringAsync().GetAwaiter().GetResult();if([int]$res.StatusCode -ne $Expected){throw "HTTP $([int]$res.StatusCode) em $Method $Path; esperado $Expected. Corpo omitido."};if($res.Content.Headers.ContentType.MediaType -eq 'application/json'){return $text|ConvertFrom-Json};return $text}finally{$req.Dispose()}
}
function Login($Email,$Password){return (Call POST /api/auth/login @{email=$Email;password=$Password}).token}
function Sql([string]$Query){return Native @('exec',"$name-db",'psql','-X','-U','demo_owner','-d',$values.POSTGRES_DB,'-At','-v','ON_ERROR_STOP=1','-c',$Query)}
function Ready {
 $timer=[Diagnostics.Stopwatch]::StartNew()
 while($timer.Elapsed.TotalSeconds -lt 600){try{$r=Invoke-WebRequest "$origin/healthz" -TimeoutSec 4 -SkipHttpErrorCheck;if($r.StatusCode -eq 200){return [Math]::Round($timer.Elapsed.TotalSeconds,1)}}catch{};Start-Sleep -Milliseconds 1000}
 throw 'Demonstração não ficou saudável em 600 segundos.'
}
try {
 $privatePath=$null
 if($KeepRunning){
  Import-Module (Join-Path $repo 'ops/MeuAssistenteTI.Operations.psm1') -Force
  $module=Get-Module MeuAssistenteTI.Operations
  & $module {param($p,$r) Assert-MatiOutsideRepository $p $r;if(Test-Path -LiteralPath $p){Assert-MatiPrivate $p ([Security.Principal.WindowsIdentity]::GetCurrent().User.Value)}else{Protect-MatiDirectory $p}} $PrivateDirectory $repo
  $privatePath=Join-Path $PrivateDirectory "$name.clixml"
  $protected=@{};foreach($key in $values.Keys){$protected[$key]=ConvertTo-SecureString $values[$key] -AsPlainText -Force}
  [pscustomobject]@{Name=$name;Origin=$origin;Values=$protected}|Export-Clixml -LiteralPath $privatePath
  & $module {param($p) Assert-MatiPrivate $p ([Security.Principal.WindowsIdentity]::GetCurrent().User.Value)} $privatePath
 }
 Native @('network','create','--label','app=mati-public-demo',$network)|Out-Null
 Native @('volume','create','--label','app=mati-public-demo',$volume)|Out-Null
 Native @('run','-d','--name',"$name-db",'--label','app=mati-public-demo','--network',$network,'--network-alias','demo-db','--env','POSTGRES_DB','--env','POSTGRES_USER','--env','POSTGRES_PASSWORD','--mount',"type=volume,source=$volume,target=/var/lib/postgresql/data",'postgres:15-alpine')|Out-Null
 $ready=$false;for($n=0;$n -lt 60;$n++){& docker exec "$name-db" pg_isready -U demo_owner -d $values.POSTGRES_DB *> $null;if(!$LASTEXITCODE){$ready=$true;break};Start-Sleep -Seconds 1};if(!$ready){throw 'PostgreSQL isolado não ficou pronto.'}
 $dockerRun=@('run','-d','--name',"$name-app",'--label','app=mati-public-demo','--network',$network,'--memory','512m','--memory-swap','512m','--cpus','0.1','--pids-limit','128','--cap-drop','ALL','--security-opt','no-new-privileges:true','--read-only','--tmpfs','/tmp:rw,noexec,nosuid,size=32m','-p',"127.0.0.1:${port}:10000")
 foreach($key in $values.Keys|Where-Object {$_ -notlike 'POSTGRES_*'}){$dockerRun+=@('--env',$key)}
 Native ($dockerRun+@($Image))|Out-Null
 $coldStart=Ready;$checks.Add('Inicialização com 512 MiB/0,1 CPU, banco exclusivo e migrações V1–V11 + V11.1')
 if((Sql 'SELECT count(*) FROM users') -ne '3'){throw 'Bootstrap de usuários divergente.'}
 foreach($item in @(@('ADMIN','administrador@demo.example','PUBLIC_DEMO_ADMIN_PASSWORD'),@('TECHNICIAN','tecnico@demo.example','PUBLIC_DEMO_TECHNICIAN_PASSWORD'),@('REQUESTER','solicitante@demo.example','PUBLIC_DEMO_REQUESTER_PASSWORD'))){$tokens[$item[0]]=Login $item[1] $values[$item[2]]}
 $checks.Add('Login dos três perfis com senhas aleatórias exclusivas')
 $users=Call GET /api/users $null $tokens.ADMIN
 if($users.Count -ne 3 -or @($users|Where-Object active).Count -ne 3){throw 'Perfis ativos divergentes.'}
 foreach($role in @('TECHNICIAN','REQUESTER')){Call GET /api/users $null $tokens[$role] 403|Out-Null;Call POST /api/users @{name='Bloqueado';email='blocked@demo.example';password=(Secret);role='ADMIN'} $tokens[$role] 403|Out-Null}
 $checks.Add('ADMIN lista usuários; Técnico e Solicitante não criam nem listam contas')
 $assets=Call GET /api/assets $null $tokens.ADMIN
 $equipment=$assets|Where-Object code -eq 'DEMO-MON-002'
 $ticket=Call POST /api/tickets @{title='[DEMONSTRAÇÃO] Homologação operacional';description='Somente informações fictícias de homologação.';category='INCIDENTE_EQUIPAMENTO';assetId=$equipment.id} $tokens.REQUESTER 201
 $tid=$ticket.id;$tech=($users|Where-Object role -eq TECHNICIAN).id
 $ticket=Call PATCH "/api/tickets/$tid/technician" @{technicianId=$tech;expectedVersion=$ticket.version} $tokens.ADMIN
 $ticket=Call PATCH "/api/tickets/$tid/status" @{status='EM_ATENDIMENTO';expectedVersion=$ticket.version} $tokens.TECHNICIAN
 Call POST "/api/tickets/$tid/comments" @{content='[DEMONSTRAÇÃO] Diagnóstico fictício concluído.'} $tokens.TECHNICIAN 201|Out-Null
 $download=[Net.Http.HttpRequestMessage]::new([Net.Http.HttpMethod]::Get,"$origin/api/tickets/1/attachment");$download.Headers.Authorization=[Net.Http.Headers.AuthenticationHeaderValue]::new('Bearer',$tokens.REQUESTER)
 try{$sample=$client.Send($download);if([int]$sample.StatusCode -ne 200){throw 'Imagem sintética inicial indisponível.'};$png=$sample.Content.ReadAsByteArrayAsync().GetAwaiter().GetResult()}finally{$download.Dispose()}
 $multipart=[Net.Http.MultipartFormDataContent]::new();$file=[Net.Http.ByteArrayContent]::new($png);$file.Headers.ContentType=[Net.Http.Headers.MediaTypeHeaderValue]::new('image/png');$multipart.Add($file,'file','ficticio.png')
 $upload=[Net.Http.HttpRequestMessage]::new([Net.Http.HttpMethod]::Post,"$origin/api/tickets/$tid/attachment");$upload.Headers.Authorization=[Net.Http.Headers.AuthenticationHeaderValue]::new('Bearer',$tokens.REQUESTER);$upload.Content=$multipart
 try{$r=$client.Send($upload);if([int]$r.StatusCode -ne 200){throw "Upload fictício falhou: $([int]$r.StatusCode)"}}finally{$upload.Dispose()}
 $ticket=Call GET "/api/tickets/$tid" $null $tokens.TECHNICIAN
 $ticket=Call PATCH "/api/tickets/$tid/status" @{status='RESOLVIDO';solution='[DEMONSTRAÇÃO] Solução inteiramente fictícia.';expectedVersion=$ticket.version} $tokens.TECHNICIAN
 if(!$ticket.resolvedAt -or !$ticket.slaStatus){throw 'SLA não registrado.'}
 $audits=Call GET "/api/tickets/$tid/audit" $null $tokens.ADMIN
 if($audits.Count -lt 3){throw 'Auditoria dos chamados incompleta.'}
 $checks.Add('Abertura, atribuição, atendimento, SLA, comentário, PNG, equipamento e auditoria')
 $resetPassword=Secret
 Call POST /api/users @{name='Conta Fictícia de Recuperação — Demonstração';email='recuperacao@demo.example';password=$resetPassword;role='REQUESTER'} $tokens.ADMIN|Out-Null
 $oldToken=Login 'recuperacao@demo.example' $resetPassword
 $known=Call POST /api/auth/password-recovery @{email='recuperacao@demo.example'} '' 202
 $unknown=Call POST /api/auth/password-recovery @{email='ausente@demo.example'} '' 202
 if(($known|ConvertTo-Json -Compress) -ne ($unknown|ConvertTo-Json -Compress)){throw 'Recuperação enumera contas.'}
 $requests=Call GET /api/admin/password-recoveries $null $tokens.ADMIN
 $request=$requests|Where-Object email -eq 'recuperacao@demo.example'
 $issued=Call POST "/api/admin/password-recoveries/$($request.id)/approve" @{expectedVersion=$request.version;identityVerified=$true} $tokens.ADMIN
 $replacement=Secret
 Call POST /api/auth/password-reset @{authorization=$issued.authorization;password=$replacement;confirmation=$replacement}|Out-Null
 Call POST /api/auth/password-reset @{authorization=$issued.authorization;password=$replacement;confirmation=$replacement} '' 400|Out-Null
 Call GET /api/tickets $null $oldToken 401|Out-Null
 $newToken=Login 'recuperacao@demo.example' $replacement
 Call GET /api/tickets $null $newToken|Out-Null
 $checks.Add('Recuperação manual sem e-mail, resposta genérica, código de uso único e revogação do JWT')
 foreach($path in @('/swagger-ui.html','/v3/api-docs','/api/v3/api-docs','/actuator/health','/api/recover-admin','/.env')){Call GET $path $null '' 404|Out-Null}
 $cli=& docker run --rm $Image recover-admin 2>&1;if($LASTEXITCODE -ne 64){throw 'CLI de manutenção disponível na imagem pública.'}
 $checks.Add('Swagger, Actuator, arquivos ocultos e CLI de manutenção indisponíveis')
 $fingerprint=Sql "SELECT md5(string_agg(row_to_json(t)::text,'' ORDER BY t.id)) FROM tickets t"
 $accounts=Sql "SELECT md5(string_agg(row_to_json(u)::text,'' ORDER BY u.id)) FROM users u"
 Native @('restart',"$name-db", "$name-app")|Out-Null;$restart=Ready
 if((Sql "SELECT md5(string_agg(row_to_json(t)::text,'' ORDER BY t.id)) FROM tickets t") -ne $fingerprint -or (Sql "SELECT md5(string_agg(row_to_json(u)::text,'' ORDER BY u.id)) FROM users u") -ne $accounts){throw 'Dados alterados no reinício.'}
 foreach($item in @(@('administrador@demo.example','PUBLIC_DEMO_ADMIN_PASSWORD'),@('tecnico@demo.example','PUBLIC_DEMO_TECHNICIAN_PASSWORD'),@('solicitante@demo.example','PUBLIC_DEMO_REQUESTER_PASSWORD'))){Login $item[0] $values[$item[1]]|Out-Null}
 $checks.Add('Reinício conserva contas, credenciais, chamados e anexo no PostgreSQL')
 $state=(Native @('inspect','--format','{{json .State}}',"$name-app"))|ConvertFrom-Json
 if($state.OOMKilled -or !$state.Running){throw 'Falha de memória/execução.'}
 $logs=(Native @('logs',"$name-app"))+(Native @('logs',"$name-db"));foreach($value in @($values.Values)+@($tokens.Values)+@($issued.authorization,$oldToken,$newToken,$replacement,$resetPassword)){if($value -is [string] -and $value.Length -ge 12 -and $logs.Contains($value)){throw 'Informação sensível encontrada nos logs.'}}
 $checks.Add('Logs não contêm senhas, JWT ou autorização temporária; sem OOM')
 $completed=$true
 [pscustomobject]@{Name=$name;Origin=$origin;DatabaseContainer="$name-db";Volume=$volume;ColdStartSeconds=$coldStart;RestartSeconds=$restart;Memory=(Native @('stats','--no-stream','--format','{{.MemUsage}}',"$name-app"));Checks=@($checks);DPAPI=$privatePath;PublicDeployment=$false}|ConvertTo-Json -Depth 5
} finally {
 if(!$KeepRunning -or !$completed){& docker stop "$name-app" "$name-db" *> $null}
 foreach($key in $values.Keys){[Environment]::SetEnvironmentVariable($key,$previous[$key])}
 $values.Clear();$tokens.Clear();$issued=$null;$oldToken=$null;$newToken=$null;$replacement=$null;$resetPassword=$null;$client.Dispose()
}
