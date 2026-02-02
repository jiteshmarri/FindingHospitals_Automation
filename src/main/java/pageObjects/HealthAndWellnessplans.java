
package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class HealthAndWellnessplans extends BasePage {

    private final WebDriverWait wait;

    //Constructor
    public HealthAndWellnessplans(WebDriver driver) {
        super(driver);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    //Locators
    By clickOnDropdown = By.xpath("//span[text()='For Corporates']");
    By selectHealthAndWellnessPlans = By.xpath("//a[text()='Health & Wellness Plans']");
    By healthAndWellnessHeader = By.xpath("(//h1[@class='ui header title'])[1]");

    //Methods
    public boolean clickOnDropdown() {
        wait.until(ExpectedConditions.elementToBeClickable(clickOnDropdown)).click();
        return true;
    }

    public void selectHealthAndWellnessPlans() {
        wait.until(ExpectedConditions.elementToBeClickable(selectHealthAndWellnessPlans)).click();
    }

    public String getHealthAndWellnessHeaderText() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(healthAndWellnessHeader));
        return driver.findElement(healthAndWellnessHeader).getText();
    }
}
