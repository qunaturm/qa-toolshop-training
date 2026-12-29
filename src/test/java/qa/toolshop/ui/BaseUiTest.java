package qa.toolshop.ui;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import qa.toolshop.config.TestConfig;

public abstract class BaseUiTest {
    protected WebDriver driver;

    @BeforeClass(alwaysRun = true)
    public void setupDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1920,1080");

        if (Boolean.parseBoolean(System.getenv("HEADLESS"))) {
            options.addArguments("--headless=new");
        }

        if (Boolean.parseBoolean(System.getenv("CI"))) {
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        }

        driver = new ChromeDriver(options);
    }

    @BeforeMethod(alwaysRun = true)
    public void openBaseUrl() {
        driver.get(TestConfig.uiBaseUrl());
    }

    protected void open(String path) {
        driver.get(TestConfig.uiBaseUrl() + path);
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
