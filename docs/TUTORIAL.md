# Tutorial: como rodar o Missão Marte no PC e no celular

O sistema tem três partes:

| Parte | O que é | Obrigatória? |
|---|---|---|
| Jogo no PC | janela libGDX (Windows, Linux ou macOS) | sim, para jogar no computador |
| App no celular | o mesmo jogo, como app Android | sim, para jogar no celular |
| Servidor | API Spring Boot com contas, ranking global e histórico | não: sem ele, o jogo funciona no modo convidado (ranking local) |

Os comandos aparecem para **Windows (PowerShell)** e para **Linux/macOS (terminal)**. No Git Bash do Windows, use os comandos de Linux.

---

## 1. Preparar o computador

### 1.1 Java 17 ou 21

O Gradle 8.7 do projeto **não roda no Java 22 ou mais novo**. Confira com `java -version`.

| Sistema | Instalação |
|---|---|
| Windows | `winget install EclipseAdoptium.Temurin.21.JDK` (feche e abra o terminal depois) |
| Fedora | `sudo dnf install java-21-openjdk-devel` (ou o Temurin 21 do repositório Adoptium) |
| Ubuntu/Debian | `sudo apt install openjdk-21-jdk` |

Se a máquina tiver um Java mais novo como padrão, aponte o `JAVA_HOME` para o 21 antes de rodar o Gradle:

```powershell
# Windows (ajuste a versão conforme a pasta em C:\Program Files\Eclipse Adoptium)
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.5.11-hotspot"
```

```bash
# Linux (veja o nome da pasta com: ls /usr/lib/jvm)
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
```

### 1.2 Baixar o projeto

```bash
git clone https://github.com/andersonolv231/Trabalho_Final_Arquiterura_Sis.git
cd Trabalho_Final_Arquiterura_Sis
```

Não precisa instalar o Gradle: cada projeto tem o seu `gradlew`. Na primeira execução ele baixa o Gradle e as bibliotecas (alguns minutos).

No Windows, evite clonar dentro do OneDrive: a sincronização da pasta `.git` e das pastas `build` costuma travar o Gradle.

---

## 2. Servidor (opcional, para contas e ranking global)

```powershell
# Windows
cd jogo\servidor
.\gradlew.bat bootRun
```

```bash
# Linux
cd jogo/servidor
./gradlew bootRun
```

Pronto quando aparecer `Started MissaoMarteServidorApplication`. Teste em `http://localhost:8080/actuator/health`, que deve responder `{"status":"UP"}`. Deixe esse terminal aberto.

Assim o servidor só aceita conexões do próprio computador. Para o celular se conectar, veja a seção 4.4.

**Servidor publicado na nuvem (Render):** `https://missao-marte-servidor-x7yv.onrender.com`. Com ele, não precisa rodar nada no computador: no jogo, use esse endereço no menu **Servidor** (PC e celular, em qualquer rede). Antes, acorde o servidor com `./executar.sh acordar` ou abrindo `https://missao-marte-servidor-x7yv.onrender.com/actuator/health` no navegador, porque o plano grátis hiberna e leva até uns 3 minutos para voltar.

Endpoints e exemplos: [API.md](API.md) e [`jogo/servidor/requests.http`](../jogo/servidor/requests.http). Publicação e variáveis de ambiente: [`jogo/servidor/DEPLOY.md`](../jogo/servidor/DEPLOY.md).

---

## 3. Jogo no PC

Em outro terminal:

```powershell
# Windows
cd jogo\cliente
.\gradlew.bat :lwjgl3:run
```

```bash
# Linux
cd jogo/cliente
./gradlew :lwjgl3:run
```

### Controles

| Tela | Teclas |
|---|---|
| Menu | número da opção (1 a 6) ou clique; ESC sai |
| Nova partida | digite o nome; ←/→ dificuldade; ↑/↓ tamanho do mapa; TAB modo (Clássico ou Expedição); ENTER começa |
| Partida | WASD ou setas movem; C ou espaço embarca; Q aborta; M liga/desliga o som |
| Entrar na conta | TAB troca de campo; F2 alterna entre entrar e criar conta; ENTER confirma |

### Objetivo

Leve a nave (`@`) até cada passageiro e embarque. Cada movimento gasta 1 ponto de combustível. Asteroides e inimigos tiram uma vida. Com todos a bordo, volte à plataforma `L` no centro. No modo **Expedição**, as células laranja `F` devolvem 6 pontos de combustível.

### Opções de execução

Acrescente ao `:lwjgl3:run`:

| Opção | Efeito |
|---|---|
| `-Dmissaomarte.servidor=http://IP:8080` | endereço do servidor (também configurável no menu **Servidor**) |
| `-Dmissaomarte.toque=true` | mostra os botões de toque, para testar o modo celular com o mouse |
| `-Dmissaomarte.semente=5` | mapa sempre igual (útil em demonstração) |
| `-Dmissaomarte.semaudio=true` | sem áudio |

---

## 4. App no celular (Android)

O celular precisa ter **Android 8.0 ou mais novo**. O app abre na horizontal.

### 4.1 Instalar o Android SDK no computador

Escolha **uma** das opções.

**Opção A: Android Studio (mais simples no Windows).** Instale com `winget install Google.AndroidStudio` (ou pelo site), abra uma vez e conclua o assistente. Ele instala o SDK em `%LOCALAPPDATA%\Android\Sdk` (Windows) ou `~/Android/Sdk` (Linux). Depois, em **More Actions → SDK Manager**, confira se estão instalados **Android 14 (API 34)** e, na aba *SDK Tools*, **Android SDK Build-Tools 34** e **Platform-Tools**.

**Opção B: só as ferramentas de linha de comando (mais leve).** Baixe *Command line tools only* em https://developer.android.com/studio (parte de baixo da página) e rode:

```bash
# Linux
mkdir -p ~/Android/Sdk/cmdline-tools
unzip ~/Downloads/commandlinetools-linux-*_latest.zip -d ~/Android/Sdk/cmdline-tools
mv ~/Android/Sdk/cmdline-tools/cmdline-tools ~/Android/Sdk/cmdline-tools/latest
export ANDROID_HOME=$HOME/Android/Sdk
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"
yes | sdkmanager --licenses
sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"
```

```powershell
# Windows: extraia o zip em %LOCALAPPDATA%\Android\Sdk\cmdline-tools\latest (as pastas bin e lib ficam dentro de latest)
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
& "$env:ANDROID_HOME\cmdline-tools\latest\bin\sdkmanager.bat" --licenses
& "$env:ANDROID_HOME\cmdline-tools\latest\bin\sdkmanager.bat" "platform-tools" "platforms;android-34" "build-tools;34.0.0"
```

### 4.2 Gerar o APK

Diga ao projeto onde está o SDK, criando o arquivo `jogo/cliente/local.properties`. Esse arquivo não vai para o Git.

```powershell
# Windows (grava, por exemplo, sdk.dir=C:/Users/voce/AppData/Local/Android/Sdk)
cd jogo\cliente
Set-Content local.properties ("sdk.dir=" + ($env:LOCALAPPDATA -replace '\\','/') + "/Android/Sdk")
.\gradlew.bat :android:assembleDebug
```

```bash
# Linux
cd jogo/cliente
echo "sdk.dir=$HOME/Android/Sdk" > local.properties
./gradlew :android:assembleDebug
```

Em vez do `local.properties`, também funciona definir a variável `ANDROID_HOME`.

Se a mensagem "Android SDK nao encontrado" aparecer, o caminho do SDK está errado. O APK sai em:

```
jogo/cliente/android/build/outputs/apk/debug/android-debug.apk
```

### 4.3 Instalar no celular

**Pelo cabo USB (recomendado):**

1. No celular, em **Configurações → Sobre o telefone**, toque 7 vezes em **Número da versão**. Em **Opções do desenvolvedor**, ligue **Depuração USB**.
2. Ligue o cabo, escolha **Transferência de arquivos** na notificação USB e deixe a tela desbloqueada.
3. No computador:

```powershell
# Windows
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices          # aceite "Permitir depuração USB?" no celular; deve aparecer "device"
& $adb install -r android\build\outputs\apk\debug\android-debug.apk
```

```bash
# Linux (no Fedora: sudo dnf install android-tools, que também cuida das permissões USB)
adb devices
adb install -r android/build/outputs/apk/debug/android-debug.apk
```

Deve aparecer `Success`. O app se chama **Missao Marte Unifor**.

**Sem cabo:** mande o `android-debug.apk` para o celular (Drive, WhatsApp, e-mail), abra o arquivo e permita "instalar apps desconhecidos".

### 4.4 Conectar o celular ao servidor

O app vem configurado para `http://10.0.2.2:8080`, que só funciona no emulador. Num celular de verdade, use **um** destes caminhos.

**Caminho 1: pela mesma rede Wi-Fi.**

1. Suba o servidor aceitando conexões da rede:

```powershell
# Windows
cd jogo\servidor
$env:SERVER_ADDRESS = "0.0.0.0"; .\gradlew.bat bootRun
```

```bash
# Linux
cd jogo/servidor
SERVER_ADDRESS=0.0.0.0 ./gradlew bootRun
```

2. Libere a porta 8080 no firewall do computador:

```powershell
# Windows (PowerShell como administrador). Se aparecer o aviso do Firewall para o Java, permita em redes privadas.
New-NetFirewallRule -DisplayName "Missao Marte 8080" -Direction Inbound -Protocol TCP -LocalPort 8080 -Action Allow
```

```bash
# Fedora
sudo firewall-cmd --add-port=8080/tcp
```

3. Descubra o IP do computador. No Windows, `ipconfig` (linha "Endereço IPv4"); no Linux, `ip -4 addr | grep inet`. O IP é algo como `192.168.0.10`.
4. No navegador do celular, abra `http://SEU_IP:8080/actuator/health`. Deve aparecer `{"status":"UP"}`.
5. No app, entre em **Servidor**, toque no campo, digite `http://SEU_IP:8080` e toque em **Salvar e testar**. Deve aparecer "O servidor respondeu".

Se o navegador do celular não abrir o endereço, a rede está isolando os aparelhos. Isso é comum em redes de visitantes, de faculdade e em alguns roteadores domésticos. Use um dos caminhos abaixo.

**Caminho 2: roteador do celular.** Ligue o **ponto de acesso** do celular, conecte o computador nessa rede, descubra o novo IP do computador e repita os passos 4 e 5. O jogo quase não usa dados móveis, porque o tráfego fica entre os dois aparelhos.

**Caminho 3: pelo cabo USB (não depende de rede).** Com o celular conectado por cabo e o servidor rodando normalmente:

```bash
adb reverse tcp:8080 tcp:8080      # no Windows: & $adb reverse tcp:8080 tcp:8080
```

No app, entre em **Servidor**, digite `http://localhost:8080` e toque em **Salvar e testar**. Repita o `adb reverse` sempre que reconectar o cabo.

O endereço fica salvo no celular. Senha e token nunca são gravados.

### 4.5 Jogar no celular

| Tela | Como usar |
|---|---|
| Menu | toque na opção |
| Nova partida | **Editar** abre o teclado para o nome; `< >` dificuldade; `- +` mapa; **Alternar modo**; **Iniciar missão** |
| Partida | direcional `^ v < >` e **Embarcar** à direita; **Abortar** pede um segundo toque |
| Entrar na conta | toque em **Usuário** ou **Senha** para abrir o teclado (o de senha fica mascarado); **Alternar** troca entre entrar e criar conta |

---

## 5. Roteiro rápido de demonstração

1. Servidor no ar (com `SERVER_ADDRESS=0.0.0.0` se o celular for usar Wi-Fi).
2. **PC:** jogar como convidado (ranking local), depois uma partida no modo Expedição.
3. **PC:** Entrar ou criar conta (F2), jogar uma vitória e uma derrota, abrir Ranking global e Meu histórico.
4. **Celular:** menu Servidor ("O servidor respondeu"), entrar com a mesma conta, jogar por toque e abrir o Ranking global com as partidas do PC e do celular.
5. **Falha:** parar o servidor e mostrar "Não foi possível conectar…" sem travar o jogo.

---

## 6. Problemas comuns

| Sintoma | Causa e solução |
|---|---|
| `Unsupported class file major version 69` (ou 66, 67, 68…) | Java novo demais. Use JDK 17 ou 21 (seção 1.1) e rode `gradlew --stop`. |
| `JAVA_HOME is set to an invalid directory` | O caminho do `JAVA_HOME` não existe. Confira o nome da pasta do JDK. |
| "Android SDK nao encontrado" | Falta o `local.properties` ou o `ANDROID_HOME` (seção 4.2). O desktop funciona mesmo assim. |
| `adb devices` vazio ou `unauthorized` | Ligue a Depuração USB, escolha "Transferência de arquivos", desbloqueie a tela e aceite o aviso. No Windows, alguns celulares precisam do driver USB do fabricante. Teste outro cabo: alguns só carregam. |
| App: "Não foi possível conectar ao servidor" | O servidor está desligado, sem `SERVER_ADDRESS=0.0.0.0`, com o firewall bloqueando, ou a rede isola os aparelhos. Teste o `/actuator/health` no navegador do celular e use o caminho 2 ou 3 da seção 4.4. |
| "Usuário ou senha inválidos" ao entrar | A conta não existe nesse servidor. Aperte F2 (ou toque em **Alternar**) e crie a conta. |
| A janela do PC não abre (erro de OpenGL) | Atualize o driver de vídeo. No Linux com Wayland, tente uma sessão Xorg. |
| Sem som ou erro de áudio | Rode com `-Dmissaomarte.semaudio=true`. |
| Porta 8080 ocupada | Rode o servidor com `PORT=8081` e use `http://...:8081` no jogo. |
