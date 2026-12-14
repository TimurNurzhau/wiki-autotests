package tests.web;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.web.ArticlePage;
import pages.web.MainPage;

/**
 * Тесты поиска статьи на Wikipedia.
 * Наследуется от BaseWebTest: браузер открывается в @BeforeClass,
 * закрывается в @AfterClass.
 */
public class SearchArticleTest extends BaseWebTest {

    /**
     * DataProvider: набор пар «поисковый запрос → ожидаемый заголовок статьи».
     * TestNG запустит тест searchAndOpenArticle столько раз, сколько строк в таблице.
     */
    @DataProvider(name = "searchQueries")
    public Object[][] searchQueries() {
        return new Object[][]{
                {"Java", "Java"},
                {"Selenium", "Selenium"},
                {"TestNG", "TestNG"}
        };
    }

    /**
     * Сценарий: ввести запрос в поиск, открыть статью, проверить заголовок.
     * Запускается три раза (по числу строк в DataProvider).
     */
    @Test(dataProvider = "searchQueries",
            description = "Поиск статьи по ключевому слову и проверка её заголовка")
    public void searchAndOpenArticle(String query, String expectedTitle) {
        MainPage mainPage = new MainPage(driver);
        mainPage.searchFor(query);

        ArticlePage articlePage = new ArticlePage(driver);

        Assert.assertTrue(articlePage.isArticlePage(),
                "После поиска '" + query + "' не открылась страница статьи. URL: "
                        + articlePage.getCurrentUrl());

        String actualTitle = articlePage.getTitle();
        Assert.assertEquals(actualTitle, expectedTitle,
                "Заголовок статьи не совпадает. Ожидалось: '" + expectedTitle
                        + "', получили: '" + actualTitle + "'");
    }

    /**
     * Сценарий: поиск несуществующей статьи — открывается страница с сообщением,
     * что статья не найдена (не падаем, проверяем, что нет заголовка статьи).
     */
    @Test(description = "Поиск несуществующей статьи не открывает страницу статьи")
    public void searchNonExistentArticle() {
        String query = "ЭтотЗапросТочноНеСуществует12345XYZ";

        MainPage mainPage = new MainPage(driver);
        mainPage.searchFor(query);

        ArticlePage articlePage = new ArticlePage(driver);

        Assert.assertFalse(articlePage.isArticlePage(),
                "Ожидалось, что статья не откроется, но открылась страница: "
                        + articlePage.getCurrentUrl());
    }
}