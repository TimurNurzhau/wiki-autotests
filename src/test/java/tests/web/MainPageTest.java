package tests.web;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.web.MainPage;

/**
 * Тесты главной страницы Wikipedia.
 * Наследуется от BaseWebTest: браузер открывается в @BeforeClass,
 * закрывается в @AfterClass.
 */
public class MainPageTest extends BaseWebTest {

    /**
     * Сценарий 1: главная страница открывается, заголовок содержит "Wikipedia".
     */
    @Test(priority = 1, description = "Главная страница Wikipedia открывается и имеет корректный заголовок")
    public void mainPageTitleIsCorrect() {
        MainPage mainPage = new MainPage(driver);
        String title = mainPage.getPageTitle();
        Assert.assertTrue(title.contains("Wikipedia"),
                "Ожидалось, что title содержит 'Wikipedia', а получили: " + title);
    }

    /**
     * Сценарий 2: на главной странице отображается поле поиска.
     */
    @Test(priority = 2, description = "На главной странице отображается строка поиска")
    public void searchInputIsDisplayed() {
        MainPage mainPage = new MainPage(driver);
        Assert.assertTrue(mainPage.isSearchInputDisplayed(),
                "Поле поиска на главной странице не отображается");
    }

    /**
     * Сценарий 3: на главной странице есть блок со счётчиком статей.
     */
    @Test(priority = 3, description = "На главной странице отображается счётчик статей")
    public void articleCountIsDisplayed() {
        MainPage mainPage = new MainPage(driver);
        String articleCount = mainPage.getArticleCountText();
        Assert.assertFalse(articleCount.isEmpty(),
                "Текст счётчика статей пустой");
        Assert.assertTrue(articleCount.toLowerCase().contains("article"),
                "Ожидалось слово 'article' в счётчике, а получили: " + articleCount);
    }
}