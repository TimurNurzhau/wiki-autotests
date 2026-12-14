# wiki-autotests

Автоматизированные тесты для веб-сайта Wikipedia и Android-приложения Wikipedia.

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
- **GitHub Actions** — CI

## Требуемое окружение

### Общее
- **JDK 17** или выше (проверено на OpenJDK 17 и 24)
- **Maven 3.8+**
- **Git**

### Для веб-тестов
- **Google Chrome** (последняя стабильная версия)
    - Драйвер `chromedriver` скачивается автоматически через WebDriverManager — вручную ставить не нужно
- Опционально: Firefox или Edge (переключается в `config.properties`)

### Для мобильных тестов
- **Node.js 18+** и **Appium Server** (устанавливается через `npm install -g appium`)
- **Android SDK** с эмулятором (или реальное Android-устройство с включённой отладкой по USB)
- **APK Wikipedia** (установлен на эмуляторе/устройстве)
- Переменная окружения `ANDROID_HOME`, указывающая на Android SDK

## Структура проекта

```
wiki-autotests/
├── .github/
│   └── workflows/
│       └── ci.yml                    # GitHub Actions workflow
├── src/
│   └── test/
│       ├── java/
│       │   ├── pages/
│       │   │   ├── web/              # Page Object-классы для сайта
│       │   │   │   ├── MainPage.java
│       │   │   │   └── ArticlePage.java
│       │   │   └── mobile/           # Page Object-классы для Android
│       │   ├── tests/
│       │   │   ├── web/              # Веб-тесты
│       │   │   │   ├── BaseWebTest.java
│       │   │   │   ├── MainPageTest.java
│       │   │   │   └── SearchArticleTest.java
│       │   │   └── mobile/           # Мобильные тесты
│       │   └── utils/
│       │       ├── ConfigReader.java # Чтение config.properties
│       │       └── DriverFactory.java # Создание WebDriver
│       └── resources/
│           ├── config.properties     # Настройки проекта
│           └── testng.xml            # Конфигурация TestNG
├── pom.xml
└── README.md
```

## Запуск веб-тестов

### Все веб-тесты (через testng.xml)

```bash
mvn test
```

Будут запущены все тесты, перечисленные в `src/test/resources/testng.xml`:
- `MainPageTest` — 3 теста главной страницы
- `SearchArticleTest` — 4 теста поиска статьи (3 через DataProvider + 1 отдельный)

### Один тестовый класс

```bash
mvn test -Dtest=MainPageTest
```

### Один тестовый метод

```bash
mvn test -Dtest=MainPageTest#mainPageTitleIsCorrect
```

### Запуск из IntelliJ IDEA

Открой любой тестовый класс (например, `src/test/java/tests/web/MainPageTest.java`) и нажми зелёную ▶ слева от названия класса или метода.

### Запуск в headless-режиме (как в CI)

```bash
mvn test -Dheadless=true
```

Или через переменную окружения:

```bash
set HEADLESS=true
mvn test
```

В headless-режиме Chrome запускается с окном 1920×1080 — это важно, чтобы Wikipedia не сворачивала строку поиска в иконку.

## Запуск мобильных тестов

> **Статус:** мобильные тесты находятся в разработке. Раздел будет дополнен после их реализации.

### Подготовка окружения (кратко)

1. Установить Appium:
   ```bash
   npm install -g appium
   appium driver install uiautomator2
   ```
2. Запустить Appium Server:
   ```bash
   appium
   ```
   По умолчанию слушает `http://127.0.0.1:4723`.
3. Запустить Android-эмулятор (через Android Studio → Device Manager) или подключить реальное устройство.
4. Установить APK Wikipedia на эмулятор/устройство:
   ```bash
   adb install wikipedia.apk
   ```
5. Узнать имя устройства и версию Android:
   ```bash
   adb devices
   adb shell getprop ro.build.version.release
   ```
6. Прописать эти значения в `src/test/resources/config.properties` (`device.name`, `platform.version`).

### Запуск (после реализации мобильных тестов)

```bash
mvn test -Dtest=MobileSmokeTest
```

## Конфигурация

Все настройки хранятся в `src/test/resources/config.properties`.

### Основные параметры

| Параметр | Описание | Значение по умолчанию |
|---|---|---|
| `browser` | Браузер для веб-тестов (`chrome`, `firefox`, `edge`) | `chrome` |
| `timeout` | Таймаут ожидания элементов (секунды) | `15` |
| `web.base.url` | Базовый URL сайта | `https://en.wikipedia.org` |
| `web.ru.url` | URL русской версии Wikipedia | `https://ru.wikipedia.org` |
| `appium.server.url` | URL Appium Server | `http://127.0.0.1:4723` |
| `device.name` | Имя эмулятора/устройства (`adb devices`) | `emulator-5554` |
| `platform.version` | Версия Android | `13` |
| `app.package` | Package приложения Wikipedia | `org.wikipedia` |
| `app.activity` | Activity главного экрана | `org.wikipedia.main.MainActivity` |
| `no.reset` | Не сбрасывать приложение между тестами | `true` |

### Переменные окружения

| Переменная | Описание |
|---|---|
| `HEADLESS` | Если `true` — браузер запускается в headless-режиме (используется в CI) |

## CI/CD

Настроен GitHub Actions workflow: `.github/workflows/ci.yml`.

**Триггеры:**
- Push в ветку `main`
- Pull request в ветку `main`

**Что делает:**
1. Клонирует репозиторий (`actions/checkout@v5`)
2. Устанавливает JDK 17 (`actions/setup-java@v5`)
3. Устанавливает стабильный Chrome (`browser-actions/setup-chrome@latest`)
4. Запускает `mvn -B clean test` с `HEADLESS=true`

**Что НЕ запускается в CI:**
- Мобильные тесты — для них нужен Appium Server и Android-эмулятор, которых нет на стандартном раннере.

**Особенности:**
- В `DriverFactory` для Chrome задан описательный `User-Agent` с контактом. Это требование Wikimedia: без него запросы с IP-адресов GitHub Actions блокируются (403 / `Wikimedia Error`).

## Отчёты

После запуска `mvn test` отчёты TestNG лежат в:

```
target/surefire-reports/
```

Основные файлы:
- `index.html` — сводный HTML-отчёт
- `tests.web.MainPageTest.txt` — текстовый отчёт по классу
- `testng-results.xml` — XML с результатами

Открыть HTML-отчёт:
```bash
start target/surefire-reports/index.html
```

## Полезные команды

```bash
# Собрать проект без запуска тестов
mvn clean test-compile

# Запустить все тесты
mvn test

# Запустить один класс
mvn test -Dtest=SearchArticleTest

# Запустить в headless-режиме
mvn test -Dheadless=true

# Посмотреть дерево зависимостей
mvn dependency:tree

# Очистить target
mvn clean
```

## Контакты

- **Автор:** TimurNurzhau
- **Репозиторий:** https://github.com/TimurNurzhau/wiki-autotests