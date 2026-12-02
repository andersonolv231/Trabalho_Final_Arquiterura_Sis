#!/usr/bin/env bash
# Missão Marte Unifor: atalhos para rodar o projeto no Linux (e no macOS).
#
#   ./executar.sh              mostra a ajuda
#   ./executar.sh preparar     baixa/atualiza o projeto, as dependências e roda os testes
#   ./executar.sh jogo         abre o jogo conectado ao servidor do Render
#
# Funciona de dois jeitos: dentro do repositório (usa a pasta dele) ou solto,
# por exemplo em ~/Downloads (usa ~/missao-marte-unifor e clona se precisar).
set -euo pipefail

RENDER_URL="https://missao-marte-servidor-x7yv.onrender.com"
LOCAL_URL="http://localhost:8080"
REPO_URL="https://github.com/andersonolv231/Trabalho_Final_Arquiterura_Sis.git"

PASTA_SCRIPT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
if [ -d "$PASTA_SCRIPT/jogo/cliente" ]; then
    RAIZ="$PASTA_SCRIPT"
else
    RAIZ="${MISSAO_MARTE_DIR:-$HOME/missao-marte-unifor}"
fi

titulo() { printf '\n\033[1;36m== %s ==\033[0m\n' "$*"; }
aviso()  { printf '\033[1;33m%s\033[0m\n' "$*"; }
erro()   { printf '\033[1;31mERRO: %s\033[0m\n' "$*" >&2; exit 1; }

ajuda() {
    cat <<EOF
Missão Marte Unifor - comandos

  ./executar.sh preparar        baixa ou atualiza o projeto, baixa as dependências e roda todos os testes
                                (rode na véspera, com internet)
  ./executar.sh jogo            abre o jogo no PC conectado ao Render ($RENDER_URL)
  ./executar.sh jogo local      abre o jogo conectado ao servidor do próprio computador ($LOCAL_URL)
  ./executar.sh jogo-toque      igual ao "jogo", com os botões de toque do celular
  ./executar.sh console         abre a versão de console (Fase 2), para mostrar a evolução
  ./executar.sh servidor        sobe o servidor neste computador, aceitando conexões da rede
  ./executar.sh acordar         acorda o servidor do Render (o plano grátis hiberna) e espera ficar UP
  ./executar.sh testes          roda os testes da Fase 2, do cliente e do servidor e mostra o total
  ./executar.sh apk             gera o APK do Android (precisa do Android SDK)
  ./executar.sh instalar-apk    instala o APK no celular conectado por cabo (adb)
  ./executar.sh atualizar       baixa a versão mais nova do GitHub

Projeto em: $RAIZ
EOF
}

garantir_projeto() {
    if [ -d "$RAIZ/jogo/cliente" ]; then
        return
    fi
    command -v git >/dev/null 2>&1 || erro "instale o git (Fedora: sudo dnf install git)"
    titulo "Baixando o projeto em $RAIZ"
    git clone "$REPO_URL" "$RAIZ"
}

# Escolhe um JDK 21 ou 17. O Gradle 8.7 do projeto não roda no Java 22 ou mais novo.
versao_maior() {
    local saida
    saida="$("$1/bin/java" -version 2>&1 || true)"
    printf '%s\n' "$saida" | awk -F'"' '/version/ {print $2; exit}' | cut -d. -f1
}

escolher_jdk() {
    local candidatos=() pasta versao alvo
    if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
        candidatos+=("$JAVA_HOME")
    fi
    for pasta in /usr/lib/jvm/* /usr/java/* /Library/Java/JavaVirtualMachines/*/Contents/Home \
                 "$HOME"/.sdkman/candidates/java/* "$HOME"/.jdks/*; do
        [ -x "$pasta/bin/javac" ] && candidatos+=("$pasta")
    done
    if command -v javac >/dev/null 2>&1; then
        candidatos+=("$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")")
    fi
    for alvo in 21 17; do
        for pasta in "${candidatos[@]+"${candidatos[@]}"}"; do
            versao="$(versao_maior "$pasta")"
            if [ "$versao" = "$alvo" ]; then
                export JAVA_HOME="$pasta"
                export PATH="$JAVA_HOME/bin:$PATH"
                echo "Java: JDK $versao em $JAVA_HOME"
                return
            fi
        done
    done
    erro "nenhum JDK 17 ou 21 encontrado. Fedora: sudo dnf install java-21-openjdk-devel (ou o Temurin 21). Ubuntu: sudo apt install openjdk-21-jdk"
}

gradle() {
    local pasta="$1"
    shift
    (cd "$RAIZ/$pasta" && chmod +x gradlew && ./gradlew "$@")
}

url_do_servidor() {
    case "${1:-render}" in
        render) echo "$RENDER_URL" ;;
        local) echo "$LOCAL_URL" ;;
        http://*|https://*) echo "$1" ;;
        *) erro "use: render, local ou um endereço http(s)://..." ;;
    esac
}

jogo() {
    local url toque="${2:-false}"
    url="$(url_do_servidor "${1:-render}")"
    titulo "Abrindo o jogo (servidor: $url)"
    if [ "$url" = "$RENDER_URL" ]; then
        aviso "Dica: se o jogo disser 'Não foi possível conectar', rode ./executar.sh acordar em outro terminal e tente de novo."
    fi
    gradle jogo/cliente :lwjgl3:run --console=plain -Dmissaomarte.servidor="$url" -Dmissaomarte.toque="$toque"
}

servidor() {
    titulo "Servidor local (Ctrl+C para parar)"
    echo "No PC:      $LOCAL_URL/actuator/health"
    if command -v ip >/dev/null 2>&1; then
        ip -4 addr 2>/dev/null | awk '/inet / && $2 !~ /^127\./ {split($2,a,"/"); print "No celular: http://" a[1] ":8080   (mesma rede Wi-Fi)"}'
    fi
    if command -v firewall-cmd >/dev/null 2>&1; then
        aviso "Fedora: se o celular não conectar, rode: sudo firewall-cmd --add-port=8080/tcp"
    fi
    (cd "$RAIZ/jogo/servidor" && chmod +x gradlew && SERVER_ADDRESS=0.0.0.0 ./gradlew bootRun)
}

acordar() {
    command -v curl >/dev/null 2>&1 || erro "instale o curl"
    titulo "Acordando o Render: $RENDER_URL"
    echo "O plano grátis hiberna depois de 15 minutos parado; acordar leva até uns 3 minutos."
    local tentativa resposta
    for tentativa in $(seq 1 36); do
        resposta="$(curl -s -m 10 "$RENDER_URL/actuator/health" || true)"
        if printf '%s' "$resposta" | grep -q '"UP"'; then
            printf '\033[1;32mServidor no ar: %s\033[0m\n' "$resposta"
            return
        fi
        printf '.'
        sleep 5
    done
    echo
    erro "o Render não respondeu em 3 minutos. Veja o painel do Render (status e logs)."
}

somar_testes() {
    # Soma o atributo tests="N" dos relatórios XML do Gradle de uma pasta de projeto.
    local total=0 falhas=0 arquivo n f
    while IFS= read -r arquivo; do
        n="$(grep -o 'tests="[0-9]*"' "$arquivo" | head -1 | grep -o '[0-9]*')"
        f="$(grep -o 'failures="[0-9]*"' "$arquivo" | head -1 | grep -o '[0-9]*')"
        total=$((total + ${n:-0}))
        falhas=$((falhas + ${f:-0}))
    done < <(find "$1" -path '*build/test-results/test/*.xml' 2>/dev/null)
    echo "$total testes, $falhas falhas"
}

testes() {
    titulo "Fase 2 (console)"
    gradle fases/fase-02-gradle test --rerun-tasks --console=plain -q
    titulo "Cliente (dominio e core)"
    gradle jogo/cliente test --rerun-tasks --console=plain -q
    titulo "Servidor"
    gradle jogo/servidor test --rerun-tasks --console=plain -q
    titulo "Resumo"
    echo "Fase 2:   $(somar_testes "$RAIZ/fases/fase-02-gradle")   (esperado: 41)"
    echo "Cliente:  $(somar_testes "$RAIZ/jogo/cliente")   (esperado: 96)"
    echo "Servidor: $(somar_testes "$RAIZ/jogo/servidor")   (esperado: 19)"
}

sdk_android() {
    local sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
    [ -d "$sdk/platforms" ] || erro "Android SDK não encontrado em $sdk. Veja docs/TUTORIAL.md, seção 4.1."
    if ! grep -qs 'sdk.dir' "$RAIZ/jogo/cliente/local.properties"; then
        echo "sdk.dir=$sdk" > "$RAIZ/jogo/cliente/local.properties"
    fi
    echo "$sdk"
}

apk() {
    local sdk
    sdk="$(sdk_android)"
    titulo "Gerando o APK (SDK em $sdk)"
    gradle jogo/cliente :android:assembleDebug --console=plain
    echo "APK: $RAIZ/jogo/cliente/android/build/outputs/apk/debug/android-debug.apk"
}

instalar_apk() {
    local sdk adb arquivo="$RAIZ/jogo/cliente/android/build/outputs/apk/debug/android-debug.apk"
    sdk="$(sdk_android)"
    adb="$(command -v adb || echo "$sdk/platform-tools/adb")"
    [ -x "$adb" ] || erro "adb não encontrado (Fedora: sudo dnf install android-tools)"
    [ -f "$arquivo" ] || apk
    titulo "Instalando no celular"
    "$adb" devices
    "$adb" install -r "$arquivo"
    aviso "No app, menu Servidor: $RENDER_URL"
}

comando="${1:-ajuda}"
[ $# -gt 0 ] && shift
case "$comando" in
    ajuda|-h|--help) ajuda ;;
    preparar)
        if [ -d "$RAIZ/.git" ]; then (cd "$RAIZ" && git pull --ff-only); else garantir_projeto; fi
        escolher_jdk
        testes
        titulo "Baixando as dependências do jogo desktop"
        gradle jogo/cliente :lwjgl3:classes --console=plain -q
        printf '\n\033[1;32mTudo pronto. Amanhã: ./executar.sh acordar e depois ./executar.sh jogo\033[0m\n'
        ;;
    atualizar) garantir_projeto; (cd "$RAIZ" && git pull --ff-only) ;;
    jogo) garantir_projeto; escolher_jdk; jogo "${1:-render}" false ;;
    jogo-toque) garantir_projeto; escolher_jdk; jogo "${1:-render}" true ;;
    console)
        garantir_projeto; escolher_jdk
        titulo "Versão de console (Fase 2)"
        gradle fases/fase-02-gradle run --console=plain -q
        ;;
    servidor) garantir_projeto; escolher_jdk; servidor ;;
    acordar) acordar ;;
    testes) garantir_projeto; escolher_jdk; testes ;;
    apk) garantir_projeto; escolher_jdk; apk ;;
    instalar-apk) garantir_projeto; escolher_jdk; instalar_apk ;;
    *) ajuda; erro "comando desconhecido: $comando" ;;
esac
