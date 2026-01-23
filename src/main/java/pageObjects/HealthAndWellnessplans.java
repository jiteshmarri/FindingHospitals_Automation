package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;


public class HealthAndWellnessplans extends BasePage {

    //Constructor
    public HealthAndWellnessplans(WebDriver driver)
    {
        super(driver);
    }

    //Locators
    By clickOnDropdown = By.xpath("//span[text()='For Corporates']");
    By selectHealthAndWellnessPlans = By.xpath("//a[text()='Health & Wellness Plans']");
    By healthAndWellnessHeader = By.xpath("(//h1[@class='ui header title'])[1]");

    //Methods
    public boolean clickOnDropdown()
    {
        driver.findElement(clickOnDropdown).click();
        return true;
    }

    public void selectHealthAndWellnessPlans()
    {
        driver.findElement(selectHealthAndWellnessPlans).click();
    }

    public String getHealthAndWellnessHeaderText()
    {
        return driver.findElement(healthAndWellnessHeader).getText();
    }




}
