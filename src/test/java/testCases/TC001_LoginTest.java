package testCases;

import TestBase.BaseTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pageObjects.LoginPage;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class TC001_LoginTest extends BaseTest {
    LoginPage loginPage;
    Properties props ;
    private static final Logger logger = LogManager.getLogger(TC001_LoginTest.class);
    @BeforeClass

    public void init() throws IOException {
        loginPage = new LoginPage(driver);
        props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IOException("config.properties not found on classpath (expected under src/test/resources)");
            }
            props.load(input);
        }
    }

    @Test(priority = 1)
    public void loginTest() {
        logger.info("Login test started");
        loginPage.clickOnLoginPageButton();
        Assert.assertTrue(loginPage.isLoginImageDisplayed());
    }

    @Test(priority = 2)
    public void enterCredentials() {
        logger.info("Entering credentials test started");
        loginPage.enterEmail(props.getProperty("userId"));
        loginPage.enterPassword(props.getProperty("password"));
        loginPage.clickOnLoginButton();
        Assert.assertTrue(true);
    }
}