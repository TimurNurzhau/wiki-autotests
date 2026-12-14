package utils;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * Фабрика Android-драйвера для Appium.
 * Настройки берутся из config.properties:
 *   appium.server.url, device.name, platform.version,
 *   app.package, app.activity, no.reset, timeout.
 */
public class AndroidDriverFactory {

    private static final int TIMEOUT_SECONDS = ConfigReader.getInt("timeout");

    /**
     * Создаёт и возвращает настроенный AndroidDriver.
     * Приложение Wikipedia Alpha должно быть установлено на эмуляторе,
     * а Appium Server — запущен на appium.server.url.
     */
    public static AndroidDriver createDriver() {
        String appiumUrl = ConfigReader.get("appium.server.url");

        UiAutomator2Options options = new UiAutomator2Options();
        options.setPlatformName("Android");
        options.setAutomationName("UiAutomator2");
        options.setDeviceName(ConfigReader.get("device.name"));
        options.setPlatformVersion(ConfigReader.get("platform.version"));
        options.setAppPackage(ConfigReader.get("app.package"));
        options.setAppActivity(ConfigReader.get("app.activity"));
        options.setNoReset(ConfigReader.getBoolean("no.reset"));

        // Увеличиваем таймауты запуска UiAutomator2 — на эмуляторе первый запуск может быть долгим
        options.setCapability("appium:uiautomator2ServerLaunchTimeout", 120000);
        options.setCapability("appium:uiautomator2ServerInstallTimeout", 120000);
        options.setCapability("appium:newCommandTimeout", 120);

        try {
            AndroidDriver driver = new AndroidDriver(new URL(appiumUrl), options);
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(TIMEOUT_SECONDS));
            return driver;
        } catch (MalformedURLException e) {
            throw new RuntimeException("Некорректный URL Appium Server: " + appiumUrl, e);
        }
    }

    /**
     * Закрывает сессию Appium. Вызывать в @AfterClass / @AfterMethod.
     */
    public static void quit(AndroidDriver driver) {
        if (driver != null) {
            driver.quit();
        }
    }
}