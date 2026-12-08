package sk.ukf.exam.support;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.ArrayList;
import java.util.List;

public final class Ui {
    private Ui() { }

    public static void open() {
        ScenarioContext context = ScenarioContext.get();
        context.driver.get(context.config.baseUrl);
    }

    public static WebElement visible(By locator) {
        return driverWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static void click(By locator) {
        driverWait().until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    public static void type(By locator, String value) {
        WebElement input = driverWait().until(ExpectedConditions.elementToBeClickable(locator));
        input.clear();
        input.sendKeys(value);
    }

    public static String text(By locator) {
        return visible(locator).getText().trim();
    }

    public static WebElement at(By locator, int index) {
        if (index < 0) {
            throw new IllegalArgumentException("index musí byť 0 alebo väčší.");
        }
        return driverWait().until(driver -> {
            List<WebElement> found = driver.findElements(locator);
            if (found.size() <= index) {
                return null;
            }
            WebElement element = found.get(index);
            return element.isDisplayed() ? element : null;
        });
    }

    public static List<String> texts(By locator) {
        driverWait().until(driver -> driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed));
        List<String> values = new ArrayList<>();
        for (WebElement element : ScenarioContext.get().driver.findElements(locator)) {
            if (element.isDisplayed()) {
                values.add(element.getText().trim());
            }
        }
        return values;
    }

    public static WebElement withText(By locator, String expected) {
        return driverWait().until(driver -> {
            for (WebElement element : driver.findElements(locator)) {
                if (element.isDisplayed() && expected.equals(element.getText().trim())) {
                    return element;
                }
            }
            return null;
        });
    }

    private static WebDriverWait driverWait() {
        return ScenarioContext.get().wait;
    }
}
