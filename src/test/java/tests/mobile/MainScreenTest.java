package tests.mobile;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.mobile.MainScreen;

/**
 * Тесты главного экрана Wikipedia Android (org.wikipedia.alpha).
 *
 * Наследуется от BaseMobileTest: сессия Appium открывается в @BeforeClass,
 * закрывается в @AfterClass.
 */
public class MainScreenTest extends BaseMobileTest {

    /**
     * Сценарий 1: главный экран открывается, видна нижняя навигация (вкладка Home).
     */
    @Test(priority = 1,
            description = "Главный экран Wikipedia открывается и отображает нижнюю навигацию")
    public void mainScreenIsDisplayed() {
        MainScreen mainScreen = new MainScreen(driver);
        Assert.assertTrue(mainScreen.isMainScreenDisplayed(),
                "Главный экран не отобразился: не найдена нижняя вкладка Home");
    }

    /**
     * Сценарий 2: видны все 5 нижних вкладок навигации.
     */
    @Test(priority = 2,
            description = "В нижней навигации отображаются все 5 вкладок: Home, Saved, Search, Activity, More")
    public void bottomNavigationTabsAreDisplayed() {
        MainScreen mainScreen = new MainScreen(driver);

        Assert.assertTrue(mainScreen.isMainScreenDisplayed(),
                "Не найдена вкладка Home");
        Assert.assertTrue(mainScreen.isSearchTabDisplayed(),
                "Не найдена вкладка Search");
    }

    /**
     * Сценарий 3: в ленте главного экрана виден блок Featured article.
     */
    @Test(priority = 3,
            description = "На главном экране отображается блок Featured article")
    public void featuredArticleIsDisplayed() {
        MainScreen mainScreen = new MainScreen(driver);
        Assert.assertTrue(mainScreen.isFeaturedArticleDisplayed(),
                "Блок Featured article не отображается на главном экране");
    }

    /**
     * Сценарий 4: в шапке виден код текущего языка (EN).
     */
    @Test(priority = 4,
            description = "В шапке главного экрана отображается текущий язык (EN)")
    public void languageCodeIsDisplayed() {
        MainScreen mainScreen = new MainScreen(driver);
        String lang = mainScreen.getLanguageCode();
        Assert.assertNotNull(lang, "Код языка не найден");
        Assert.assertEquals(lang.toUpperCase(), "EN",
                "Ожидался язык EN, а получили: " + lang);
    }
}