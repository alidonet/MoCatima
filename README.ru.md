# MoCatima

![MoCatima](docs/assets/MoCatima-banner.png)

MoCatima — просто форк [Catima](https://github.com/CatimaLoyalty/Android) для некоторого улучшения UI. Лицензия GPLv3+ сохранена.

Версии: **2.46.1.1** — версия основы Catima плюс номер выпуска форка. При изменениях MoCatima увеличиваем четвёртое число; при обновлении основы начинаем его с 1. Android versionCode растёт независимо с шагом 2.

Имя пакета: me.alidonet.mocatima, для отладочной сборки — me.alidonet.mocatima.debug. Приложение устанавливается отдельно от Catima Modern; для переноса карт используйте экспорт и импорт.

Сборка: gradlew.bat :app:exportMoCatimaApk. APK с отладочной подписью появится в dist с именем MoCatima-2.46.1.1-foss-debug.apk.

Release: запустите `./build-release.ps1` в PowerShell. Скрипт соберёт FOSS release, подпишет и проверит `dist/MoCatima-<версия>-foss-release.apk`. Только для самого первого выпуска создайте ключ командой `./build-release.ps1 -InitializeKey`. Сохраните защищённую резервную копию всей папки `.signing` (ключ и файл пароля); она исключена из Git. Не создавайте новый ключ для обновлений. Для следующих выпусков сохраняйте applicationId и ключ, увеличивайте versionCode и версию. Release устанавливается отдельно от debug, карты переносятся экспортом и импортом.

За основу нового логотипа взят логотип Catima авторов [il-Luca](https://github.com/il-Luca) и [Aeven-Dev](https://github.com/aeven-dev), основанный на оригинале [Rose (TangentFoxy)](https://github.com/TangentFoxy). Автор первоначального баннера — [Ziad OUALHADJ](https://github.com/ziadOUA). Графика обновлена с предоставленным логотипом и кремовым фоном. Скриншоты пока оставлены без изменений.

[Полная документация на английском](docs/README.md). Ссылки на магазины в ней относятся к исходной Catima.
