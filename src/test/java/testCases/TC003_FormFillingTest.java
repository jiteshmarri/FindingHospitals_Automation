package testCases;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.BeforeClass;
import TestBase.BaseTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pageObjects.FillingFormAndCapture;

public class TC003_FormFillingTest extends BaseTest {
    FillingFormAndCapture ffc;
    SoftAssert softAssert = new SoftAssert();
    private static final Logger logger = LogManager.getLogger(TC003_FormFillingTest.class);

    @BeforeClass
    public void init()
    {
        ffc=new FillingFormAndCapture(driver);
    }

    @Test(priority = 5)
    public void formFillingTest()
    {
        logger.info("Form Filling test started");
        ffc.enterName("Suraj");
        ffc.enterOrganizationName("Cognizant");
        ffc.enterContactNumber("630494836");
        ffc.enterOfficialEmailId("Shaiksuraj113@gmail.com");
        ffc.selectOrganizationSize("501-1000");
        ffc.selectIntrestedIn("Taking a demo");
        boolean isButtonEnabled = ffc.isEnabledScheduleDemoButton();
        if (!isButtonEnabled){
            ffc.takeScreenshot("C:\\Users\\2457259\\OneDrive - Cognizant\\Desktop\\FindingHospitals\\Screenshot\\screenshot2.png");
        }
        softAssert.assertTrue(isButtonEnabled,"the given Data in the form is not accepted");
        ffc.gotoPreviousPage();
        softAssert.assertAll();


    }
}
