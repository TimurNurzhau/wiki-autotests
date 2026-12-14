package tests.web;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import utils.ConfigReader;
import utils.DriverFactory;

/**
 * Базовый класс для всех веб-тестов.
 * Наследники получают готовый driver (браузер уже открыт).
 *
 * Жизненный цикл:
 *   @BeforeClass  — один раз создаём браузер
 *   @BeforeMethod — перед КАЖДЫМ @Test открываем главную страницу (чистое состояние)
 *   @AfterClass   — один раз закрываем браузер
 */
public class BaseWebTest {

    protected WebDriver driver;

    @BeforeClass
    public void setUp() {
        driver = DriverFactory.createDriver();
    }

    /**
     * Перед каждым тестом возвращаемся на базовый URL.
     * Это гарантирует, что тесты не зависят друг от друга:
     * если предыдущий тест ушёл на статью — следующий всё равно начнётся с главной.
     */
    @BeforeMethod
    public void goToBaseUrl() {
        driver.get(ConfigReader.get("web.base.url"));
    }

    @AfterClass
    public void tearDown() {
        DriverFactory.quit(driver);
    }
}