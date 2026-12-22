# MoCatima

![MoCatima](docs/assets/MoCatima-banner.png)

MoCatima is simply a fork of [Catima](https://github.com/CatimaLoyalty/Android) for some UI improvements. It retains the GPLv3+ license.

Versions use the upstream version plus a fork revision: **2.46.1.3**. Increment the fourth number for each fork release; reset it to 1 after updating upstream. Android versionCode increases independently by two.

Package: me.alidonet.mocatima (debug: me.alidonet.mocatima.debug). This installs separately from Catima Modern; export and import cards to migrate.

Build and export: gradlew.bat :app:exportMoCatimaApk. This produces a development-signed APK in dist.

For a signed FOSS release, run `./build-release.ps1` in PowerShell. It builds, signs and verifies `dist/MoCatima-<version>-foss-release.apk`. Use `-InitializeKey` only for the first release. Keep a secure backup of the entire Git-ignored `.signing` directory (keystore and password file). Reuse that key and applicationId and increase versionCode for every update. Release installs separately from debug; transfer cards through export/import.

Modern List and Modern Grid use a portrait card-presentation screen with the card name, a large barcode or photo, and a small edit button. Swipe horizontally between the current card’s barcode and images. The existing brightness and screen-timeout settings apply. Classic retains its original presentation screen.

Modern Grid follows the “Show name below image thumbnail” option. When disabled, the name appears inside cards without a photo. When enabled, every card has a single-line name below it, with an ellipsis for long names.

## Artwork credits

The MoCatima logo is based on the Catima logo contributed by [il-Luca](https://github.com/il-Luca) and [Aeven-Dev](https://github.com/aeven-dev), based on the original logo by [Rose (TangentFoxy)](https://github.com/TangentFoxy). Original feature graphic: [Ziad OUALHADJ](https://github.com/ziadOUA). New graphics use the supplied logo and cream background. Screenshots remain unchanged.

[Full documentation](docs/README.md).
