package pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;

/**
 * Page Object страницы статьи Wikipedia.
 * Используется после поиска или перехода по ссылке на статью.
 */
public class ArticlePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Заголовок статьи (первый h1 на странице)
    private static final By ARTICLE_TITLE = By.id("firstHeading");

    // Основной контент статьи
    private static final By ARTICLE_CONTENT = By.id("mw-content-text");

    // Ссылка "Edit" / "Edit source" вверху статьи (признак того, что мы на странице статьи)
    private static final By EDIT_LINK = By.id("ca-edit");

    public ArticlePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("timeout")));
    }

    /**
     * Возвращает заголовок открытой статьи (например, "Java").
     */
    public String getTitle() {
        WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(ARTICLE_TITLE));
        return title.getText();
    }

    /**
     * Проверяет, что на странице есть контент статьи.
     */
    public boolean isContentDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(ARTICLE_CONTENT)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Проверяет, что мы действительно на странице статьи (есть ссылка "Edit").
     */
    public boolean isArticlePage() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(EDIT_LINK)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Возвращает текущий URL.
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}