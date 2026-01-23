package TestBase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.ITestListener;
import org.testng.annotations.*;
//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;

public class BaseTest {

    //Create the driver
    public static WebDriver driver;
   // public Logger logger;


    @BeforeSuite(alwaysRun = true)
    public void createDriverOnce() throws IOException {
        if (driver == null) {
            driver = new ChromeDriver();
           // logger = LogManager.getLogger(BaseTest.class);
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("https://www.practo.com/");


        }
    }

//    @AfterSuite(alwaysRun = true)
    public void tearDownOnce() {
        if (driver != null) {
            driver.quit();
           // logger.info("Driver has been closed.");
            driver = null;
        }
    }


}
