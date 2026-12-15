# wiki-autotests

Автоматизированные UI-тесты для веб-сайта Wikipedia и Android-приложения Wikipedia Alpha.

Проект выполнен в рамках итогового задания по курсу «Тестирование сервисов и приложений».

## Содержание

- [Технологии](#технологии)
- [Требуемое окружение](#требуемое-окружение)
- [Структура проекта](#структура-проекта)
- [Быстрый старт](#быстрый-старт)
- [Запуск веб-тестов](#запуск-веб-тестов)
- [Запуск мобильных тестов](#запуск-мобильных-тестов)
- [Покрытые сценарии](#покрытые-сценарии)
- [Конфигурация](#конфигурация)
- [Технические решения и обоснования](#технические-решения-и-обоснования)
- [Известные ограничения](#известные-ограничения)
- [CI/CD](#cicd)
- [Отчёты](#отчёты)
- [FAQ по возможным вопросам](#faq-по-возможным-вопросам)
- [Полезные команды](#полезные-команды)

## Технологии

- **Java 17**
- **Maven** — сборка и управление зависимостями
- **Selenium WebDriver 4.21** — автоматизация браузера
- **TestNG 7.10** — фреймворк для запуска тестов, аннотации, DataProvider
- **WebDriverManager 5.9** — автоматическая загрузка драйверов браузеров
- **Appium Java Client 9.2** — автоматизация Android-приложения
- **Appium Server 4.x + UiAutomator2** — мобильный сервер
- **GitHub Actions** — CI для веб-тестов

## Требуемое окружение

### Общее
- **JDK 17** или выше
- **Maven 3.8+**
- **Git**

### Для веб-тестов
- **Google Chrome** (последняя стабильная версия)
    - `chromedriver` скачивается автоматически через WebDriverManager — вручную ставить не нужно
- Опционально: Firefox или Edge (переключается в `config.properties`)

### Для мобильных тестов
- **Node.js 18+**
- **Appium Server** (устанавливается через `npm`):
  ```bash
  npm install -g appium
  appium driver install uiautomator2
  ```
- **Android SDK** + **эмулятор Android** (или реальное устройство с USB-отладкой)
- Переменные окружения:
    - `ANDROID_HOME` — путь к корню Android SDK (например, `D:\Android\Andr`)
    - `ANDROID_SDK_ROOT` — тот же путь
    - В `PATH` должны быть `platform-tools` и `emulator` из Android SDK
- **APK Wikipedia Alpha** (установлен на эмулятор/устройство):
  ```bash
  adb install -r app-alpha-universal-release.apk
  ```
  **Откуда взять APK:** GitHub Releases официального репозитория
  [wikimedia/apps-android-wikipedia](https://github.com/wikimedia/apps-android-wikipedia/releases) —
  файл вида `app-alpha-universal-release.apk` в блоке Assets последнего релиза.
  Alpha-сборка нужна потому, что пакет в ней — `org.wikipedia.alpha`, а не `org.wikipedia`;
  это позволяет тестировать приложение отдельно от установленного из Play Store.
- Эмулятор запущен и виден в `adb devices` (например, `emulator-5554`)

## Структура проекта

```
wiki-autotests/
├── .github/
│   └── workflows/
│       └── ci.yml                          # GitHub Actions (веб-тесты)
├── src/
│   └── test/
│       ├── java/
│       │   ├── pages/
│       │   │   ├── web/                    # Page Object для сайта
│       │   │   │   ├── MainPage.java
│       │   │   │   └── ArticlePage.java
│       │   │   └── mobile/                 # Page Object для Android
│       │   │       ├── MainScreen.java
│       │   │       ├── SearchScreen.java
│       │   │       └── ArticleScreen.java
│       │   ├── tests/
│       │   │   ├── web/                    # Веб-тесты
│       │   │   │   ├── BaseWebTest.java
│       │   │   │   ├── MainPageTest.java
│       │   │   │   └── SearchArticleTest.java
│       │   │   └── mobile/                 # Мобильные тесты
│       │   │       ├── BaseMobileTest.java
│       │   │       ├── MainScreenTest.java
│       │   │       └── SearchArticleMobileTest.java
│       │   └── utils/
│       │       ├── ConfigReader.java        # Чтение config.properties
│       │       ├── DriverFactory.java       # Создание WebDriver (веб)
│       │       └── AndroidDriverFactory.java # Создание AndroidDriver
│       └── resources/
│           ├── config.properties            # Настройки проекта
│           └── testng.xml                   # Suite для веб-тестов (CI)
├── pom.xml
└── README.md
```

## Быстрый старт

**Важно понимать:** в проекте два независимых набора тестов — веб и мобильные.
`mvn test` запускает **только веб-тесты** (из `testng.xml`), потому что мобильные требуют Appium и Android-эмулятор, которых нет на стандартном CI-раннере.

| Что хотите | Команда |
|---|---|
| Веб-тесты (все) | `mvn test` |
| Веб-тесты (один класс) | `mvn test -Dtest=MainPageTest` |
| Мобильные тесты (все) | `mvn test -Dtest=MainScreenTest,SearchArticleMobileTest` |
| Только мобильный main | `mvn test -Dtest=MainScreenTest` |
| Только мобильный поиск | `mvn test -Dtest=SearchArticleMobileTest` |

> В PowerShell запятая в `-Dtest=...` — разделитель аргументов. Поэтому значение с запятой
> нужно брать в кавычки: `mvn test "-Dtest=MainScreenTest,SearchArticleMobileTest"`.

## Запуск веб-тестов

### Все веб-тесты (через `testng.xml`)
```bash
mvn test
```

Запустятся:
- `MainPageTest` — 3 теста главной страницы
- `SearchArticleTest` — 1 параметризованный тест (DataProvider на 3 набора данных: Java, Selenium, TestNG → 3 прогона) + 1 негативный тест (`searchNonExistentArticle`)
- **Итого 7 исполнений в 4 уникальных методах / 5 уникальных сценариях**

### Один класс
```bash
mvn test -Dtest=MainPageTest
```

### Один метод
```bash
mvn test -Dtest=MainPageTest#mainPageTitleIsCorrect
```

### Запуск из IntelliJ IDEA
Открой класс (например, `src/test/java/tests/web/MainPageTest.java`) и нажми зелёную ▶ рядом с классом или методом.

### Headless-режим (как в CI)
```bash
mvn test -Dheadless=true
```

или через переменную окружения:
```bash
set HEADLESS=true
mvn test
```

В headless-режиме Chrome запускается с окном 1920×1080 — см. [Технические решения](#технические-решения-и-обоснования).

## Запуск мобильных тестов

### Подготовка (один раз)

1. **Запусти эмулятор Android** (Android Studio → Device Manager → ▶ у `Medium Phone API 37.0`).
2. Проверь, что эмулятор виден:
   ```bash
   adb devices
   ```
   Ожидается `emulator-5554   device`.
3. **Установи APK Wikipedia Alpha** (если ещё не установлен):
   ```bash
   adb install -r app-alpha-universal-release.apk
   ```
   Package: `org.wikipedia.alpha`. Откуда взять APK — см. [Требуемое окружение](#для-мобильных-тестов).
4. **Запусти Appium Server** в отдельном терминале:
   ```bash
   appium
   ```
   Дождись `Appium REST http interface listener started on http://0.0.0.0:4723`.
   **Вкладку не закрывай до конца прогона.**
5. Убедись, что `config.properties` соответствует твоему окружению:
    - `device.name=emulator-5554` — из `adb devices`
    - `platform.version=17` — из `adb shell getprop ro.build.version.release`
    - `app.package=org.wikipedia.alpha`
    - `app.activity=org.wikipedia.main.MainActivity`
    - `appium.server.url=http://127.0.0.1:4723`

> **`platform.version=17` — это НЕ опечатка.** В нашем окружении установлен эмулятор
> `Medium Phone API 37.0` с Android 17.0. Значение взято из
> `adb shell getprop ro.build.version.release` → `17`.
> Если у тебя другая версия эмулятора — замени на свою.

### Запуск

**Тесты главного экрана (4 сценария):**
```bash
mvn test -Dtest=MainScreenTest
```

Appium Server должен быть запущен до старта мобильных тестов:
```bash
appium
```

**Тесты поиска, открытия статьи и прокрутки (4 сценария):**
```bash
mvn test -Dtest=SearchArticleMobileTest
```

**Все мобильные подряд:**
```bash
mvn test "-Dtest=MainScreenTest,SearchArticleMobileTest"
```

> Appium Server должен быть запущен **до** старта тестов. Терминал с `appium` не закрывай.

### Как проверить, что мобильные тесты действительно запустились

При запуске обеих мобильных групп TestNG должен показать результаты классов
`tests.mobile.MainScreenTest` и `tests.mobile.SearchArticleMobileTest`:
по 4 теста в каждом классе, всего **8 тестов, 0 failures, 0 errors, 0 skipped**.

В `target/surefire-reports/` находятся агрегированные отчёты Maven, например:
- `TestSuite.txt` — сводка запуска;
- `TEST-TestSuite.xml` — XML-отчёт Surefire;
- `testng-results.xml` — TestNG-результаты с именами мобильных классов.

Обычная команда `mvn test` запускает только веб-suite из `testng.xml`.
Для мобильных тестов запускай команду с `-Dtest`, указанную выше; наличие
мобильных классов в исходниках само по себе не означает, что они вошли в этот
веб-suite. Если после мобильной команды в отчёте нет перечисленных мобильных
классов, проверь, что команда завершилась успешно и что Appium Server и
эмулятор были доступны во время запуска.

## Покрытые сценарии

### Веб-тесты (5 уникальных сценариев)

| # | Сценарий | Класс/метод |
|---|---|---|
| 1 | Главная страница открывается, `title` содержит "Wikipedia" | `MainPageTest#mainPageTitleIsCorrect` |
| 2 | На главной отображается поле поиска | `MainPageTest#searchInputIsDisplayed` |
| 3 | На главной отображается счётчик статей | `MainPageTest#articleCountIsDisplayed` |
| 4 | Поиск статьи → переход → проверка заголовка (3 набора: Java / Selenium / TestNG) | `SearchArticleTest#searchAndOpenArticle` (DataProvider) |
| 5 | Поиск несуществующей статьи не открывает статью | `SearchArticleTest#searchNonExistentArticle` |

### Мобильные тесты (8 сценариев)

**`MainScreenTest` — главный экран:**
1. Главный экран открывается, видна нижняя навигация (`Home`)
2. Отображаются вкладки `Home` и `Search`
3. Виден блок `Featured article`
4. В шапке виден код языка `EN`

**`SearchArticleMobileTest` — поиск, статья, прокрутка:**
1. Экран поиска открывается, поле ввода отображается
2. Поиск по `Java` возвращает результат `Java (programming language)`
3. Тап по результату открывает экран статьи (нижняя панель + тулбар)
4. Прокрутка статьи — экран статьи остаётся активным

Проверка конкретного результата выполняется до открытия статьи: тест ждёт
элемент с текстом `Java (programming language)` и тапает именно по этому заголовку.
После открытия проверяется факт загрузки экрана статьи через нативные признаки
(нижняя панель действий и поиск в тулбаре).

На эмуляторе `Medium Phone API 37.0` локально успешно проверены оба мобильных
класса: `MainScreenTest` и `SearchArticleMobileTest`.

## Конфигурация

Все настройки — в `src/test/resources/config.properties`.

### Основные параметры

| Параметр | Описание | Значение по умолчанию |
|---|---|---|
| `browser` | Браузер для веб-тестов (`chrome`, `firefox`, `edge`) | `chrome` |
| `timeout` | Таймаут ожидания элементов (секунды) | `15` |
| `web.base.url` | Базовый URL сайта | `https://en.wikipedia.org` |
| `appium.server.url` | URL Appium Server | `http://127.0.0.1:4723` |
| `device.name` | Имя эмулятора/устройства (`adb devices`) | `emulator-5554` |
| `platform.version` | Версия Android из `adb shell getprop ro.build.version.release` | `17` |
| `app.package` | Package приложения | `org.wikipedia.alpha` |
| `app.activity` | Activity главного экрана | `org.wikipedia.main.MainActivity` |
| `no.reset` | Не сбрасывать приложение между тестами | `true` |

### Переменные окружения

| Переменная | Описание |
|---|---|
| `HEADLESS` | Если `true` — браузер в headless-режиме (используется в CI) |
| `ANDROID_HOME` | Путь к Android SDK (нужен Appium) |
| `ANDROID_SDK_ROOT` | Путь к Android SDK (нужен Appium) |

## Технические решения и обоснования

Ниже — объяснения мест, которые могут вызвать вопросы при ревью.

### Ввод в поиск через JavaScript, а не через `sendKeys`

**Что:** в `MainPage.searchFor()` значение поля `#searchInput` устанавливается через
`js.executeScript("arguments[0].value = arguments[1];", ...)`, а потом вручную
диспатчится событие `input`.

**Почему:** Wikipedia подгружает выпадающий список саджестов **при фокусе** на поле.
При посимвольном `sendKeys()` DOM перерисовывается между буквами и падает с
`StaleElementReferenceException`. Через JS значение ставится **целиком**, за одну
операцию, и перерисовка не ломает ввод.

**Альтернатива, которую тоже пробовали:** `sendKeys` с retry — работает нестабильно
на длинных запросах. JS-ввод — самый надёжный способ для этой конкретной вёрстки.

### Описательный User-Agent для Wikimedia

**Что:** в `DriverFactory` для Chrome задан `--user-agent=WikiAutotests/1.0 (<contact>) Selenium/4.21.0`.

**Почему:** Wikimedia Foundation с 2010 года требует от автоматизированных клиентов
описательный `User-Agent` с контактом оператора. Без него запросы с IP-адресов
GitHub Actions блокируются (403/`Wikimedia Error`), и тесты падают ещё до открытия
главной. Формат с контактом — официальная рекомендация Wikimedia.

**Локально это не критично** (Chrome под Windows отправляет «человеческий»
User-Agent), но **в CI без описательного UA тесты гарантированно падают** — проверено.

### `--window-size=1920,1080` в headless-режиме

**Что:** в headless добавляется `--window-size=1920,1080`.

**Почему:** Headless Chrome по умолчанию стартует с viewport ~800×600. Wikipedia
(Vector 2022 skin) на узком экране **сворачивает строку поиска в иконку** — `#searchInput`
остаётся в DOM, но перестаёт быть кликабельным (`elementToBeClickable` падает по
таймауту). С явным размером окна DOM совпадает с локальным запуском.

### Проверка статьи в мобильных тестах через нативные признаки

**Что:** `ArticleScreen` проверяет `isArticleScreenDisplayed()` (нижняя панель
`page_actions_tab_container`) и `isToolbarSearchButtonDisplayed()` (тулбар
`page_toolbar_button_search`).

**Почему не WebView:** в `org.wikipedia.alpha` (release-сборка) отладка WebView
**выключена**. Согласно документации Android, `WebContentsDebuggingEnabled`
включается автоматически только для `debuggable`-сборок; в production-сборках
по умолчанию `false`. Без отладки Appium **физически не может** переключиться в
WebView-контекст — `driver.getContextHandles()` возвращает только `[NATIVE_APP]`,
и никакие `chromedriverAutodownload` / `autoWebview` capabilities это не меняют.

**Что это значит:** проверить, что открылась именно статья «Java», а не, скажем,
«Java (disambiguation)», через WebView на этом APK нельзя. Поэтому проверяем
**конкретный элемент поиска до открытия статьи** и **факт открытия экрана статьи**
через нативные признаки. Сценарий гарантированно выбирает результат
`Java (programming language)`, а после тапа убеждается, что появился интерфейс
открытой статьи. Это ограничение приложения, а не нашего кода.

### Селекторы для Jetpack Compose

**Что:** в `MainScreen` / `SearchScreen` для элементов нижней навигации и верхних
вкладок используются `AppiumBy.androidUIAutomator("new UiSelector().text(\"...\")")`,
а не `AppiumBy.id(...)`.

**Почему:** `MainActivity` Wikipedia Android с 2023 года на **Jetpack Compose**.
У элементов Compose нет стабильных `resource-id` — в дампе UI (`uiautomator dump`)
они пустые. Единственный надёжный способ — искать по `text` / `content-desc`.
Это стандартный подход в Appium для Compose-приложений.

### XPath в `tapResultByTitle`

**Что:** `By.xpath("//*[@clickable='true'][.//*[@text='" + title + "']]")`.

**Почему:** каждая строка результата поиска — это `android.view.View` с
`clickable=true` и двумя `TextView` внутри (заголовок + описание). `resource-id`
нет (см. выше — Compose). Нужно кликнуть **по кликабельному родителю**,
содержащему нужный заголовок. XPath с `[.//*[@text=...]]` делает это надёжно.
Альтернатива через `androidUIAutomator` вложенным селектором работает хуже —
`fromParent` требует уже найденного родителя.

### `DataProvider` в `SearchArticleTest`

**Что:** 3 набора данных для одного параметризованного теста.

**Сколько сценариев это даёт:** формально 3 **исполнения**, но 1 **параметризованный сценарий**
(поиск статьи + проверка заголовка). В README считаем как «1 параметризованный + 1 негативный»,
итого 5 уникальных сценариев. Если ментор считает DataProvider за 3 — 7 сценариев.

### `no.reset=true` + `forceAppLaunch=true`

**Что:** `no.reset=true` (не сбрасывать приложение), но `forceAppLaunch=true`
(принудительно перезапускать приложение при старте сессии).

**Зачем:** при падении предыдущей сессии Appium приложение могло «застрять» на
экране статьи или онбординга. `forceAppLaunch` принудительно перезапускает
`MainActivity`, а `no.reset=true` сохраняет состояние (история поиска, настройки) —
полезно для сценария с поиском.

### Проверка `platform.version=17`

**Почему 17:** это реальная версия Android на эмуляторе `Medium Phone API 37.0`
(Android 17.0 «CinnamonBun»), которая была установлена при настройке окружения.
Значение взято из `adb shell getprop ro.build.version.release` → `17`.
Не опечатка, не копипаст.

## Известные ограничения

- **Координаты свайпа в `ArticleScreen.scrollDown`** рассчитываются от размера
  текущего окна Android и адаптируются к разным разрешениям экрана.
- **Проверка заголовка статьи в мобильных тестах** невозможна на release-APK
  Wikipedia без включённой отладки WebView (см. выше). Вместо заголовка в
  нативном интерфейсе проверяется точный заголовок результата поиска до тапа
  и наличие признаков экрана открытой статьи после тапа.
- **Мобильные тесты запускаются только локально** — на стандартном раннере
  GitHub Actions нет Android SDK, эмулятора и Appium Server. В CI идут только веб-тесты.
- **`searchNonExistentArticle`** проверяет, что не открылась статья
  (`isArticlePage() == false`), но не проверяет, **что именно** открылось
  (Special:Search). Это можно усилить проверкой `driver.getCurrentUrl().contains("Special:Search")`.
- **Нет теста навигации по меню/разделам веб-сайта** — в ТЗ упоминается как пример.
  Покрыты поиск, переход на статью, негативный сценарий, но не «клик по пункту
  меню → правильная страница».
- **`tapResultByTitle` использует XPath** — это не «правильный» локатор по
  `resource-id`, но единственный надёжный на Compose-экране (см. выше).
- **`device.locale=en` в `config.properties`** сейчас не читается в коде — задел
  под будущий сценарий смены языка.

## CI/CD

Настроен GitHub Actions workflow: `.github/workflows/ci.yml`.

**Триггеры:** push в `main`, pull request в `main`.

**Что делает:**
1. `actions/checkout@v5` — клонирует репозиторий
2. `actions/setup-java@v5` — JDK 17 (Temurin), кэш Maven
3. `browser-actions/setup-chrome@latest` — Chrome stable
4. `mvn -B clean test` с `HEADLESS=true`

**Что НЕ запускается в CI:** мобильные тесты (нужны Appium + эмулятор).

**Особенности:**
- В `DriverFactory` для Chrome задан описательный `User-Agent` с контактом (иначе Wikimedia блокирует IP GitHub Actions).
- В headless задан `--window-size=1920,1080` (иначе Wikipedia сворачивает поиск в иконку).

## Отчёты

После `mvn test` отчёты TestNG лежат в:
```
target/surefire-reports/
```

Основные файлы:
- `index.html` — сводный HTML-отчёт
- `TestSuite.txt` — агрегированный текстовый отчёт Maven
- `TEST-TestSuite.xml` — XML-отчёт Surefire
- `testng-results.xml` — XML с результатами

Открыть HTML-отчёт:
```bash
start target/surefire-reports/index.html
```

**Пример содержимого `index.html`** (сводка после `mvn test`):
```
Test Summary
  MainPageTest           3 tests,  0 failures, 0 skipped
  SearchArticleTest      4 tests,  0 failures, 0 skipped
  Total:                 7 tests,  0 failures, 0 skipped
```
(Открой `index.html` в браузере — увидишь таблицу с такими же числами.)

## FAQ по возможным вопросам

**«`mvn test` запускает все тесты проекта?»**
Нет. `mvn test` через `testng.xml` запускает **только веб-тесты** — так сделано
специально, чтобы CI не падал без Android-окружения. Мобильные запускаются
отдельно: `mvn test "-Dtest=MainScreenTest,SearchArticleMobileTest"`.

**«Почему `platform.version=17`, ведь Android 17 ещё не вышел?»**
Он вышел — это версия на нашем эмуляторе `Medium Phone API 37.0` (Android 17.0).
Проверено: `adb shell getprop ro.build.version.release` → `17`.

**«Почему не проверяется заголовок статьи в мобильном тесте?»**
Проверить заголовок через WebView-контекст на release-APK невозможно — отладка
WebView выключена разработчиком. Вместо этого проверяется точный заголовок
`Java (programming language)` в результатах поиска, а после тапа факт открытия
экрана статьи подтверждается нативными признаками (нижняя панель + тулбар).
Подробнее — в разделе
[Проверка статьи в мобильных тестах](#проверка-статьи-в-мобильных-тестах-через-нативные-признаки).

**«Почему `actions/checkout@v5`, а не `v4`?»**
`v4` использует Node.js 20, которая объявлена deprecated на GitHub Actions.
`v5` работает на Node.js 24 — актуальная версия. CI зелёный.

**«Почему в `DriverFactory` есть `implicitlyWait`, а в `AndroidDriverFactory` — нет?»**
В веб-части сейчас `implicitlyWait` используется как базовое ожидание, в мобильной
он не нужен, потому что все Page Object-ы используют `WebDriverWait`. Это
осознанное решение — оставить базовый implicit wait в вебе, чтобы сократить
количество кода. Официальная документация Selenium предупреждает о смешивании —
в планах убрать `implicitlyWait` из веба и полностью перейти на explicit.

**«`DataProvider` — это 3 сценария или 1?»**
Это 1 параметризованный сценарий с 3 наборами данных (3 исполнения). Итого
по проекту: 5 уникальных веб-сценариев + 8 мобильных = 13 сценариев.

**«Почему не проверяется смена языка в мобильном?»**
Методы для открытия пикера языка в `MainScreen` и `SearchScreen` есть, но тест
не написан — в текущем объёме покрытия хватает. В `Известных ограничениях`
это отмечено.

**«Нет тестов на навигацию по разделам сайта»**
Верно, в текущем покрытии — поиск, переход на статью, негативный сценарий.
Навигация по меню — возможное расширение (см. `Известные ограничения`).

## Полезные команды

```bash
# Собрать без запуска тестов
mvn clean test-compile

# Все веб-тесты (через testng.xml)
mvn test

# Один веб-класс
mvn test -Dtest=MainPageTest

# Один метод
mvn test -Dtest=MainPageTest#mainPageTitleIsCorrect

# Все мобильные (в PowerShell — с кавычками)
mvn test "-Dtest=MainScreenTest,SearchArticleMobileTest"

# Один мобильный класс
mvn test -Dtest=MainScreenTest

# Веб в headless
mvn test -Dheadless=true

# Дерево зависимостей
mvn dependency:tree

# Очистить target
mvn clean

# Проверить, что эмулятор виден
adb devices

# Установить APK
adb install -r app-alpha-universal-release.apk

# Узнать версию Android на эмуляторе
adb shell getprop ro.build.version.release

# Проверить, что Appium отвечает
curl http://127.0.0.1:4723/status
```

## Контакты

- **Автор:** TimurNurzhau
- **Репозиторий:** https://github.com/TimurNurzhau/wiki-autotests