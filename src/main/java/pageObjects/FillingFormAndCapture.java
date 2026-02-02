
package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.time.Duration;

public class FillingFormAndCapture extends BasePage {

    private final WebDriverWait wait;

    //Constructor
    public FillingFormAndCapture(WebDriver driver) {
        super(driver);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    //Locators
    By inputName = By.xpath("//input[@id='name']");
    By inputOrganizationName = By.xpath("//input[@id='organizationName']");
    By inputContactNumber = By.xpath("//input[@id='contactNumber']");
    By inputOfficialEmailId = By.xpath("//input[@id='officialEmailId']");
    By organizationSize = By.xpath("//select[@id='organizationSize']");
    By intrestedIn = By.xpath("//select[@id='interestedIn']");
    By scheduleDemoButton = By.xpath("//button[text()='Schedule a demo']");

    //Actions
    public void enterName(String name) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputName));
        wait.until(ExpectedConditions.elementToBeClickable(inputName));
        driver.findElement(inputName).clear();
        driver.findElement(inputName).sendKeys(name);
    }

    public void enterOrganizationName(String organizationName) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputOrganizationName));
        wait.until(ExpectedConditions.elementToBeClickable(inputOrganizationName));
        driver.findElement(inputOrganizationName).clear();
        driver.findElement(inputOrganizationName).sendKeys(organizationName);
    }

    public void enterContactNumber(String contactNumber) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputContactNumber));
        wait.until(ExpectedConditions.elementToBeClickable(inputContactNumber));
        driver.findElement(inputContactNumber).clear();
        driver.findElement(inputContactNumber).sendKeys(contactNumber);
    }

    public void enterOfficialEmailId(String officialEmailId) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputOfficialEmailId));
        wait.until(ExpectedConditions.elementToBeClickable(inputOfficialEmailId));
        driver.findElement(inputOfficialEmailId).clear();
        driver.findElement(inputOfficialEmailId).sendKeys(officialEmailId);
    }

    public void selectOrganizationSize(String size) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(organizationSize));
        select = new Select(driver.findElement(organizationSize));
        select.selectByVisibleText(size);
    }

    public void selectIntrestedIn(String interest) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(intrestedIn));
        select = new Select(driver.findElement(intrestedIn));
        select.selectByVisibleText(interest);
    }

    public void takeScreenshot(String filePath) {
        // Ensure page is stable before capture (tiny explicit wait on body tag or any stable element is optional)
        File f = ts.getScreenshotAs(OutputType.FILE);
        File file = new File(filePath);
        // Best-effort move (renameTo returns boolean; leaving your behavior intact)
        f.renameTo(file);
    }

    public boolean isEnabledScheduleDemoButton() {
        wait.until(ExpectedConditions.presenceOfElementLocated(scheduleDemoButton));
        wait.until(ExpectedConditions.visibilityOfElementLocated(scheduleDemoButton));
        return driver.findElement(scheduleDemoButton).isEnabled();
    }

    public void gotoPreviousPage() {
        driver.navigate().back();
    }
}
