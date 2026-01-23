package testCases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pageObjects.HomePage;
import TestBase.BaseTest;
import pageObjects.ListOfHospitals;

import java.io.IOException;

public class TC004_HomePage extends BaseTest {

    HomePage homePage;

    @BeforeClass
    public void init()
    {
        homePage = new HomePage(driver);
    }


    @Test(priority = 6)
    public void  location()
    {
        homePage.enterLocation("Banga");
        Boolean status=homePage.selectSuggestion();
        Assert.assertTrue(status);
    }

    @Test(priority = 7)
    public void SearchHospitalTest()
    {
        homePage.enterHospitalName("Hospi");
        Boolean status=homePage.selectHospitalSuggestion();
        Assert.assertTrue(status);
    }

    @Test(priority = 10)
    public void testListOfHospitals() {

        homePage.getHospitalsOpen247WithRatingAbove35();
    }


    @Test(priority = 8)
    public void testFilterCardiologyHospitals() {

        homePage.clickOnCardiologyHospitalsFilter();
    }

    @Test(priority = 9)
    public void isdisplayed() {

        homePage.isHospitalShowing();
        homePage.backToPreviousPage();
    }

    @Test(priority = 11)
    public void writeIntoExcel() throws  IOException {
        homePage.writeHospitalNamesToExcel();
    }
}
