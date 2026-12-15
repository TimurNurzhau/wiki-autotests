package pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;

/**
 * Page Object экрана поиска Wikipedia Android (org.wikipedia.alpha).
 *
 * Состоит из двух экранов:
 *   1. Экран поиска с карточкой "Search Wikipedia" (search_card)
 *   2. Экран ввода запроса с полем search_src_text
 * Также может появляться промо-окно "A Faster way to Search" (bottom sheet).
 */
public class SearchScreen {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    private static final String SEARCH_INPUT_ID = "org.wikipedia.alpha:id/search_src_text";
    private static final String SEARCH_LANG_BUTTON_ID = "org.wikipedia.alpha:id/search_lang_button";
    private static final String LANG_CODE_ID = "org.wikipedia.alpha:id/langCodeText";
    private static final String SEARCH_RESULTS_ID = "org.wikipedia.alpha:id/fragment_search_results";
    private static final String SEARCH_CARD_ID = "org.wikipedia.alpha:id/search_card";

    public SearchScreen(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("timeout")));
    }

    /**
     * Открывает поле ввода поиска с экрана поиска.
     * Если появилось промо-окно "A Faster way to Search" — закрывает его.
     * Затем тапает по карточке "Search Wikipedia" и ждёт поле ввода.
     */
    public void openSearchInput() {
        // Закрываем промо-окно "A Faster way to Search", если появилось
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(2));
            shortWait.until(ExpectedConditions.presenceOfElementLocated(
                    AppiumBy.androidUIAutomator("new UiSelector().text(\"A Faster way to Search\")")));
            WebElement closeBtn = driver.findElement(
                    AppiumBy.androidUIAutomator("new UiSelector().description(\"Close\")"));
            closeBtn.click();
        } catch (Exception ignored) {
            // Промо-окна нет — это нормально
        }

        // Тапаем по карточке "Search Wikipedia" для перехода к полю ввода
        WebElement searchCard = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id(SEARCH_CARD_ID)));
        searchCard.click();

        // Ждём появления поля ввода
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                AppiumBy.id(SEARCH_INPUT_ID)));
    }

    public boolean isSearchScreenDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(
                    AppiumBy.id(SEARCH_INPUT_ID))).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void enterQuery(String query) {
        WebElement searchField = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id(SEARCH_INPUT_ID)));
        searchField.click();
        searchField.sendKeys(query);
    }

    public void clearQuery() {
        WebElement searchField = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id(SEARCH_INPUT_ID)));
        searchField.clear();
    }

    public String getSearchInputText() {
        WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                AppiumBy.id(SEARCH_INPUT_ID)));
        return searchField.getText();
    }

    public String getLanguageCode() {
        WebElement langCode = wait.until(ExpectedConditions.visibilityOfElementLocated(
                AppiumBy.id(LANG_CODE_ID)));
        return langCode.getText();
    }

    public void openLanguagePicker() {
        WebElement langButton = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id(SEARCH_LANG_BUTTON_ID)));
        langButton.click();
    }

    public boolean isResultsContainerDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(
                    AppiumBy.id(SEARCH_RESULTS_ID))).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Ждёт появления в результатах поиска элемента с указанным заголовком.
     */
    public boolean waitForResultWithTitle(String title) {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    AppiumBy.androidUIAutomator("new UiSelector().text(\"" + title + "\")")));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Тапает по результату поиска с указанным заголовком.
     * Ищет кликабельный родительский элемент, содержащий TextView с этим текстом.
     */
    public void tapResultByTitle(String title) {
        By xpath = By.xpath("//*[@clickable='true'][.//*[@text='" + title + "']]");
        WebElement result = wait.until(ExpectedConditions.elementToBeClickable(xpath));
        result.click();
    }
}