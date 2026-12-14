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
 */
public class DriverFactory {

    private static final int TIMEOUT_SECONDS = ConfigReader.getInt("timeout");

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
                driver = new ChromeDriver(chromeOptions);
                break;

            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                firefoxOptions.addArguments("--width=1920");
                firefoxOptions.addArguments("--height=1080");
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
     * Закрывает браузер. Вызывать в @AfterClass / @AfterMethod.
     */
    public static void quit(WebDriver driver) {
        if (driver != null) {
            driver.quit();
        }
    }
}