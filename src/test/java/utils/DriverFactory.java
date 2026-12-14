package utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * Фабрика браузеров.
 * Создаёт WebDriver по имени браузера из config.properties ("browser").
 * Драйверы скачиваются автоматически через WebDriverManager.
 *
 * Поддержка headless-режима:
 *   - переменная окружения HEADLESS=true (используется в CI)
 *   - или системное свойство -Dheadless=true
 */
public class DriverFactory {

    private static final int TIMEOUT_SECONDS = ConfigReader.getInt("timeout");

    /**
     * Описательный User-Agent для обхода блокировки Wikimedia.
     *
     * Wikipedia (Wikimedia Foundation) с 2010 года требует, чтобы все
     * автоматизированные клиенты отправляли User-Agent с идентификацией
     * и контактом оператора. Headless Chrome в CI отправляет стандартный
     * «безликий» User-Agent, и Wikimedia блокирует такие запросы (403/429)
     * или возвращает страницу "Wikimedia Error".
     *
     * Формат рекомендуется такой:
     *   <client>/<version> (<contact>) <library>/<version>
     * Контакт — email или URL репозитория.
     */
    private static final String USER_AGENT =
            "WikiAutotests/1.0 (https://github.com/TimurNurzhau/wiki-autotests; "
                    + "contact: TimurNurzhau@users.noreply.github.com) "
                    + "Selenium/4.21.0";

    /**
     * Создаёт и возвращает настроенный WebDriver.
     */
    public static WebDriver createDriver() {
        String browser = ConfigReader.get("browser").toLowerCase();

        WebDriver driver;
        switch (browser) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--start-maximized");
                chromeOptions.addArguments("--disable-notifications");
                chromeOptions.addArguments("--remote-allow-origins=*");
                // Описательный User-Agent — обязателен для Wikipedia
                chromeOptions.addArguments("--user-agent=" + USER_AGENT);
                // Скрываем признаки автоматизации (на всякий случай)
                chromeOptions.addArguments("--disable-blink-features=AutomationControlled");
                chromeOptions.setExperimentalOption("excludeSwitches",
                        new String[]{"enable-automation"});
                applyHeadlessIfNeeded(chromeOptions);
                driver = new ChromeDriver(chromeOptions);
                break;

            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                firefoxOptions.addArguments("--width=1920");
                firefoxOptions.addArguments("--height=1080");
                // Описательный User-Agent для Firefox
                firefoxOptions.addPreference("general.useragent.override", USER_AGENT);
                applyHeadlessIfNeeded(firefoxOptions);
                driver = new FirefoxDriver(firefoxOptions);
                break;

            case "edge":
                WebDriverManager.edgedriver().setup();
                driver = new EdgeDriver();
                break;

            default:
                throw new RuntimeException(
                        "Неизвестный браузер в config.properties: " + browser
                                + ". Доступны: chrome, firefox, edge");
        }

        // Неявное ожидание: если элемент не найден сразу — WebDriver подождёт до TIMEOUT_SECONDS
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(TIMEOUT_SECONDS));

        return driver;
    }

    /**
     * Если запуск в CI (переменная окружения HEADLESS=true или -Dheadless=true),
     * добавляет в опции браузера флаги для headless-режима.
     *
     * ВАЖНО: --window-size=1920,1080 обязателен. Headless Chrome по умолчанию
     * стартует с viewport ~800x600, и тогда Wikipedia (Vector 2022 skin) сворачивает
     * строку поиска в иконку — #searchInput перестаёт быть кликабельным,
     * и тесты падают по таймауту. С явным размером окна DOM совпадает с локальным.
     */
    private static void applyHeadlessIfNeeded(ChromeOptions options) {
        if (isHeadless()) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
        }
    }

    private static void applyHeadlessIfNeeded(FirefoxOptions options) {
        if (isHeadless()) {
            options.addArguments("-headless");
        }
    }

    private static boolean isHeadless() {
        String env = System.getenv("HEADLESS");
        if (env != null && env.equalsIgnoreCase("true")) {
            return true;
        }
        String prop = System.getProperty("headless");
        return prop != null && prop.equalsIgnoreCase("true");
    }

    /**
     * Закрывает браузер. Вызывать в @AfterClass / @AfterMethod.
     */
    public static void quit(WebDriver driver) {
        if (driver != null) {
            driver.quit();
        }
    }
}