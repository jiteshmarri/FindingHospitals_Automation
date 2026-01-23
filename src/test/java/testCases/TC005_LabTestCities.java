package testCases;

import TestBase.BaseTest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pageObjects.FillingFormAndCapture;
import pageObjects.LabTest;

import java.io.IOException;

public class TC005_LabTestCities extends BaseTest {

    LabTest labTest;

    @BeforeClass
    public void init()
    {
        labTest=new LabTest(driver);
    }

    @Test(priority = 12)
    public void clickOnLogoTest() throws IOException {
        labTest.clickOnLogo();
        labTest.clickOnLabTests();
        labTest.storingCityNamesIntoList();
        labTest.pushingNamesIntoExcel();
    }




}