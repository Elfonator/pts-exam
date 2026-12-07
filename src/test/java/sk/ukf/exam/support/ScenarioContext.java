package sk.ukf.exam.support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class ScenarioContext {
    private static final ThreadLocal<ScenarioContext> CURRENT = new ThreadLocal<>();

    public TestConfig config;
    public WebDriver driver;
    public WebDriverWait wait;

    public static ScenarioContext get() {
        ScenarioContext context = CURRENT.get();
        if (context == null) {
            throw new IllegalStateException("ScenarioContext nie je inicializovaný. Skontrolujte Hooks.");
        }
        return context;
    }

    static void set(ScenarioContext context) {
        CURRENT.set(context);
    }

    static void clear() {
        CURRENT.remove();
    }
}
