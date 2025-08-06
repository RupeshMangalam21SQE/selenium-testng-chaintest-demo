package test;

import com.aventstack.chaintest.plugins.ChainTestListener;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.File;
import java.io.IOException;

@Listeners(ChainTestListener.class)
public class FirstTest {
    private static final Logger log = LoggerFactory.getLogger(FirstTest.class);
    private WebDriver driver;

    @BeforeClass
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        log.info("Setup complete.");
    }

    @Test
    public void openHerokuAppFailureTest() {
        driver.get("https://the-internet.herokuapp.com/");
        ChainTestListener.log("Opened Heroku app (Failure Test)");
        log.info("Navigated to Heroku app.");
        captureAndEmbedScreenshot("FailureTest_Step");

        // Intentional failure for testing reporting
//        Assert.fail("Intentional failure to test reporting");
    }

    @Test
    public void openHerokuAppSuccessTest() {
        driver.get("https://the-internet.herokuapp.com/");
        ChainTestListener.log("Opened Heroku app (Success Test)");
        log.info("Navigated to Heroku app successfully.");
        captureAndEmbedScreenshot("SuccessTest_Step");

        Assert.assertTrue(true, "Intentional pass for success test.");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            log.info("Driver quit successfully.");
        }
    }

    /**
     * Captures and embeds a screenshot for reporting.
     * The screenshot name is sanitized.
     */
    private void captureAndEmbedScreenshot(String stepDescription) {
        if (driver == null) {
            log.warn("WebDriver is null. Cannot capture screenshot for: {}", stepDescription);
            return;
        }
        try {
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String screenshotDir = "screenshots";
            File dir = new File(screenshotDir);
            if (!dir.exists() && !dir.mkdirs()) {
                log.warn("Could not create screenshot directory: {}", screenshotDir);
            }

            String safeStep = stepDescription.replaceAll("[^a-zA-Z0-9-_]", "_");
            String screenshotPath = screenshotDir + File.separator + safeStep + "_" + System.currentTimeMillis() + ".png";
            File destFile = new File(screenshotPath);
            FileUtils.copyFile(screenshot, destFile);

            ChainTestListener.log(stepDescription);
            ChainTestListener.embed(destFile, "image/png");

            log.info("Captured and embedded screenshot: {}", screenshotPath);
        } catch (IOException e) {
            log.error("Failed to capture and embed screenshot for {}", stepDescription, e);
        } catch (Exception e) {
            log.error("Unexpected error while capturing screenshot for {}", stepDescription, e);
        }
    }
}
