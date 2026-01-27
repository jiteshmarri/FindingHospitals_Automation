package testCases;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pageObjects.HomePage;
import TestBase.BaseTest;


import java.io.IOException;

public class TC004_HomePage extends BaseTest {

    HomePage homePage;
    private static final Logger logger = LogManager.getLogger(TC004_HomePage.class);


    @BeforeClass
    public void init()
    {
        homePage = new HomePage(driver);
    }


    @Test(priority = 6)
    public void  location()
    {
        logger.info("Location test started");
        homePage.enterLocation("Banga");
        Boolean status=homePage.selectSuggestion();
        Assert.assertTrue(status);
    }

    @Test(priority = 7)
    public void SearchHospitalTest()
    {
        logger.info("Search Hospital test started");
        homePage.enterHospitalName("Hospi");
        Boolean status=homePage.selectHospitalSuggestion();
        Assert.assertTrue(status);
    }

    @Test(priority = 10)
    public void testListOfHospitals() {
        logger.info("Listing Hospitals test started");
        homePage.getHospitalsOpen247WithRatingAbove35();
    }


    @Test(priority = 8)
    public void testFilterCardiologyHospitals() {
        logger.info("Filter Cardiology Hospitals test started");
        homePage.clickOnCardiologyHospitalsFilter();
    }

    @Test(priority = 9)
    public void isdisplayed() {
        logger.info("Verifying Hospital Display test started");
        homePage.isHospitalShowing();
        homePage.backToPreviousPage();
    }

    @Test(priority = 11)
    public void writeIntoExcel() throws  IOException {
        logger.info("Writing Hospital Names to Excel test started");
        homePage.writeHospitalNamesToExcel();
    }
}
