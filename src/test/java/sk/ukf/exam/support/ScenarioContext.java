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
            throw new IllegalStateException("ScenarioContext nie je inicializovaný. Skontrolujte Hooks alebo BrowserTest.");
        }
        return context;
    }

    public static void start() {
        ScenarioContext context = new ScenarioContext();
        context.config = TestConfig.load();
        context.driver = BrowserFactory.create(context.config);
        context.wait = new WebDriverWait(context.driver, context.config.timeout);
        CURRENT.set(context);
    }

    public static void stop() {
        ScenarioContext context = get();
        if (context.driver != null) {
            context.driver.quit();
        }
        CURRENT.remove();
    }
}
