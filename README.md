# wiki-autotests

Автоматизированные тесты для веб-сайта Wikipedia и Android-приложения Wikipedia Alpha.

Проект выполнен в рамках итогового задания по курсу «Тестирование сервисов и приложений».

## Содержание

- [Технологии](#технологии)
- [Требуемое окружение](#требуемое-окружение)
- [Структура проекта](#структура-проекта)
- [Запуск веб-тестов](#запуск-веб-тестов)
- [Запуск мобильных тестов](#запуск-мобильных-тестов)
- [Конфигурация](#конфигурация)
- [CI/CD](#cicd)
- [Отчёты](#отчёты)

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
   - `chromedriver` скачивается автоматически через WebDriverManager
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
- **APK Wikipedia Alpha** (`app-alpha-universal-release.apk`) установлен на эмулятор/устройство:
  ```bash
  adb install -r app-alpha-universal-release.apk
  ```
- Эмулятор запущен и виден в `adb devices` (например, `emulator-5554`)

## Структура проекта

```
wiki-autotests/
├── .github/
│   └── workflows/
│       └── ci.yml                          # GitHub Actions workflow (веб-тесты)
├── src/
│   └── test/
│       ├── java/
│       │   ├── pages/
│       │   │   ├── web/                    # Page Object-классы для сайта
│       │   │   │   ├── MainPage.java
│       │   │   │   └── ArticlePage.java
│       │   │   └── mobile/                 # Page Object-классы для Android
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
│       │       └── AndroidDriverFactory.java # Создание AndroidDriver (Appium)
│       └── resources/
│           ├── config.properties            # Настройки проекта
│           └── testng.xml                   # Конфигурация TestNG (веб-тесты для CI)
├── pom.xml
└── README.md
```

## Запуск веб-тестов

### Все веб-тесты (через `testng.xml`)
```bash
mvn test
```

Будут запущены тесты, перечисленные в `src/test/resources/testng.xml`:
- `MainPageTest` — 3 теста главной страницы
- `SearchArticleTest` — 4 теста поиска статьи (3 через DataProvider + 1 отдельный)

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

В headless-режиме Chrome запускается с окном 1920×1080, чтобы Wikipedia не сворачивала строку поиска.

## Запуск мобильных тестов

### Подготовка

1. **Запусти эмулятор Android** (например, из Android Studio → Device Manager).
2. Проверь, что эмулятор виден:
   ```bash
   adb devices
   ```
   Ожидается `emulator-5554   device`.
3. **Установи APK Wikipedia Alpha** (если ещё не установлен):
   ```bash
   adb install -r app-alpha-universal-release.apk
   ```
   Package: `org.wikipedia.alpha`.
4. **Запусти Appium Server** в отдельном терминале:
   ```bash
   appium
   ```
   Дождись строки `Appium REST http interface listener started on http://0.0.0.0:4723`.
5. Убедись, что параметры в `config.properties` соответствуют твоему окружению:
   - `device.name=emulator-5554`
   - `platform.version=17` (или твоя версия Android из `adb shell getprop ro.build.version.release`)
   - `app.package=org.wikipedia.alpha`
   - `app.activity=org.wikipedia.main.MainActivity`
   - `appium.server.url=http://127.0.0.1:4723`

### Запуск тестов

**Тесты главного экрана (4 сценария):**
```bash
mvn test -Dtest=MainScreenTest
```

**Тесты поиска, открытия статьи и прокрутки (4 сценария):**
```bash
mvn test -Dtest=SearchArticleMobileTest
```

**Все мобильные тесты подряд:**
```bash
mvn test -Dtest=MainScreenTest,SearchArticleMobileTest
```

> ⚠️ Appium Server должен быть запущен **до** старта тестов. Терминал с `appium` не закрывай.

### Реализованные мобильные сценарии

**`MainScreenTest`:**
1. Главный экран открывается, видна нижняя навигация (`Home`)
2. Отображаются вкладки `Home` и `Search`
3. На главном экране виден блок `Featured article`
4. В шапке отображается код языка `EN`

**`SearchArticleMobileTest`:**
1. Экран поиска открывается, поле ввода отображается
2. Поиск по `Java` возвращает результат `Java (programming language)`
3. Тап по результату открывает экран статьи
4. Прокрутка статьи — экран статьи остаётся активным

## Конфигурация

Все настройки — в `src/test/resources/config.properties`.

### Основные параметры

| Параметр | Описание | Значение по умолчанию |
|---|---|---|
| `browser` | Браузер для веб-тестов (`chrome`, `firefox`, `edge`) | `chrome` |
| `timeout` | Таймаут ожидания элементов (секунды) | `15` |
| `web.base.url` | Базовый URL сайта | `https://en.wikipedia.org` |
| `web.ru.url` | URL русской версии Wikipedia | `https://ru.wikipedia.org` |
| `appium.server.url` | URL Appium Server | `http://127.0.0.1:4723` |
| `device.name` | Имя эмулятора/устройства (`adb devices`) | `emulator-5554` |
| `platform.version` | Версия Android | `17` |
| `app.package` | Package приложения | `org.wikipedia.alpha` |
| `app.activity` | Activity главного экрана | `org.wikipedia.main.MainActivity` |
| `no.reset` | Не сбрасывать приложение между тестами | `true` |

### Переменные окружения

| Переменная | Описание |
|---|---|
| `HEADLESS` | Если `true` — браузер запускается в headless-режиме (используется в CI) |
| `ANDROID_HOME` | Путь к Android SDK (нужен Appium) |
| `ANDROID_SDK_ROOT` | Путь к Android SDK (нужен Appium) |

## CI/CD

Настроен GitHub Actions workflow: `.github/workflows/ci.yml`.

**Триггеры:**
- Push в `main`
- Pull request в `main`

**Что делает:**
1. `actions/checkout@v5`
2. `actions/setup-java@v5` — JDK 17
3. `browser-actions/setup-chrome@latest` — стабильный Chrome
4. `mvn -B clean test` с `HEADLESS=true`

**Что НЕ запускается в CI:**
- Мобильные тесты: на стандартном раннере GitHub Actions нет Android SDK, эмулятора и Appium Server. Они запускаются локально по инструкции выше.

**Особенности:**
- В `DriverFactory` для Chrome задан описательный `User-Agent` с контактом — требование Wikimedia, иначе запросы с IP-адресов GitHub Actions блокируются.
- В headless-режиме задан `--window-size=1920,1080`, иначе Wikipedia сворачивает строку поиска в иконку.

## Отчёты

После `mvn test` отчёты лежат в:
```
target/surefire-reports/
```

Основные файлы:
- `index.html` — сводный HTML-отчёт
- `tests.web.MainPageTest.txt`, `tests.mobile.MainScreenTest.txt` и т.д. — отчёты по классам
- `testng-results.xml` — XML с результатами

Открыть HTML-отчёт:
```bash
start target/surefire-reports/index.html
```

## Полезные команды

```bash
# Собрать без запуска тестов
mvn clean test-compile

# Все веб-тесты
mvn test

# Один веб-класс
mvn test -Dtest=SearchArticleTest

# Один мобильный класс
mvn test -Dtest=MainScreenTest

# Мобильные тесты поиска
mvn test -Dtest=SearchArticleMobileTest

# Веб-тесты в headless-режиме
mvn test -Dheadless=true

# Дерево зависимостей
mvn dependency:tree

# Очистить target
mvn clean
```

## Контакты

- **Автор:** TimurNurzhau
- **Репозиторий:** https://github.com/TimurNurzhau/wiki-autotests