package pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;

/**
 * Page Object главного экрана Wikipedia Android (org.wikipedia.alpha).
 *
 * Экран состоит из:
 *   - верхних вкладок: Community / For you
 *   - кнопки выбора языка: EN
 *   - ленты с блоком Featured article
 *   - нижней навигации: Home, Saved, Search, Activity, More
 *
 * Локаторы построены по text/content-desc из дампа ui_main.xml,
 * так как экран на Jetpack Compose и resource-id у элементов пустые.
 */
public class MainScreen {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public MainScreen(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("timeout")));
    }

    // ============================================
    // Проверки отображения
    // ============================================

    /**
     * Проверяет, что главный экран открылся: видна нижняя навигация
     * и вкладка Home (или For you).
     */
    public boolean isMainScreenDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(
                            AppiumBy.androidUIAutomator("new UiSelector().text(\"Home\")")))
                    .isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Проверяет, что видна нижняя вкладка Search.
     */
    public boolean isSearchTabDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(
                            AppiumBy.androidUIAutomator("new UiSelector().text(\"Search\")")))
                    .isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Проверяет, что виден блок Featured article (лента главной).
     */
    public boolean isFeaturedArticleDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(
                            AppiumBy.androidUIAutomator("new UiSelector().text(\"Featured article\")")))
                    .isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Возвращает код текущего языка интерфейса (например, "EN").
     */
    public String getLanguageCode() {
        WebElement lang = wait.until(ExpectedConditions.visibilityOfElementLocated(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"EN\")")));
        return lang.getText();
    }

    // ============================================
    // Действия
    // ============================================

    /**
     * Открывает экран поиска (нажимает нижнюю вкладку Search).
     */
    public void openSearch() {
        WebElement searchTab = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"Search\")")));
        searchTab.click();
    }

    /**
     * Открывает экран Saved (нажимает нижнюю вкладку Saved).
     */
    public void openSaved() {
        WebElement savedTab = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"Saved\")")));
        savedTab.click();
    }

    /**
     * Открывает экран Activity (нажимает нижнюю вкладку Activity).
     */
    public void openActivity() {
        WebElement activityTab = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"Activity\")")));
        activityTab.click();
    }

    /**
     * Открывает меню «More» (нажимает нижнюю вкладку More).
     */
    public void openMore() {
        WebElement moreTab = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"More\")")));
        moreTab.click();
    }

    /**
     * Открывает выбор языка (нажимает кнопку EN в шапке).
     */
    public void openLanguagePicker() {
        WebElement langButton = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"EN\")")));
        langButton.click();
    }

    /**
     * Переключается на вкладку For you (в шапке).
     */
    public void openForYouTab() {
        WebElement forYou = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"For you\")")));
        forYou.click();
    }

    /**
     * Переключается на вкладку Community (в шапке).
     */
    public void openCommunityTab() {
        WebElement community = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"Community\")")));
        community.click();
    }
}