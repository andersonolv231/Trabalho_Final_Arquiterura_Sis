# Missao Marte Unifor: atalhos para rodar o projeto no Windows.
#
#   powershell -ExecutionPolicy Bypass -File .\executar.ps1            (ajuda)
#   powershell -ExecutionPolicy Bypass -File .\executar.ps1 preparar
#   powershell -ExecutionPolicy Bypass -File .\executar.ps1 jogo
#
# (Mensagens sem acento de proposito: o PowerShell 5 do Windows le scripts como ANSI.)
param(
    [string]$Comando = "ajuda",
    [string]$Opcao = ""
)
$ErrorActionPreference = "Stop"
# O PowerShell 5 pode tentar HTTPS antigo; o Render exige TLS 1.2 ou mais novo.
[Net.ServicePointManager]::SecurityProtocol = [Net.ServicePointManager]::SecurityProtocol -bor [Net.SecurityProtocolType]::Tls12

$RenderUrl = "https://missao-marte-servidor-x7yv.onrender.com"
$LocalUrl = "http://localhost:8080"
$RepoUrl = "https://github.com/andersonolv231/Trabalho_Final_Arquiterura_Sis.git"

if (Test-Path (Join-Path $PSScriptRoot "jogo\cliente")) {
    $Raiz = $PSScriptRoot
} elseif ($env:MISSAO_MARTE_DIR) {
    $Raiz = $env:MISSAO_MARTE_DIR
} else {
    $Raiz = Join-Path $HOME "missao-marte-unifor"
}

function Titulo($texto) { Write-Host "`n== $texto ==" -ForegroundColor Cyan }
function Aviso($texto) { Write-Host $texto -ForegroundColor Yellow }
function Falhar($texto) { Write-Host "ERRO: $texto" -ForegroundColor Red; exit 1 }

function Mostrar-Ajuda {
    Write-Host @"
Missao Marte Unifor - comandos (rode com: powershell -ExecutionPolicy Bypass -File .\executar.ps1 COMANDO)

  preparar        baixa ou atualiza o projeto, baixa as dependencias e roda todos os testes
  jogo            abre o jogo no PC conectado ao Render ($RenderUrl)
  jogo local      abre o jogo conectado ao servidor deste computador ($LocalUrl)
  jogo-toque      igual ao "jogo", com os botoes de toque do celular
  console         abre a versao de console (Fase 2)
  servidor        sobe o servidor neste computador, aceitando conexoes da rede
  acordar         acorda o servidor do Render e espera ficar UP
  testes          roda os testes da Fase 2, do cliente e do servidor
  apk             gera o APK do Android (precisa do Android SDK)
  instalar-apk    instala o APK no celular conectado por cabo (adb)
  atualizar       baixa a versao mais nova do GitHub

Projeto em: $Raiz
"@
}

function Garantir-Projeto {
    if (Test-Path (Join-Path $Raiz "jogo\cliente")) { return }
    if (-not (Get-Command git -ErrorAction SilentlyContinue)) { Falhar "instale o Git: winget install Git.Git" }
    Titulo "Baixando o projeto em $Raiz"
    git clone -c core.autocrlf=false $RepoUrl $Raiz
    if ($LASTEXITCODE -ne 0) { Falhar "git clone falhou" }
}

function Versao-Java($pasta) {
    $java = Join-Path $pasta "bin\java.exe"
    if (-not (Test-Path $java)) { return 0 }
    # "java -version" escreve no stderr; com ErrorActionPreference=Stop, o PowerShell 5 trataria isso como erro.
    $anterior = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    try {
        $saida = (& $java -version 2>&1 | ForEach-Object { "$_" }) -join " "
    } finally {
        $ErrorActionPreference = $anterior
    }
    if ($saida -match 'version "(\d+)') { return [int]$Matches[1] }
    return 0
}

# O Gradle 8.7 do projeto nao roda no Java 22 ou mais novo: escolhe um JDK 21 ou 17.
function Escolher-Jdk {
    $candidatos = @()
    if ($env:JAVA_HOME) { $candidatos += $env:JAVA_HOME }
    foreach ($base in @("$env:ProgramFiles\Eclipse Adoptium", "$env:ProgramFiles\Java", "$env:ProgramFiles\Microsoft",
                        "$env:ProgramFiles\Zulu", "$env:ProgramFiles\Amazon Corretto", "$HOME\.jdks")) {
        if (Test-Path $base) {
            $candidatos += Get-ChildItem $base -Directory | ForEach-Object { $_.FullName }
        }
    }
    foreach ($alvo in 21, 17) {
        foreach ($pasta in $candidatos) {
            if ((Test-Path (Join-Path $pasta "bin\javac.exe")) -and ((Versao-Java $pasta) -eq $alvo)) {
                $env:JAVA_HOME = $pasta
                $env:Path = "$pasta\bin;$env:Path"
                Write-Host "Java: JDK $alvo em $pasta"
                return
            }
        }
    }
    Falhar "nenhum JDK 17 ou 21 encontrado. Instale com: winget install EclipseAdoptium.Temurin.21.JDK"
}

function Gradle($pasta, [string[]]$argumentos) {
    Push-Location (Join-Path $Raiz $pasta)
    try {
        & .\gradlew.bat @argumentos
        if ($LASTEXITCODE -ne 0) { Falhar "gradlew $($argumentos -join ' ') falhou em $pasta" }
    } finally {
        Pop-Location
    }
}

function Url-Servidor($opcao) {
    switch -Regex ($opcao) {
        '^(|render)$' { return $RenderUrl }
        '^local$' { return $LocalUrl }
        '^https?://' { return $opcao }
        default { Falhar "use: render, local ou um endereco http(s)://..." }
    }
}

function Abrir-Jogo($opcao, $toque) {
    $url = Url-Servidor $opcao
    Titulo "Abrindo o jogo (servidor: $url)"
    if ($url -eq $RenderUrl) {
        Aviso "Dica: se o jogo disser 'Nao foi possivel conectar', rode 'executar.ps1 acordar' em outro terminal e tente de novo."
    }
    Gradle "jogo\cliente" @(":lwjgl3:run", "--console=plain", "-Dmissaomarte.servidor=$url", "-Dmissaomarte.toque=$toque")
}

function Subir-Servidor {
    Titulo "Servidor local (Ctrl+C para parar)"
    Write-Host "No PC:      $LocalUrl/actuator/health"
    Get-NetIPAddress -AddressFamily IPv4 -ErrorAction SilentlyContinue |
        Where-Object { $_.IPAddress -notlike "127.*" -and $_.IPAddress -notlike "169.254.*" } |
        ForEach-Object { Write-Host "No celular: http://$($_.IPAddress):8080   (mesma rede Wi-Fi)" }
    Aviso "Se o Windows perguntar sobre o Firewall para o Java, permita em redes privadas."
    $env:SERVER_ADDRESS = "0.0.0.0"
    Gradle "jogo\servidor" @("bootRun")
}

function Acordar-Render {
    Titulo "Acordando o Render: $RenderUrl"
    Write-Host "O plano gratis hiberna depois de 15 minutos parado; acordar leva ate uns 3 minutos."
    for ($i = 0; $i -lt 36; $i++) {
        try {
            $resposta = Invoke-RestMethod -Uri "$RenderUrl/actuator/health" -TimeoutSec 10
            if ($resposta.status -eq "UP") { Write-Host "Servidor no ar: status UP" -ForegroundColor Green; return }
        } catch { }
        Write-Host -NoNewline "."
        Start-Sleep -Seconds 5
    }
    Falhar "o Render nao respondeu em 3 minutos. Veja o painel do Render (status e logs)."
}

function Somar-Testes($pasta) {
    $total = 0; $falhas = 0
    Get-ChildItem (Join-Path $Raiz $pasta) -Recurse -Filter *.xml -ErrorAction SilentlyContinue |
        Where-Object { $_.FullName -match 'build\\test-results\\test\\' } |
        ForEach-Object {
            $xml = [xml](Get-Content $_.FullName -Raw)
            $total += [int]$xml.testsuite.tests
            $falhas += [int]$xml.testsuite.failures
        }
    return "$total testes, $falhas falhas"
}

function Rodar-Testes {
    Titulo "Fase 2 (console)"
    Gradle "fases\fase-02-gradle" @("test", "--rerun-tasks", "--console=plain", "-q")
    Titulo "Cliente (dominio e core)"
    Gradle "jogo\cliente" @("test", "--rerun-tasks", "--console=plain", "-q")
    Titulo "Servidor"
    Gradle "jogo\servidor" @("test", "--rerun-tasks", "--console=plain", "-q")
    Titulo "Resumo"
    Write-Host "Fase 2:   $(Somar-Testes 'fases\fase-02-gradle')   (esperado: 41)"
    Write-Host "Cliente:  $(Somar-Testes 'jogo\cliente')   (esperado: 96)"
    Write-Host "Servidor: $(Somar-Testes 'jogo\servidor')   (esperado: 19)"
}

function Sdk-Android {
    $sdk = $env:ANDROID_HOME
    if (-not $sdk) { $sdk = Join-Path $env:LOCALAPPDATA "Android\Sdk" }
    if (-not (Test-Path (Join-Path $sdk "platforms"))) { Falhar "Android SDK nao encontrado em $sdk. Veja docs\TUTORIAL.md, secao 4.1." }
    $props = Join-Path $Raiz "jogo\cliente\local.properties"
    if (-not ((Test-Path $props) -and (Select-String -Path $props -Pattern "sdk.dir" -Quiet))) {
        Set-Content $props ("sdk.dir=" + ($sdk -replace '\\', '/'))
    }
    return $sdk
}

function Gerar-Apk {
    $sdk = Sdk-Android
    Titulo "Gerando o APK (SDK em $sdk)"
    Gradle "jogo\cliente" @(":android:assembleDebug", "--console=plain")
    Write-Host "APK: $Raiz\jogo\cliente\android\build\outputs\apk\debug\android-debug.apk"
}

function Instalar-Apk {
    $sdk = Sdk-Android
    $adb = Join-Path $sdk "platform-tools\adb.exe"
    if (-not (Test-Path $adb)) { Falhar "adb nao encontrado em $adb" }
    $apk = Join-Path $Raiz "jogo\cliente\android\build\outputs\apk\debug\android-debug.apk"
    if (-not (Test-Path $apk)) { Gerar-Apk }
    Titulo "Instalando no celular"
    & $adb devices
    & $adb install -r $apk
    Aviso "No app, menu Servidor: $RenderUrl"
}

switch ($Comando) {
    "ajuda" { Mostrar-Ajuda }
    "preparar" {
        if (Test-Path (Join-Path $Raiz ".git")) { git -C $Raiz pull --ff-only } else { Garantir-Projeto }
        Escolher-Jdk
        Rodar-Testes
        Titulo "Baixando as dependencias do jogo desktop"
        Gradle "jogo\cliente" @(":lwjgl3:classes", "--console=plain", "-q")
        Write-Host "`nTudo pronto. Na apresentacao: executar.ps1 acordar e depois executar.ps1 jogo" -ForegroundColor Green
    }
    "atualizar" { Garantir-Projeto; git -C $Raiz pull --ff-only }
    "jogo" { Garantir-Projeto; Escolher-Jdk; Abrir-Jogo $Opcao "false" }
    "jogo-toque" { Garantir-Projeto; Escolher-Jdk; Abrir-Jogo $Opcao "true" }
    "console" { Garantir-Projeto; Escolher-Jdk; Titulo "Versao de console (Fase 2)"; Gradle "fases\fase-02-gradle" @("run", "--console=plain", "-q") }
    "servidor" { Garantir-Projeto; Escolher-Jdk; Subir-Servidor }
    "acordar" { Acordar-Render }
    "testes" { Garantir-Projeto; Escolher-Jdk; Rodar-Testes }
    "apk" { Garantir-Projeto; Escolher-Jdk; Gerar-Apk }
    "instalar-apk" { Garantir-Projeto; Escolher-Jdk; Instalar-Apk }
    default { Mostrar-Ajuda; Falhar "comando desconhecido: $Comando" }
}
