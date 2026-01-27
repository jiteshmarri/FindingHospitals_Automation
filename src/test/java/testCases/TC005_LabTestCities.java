package testCases;

import TestBase.BaseTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pageObjects.FillingFormAndCapture;
import pageObjects.LabTest;

import java.io.IOException;

public class TC005_LabTestCities extends BaseTest {

    LabTest labTest;
    private static final Logger logger = LogManager.getLogger(TC005_LabTestCities.class);


    @BeforeClass
    public void init()
    {
        labTest=new LabTest(driver);
    }

    @Test(priority = 12)
    public void clickOnLogoTest() throws IOException {
        logger.info("Lab Test Cities extraction started");
        labTest.clickOnLogo();
        labTest.clickOnLabTests();
        labTest.storingCityNamesIntoList();
        labTest.pushingNamesIntoExcel();
    }




}