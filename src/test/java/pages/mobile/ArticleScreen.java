package pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Page Object экрана статьи Wikipedia Android (org.wikipedia.alpha).
 *
 * Содержимое статьи рендерится в WebView (page_web_view), поэтому в нативном
 * дереве виден только сам WebView. Признаки экрана статьи:
 *   - нижняя панель действий: page_actions_tab_container (Save / Language / ...)
 *   - тулбар с кнопкой "Search Wikipedia": page_toolbar_button_search
 */
public class ArticleScreen {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    private static final String ACTIONS_CONTAINER_ID = "org.wikipedia.alpha:id/page_actions_tab_container";
    private static final String TOOLBAR_SEARCH_BUTTON_ID = "org.wikipedia.alpha:id/page_toolbar_button_search";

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
     * Проверяет, что виден тулбар статьи с кнопкой "Search Wikipedia".
     * Дополнительный признак того, что мы на экране статьи (а не на поиске/главной).
     */
    public boolean isToolbarSearchButtonDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(
                    AppiumBy.id(TOOLBAR_SEARCH_BUTTON_ID))).isDisplayed();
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
}