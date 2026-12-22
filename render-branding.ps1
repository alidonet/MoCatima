$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$root = $PSScriptRoot
$logo = [Drawing.Image]::FromFile("$root/docs/assets/MoCatima-512.png")
$bitmap = [Drawing.Bitmap]::new(1024, 500)
$graphics = [Drawing.Graphics]::FromImage($bitmap)
$titleFont = [Drawing.Font]::new('Segoe UI', 54, [Drawing.FontStyle]::Bold, [Drawing.GraphicsUnit]::Pixel)
$taglineFont = [Drawing.Font]::new('Segoe UI', 25, [Drawing.FontStyle]::Regular, [Drawing.GraphicsUnit]::Pixel)
$accent = [Drawing.SolidBrush]::new([Drawing.ColorTranslator]::FromHtml('#C18046'))
$ink = [Drawing.SolidBrush]::new([Drawing.ColorTranslator]::FromHtml('#965A2F'))
$format = [Drawing.StringFormat]::GenericTypographic.Clone()
try {
    $graphics.Clear([Drawing.ColorTranslator]::FromHtml('#FAF2E2'))
    $graphics.InterpolationMode = [Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $graphics.TextRenderingHint = [Drawing.Text.TextRenderingHint]::AntiAliasGridFit
    $graphics.DrawImage($logo, 40, 50, 400, 400)
    $x = [single]490
    $y = [single]177
    $taglineWidth = $graphics.MeasureString('Modern Catima. More Catima.', $taglineFont, 1000, $format).Width
    $titleWidth = $graphics.MeasureString('MoCatima', $titleFont, 1000, $format).Width
    $titleSize = [single]($titleFont.Size * $taglineWidth / $titleWidth)
    $titleFont.Dispose()
    $titleFont = [Drawing.Font]::new('Segoe UI', $titleSize, [Drawing.FontStyle]::Bold, [Drawing.GraphicsUnit]::Pixel)
    $moWidth = $graphics.MeasureString('Mo', $titleFont, 1000, $format).Width
    $graphics.DrawString('Mo', $titleFont, $accent, $x, $y, $format)
    $graphics.DrawString('Catima', $titleFont, $ink, [single]($x + $moWidth), $y, $format)
    $graphics.DrawString('Modern Catima. More Catima.', $taglineFont, $ink, $x, [single]268, $format)
    $banner = "$root/docs/assets/MoCatima-banner.png"
    $bitmap.Save($banner, [Drawing.Imaging.ImageFormat]::Png)
    Get-ChildItem "$root/fastlane/metadata/android" -Filter featureGraphic.png -Recurse | ForEach-Object {
        Copy-Item -LiteralPath $banner -Destination $_.FullName
    }
} finally {
    $format.Dispose()
    $titleFont.Dispose()
    $taglineFont.Dispose()
    $accent.Dispose()
    $ink.Dispose()
    $graphics.Dispose()
    $bitmap.Dispose()
    $logo.Dispose()
}
