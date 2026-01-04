# Tapa Certo - Aplicativo Android

Aplicativo Android para sortear cartas do jogo "Tapa Certo".

## Estrutura do Projeto

```
android/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/tapacerto/app/
│   │   │   │   ├── AppConfig.java          # Configurações centralizadas
│   │   │   │   ├── GameSettings.java       # Configurações do jogo
│   │   │   │   ├── Player.java             # Classe do jogador
│   │   │   │   ├── SoundManager.java       # Gerenciador de sons
│   │   │   │   ├── SplashActivity.java     # Tela inicial (splash)
│   │   │   │   ├── SetupActivity.java      # Tela de configuração
│   │   │   │   ├── PlayersConfigActivity.java  # Configuração de jogadores
│   │   │   │   ├── GameActivity.java       # Tela principal do jogo
│   │   │   │   └── ScoreActivity.java      # Tela de pontuação
│   │   │   ├── res/
│   │   │   │   ├── layout/                 # Layouts XML
│   │   │   │   ├── drawable/               # Imagens (cartas e splash)
│   │   │   │   ├── raw/                    # Arquivos de áudio (.mp3)
│   │   │   │   └── values/                 # Strings, cores, temas
│   │   │   └── AndroidManifest.xml
│   │   └── build.gradle
│   └── build.gradle
└── build.gradle
```

## Configuração dos Recursos

### Imagens

1. **Splash Screen**: 
   - Copie `tapa-certo/input/telas/splash.png` para `app/src/main/res/drawable/splash_image.png`

2. **Cartas**:
   - Copie todas as 45 imagens de `tapa-certo/input/cartas/` para `app/src/main/res/drawable/`
   - Renomeie para: `img001.jpg`, `img002.jpg`, ..., `img045.jpg`
   - Ou mantenha os nomes originais se já estiverem no formato correto

### Arquivos de Áudio

Coloque os seguintes arquivos `.mp3` em `app/src/main/res/raw/`:

- `button_click.mp3` - Som ao pressionar botão iniciar
- `card_appear.mp3` - Som quando a carta aparece na tela
- `setup_background.mp3` - Música de fundo da tela de setup
- `game_background.mp3` - Música de fundo durante o jogo
- `score_background.mp3` - Música de fundo da tela de pontuação

**Nota**: Os nomes dos arquivos devem corresponder exatamente aos definidos em `AppConfig.java`.

## Funcionalidades

### Tela Splash
- Exibe por 5 segundos a imagem de splash
- Transição automática para tela de setup

### Tela de Setup
- Seletor de tempo de apresentação (1-10 segundos)
- Seletor de modo de jogo (Unitário ou Múltiplo)
- Seletor de quantidade de cartas (2-3, apenas no modo múltiplo)
- Toggle para modo piscante
- Seletor de tempo do modo piscante (1-5 segundos, apenas se ativado)
- Botão para configurar jogadores
- Botão iniciar (com som)
- Música de fundo em loop

### Tela de Configuração de Jogadores
- Seletor de quantidade de jogadores (2-3)
- Campos de texto para nomes dos jogadores
- Botão para remover todos os jogadores
- Botão OK para salvar e voltar

### Tela de Jogo
- **Modo Unitário**: Uma carta em tela cheia
- **Modo Múltiplo**: 2 ou 3 cartas simultaneamente
  - 2 cartas: lado a lado
  - 3 cartas: 2 no topo lado a lado, 1 embaixo centralizada
- Contador regressivo antes de mostrar cada carta
- Modo piscante: carta aparece por 1s, depois tela preta, repete a cada N segundos
- Som ao apresentar cada carta
- Música de fundo em loop
- Botão de sair (transparente, canto superior direito) com confirmação
- Ao clicar na carta, avança para a próxima
- Ao terminar todas as cartas, vai para tela de pontuação

### Tela de Pontuação
- Exibe pontuação de cada jogador
- Seletor para escolher jogador vencedor (adiciona +1 ponto)
- Botão para voltar à tela de setup
- Música de fundo em loop
- Mantém pontuação mesmo ao voltar para setup

## Compilação

1. Certifique-se de ter o Android SDK instalado
2. Abra o projeto no Android Studio
3. Sincronize o Gradle
4. Adicione os recursos (imagens e áudios) conforme descrito acima
5. Compile e execute no dispositivo ou emulador

## Requisitos

- Android SDK 24 (Android 7.0) ou superior
- Target SDK 34 (Android 14)
- Compile SDK 34

## Notas Importantes

- O aplicativo sempre roda em modo retrato (vertical)
- As cartas são embaralhadas aleatoriamente a cada jogo
- A pontuação dos jogadores é mantida durante toda a sessão do aplicativo
- Todos os sons e músicas devem estar no formato `.mp3`
- Os nomes dos arquivos de áudio devem corresponder exatamente aos definidos em `AppConfig.java`

