# Instruções de Configuração - Tapa Certo

## Passo a Passo para Configurar o Projeto

### 1. Copiar Recursos (Imagens)

Execute o script PowerShell para copiar as imagens automaticamente:

```powershell
cd android
.\copy_resources.ps1
```

Ou copie manualmente:
- `tapa-certo/input/telas/splash.png` → `android/app/src/main/res/drawable/splash_image.png`
- Todas as 45 cartas de `tapa-certo/input/cartas/` → `android/app/src/main/res/drawable/`
  - Mantenha os nomes: `img001.jpg`, `img002.jpg`, ..., `img045.jpg`

### 2. Adicionar Arquivos de Áudio

Crie a pasta `android/app/src/main/res/raw/` se não existir e adicione os seguintes arquivos `.mp3`:

- **button_click.mp3** - Som ao pressionar o botão iniciar
- **card_appear.mp3** - Som quando a carta aparece na tela
- **setup_background.mp3** - Música de fundo da tela de setup
- **game_background.mp3** - Música de fundo durante o jogo
- **score_background.mp3** - Música de fundo da tela de pontuação

**IMPORTANTE**: Os nomes dos arquivos devem ser exatamente como listado acima (sem espaços, tudo minúsculo).

### 3. Abrir no Android Studio

1. Abra o Android Studio
2. Selecione "Open an Existing Project"
3. Navegue até a pasta `tapa-certo/android`
4. Aguarde o Gradle sincronizar

### 4. Verificar Dependências

O projeto usa:
- AndroidX
- Material Components
- ConstraintLayout

Todas as dependências estão configuradas no `build.gradle`.

### 5. Compilar e Executar

1. Conecte um dispositivo Android ou inicie um emulador
2. Clique em "Run" (Shift+F10) ou use o menu Run > Run 'app'
3. O aplicativo será instalado e executado automaticamente

## Estrutura de Pastas dos Recursos

```
app/src/main/res/
├── drawable/
│   ├── splash_image.png          # Imagem de splash
│   ├── img001.jpg                # Carta 1
│   ├── img002.jpg                # Carta 2
│   └── ...                       # Cartas 3-45
├── raw/
│   ├── button_click.mp3
│   ├── card_appear.mp3
│   ├── setup_background.mp3
│   ├── game_background.mp3
│   └── score_background.mp3
└── layout/
    ├── activity_splash.xml
    ├── activity_setup.xml
    ├── activity_players_config.xml
    ├── activity_game.xml
    └── activity_score.xml
```

## Solução de Problemas

### Erro: "Resource not found"
- Verifique se todas as imagens foram copiadas para `res/drawable/`
- Verifique se os nomes das imagens estão corretos (img001.jpg até img045.jpg)

### Erro: "Audio file not found"
- Verifique se os arquivos de áudio estão em `res/raw/`
- Verifique se os nomes estão exatamente como definidos em `AppConfig.java`
- Certifique-se de que os arquivos são `.mp3`

### Erro de compilação do Gradle
- Verifique se o Android SDK está instalado
- Verifique se o `compileSdk` e `targetSdk` estão corretos (34)
- Tente fazer "Sync Project with Gradle Files"

### Aplicativo não roda em modo retrato
- Verifique o `AndroidManifest.xml` - todas as Activities devem ter `android:screenOrientation="portrait"`

## Notas Finais

- O aplicativo sempre roda em modo retrato (vertical)
- As cartas são embaralhadas aleatoriamente a cada jogo
- A pontuação dos jogadores é mantida durante toda a sessão
- Todos os sons e músicas devem estar em formato `.mp3`
- O modo piscante mostra a carta por 1 segundo, depois tela preta, e repete a cada N segundos configurados

