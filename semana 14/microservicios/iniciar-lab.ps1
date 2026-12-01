param([switch]$SinCompilar)
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

if (-not $SinCompilar) {
    mvn -B -DskipTests package
    if ($LASTEXITCODE) { throw "Maven devolvió $LASTEXITCODE." }
}

$config = Join-Path $PSScriptRoot '.lab-config-repo'
New-Item -ItemType Directory -Force $config,'.lab-data','.lab-logs' | Out-Null
if (-not (Test-Path -LiteralPath (Join-Path $config '.git'))) {
    git -C $config init --initial-branch=main
    if ($LASTEXITCODE) { throw 'No se pudo inicializar el repositorio local de configuración.' }
}
Copy-Item -Path (Join-Path $PSScriptRoot 'config-repo\*.yml') -Destination $config -Force
git -C $config add -- '*.yml'
if ($LASTEXITCODE) { throw 'No se pudieron preparar los YAML.' }
git -C $config diff --cached --quiet
if ($LASTEXITCODE -eq 1) {
    git -C $config -c user.name='Laboratorio 14' -c user.email='lab14@example.test' commit -m 'Configurar perfiles del laboratorio'
    if ($LASTEXITCODE) { throw 'No se pudieron registrar los YAML.' }
}
$env:CONFIG_REPO_URI = [uri]::new($config + [IO.Path]::DirectorySeparatorChar).AbsoluteUri
$java = (Get-Command java -CommandType Application).Source

function Iniciar([string]$module){
    $jar = Join-Path $PSScriptRoot "$module\target\$module-1.0.0.jar"
    if (-not (Test-Path -LiteralPath $jar)) { throw "No se encontró el JAR de $module." }
    Start-Process -FilePath $java -ArgumentList ('-jar "{0}"' -f $jar) -WindowStyle Hidden -WorkingDirectory $PSScriptRoot -RedirectStandardOutput ".lab-logs\$module.log" -RedirectStandardError ".lab-logs\$module.err.log" -PassThru
}

$configPid=Iniciar 'config-server'
$ready = $false
for ($i=0; $i -lt 45; $i++){
    try {
        $response = Invoke-RestMethod 'http://127.0.0.1:8888/categoria-service/dev' -TimeoutSec 2
        if ($response.version) { $ready=$true; break }
    } catch {
        if ($configPid.HasExited) { break }
    }
    Start-Sleep -Seconds 1
}
if (-not $ready) { throw 'Config Server no respondió. Revisa .lab-logs/config-server.log.' }
$processes=@($configPid)
foreach ($module in 'eureka-server','categoria-service','producto-service','cliente-service','pedido-service','gateway-service') {
    $processes+=Iniciar $module
}
$processes | Select-Object Id,ProcessName
