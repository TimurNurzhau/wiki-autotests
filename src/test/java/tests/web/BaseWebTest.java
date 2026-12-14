package tests.web;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import utils.ConfigReader;
import utils.DriverFactory;

/**
 * Базовый класс для всех веб-тестов.
 * Наследники получают готовый driver (браузер уже открыт).
 */
public class BaseWebTest {

    protected WebDriver driver;

    /**
     * Выполняется один раз перед первым @Test в классе-наследнике.
     * Создаёт браузер и открывает базовый URL из config.properties.
     */
    @BeforeClass
    public void setUp() {
        driver = DriverFactory.createDriver();
        driver.get(ConfigReader.get("web.base.url"));
    }

    /**
     * Выполняется один раз после всех @Test в классе-наследнике.
     * Закрывает браузер.
     */
    @AfterClass
    public void tearDown() {
        DriverFactory.quit(driver);
    }
}