# MoCatima

![MoCatima](docs/assets/MoCatima-banner.png)

MoCatima is simply a fork of [Catima](https://github.com/CatimaLoyalty/Android) for some UI improvements. It retains the GPLv3+ license.

Package: me.alidonet.mocatima (debug: me.alidonet.mocatima.debug). This installs separately from Catima Modern; export and import cards to migrate.

Build and export: gradlew.bat :app:exportMoCatimaApk. This produces a development-signed APK in dist.

For a signed FOSS release, run `./build-release.ps1` in PowerShell. It builds, signs and verifies `dist/MoCatima-<version>-foss-release.apk`. Use `-InitializeKey` only for the first release. Keep a secure backup of the entire Git-ignored `.signing` directory (keystore and password file). Reuse that key and applicationId and increase versionCode for every update. Release installs separately from debug; transfer cards through export/import.

## Differences from upstream Catima

- Classic, Modern List and a two-column Modern Grid, with a toolbar layout switch.
- Pastel card backgrounds, photos, favorite indicators and a Favorites tab. Photo numbers automatically use dark or light text based on the background beneath them; only white numbers receive a light bottom shade.
- Grid names appear inside cards without photos, or below every card in one ellipsized line when enabled.
- Portrait presentation screen with a branded gradient header, an uncropped logo without an added background, groups and note, back, edit and action-menu buttons at the top, and a large barcode. Swipe between the barcode and photos of the current card; existing brightness settings apply.
- Import updates cards matching both a nonempty number and name. Cards with the same number and different names stay separate. Imported fields and supplied photos replace existing values; groups are added.
- Separate applicationId and branding; Catima database and backup formats remain compatible.

## Artwork credits

The MoCatima logo is based on the Catima logo contributed by [il-Luca](https://github.com/il-Luca) and [Aeven-Dev](https://github.com/aeven-dev), based on the original logo by [Rose (TangentFoxy)](https://github.com/TangentFoxy). Original feature graphic: [Ziad OUALHADJ](https://github.com/ziadOUA). New graphics use the supplied logo and cream background.
