package tests.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import utils.AndroidDriverFactory;
import utils.ConfigReader;

import java.util.List;

/**
 * Базовый класс для всех мобильных тестов Wikipedia Android.
 *
 * Жизненный цикл:
 *   @BeforeClass  — один раз создаём сессию Appium (AndroidDriver)
 *   @BeforeMethod — перед каждым тестом гарантируем, что приложение на переднем
 *                   плане и открыт главный экран (Home)
 *   @AfterClass   — один раз закрываем сессию
 */
public class BaseMobileTest {

    protected AndroidDriver driver;

    @BeforeClass
    public void setUp() {
        driver = AndroidDriverFactory.createDriver();
    }

    /**
     * Возвращает приложение на главный экран.
     *
     * Алгоритм:
     *   1. activateApp — если Android выкинул на лаунчер (после падения прошлой
     *      сессии или закрытия приложения), поднимаем приложение на передний план.
     *   2. В цикле до 6 раз: ищем вкладку "Home" нижней навигации. Если нашли —
     *      тапаем и выходим. Если нет — жмём системный «назад» (работает из статьи,
     *      поиска, онбординга — но не с лаунчера, там back ничего не делает).
     *   3. Если за 6 попыток Home так и не найден — бросаем RuntimeException,
     *      чтобы тест упал с понятным сообщением, а не «завис» на таймауте
     *      следующего шага.
     *
     * Без Thread.sleep: никаких неявных задержек, только явные ожидания в Page Object-ах.
     */
    @BeforeMethod
    public void goToHome() {
        // 1. Поднимаем приложение на передний план (если оно в фоне или свёрнуто)
        try {
            driver.activateApp(ConfigReader.get("app.package"));
        } catch (Exception ignored) {
            // Если activateApp не сработал — возможно, приложение уже на переднем плане.
            // Продолжаем: следующая проверка «есть ли Home на экране» разберётся.
        }

        // 2. Ищем Home, при необходимости жмём «назад»
        for (int i = 0; i < 6; i++) {
            List<WebElement> homeTabs = driver.findElements(
                    AppiumBy.androidUIAutomator("new UiSelector().text(\"Home\")"));

            if (!homeTabs.isEmpty()) {
                homeTabs.get(0).click();
                return;
            }

            try {
                driver.navigate().back();
            } catch (Exception ignored) {
                // Если back не сработал (например, мы уже на лаунчере) — просто идём на следующую итерацию.
            }
        }

        throw new RuntimeException(
                "Не удалось вернуться на главный экран Wikipedia: вкладка Home не найдена "
                        + "за 6 попыток. Проверь, что приложение установлено (package "
                        + ConfigReader.get("app.package") + ") и эмулятор отвечает.");
    }

    @AfterClass
    public void tearDown() {
        AndroidDriverFactory.quit(driver);
    }
}