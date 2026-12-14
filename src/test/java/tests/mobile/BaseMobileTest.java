package tests.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import utils.AndroidDriverFactory;

import java.util.List;

/**
 * Базовый класс для всех мобильных тестов Wikipedia Android.
 *
 * Жизненный цикл:
 *   @BeforeClass  — один раз создаём сессию Appium (AndroidDriver)
 *   @BeforeMethod — перед каждым тестом возвращаемся на Home
 *   @AfterClass   — один раз закрываем сессию
 */
public class BaseMobileTest {

    protected AndroidDriver driver;

    @BeforeClass
    public void setUp() {
        driver = AndroidDriverFactory.createDriver();
    }

    /**
     * Перед каждым тестом возвращаемся на главный экран (Home).
     * Если мы на статье / поиске / другом экране — нажимаем «назад»,
     * пока не увидим нижнюю навигацию ("Home"), затем тапаем Home.
     */
    @BeforeMethod
    public void goToHome() {
        List<WebElement> homeTabs = driver.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"Home\")"));

        if (homeTabs.isEmpty()) {
            // Мы не на экране с нижней навигацией — жмём «назад» до появления Home
            for (int i = 0; i < 6; i++) {
                try {
                    driver.navigate().back();
                } catch (Exception e) {
                    break;
                }
                homeTabs = driver.findElements(
                        AppiumBy.androidUIAutomator("new UiSelector().text(\"Home\")"));
                if (!homeTabs.isEmpty()) {
                    break;
                }
            }
        }

        if (!homeTabs.isEmpty()) {
            try {
                homeTabs.get(0).click();
                Thread.sleep(500);
            } catch (Exception ignored) {
            }
        }
    }

    @AfterClass
    public void tearDown() {
        AndroidDriverFactory.quit(driver);
    }
}