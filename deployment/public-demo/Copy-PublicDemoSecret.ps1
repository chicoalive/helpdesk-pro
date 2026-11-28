#Requires -Version 7.4
param(
 [Parameter(Mandatory)][string]$ProtectedFile,
 [Parameter(Mandatory)][ValidateSet('PUBLIC_DEMO_JWT_SECRET','PUBLIC_DEMO_ADMIN_PASSWORD','PUBLIC_DEMO_TECHNICIAN_PASSWORD','PUBLIC_DEMO_REQUESTER_PASSWORD')][string]$Key
)
$ErrorActionPreference='Stop'
if(!$IsWindows){throw 'Este utilitário exige DPAPI do usuário Windows.'}
$clipboard=Get-ItemProperty -LiteralPath 'HKCU:\Software\Microsoft\Clipboard' -ErrorAction SilentlyContinue
if($clipboard.EnableClipboardHistory -eq 1 -or $clipboard.EnableCloudClipboard -eq 1){throw 'Desabilite histórico e sincronização da área de transferência antes de copiar um segredo.'}
$repo=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
Import-Module (Join-Path $repo 'ops/MeuAssistenteTI.Operations.psm1') -Force
$module=Get-Module MeuAssistenteTI.Operations
& $module {param($p,$r) Assert-MatiOutsideRepository $p $r;Assert-MatiPrivate $p ([Security.Principal.WindowsIdentity]::GetCurrent().User.Value)} $ProtectedFile $repo
$protected=Import-Clixml -LiteralPath $ProtectedFile
if($protected.Values[$Key] -isnot [Security.SecureString]){throw 'Arquivo de demonstração incompatível.'}
try{
 $credential=[pscredential]::new('demo',$protected.Values[$Key])
 Set-Clipboard -Value $credential.GetNetworkCredential().Password
 Write-Output 'Valor copiado sem exibição. Cole somente no destino autorizado e execute Set-Clipboard -Value $null. Desabilite histórico/sincronização da área de transferência antes de usar.'
}finally{$credential=$null;$protected=$null}
