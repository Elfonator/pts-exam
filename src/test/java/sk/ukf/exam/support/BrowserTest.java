package sk.ukf.exam.support;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

/** JUnit testy rozšíria túto triedu. Cucumber používa {@link Hooks}. */
public abstract class BrowserTest {

    @BeforeEach
    void startBrowser() {
        ScenarioContext.start();
    }

    @AfterEach
    void stopBrowser() {
        ScenarioContext.stop();
    }
}
