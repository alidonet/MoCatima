# Catima Modern — технический аудит

**Рекомендация к согласованию.** Добавить сменное представление карточки в существующий RecyclerView телефона. Поиск, выбор группы, сортировку, массовые действия и переход к предъявлению оставить в MainActivity. Первым прототипом сделать Modern List с переходом обратно в Classic. Это проверит наиболее связанный с upstream участок до работы над фотографиями и каруселью.

## База и границы проверки

Проверены локальная ветка main и удалённый HEAD [CatimaLoyalty/Android](https://github.com/CatimaLoyalty/Android/commit/06b9de8815aeac50faa30d529494ed48111f801f). На момент аудита обе указывали на `06b9de8815aeac50faa30d529494ed48111f801f`. Рабочее дерево перед аудитом чистое. Телефонная версия 2.46.1 (1010). Далее факты о реализации получены чтением именно этой ревизии. Рекомендации и сценарии приёмки описывают будущую работу. На первом этапе тесты не запускались. Результаты последующей проверки телефона приведены в конце отчёта.

## Что подтверждает исходный код

В таблице пути Java/Kotlin телефона даны относительно `app/src/main/java/protect/card_locker/`, ресурсы — относительно `app/src/main/res/`.

| Участок | Файлы и действующее поведение |
|---|---|
| Главный экран | `MainActivity.kt`, `layout/main_activity.xml`, `layout/content_main.xml`. В `onCreate` один LoyaltyCardCursorAdapter подключается к RecyclerView. XML задаёт GridLayoutManager, в `onResume` число колонок берётся из `preferences/Settings.java#getPreferredColumnCount`. Одна колонка и сетка используют одну разметку элемента. |
| Данные списка | `DBHelper.java#getLoyaltyCardCursor` выполняет FTS MATCH по словам с префиксным поиском, учитывает членство в группе и видимость архива. Порядок задаётся сначала архивностью, затем избранным, затем выбранным полем и направлением с дополнительной сортировкой по магазину. `MainActivity.updateLoyaltyCardList` передаёт курсор в `swapCursor` и различает пустую базу, группу и результат поиска. |
| Поиск и действия | `MainActivity.onCreateOptionsMenu/onQueryTextChange`, `setSort`, `onRowClicked/onRowLongClicked`, ActionMode и `DBHelper.updateLoyaltyCardStarStatus`. Избранное — поле карты, массовая операция и приоритет сортировки. Звезду можно рисовать по `starStatus`. Отдельная вкладка избранного потребует фильтра. FAB запускает `ScanActivity.kt` и передаёт группу для редактора. |
| Группы | `MainActivity.updateTabGroups` строит Material TabLayout из `DBHelper.getGroups`, прячет полосу без групп. Обработчик выбора читает `tab.tag` и запоминает позицию. FAB читает **текст** вкладки в `BUNDLE_ADDGROUP`. Управление группами вынесено в `ManageGroupsActivity.kt` и `ManageGroupActivity.kt`. |
| Элемент карты | `LoyaltyCardCursorAdapter.java#onCreateViewHolder/onBindViewHolder`, `layout/loyalty_card_layout.xml`. Адаптер наследует BaseCursorAdapter, использует стабильные ID, `LoyaltyCard.fromCursor`, собственный типизированный ViewHolder и состояние выделения по позициям. `LoyaltyCardListDisplayOptionsManager.java` сохраняет в SharedPreferences показ имени под миниатюрой, заметки, номера, баланса, срока и архива. Номер по умолчанию скрыт. |
| Изображения и цвет | `LoyaltyCard.java#getImageThumbnail/getImageFront/getImageBack` лениво читают изображения по путям. Миниатюра возвращается как копия Bitmap. Имена файлов строятся по ID и позиции icon/front/back. `LoyaltyCardEditActivity.java` обслуживает редактирование; `Utils.java#getHeaderColor` использует headerColor либо цвет по названию через LetterBitmap. ForegroundColorHelper выбирает контрастный передний план. |
| Предъявление | `cardview/LoyaltyCardViewActivity.java`, `layout/loyalty_card_view_layout.xml`, `cardview/LoyaltyCardImageNavigator.java`, `cardview/LoyaltyCardMainImageRenderer.java#renderCurrent`. Рендерер получает отдельно cardId, значение штрихкода, формат, кодировку и размеры цели. Обрабатывает отсутствие изображения, фото и белое поле для кода, умеет дождаться перерасчёта размеров. Генерация вынесена в `BarcodeImageWriterTask.java`. |
| UI-стек | В `app/build.gradle.kts` одновременно включены View Binding и Compose Material 3. Пример Compose на телефоне — `AboutActivity.kt`, `compose/AboutActivity.kt`, `compose/theme/Theme.kt`. На часах уже есть собственные Compose-экраны в `wear/src/main/java/me/hackerchick/catima/wear/ui/`. Главный список телефона подходит для расширения через XML и Views. |
| Резервные копии | `importexport/CatimaExporter.java#writeCSV`, `importexport/CatimaImporter.java`, `ImportExportActivity.kt`. Экспортёр пишет ZIP с catima.csv и файлами изображений по исходным именам, поддерживает пароль. Для новых видов достаточно локальной настройки режима. Отдельная установка получит собственные данные; перенос карт выполняется штатным экспортом и импортом. |

## Предлагаемая интеграция и порядок реализации

1. **Базовая линия.** Сначала получить зелёную сборку исходной ревизии и сохранить тестовые архивы с группами, избранным, архивными картами, тремя видами изображений и различающимися cardId и barcodeId. Включить в приёмку импорт в обе стороны, в том числе архива с паролем. Сравнивать содержимое карт и изображения после восстановления.
2. **Classic и Modern List.** В новом пакете `modern/` разместить настройку режима, фабрику представления и привязку полей. Новые XML и строки именовать с префиксом `modern_`; английский текст в values, русский в values-ru. Подключить выбор режима рядом с существующими параметрами отображения; отсутствие ключа означает Classic. Точки встраивания — MainActivity для выбора раскладки и LoyaltyCardCursorAdapter для создания и заполнения элемента. Его holder сейчас зависит от конкретного binding; сначала выделить минимальный общий контракт для клика, долгого нажатия и выделения, оставив классическую привязку на месте. Не копировать весь адаптер. При смене типа пересоздавать представления, завершать или восстанавливать выделение по ID. Проверить возврат из редактирования и восстановление прокрутки.
3. **Modern Grid и Carousel.** Переиспользовать визуальный компонент карты, существующий цвет, звезду и опцию показа номера. Для сетки выбрать число колонок по доступной ширине, для карусели — горизонтальный менеджер с одной строкой и SnapHelper. Выбор менеджера собрать в одной точке: текущее приведение `as GridLayoutManager?` в onResume упадёт при подстановке LinearLayoutManager. При выходе из карусели отсоединять SnapHelper и возвращать классическое число колонок. Проверить поворот, крупный шрифт, TalkBack, контраст градиента и выбранного состояния в обеих темах.
4. **Вкладки.** Добавить счётчик отдельным дочерним View, имя группы брать из модели. Число внутри строки имени нарушит добавление карты из группы. Предлагаемая семантика — количество карт при текущих условиях поиска и архива для каждой группы, включая нули; карта может входить в несколько групп. Предпочтителен один агрегированный запрос с тем же критерием поиска, без загрузки изображений и без запроса на каждую вкладку. Для фиксированных вкладок «Все» и «Избранное» хранить отдельные ключи и восстанавливать выбор по ключу с обработкой старого индекса. Проверить создание, удаление и переименование группы при активном поиске.
5. **Фотообложки.** Начать с глобальной опции «Использовать лицевую сторону» с запасным вариантом thumbnail → название на цветном фоне. Читать уменьшенную копию под размер ячейки вне UI-потока. Привязывать результат к ID, сбрасывать устаревшие загрузки при переиспользовании holder, обновлять кэш после редактирования. Измерить прокрутку и память на коллекции с крупными фото. Индивидуальный выбор стороны для каждой карты потребует отдельного решения о переносимости настройки.
6. **Предъявление.** Добавить оформление внутри существующей Activity, сохранив её точки входа, навигацию между фото и кодом, действия, яркость, поворот и полноэкранный режим. Передавать штатному рендереру реальный размер белой области после layout. Проверить физическим сканером или вторым телефоном QR и линейные форматы, длинные значения, свободные поля по краям, горизонтальную ориентацию, карту только с номером и карту только с фото. Размер из макета сам по себе читаемость не подтверждает.

## Параллельная установка

| Поверхность | Что установлено и что проверить на устройствах |
|---|---|
| Пакеты | В `app/build.gradle.kts` и `wear/build.gradle.kts` исходный applicationId одинаковый, `me.hackerchick.catima`, debug добавляет `.debug`. Предлагаемый ID форка для обоих модулей — `me.alidonet.catimamodern`, окончательный выбор за владельцем. Сохранить namespace и пакеты классов, дать сборке различимые имя и значок. Проверять совместную установку двух release-подобных APK, подписанных разными ключами. |
| Провайдеры | В `app/src/main/AndroidManifest.xml` FileProvider использует `${applicationId}`, CardsContentProvider — `${applicationId}.contentprovider.cards`, разрешение — `${applicationId}.READ_CARDS`. Камера формирует URI через BuildConfig.APPLICATION_ID, `cardimageview/LoyaltyCardImageViewActivity.kt` — через context.packageName. Статических конфликтов этих authorities не видно. Проверить merged manifests, снимок с камеры, передачу фото и доступ клиента к нужному провайдеру. |
| Виджеты и внешние входы | `ListWidget.kt` использует ComponentName, RemoteViews и действие на основе packageName; действие в manifest параметризовано. Добавить по виджету от каждой установки с разными картами и проверить обновление и нажатие. Общие фильтры импорта и URL остаются кандидатами на один intent; проверить выбор приложения, ярлыки и запуск предъявления из виджета. В `AboutActivity.kt` ссылка Google Play ведёт на исходный пакет. |
| Wear OS | `shared/src/main/java/protect/card_locker/shared/WearBluetoothProtocol.kt` содержит константы BT_SERVICE_UUID и BT_SERVICE_NAME. `wearos/BluetoothServerService.kt` телефона и `BluetoothCardClient.kt` часов используют этот UUID для RFCOMM. Изменение applicationId не разделяет обнаружение Bluetooth-сервиса. Для независимых пар выделить UUID Modern в общей конфигурации телефона и часов; исходная Catima продолжает использовать свой UUID. На физической паре запустить оба сервера и оба клиента с разными картами, проверить первичное сопряжение, повторное подключение и отсутствие перекрёстной выдачи. Совместимость с оригинальным клиентом часов при отдельном UUID потребовала бы отдельного решения. |

## Сборка, тесты и сопровождение

Параметры взяты из Gradle-файлов модулей, `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties` и `.github/workflows/{android,wear}.yml`. Wrapper 9.9.0, Android Gradle Plugin 9.4.1, Kotlin 2.4.21, JVM toolchain 21. Android CI запускает Gradle под JDK 25. Для воспроизведения подготовить JDK запуска и доступный toolchain 21, Android SDK Platform 37, соответствующие Build Tools, platform-tools, принятые лицензии и SDK через ANDROID_HOME либо sdk.dir. Минимальный API телефона 23, часов 26. Для первого разрешения зависимостей требуется доступ к репозиториям из settings.gradle.kts либо заполненный кэш. Для инструментальных тестов нужен эмулятор или устройство.

Попытка в Windows на чистом исходном коде:

```powershell
.\gradlew.bat :app:assembleFossDebug :wear:assembleDebug :app:testFossDebugUnitTest :app:connectedFossDebugAndroidTest
```

Wrapper завершился с кодом 1: JAVA_HOME не задан и java отсутствует в PATH. adb также не найден в PATH. До конфигурирования проекта, компиляции и тестов выполнение не дошло. APK не получен. Это результат проверки окружения; работоспособность исходной ревизии, параллельной установки и восстановления копий в этой среде остаётся непроверенной.

После подготовки окружения выполнить команды по отдельности, чтобы получить независимые результаты. Ожидаемый телефонный APK — `app/build/outputs/apk/foss/debug/app-foss-debug.apk`. Для установки release нужен собственный постоянный ключ подписи. Регрессионная база в `app/src/test/java/protect/card_locker/` включает MainActivityTest.java, LoyaltyCardViewActivityTest.java, ScanActivityTest.kt, ImportExportTest.java и contentprovider/CardsContentProviderTest.java.

**Ветки и CI.** Сохранить origin для форка и upstream для оригинала. main — проверенная интеграционная ветка, небольшие изменения — отдельными PR из codex/*. Для обновления выполнить `git fetch upstream`, создать от main ветку `codex/sync-upstream-YYYYMMDD`, влить upstream/main и проверить diff относительно нового upstream прежде всего в MainActivity, адаптере, Gradle и Bluetooth-протоколе. Сохранять историю слияний; отмечать в PR исходный и новый SHA. Синхронизацию можно проверять еженедельно и при релизе, объединять после прохождения CI.

Использовать существующие android.yml (foss, fdroidLegacy, gplay, release/lint, unit, инструментальные тесты API 23 и 35) и wear.yml (release/lint). Для PR Modern добавить сборку устанавливаемых debug APK телефона и часов, проверку итоговых package/authorities и сохранение APK и отчётов тестов. Перед релизом дополнить CI проверкой на API 37, двусторонним восстановлением архивов и ручным прогоном сканирования, виджетов и Bluetooth. Сетевые сервисы или новые библиотеки в приложении для этих проверок не требуются.

## Повторная проверка на Windows — телефон, 22 декабря 2026 года

Проверяемая ревизия осталась `06b9de88`. Для установки на тестовое устройство выбраны debug-варианты трёх исходных flavor. Разрешение проекта включает shared и конфигурирование wear из settings.gradle.kts. Задачи сборки и тестов запрошены только для app.

| Компонент | Фактически подготовлено |
|---|---|
| Java и Gradle | Eclipse Temurin JDK 21.0.13.1+2 в пользовательском JAVA_HOME. Wrapper 9.9.0 запущен под JDK 21. ZIP получен из официального релиза gradle/gradle-distributions и проверен по SHA-256 в gradle-wrapper.properties. |
| SDK | Пользовательский ANDROID_HOME указывает на `%LOCALAPPDATA%\Android\Sdk`. Установлены Android Platform 37.0 rev. 2, Build Tools 36.0.0 и 37.0.0, Platform Tools 37.0.3. |
| Устройство | Эмулятор 37.3.10, ускорение WHPX, отдельный AVD Catima_Audit_API35. Через adb подтверждены завершение загрузки, Android API 35 и ABI x86_64. |
| Репозитории сборки | Прямые обращения к Plugin Portal, Maven Central и JitPack были нестабильны. Для этой рабочей станции подготовлен `%LOCALAPPDATA%\CatimaBuild\repositories.init.gradle`. Он использует Google Maven, зеркало Maven Central у Google и локальную копию зависимости JitPack. Те же координаты и версии, исходные файлы проекта сохранены. |
| uCrop | POM и AAR получены из JitPack по координатам com.github.yalantis:ucrop:2.2.11. AAR собран из HTTP-диапазонов и сверен с опубликованным SHA-1 `77e8fcaeb33a1462277f7687afaf42dc6c34e355`. SHA-256 локального файла — `c12db23784aaa954d8998106cf5c1cfee2993c62f7601c790da8e21d4c51a0a9`. Файлы лежат под `%LOCALAPPDATA%\CatimaBuild\maven`. |

Для повторения из PowerShell на этой машине:

```powershell
$env:JAVA_HOME = [Environment]::GetEnvironmentVariable('JAVA_HOME', 'User')
$env:ANDROID_HOME = [Environment]::GetEnvironmentVariable('ANDROID_HOME', 'User')
$init = Join-Path $env:LOCALAPPDATA 'CatimaBuild\repositories.init.gradle'
.\gradlew.bat -I $init :app:assembleDebug
.\gradlew.bat -I $init :app:testFossDebugUnitTest :app:testFdroidLegacyDebugUnitTest :app:testGplayDebugUnitTest
# При загруженном AVD и после проверки, что Gradle выберет только тестовое устройство
.\gradlew.bat -I $init :app:connectedFossDebugAndroidTest
```

### Проверенные артефакты и модульные тесты

Таблица ниже фиксирует исходные APK на этапе аудита. После реализации первого этапа путь `app/build/outputs/apk/foss/debug/app-foss-debug.apk` содержит Catima Modern. Результаты проверки Modern приведены в конце отчёта.

Все три debug APK имеют package ID `me.hackerchick.catima.debug`, minSdk 23 и targetSdk 37. Они устанавливаются отдельно от релизной Catima. Между собой эти варианты занимают один пакет. Файлы проверены Android Build Tools (apksigner и aapt).

| Flavor | APK в рабочем дереве | Размер, байт | SHA-256 |
|---|---|---:|---|
| foss | [app-foss-debug.apk](../app/build/outputs/apk/foss/debug/app-foss-debug.apk) | 26 006 098 | `c4c840b2d76c1a85efe5587e858e8d1309340b77602606f6fa9a2f99ebce9890` |
| fdroidLegacy | [app-fdroidLegacy-debug.apk](../app/build/outputs/apk/fdroidLegacy/debug/app-fdroidLegacy-debug.apk) | 26 006 115 | `b2f803996f1c6149665c32bab4408025d96d0be7da668dcc5cb47050c117c267` |
| gplay | [app-gplay-debug.apk](../app/build/outputs/apk/gplay/debug/app-gplay-debug.apk) | 26 006 114 | `3c63ddb4e9a91f10f28c03cbbbcd6e43294100de2f3d67b142d2fddb1514234a` |

В JUnit XML по **122 успешных теста в 15 классах на каждый flavor**, всего 366 выполнений. Пропусков и падений нет. Среди них DatabaseTest, ImportExportTest, MainActivityTest, LoyaltyCardCursorAdapterTest и LoyaltyCardViewActivityTest. Тесты пакета wearos, входящие в телефонный модуль, также прошли. Проверялись исходные сценарии Catima; двустороннее восстановление между оригиналом и будущим Modern останется отдельным приёмочным сценарием. Машиночитаемые результаты лежат в `app/build/test-results/test{Foss,FdroidLegacy,Gplay}DebugUnitTest/`.

### Инструментальные тесты FOSS на API 35

На AVD `Catima_Audit_API35` (`emulator-5580`, API 35, x86_64) прошли **5 из 5 инструментальных тестов**. JUnit XML подтверждает нулевые значения failures, errors и skipped. Проверены AboutActivityTest и MainActivitySearchViewTest. Результат сохранён в [JUnit XML](../app/build/outputs/androidTest-results/connected/debug/flavors/foss/TEST-Catima_Audit_API35(AVD)%20-%2015.xml).

Исходный запуск `connectedFossDebugAndroidTest` также обнаружил дополнительное ADB-устройство `db5263e9`. Попытка установки APK на него завершилась `INSTALL_FAILED_USER_RESTRICTED`, обе попытки очистки debug-пакетов — `DELETE_FAILED_INTERNAL_ERROR`. При этом Gradle вернул `BUILD SUCCESSFUL`, поэтому подтверждение успешных тестов относится к результату XML эмулятора API 35. Для будущих запусков требуется явно адресовать тестовый AVD и проверять список выбранных Gradle устройств перед установкой.

После возобновления работы по указанию пользователя оба созданных эмулятора, `Catima_Audit_API35` (`emulator-5580`) и `Catima_Audit_API23` (`emulator-5582`), остановлены адресными командами `adb -s <serial> emu kill`. Обе команды подтвердили остановку. На API 23 тесты не выполнялись. На этом этапе выполнялись чтение сохранённого XML, остановка эмуляторов и дополнение отчёта.

## Первый этап Modern List — реализация после согласования

Добавлены `modern/ModernDisplaySettings.java`, `modern/ModernCardThumbnail.java`, отдельная XML-разметка `modern_loyalty_card_layout.xml` и английские/русские строки `modern_strings.xml`. Миниатюра использует существующее изображение либо цвет карты с градиентом и названием. Название магазина, избранное, архивность и выделение отображаются в строке. Видимость номера, заметки, баланса и сроков следует существующим параметрам отображения.

В `LoyaltyCardCursorAdapter` добавлены два типа представления и общий контракт полей holder. Действия, курсор и состояние выделения обслуживаются существующим адаптером. Выбор Classic / Modern List добавлен кнопкой «Вид карточек» в диалоге параметров отображения. Настройка хранится в локальном SharedPreferences; при отсутствии ключа выбирается Classic. Modern использует одну колонку; Classic восстанавливает настроенное число колонок. `MainActivity.onResume` учитывает выбранный режим.

Телефонный applicationId установлен в `me.alidonet.catimamodern`; собранный FOSS Debug имеет ID `me.alidonet.catimamodern.debug` и название Catima Modern. На AVD API 35 подтверждено одновременное наличие исходной Catima Debug и Modern Debug. В итоговом манифесте authorities и разрешение READ_CARDS формируются с новым ID.

После реализации прошли 122 модульных теста FOSS и все 7 инструментальных тестов на API 35. Два новых теста `ModernListTest` проверяют переключение видов с сохранением выделения, сохранение режима при пересоздании Activity, показ номера по настройке, восстановление классических колонок, поиск и открытие штатного экрана предъявления. Оба новых теста дополнительно прошли в тёмной теме при масштабе шрифта 130%. Просмотрены реальные снимки экрана на фиктивной карте. Протоколы и снимки находятся в `app/build/reports/modern/`. Ручная проверка чтения интерфейса через TalkBack остаётся отдельной задачей.

Сборка выполнялась с подготовленным внешним init-скриптом репозиториев и параметром `-Pkotlin.incremental=false` после сбоя инкрементального кэша Kotlin. Установка и инструментальные тесты адресовались только `emulator-5580` через `adb -s`; общий Gradle connected-прогон для этого этапа не использовался.

Итоговый FOSS Debug APK находится в `app/build/outputs/apk/foss/debug/app-foss-debug.apk`, SHA-256 — `4ca10bab91dd598a440b3b20536aad4b2a35e1c134c54f47f3ad5e01f80cfc11`. Проверка подписи завершилась успешно. После уточнения XML-разметки оба Modern-теста повторно прошли на окончательном APK. `lintFossDebug` завершился успешно, ошибок нет; в проекте остались 196 предупреждений и одна подсказка. Отчёт Lint находится в `app/build/reports/lint-results-fossDebug.html`. Созданный для проверки эмулятор API 35 остановлен.

## Modern Grid — второй согласованный режим Modern

Добавлены `modern/ModernGridCard.java`, `layout/modern_grid_card.xml` и `drawable/modern_star.xml`. Сетка использует две колонки и пропорцию пластиковой карты 85,6:53,98, название сверху, номер снизу и золотую звезду 16 dp в углу. Число отображается по существующей настройке видимости номера. Градиент строится из сохранённого цвета карты; текст выбирается по контрасту. Классическая раскладка и компактный Modern List доступны в том же переключателе режима.

`ModernDisplaySettings` хранит индекс режима и читает старый boolean `modern_list` при отсутствии нового ключа. `getColumnCount` централизует число колонок для всех трёх видов. Сетка использует существующие курсор, сортировку, избранное, выделение и переход к предъявлению. Дополнительные поля карты доступны через прежние режимы и экран предъявления.

Проверены 125 модульных тестов и 8 инструментальных тестов на API 35. Новые проверки охватывают перенос старой настройки, повторную привязку номера, прозрачный сохранённый цвет, геометрию сетки, малый размер звезды, восстановление режима и переключение Grid → List → Classic. Lint завершился без ошибок, с 196 предупреждениями и одной подсказкой в проекте.

При первом UI-прогоне одновременно с Lint нажатие в одном сценарии открыло выделение вместо предъявления. Отдельный повтор этого теста и полный последовательный прогон всех восьми тестов прошли. Протоколы сохранены в `app/build/reports/modern/grid-first-ui-run.txt`, `grid-targeted-api35.txt` и `grid-instrumentation-api35.txt`. Это наблюдение о стабильности тестового запуска; причина первого сбоя окончательно не установлена.

Превью на шести фиктивных картах сохранено в `app/build/reports/modern/modern-grid-six-dark.png`. Все установки и взаимодействия выполнялись адресно через `adb -s emulator-5580`.

Текущий FOSS Debug APK находится в `app/build/outputs/apk/foss/debug/app-foss-debug.apk`, SHA-256 — `0853b068aca9817abee90c63435df0bcf2e7eef9d3a23f4b31f726e3d00687f9`. Подпись проверена. Эмулятор остановлен после сохранения превью.

## Исправление отображения фото в Modern Grid

В Grid добавлен слой изображения из `LoyaltyCard.getImageThumbnail`, который использует выбранную миниатюру карты так же, как Classic и Modern List. Изображение масштабируется существующим `Utils.getRecommendedScaleTypeForThumbnailImage`. Затемнение поверх фото сохраняет читаемость названия и номера. При повторном использовании ячейки старый bitmap очищается, а карточка без миниатюры получает цветной градиент.

Пройдены две целевые проверки `ModernGridCardTest`, включая фото и переход к карте без фото при повторной привязке. `lintFossDebug` завершился без ошибок. На эмуляторе API 35 проверено изображение из тестового ресурса `example-front.jpg` в миниатюре одной из шести фиктивных карт. Тёмное превью сохранено в `app/build/reports/modern/modern-grid-photo-dark.png`, протокол — в `grid-photo-check.txt`. Эмулятор остановлен после проверки.

Текущий FOSS Debug APK находится в `app/build/outputs/apk/foss/debug/app-foss-debug.apk`, SHA-256 — `b494757dc1332621c0f1328c173e168f36b5f14ce21e3e68f22da854edd5a8cd`.
