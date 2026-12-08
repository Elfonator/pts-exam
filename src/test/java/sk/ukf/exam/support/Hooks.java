package sk.ukf.exam.support;

import io.cucumber.java.After;
import io.cucumber.java.Before;

public class Hooks {

    @Before
    public void setUp() {
        ScenarioContext.start();
    }

    @After
    public void tearDown() {
        ScenarioContext.stop();
    }
}
