package pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Page Object экрана статьи Wikipedia Android (org.wikipedia.alpha).
 *
 * Содержимое статьи рендерится в WebView (page_web_view), поэтому в нативном
 * дереве виден только сам WebView. Признаки экрана статьи:
 *   - нижняя панель действий: page_actions_tab_container
 *   - кнопки: page_save ("Save"), page_language ("Language"),
 *             page_find_in_article ("Find in article"), page_theme ("Theme"),
 *             page_contents ("Contents")
 *   - тулбар: page_toolbar_button_search ("Search Wikipedia")
 */
public class ArticleScreen {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    private static final String ACTIONS_CONTAINER_ID = "org.wikipedia.alpha:id/page_actions_tab_container";
    private static final String SAVE_BUTTON_ID = "org.wikipedia.alpha:id/page_save";
    private static final String LANGUAGE_BUTTON_ID = "org.wikipedia.alpha:id/page_language";
    private static final String CONTENTS_BUTTON_ID = "org.wikipedia.alpha:id/page_contents";
    private static final String WEB_VIEW_ID = "org.wikipedia.alpha:id/page_web_view";

    public ArticleScreen(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("timeout")));
    }

    /**
     * Проверяет, что открыт экран статьи: видна нижняя панель действий (Save/Language/...).
     */
    public boolean isArticleScreenDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(
                    AppiumBy.id(ACTIONS_CONTAINER_ID))).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Проверяет, что кнопка Save видна (дополнительный признак экрана статьи).
     */
    public boolean isSaveButtonDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(
                    AppiumBy.id(SAVE_BUTTON_ID))).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Проверяет, что WebView отображается.
     */
    public boolean isWebViewDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(
                    AppiumBy.id(WEB_VIEW_ID))).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Прокручивает статью вниз (свайп вверх по WebView).
     */
    public void scrollDown() {
        Map<String, Object> params = new HashMap<>();
        params.put("left", 100);
        params.put("top", 500);
        params.put("width", 880);
        params.put("height", 1000);
        params.put("direction", "up");
        params.put("percent", 0.75);
        driver.executeScript("mobile: swipeGesture", params);
    }

    /**
     * Открывает экран выбора языка (кнопка Language в нижней панели).
     */
    public void openLanguagePicker() {
        WebElement languageButton = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id(LANGUAGE_BUTTON_ID)));
        languageButton.click();
    }

    /**
     * Открывает оглавление статьи (кнопка Contents).
     */
    public void openContents() {
        WebElement contentsButton = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id(CONTENTS_BUTTON_ID)));
        contentsButton.click();
    }

    /**
     * Пытается получить заголовок статьи из WebView.
     * Переключается в WebView-контекст, ищет h1 (firstHeading), возвращает текст.
     * Если WebView-контекст недоступен — возвращает null (не падает).
     */
    public String getTitleViaWebView() {
        try {
            Set<String> contexts = driver.getContextHandles();
            String webViewContext = null;
            for (String c : contexts) {
                if (c.toUpperCase().startsWith("WEBVIEW")) {
                    webViewContext = c;
                    break;
                }
            }
            if (webViewContext == null) {
                return null;
            }
            driver.context(webViewContext);
            WebElement title = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//h1[contains(@class,'firstHeading')]")));
            String text = title.getText();
            driver.context("NATIVE_APP");
            return text;
        } catch (Exception e) {
            // Возвращаемся в нативный контекст, если застряли в WebView
            try {
                driver.context("NATIVE_APP");
            } catch (Exception ignored) {
            }
            return null;
        }
    }
}