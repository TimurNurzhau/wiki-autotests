package tests.mobile;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.mobile.ArticleScreen;
import pages.mobile.MainScreen;
import pages.mobile.SearchScreen;

/**
 * Тесты поиска и открытия статьи в Wikipedia Android (org.wikipedia.alpha).
 *
 * Наследуется от BaseMobileTest:
 *   - @BeforeClass  — создание сессии Appium
 *   - @BeforeMethod — возврат на Home перед каждым тестом
 *   - @AfterClass   — закрытие сессии
 */
public class SearchArticleMobileTest extends BaseMobileTest {

    /**
     * Сценарий 1: экран поиска открывается, поле ввода отображается.
     */
    @Test(priority = 1,
            description = "Экран поиска открывается, отображается поле ввода")
    public void searchScreenOpens() {
        MainScreen mainScreen = new MainScreen(driver);
        mainScreen.openSearch();

        SearchScreen searchScreen = new SearchScreen(driver);
        searchScreen.openSearchInput();

        Assert.assertTrue(searchScreen.isSearchScreenDisplayed(),
                "Поле ввода поиска не отображается после открытия экрана Search");
    }

    /**
     * Сценарий 2: поиск по запросу 'Java' возвращает результат 'Java (programming language)'.
     */
    @Test(priority = 2,
            description = "Поиск по запросу 'Java' возвращает ожидаемый результат")
    public void searchReturnsExpectedResult() {
        MainScreen mainScreen = new MainScreen(driver);
        mainScreen.openSearch();

        SearchScreen searchScreen = new SearchScreen(driver);
        searchScreen.openSearchInput();
        searchScreen.enterQuery("Java");

        Assert.assertTrue(searchScreen.waitForResultWithTitle("Java (programming language)"),
                "Результат 'Java (programming language)' не появился в списке поиска");
    }

    /**
     * Сценарий 3: тап по результату поиска открывает экран статьи,
     * и видны нативные признаки статьи (нижняя панель, тулбар).
     */
    @Test(priority = 3,
            description = "Тап по результату поиска открывает экран статьи")
    public void openArticleFromSearch() {
        MainScreen mainScreen = new MainScreen(driver);
        mainScreen.openSearch();

        SearchScreen searchScreen = new SearchScreen(driver);
        searchScreen.openSearchInput();
        searchScreen.enterQuery("Java");
        searchScreen.tapResultByTitle("Java (programming language)");

        ArticleScreen articleScreen = new ArticleScreen(driver);
        Assert.assertTrue(articleScreen.isArticleScreenDisplayed(),
                "Экран статьи не открылся после тапа по результату поиска");

        Assert.assertTrue(articleScreen.isToolbarSearchButtonDisplayed(),
                "Тулбар статьи с кнопкой 'Search Wikipedia' не отображается");
    }

    /**
     * Сценарий 4: прокрутка статьи — экран статьи остаётся активным.
     */
    @Test(priority = 4,
            description = "Прокрутка статьи — экран статьи остаётся активным")
    public void scrollArticle() {
        MainScreen mainScreen = new MainScreen(driver);
        mainScreen.openSearch();

        SearchScreen searchScreen = new SearchScreen(driver);
        searchScreen.openSearchInput();
        searchScreen.enterQuery("Java");
        searchScreen.tapResultByTitle("Java (programming language)");

        ArticleScreen articleScreen = new ArticleScreen(driver);
        Assert.assertTrue(articleScreen.isArticleScreenDisplayed(),
                "Экран статьи не открылся");

        articleScreen.scrollDown();

        Assert.assertTrue(articleScreen.isArticleScreenDisplayed(),
                "После прокрутки экран статьи не отображается");
    }
}