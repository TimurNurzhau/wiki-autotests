package pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;

/**
 * Page Object главной страницы Wikipedia (https://en.wikipedia.org/wiki/Main_Page).
 * Содержит локаторы и методы для работы с элементами главной страницы.
 */
public class MainPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Локаторы элементов главной страницы
    private static final By SEARCH_INPUT = By.id("searchInput");
    private static final By SEARCH_BUTTON = By.id("searchButton");
    private static final By ARTICLE_COUNT = By.id("articlecount");

    public MainPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("timeout")));
    }

    /**
     * Вводит поисковый запрос в строку поиска и нажимает Enter.
     *
     * ВАЖНО: значение устанавливается через JavaScript, а не через sendKeys.
     * Причина: Wikipedia при фокусе на поле поиска перерисовывает DOM (подгружает
     * выпадающий список саджестов), из-за чего sendKeys по буквам падает с
     * StaleElementReferenceException. Через JS значение ставится сразу целиком.
     */
    public void searchFor(String query) {
        WebElement searchField = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_INPUT));

        JavascriptExecutor js = (JavascriptExecutor) driver;
        // Устанавливаем значение целиком — без посимвольного sendKeys
        js.executeScript("arguments[0].value = arguments[1];", searchField, query);
        // Сообщаем странице, что значение изменилось (Wikipedia слушает событие 'input')
        js.executeScript(
                "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));",
                searchField);

        // Заново находим поле (на случай, если DOM всё-таки перерисовался) и жмём Enter
        searchField = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_INPUT));
        searchField.sendKeys(Keys.ENTER);
    }

    /**
     * Проверяет, отображается ли поле поиска на главной странице.
     */
    public boolean isSearchInputDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_INPUT)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Возвращает текст блока со счётчиком статей (например, "6,900,000+ articles").
     */
    public String getArticleCountText() {
        WebElement articleCount = wait.until(ExpectedConditions.visibilityOfElementLocated(ARTICLE_COUNT));
        return articleCount.getText();
    }

    /**
     * Возвращает заголовок текущей страницы (title вкладки браузера).
     */
    public String getPageTitle() {
        return driver.getTitle();
    }
}