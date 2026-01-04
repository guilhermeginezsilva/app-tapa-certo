# Script PowerShell para copiar recursos para o projeto Android

$sourceCartas = "..\input\cartas"
$sourceSplash = "..\input\telas\splash.png"
$targetDrawable = "app\src\main\res\drawable"
$targetRaw = "app\src\main\res\raw"

Write-Host "Copiando imagens das cartas..." -ForegroundColor Green

# Criar diretório se não existir
if (-not (Test-Path $targetDrawable)) {
    New-Item -ItemType Directory -Path $targetDrawable -Force | Out-Null
}

# Copiar splash
if (Test-Path $sourceSplash) {
    Copy-Item $sourceSplash "$targetDrawable\splash_image.png" -Force
    Write-Host "Splash copiado: splash_image.png" -ForegroundColor Green
} else {
    Write-Host "AVISO: Arquivo splash.png não encontrado!" -ForegroundColor Yellow
}

# Copiar cartas
if (Test-Path $sourceCartas) {
    $cartas = Get-ChildItem -Path $sourceCartas -Filter "*.jpg"
    foreach ($carta in $cartas) {
        $nome = $carta.Name
        Copy-Item $carta.FullName "$targetDrawable\$nome" -Force
    }
    Write-Host "$($cartas.Count) cartas copiadas para drawable/" -ForegroundColor Green
} else {
    Write-Host "AVISO: Diretório de cartas não encontrado!" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "IMPORTANTE: Adicione os arquivos de áudio .mp3 manualmente em:" -ForegroundColor Yellow
Write-Host "  $targetRaw" -ForegroundColor Yellow
Write-Host ""
Write-Host "Arquivos necessários:" -ForegroundColor Yellow
Write-Host "  - button_click.mp3" -ForegroundColor Cyan
Write-Host "  - card_appear.mp3" -ForegroundColor Cyan
Write-Host "  - setup_background.mp3" -ForegroundColor Cyan
Write-Host "  - game_background.mp3" -ForegroundColor Cyan
Write-Host "  - score_background.mp3" -ForegroundColor Cyan
Write-Host ""

