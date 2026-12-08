package sk.ukf.exam.example;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import sk.ukf.exam.support.BrowserTest;
import sk.ukf.exam.support.ScenarioContext;
import sk.ukf.exam.support.Ui;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Celá úloha v Selenium / JUnit.
 * Vyhľadávanie cez Zápis predmetov je vynechané!
 */
public class AisSubjectsSeleniumTest extends BrowserTest {

    private static final By LOGIN = By.id("login");
    private static final By PASSWORD = By.id("heslo");
    private static final By LOGIN_SUBMIT = By.id("login-form-submit-btn");
    private static final By DISPLAY_NAME = By.cssSelector("div.card h4.card-header strong");
    private static final By MY_SUBJECTS = By.xpath(
            "//a[.//span[contains(normalize-space(.),'Moje predmety')]]");
    private static final By SUBJECT_NAMES = By.cssSelector(
            "app-znamky-tabulka mat-card div.col-5 b");
    private static final By DETAIL_HEADER = By.cssSelector("lib-dialog-header");
    private static final By DETAIL_CLOSE = By.cssSelector("button.close-button");
    private static final By USER_MENU = By.cssSelector("a[title='Ďalšie možnosti']");
    private static final By LOGOUT = By.cssSelector("a[href='/ais/logout.do']");

    @Test
    void loginListDetailLogout() {
        ScenarioContext ctx = ScenarioContext.get();

        Ui.open();
        Ui.type(LOGIN, ctx.config.email);
        Ui.type(PASSWORD, ctx.config.password);
        Ui.click(LOGIN_SUBMIT);

        String shownName = Ui.text(DISPLAY_NAME);
        System.out.println("Prihlásený používateľ: expected=[" + ctx.config.displayName
                + "] actual=[" + shownName + "]");
        assertEquals(ctx.config.displayName, shownName);

        Ui.click(MY_SUBJECTS);

        List<String> names = Ui.texts(SUBJECT_NAMES);
        System.out.println("Zoznam predmetov (" + names.size() + "): " + names);
        assertTrue(names.size() >= 2, "Zoznam má aspoň 2 predmety");

        WebElement first = Ui.at(SUBJECT_NAMES, 0);
        String savedSubjectName = first.getText().trim();
        System.out.println("Uložený názov 1. predmetu: " + savedSubjectName);
        assertFalse(savedSubjectName.isBlank(), "Uložený názov nie je prázdny");

        first.click();
        // ng-reflect-* can be truncated by Angular - use visible dialog text
        String detailText = Ui.text(DETAIL_HEADER);
        System.out.println("Názov v detaile: saved=[" + savedSubjectName
                + "] detail=[" + detailText + "]");
        assertTrue(detailText.contains(savedSubjectName),
                "Detail neobsahuje uložený názov predmetu");

        Ui.click(DETAIL_CLOSE);

        // - Príklad vyhľadávania -
        // By zapisPredmetov = By.xpath("//button[.//span[contains(normalize-space(.),'Zápis predmetov')]]");
        // By vyhladajPredmet = By.xpath("//button[.//span[contains(normalize-space(.),'Vyhľadaj predmet')]]");
        // By searchInput = By.cssSelector("section.search-section input.mat-mdc-input-element");
        // By searchResultNames = By.cssSelector("app-znamky-tabulka mat-card div.col-5 b");
        //
        // Ui.click(zapisPredmetov);
        // Ui.click(vyhladajPredmet);
        // String query = savedSubjectName.substring(0, Math.min(6, savedSubjectName.length()));
        // System.out.println("Vyhľadávanie podľa začiatku názvu: " + query);
        // Ui.type(searchInput, query);
        // // filter beží live, bez submit tlačidla
        // WebElement found = Ui.withText(searchResultNames, savedSubjectName);
        // System.out.println("Nájdený predmet vo výsledkoch: " + found.getText().trim());

        Ui.click(USER_MENU);
        Ui.click(LOGOUT);
        Ui.visible(LOGIN);
        System.out.println("Odhlásenie OK, login formulár je viditeľný");
    }
}
