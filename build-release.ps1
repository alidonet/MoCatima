param([switch]$InitializeKey)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$signingDir = Join-Path $PSScriptRoot '.signing'
$keyFile = Join-Path $signingDir 'mocatima-release.p12'
$passwordFile = Join-Path $signingDir 'keystore-password.txt'
$javaBin = Join-Path $env:JAVA_HOME 'bin'
if (!(Test-Path $keyFile)) {
    if (!$InitializeKey) { throw 'Release key missing. Restore .signing from backup, or use -InitializeKey for the FIRST release only.' }
    if (Test-Path $passwordFile) { throw 'Password file already exists. Restore the matching keystore.' }
    New-Item $signingDir -ItemType Directory -Force | Out-Null
    $ownerSid = [Security.Principal.WindowsIdentity]::GetCurrent().User.Value
    & icacls.exe $signingDir /inheritance:r /grant:r "*${ownerSid}:(OI)(CI)F" | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Cannot restrict access to the signing directory.' }
    $passwordBytes = New-Object byte[] 48
    [Security.Cryptography.RandomNumberGenerator]::Fill($passwordBytes)
    [IO.File]::WriteAllText($passwordFile, [Convert]::ToBase64String($passwordBytes))
    & "$javaBin/keytool.exe" -genkeypair -keystore $keyFile -storetype PKCS12 -alias mocatima -keyalg RSA -keysize 3072 -validity 36500 -dname 'CN=MoCatima' -storepass:file $passwordFile
    if ($LASTEXITCODE -ne 0) { throw 'Key generation failed.' }
}
if (!(Test-Path $passwordFile)) { throw 'Restore the release keystore password file.' }
$env:Path = "$javaBin;$env:Path"
& ./gradlew.bat :app:assembleFossRelease
if ($LASTEXITCODE -ne 0) { throw 'Release build failed.' }
$buildTools = Get-ChildItem "$env:ANDROID_HOME/build-tools" -Directory | Where-Object { Test-Path (Join-Path $_.FullName 'apksigner.bat') } | Sort-Object { [version]($_.Name -replace '-.*$','') } -Descending | Select-Object -First 1
if (!$buildTools) { throw 'Android SDK apksigner not found.' }
$version = [regex]::Match([IO.File]::ReadAllText("$PSScriptRoot/app/build.gradle.kts"), 'versionName = "([^"]+)"').Groups[1].Value
New-Item dist -ItemType Directory -Force | Out-Null
$apk = "$PSScriptRoot/dist/MoCatima-$version-foss-release.apk"
& "$($buildTools.FullName)/apksigner.bat" sign --ks $keyFile --ks-key-alias mocatima --ks-pass "file:$passwordFile" --out $apk "$PSScriptRoot/app/build/outputs/apk/foss/release/app-foss-release-unsigned.apk"
if ($LASTEXITCODE -ne 0) { throw 'APK signing failed.' }
& "$($buildTools.FullName)/apksigner.bat" verify --verbose --print-certs $apk
if ($LASTEXITCODE -ne 0) { throw 'APK verification failed.' }
Get-FileHash $apk -Algorithm SHA256 | Format-List
Write-Host "Release APK: $apk"
