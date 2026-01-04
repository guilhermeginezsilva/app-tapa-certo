# Checklist de Configuração - Tapa Certo

Use este checklist para garantir que tudo está configurado corretamente antes de compilar o aplicativo.

## ✅ Recursos de Imagem

- [ ] Imagem splash copiada:
  - [ ] `input/telas/splash.png` → `app/src/main/res/drawable/splash_image.png`

- [ ] Todas as 45 cartas copiadas:
  - [ ] `img001.jpg` → `app/src/main/res/drawable/img001.jpg`
  - [ ] `img002.jpg` → `app/src/main/res/drawable/img002.jpg`
  - [ ] ... (até img045.jpg)
  - [ ] Verificar que todas as 45 cartas estão presentes

## ✅ Arquivos de Áudio

Criar pasta `app/src/main/res/raw/` se não existir e adicionar:

- [ ] `button_click.mp3` - Som do botão iniciar
- [ ] `card_appear.mp3` - Som quando carta aparece
- [ ] `setup_background.mp3` - Música de fundo do setup
- [ ] `game_background.mp3` - Música de fundo do jogo
- [ ] `score_background.mp3` - Música de fundo da pontuação

**IMPORTANTE**: Nomes devem ser exatamente como acima (minúsculas, sem espaços)

## ✅ Configuração do Android Studio

- [ ] Android Studio instalado
- [ ] Android SDK instalado (SDK 24+)
- [ ] Projeto aberto no Android Studio
- [ ] Gradle sincronizado (Sync Project with Gradle Files)
- [ ] Sem erros de compilação

## ✅ Testes Básicos

- [ ] Tela splash aparece por 5 segundos
- [ ] Tela de setup carrega corretamente
- [ ] Seletores funcionam (tempo, modo, etc.)
- [ ] Toggle do modo piscante funciona
- [ ] Botão de configurar jogadores abre a tela correta
- [ ] Botão iniciar funciona e vai para o jogo
- [ ] Cartas aparecem corretamente no jogo
- [ ] Contador regressivo funciona
- [ ] Som toca quando carta aparece
- [ ] Música de fundo toca
- [ ] Modo piscante funciona (se ativado)
- [ ] Botão de sair funciona com confirmação
- [ ] Tela de pontuação exibe corretamente
- [ ] Seletor de vencedor adiciona pontos
- [ ] Pontuação é mantida ao voltar para setup

## ✅ Verificações Finais

- [ ] Aplicativo sempre roda em modo retrato (vertical)
- [ ] Todas as 45 cartas são embaralhadas e exibidas
- [ ] Sons e músicas tocam corretamente
- [ ] Não há crashes ou erros
- [ ] Interface está responsiva e funcional

## 📝 Notas

- Se algum arquivo de áudio não estiver disponível, o app ainda funcionará, mas sem os sons correspondentes
- As imagens das cartas são obrigatórias - sem elas o jogo não funcionará
- Verifique os logs do Android Studio se houver problemas

## 🆘 Problemas Comuns

### "Resource not found"
- Verifique se os arquivos estão nos diretórios corretos
- Verifique se os nomes estão exatamente corretos (case-sensitive)

### "Audio file not found"
- Verifique se os arquivos estão em `res/raw/`
- Verifique se os nomes correspondem a `AppConfig.java`

### App não compila
- Verifique se o Gradle está sincronizado
- Verifique se todas as dependências estão instaladas
- Limpe o projeto (Build > Clean Project) e reconstrua

### App não roda em modo retrato
- Verifique o `AndroidManifest.xml`
- Todas as Activities devem ter `android:screenOrientation="portrait"`

