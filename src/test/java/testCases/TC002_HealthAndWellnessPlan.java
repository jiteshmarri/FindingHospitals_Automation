package testCases;

import TestBase.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pageObjects.HealthAndWellnessplans;

public class TC002_HealthAndWellnessPlan extends BaseTest {
    HealthAndWellnessplans hw;

    @BeforeClass
    public void init() {
        hw = new HealthAndWellnessplans(driver);
    }

    @Test(priority = 3)
    public void healthAndWellnessPlanTest() {
       Boolean status= hw.clickOnDropdown();
        Assert.assertTrue(status);
    }

    @Test(priority = 4)
    public void SelectHealthAndWellnessPlanTest() {
        hw.selectHealthAndWellnessPlans();
        Assert.assertEquals(hw.getHealthAndWellnessHeaderText(), "Your Workplace Health and Wellness Partner");

    }
}