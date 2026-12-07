package sk.ukf.exam.support;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Hooks {

    @Before
    public void setUp() {
        ScenarioContext context = new ScenarioContext();
        context.config = TestConfig.load();
        context.driver = BrowserFactory.create(context.config);
        context.wait = new WebDriverWait(context.driver, context.config.timeout);
        ScenarioContext.set(context);
    }

    @After
    public void tearDown() {
        ScenarioContext context = ScenarioContext.get();
        if (context.driver != null) {
            context.driver.quit();
        }
        ScenarioContext.clear();
    }
}
