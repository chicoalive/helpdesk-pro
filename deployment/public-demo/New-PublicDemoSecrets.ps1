#Requires -Version 7.4
param([string]$PrivateDirectory=(Join-Path $env:LOCALAPPDATA 'MeuAssistenteTI\public-demo-cloud'))
$ErrorActionPreference='Stop'
if(!$IsWindows){throw 'Este utilitário exige DPAPI do usuário Windows.'}
$repo=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
Import-Module (Join-Path $repo 'ops/MeuAssistenteTI.Operations.psm1') -Force
$module=Get-Module MeuAssistenteTI.Operations
& $module {param($p,$r) Assert-MatiOutsideRepository $p $r;if(Test-Path -LiteralPath $p){Assert-MatiPrivate $p ([Security.Principal.WindowsIdentity]::GetCurrent().User.Value)}else{Protect-MatiDirectory $p}} $PrivateDirectory $repo
$deployment=[guid]::NewGuid().ToString()
$path=Join-Path $PrivateDirectory "public-demo-$deployment.clixml"
$values=@{}
foreach($key in @('PUBLIC_DEMO_JWT_SECRET','PUBLIC_DEMO_ADMIN_PASSWORD','PUBLIC_DEMO_TECHNICIAN_PASSWORD','PUBLIC_DEMO_REQUESTER_PASSWORD')){
 $value='D9!'+[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(36))
 $values[$key]=ConvertTo-SecureString $value -AsPlainText -Force
}
[pscustomobject]@{Scope='public-demo-cloud';DeploymentId=$deployment;Values=$values}|Export-Clixml -LiteralPath $path
& $module {param($p) Assert-MatiPrivate $p ([Security.Principal.WindowsIdentity]::GetCurrent().User.Value)} $path
$values.Clear();$value=$null
[pscustomobject]@{DeploymentId=$deployment;ProtectedFile=$path;CreatedExternalResources=$false}
