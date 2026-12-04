$densities = @('mipmap-mdpi', 'mipmap-hdpi', 'mipmap-xhdpi', 'mipmap-xxhdpi', 'mipmap-xxxhdpi')

foreach ($dir in $densities) {
    $targetDir = 'app/src/main/res/' + $dir
    if (!(Test-Path $targetDir)) { New-Item -ItemType Directory -Path $targetDir | Out-Null }
    Copy-Item 'square_icon.png' "$targetDir/ic_launcher.png" -Force
    Copy-Item 'round_icon.png' "$targetDir/ic_launcher_round.png" -Force
}

$splashDest = 'app/src/main/res/drawable/app_icon_splash.png'
Copy-Item 'square_icon.png' $splashDest -Force
Write-Host "Icons copied successfully to all mipmap directories."
