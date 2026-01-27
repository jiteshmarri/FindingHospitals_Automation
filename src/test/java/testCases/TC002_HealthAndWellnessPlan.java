package testCases;

import TestBase.BaseTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pageObjects.HealthAndWellnessplans;

public class TC002_HealthAndWellnessPlan extends BaseTest {
    HealthAndWellnessplans hw;
    private static final Logger logger = LogManager.getLogger(TC002_HealthAndWellnessPlan.class);
    @BeforeClass
    public void init() {
        hw = new HealthAndWellnessplans(driver);
    }

    @Test(priority = 3)
    public void healthAndWellnessPlanTest() {
        logger.info("Health and Wellness Plan test started");
       Boolean status= hw.clickOnDropdown();
        Assert.assertTrue(status);
    }

    @Test(priority = 4)
    public void SelectHealthAndWellnessPlanTest() {
        logger.info("Selecting Health and Wellness Plan test started");
        hw.selectHealthAndWellnessPlans();
        Assert.assertEquals(hw.getHealthAndWellnessHeaderText(), "Your Workplace Health and Wellness Partner");

    }
}