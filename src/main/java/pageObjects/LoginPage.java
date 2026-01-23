package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage extends BasePage {

    //Constructor
    public LoginPage(WebDriver driver)
    {
        super(driver);
    }

    //Locators
    By loginPageButton = By.xpath("//a[@name='Practo login']");
    By emailField = By.xpath("//input[@id='username']");
    By passwordField = By.xpath("//input[@id='password']");
    By loginButton = By.xpath("//button[@class='btn  btn-lg common-btn practo-btn']");
    By loginpageImage=By.xpath("//img[@class='img-responsive']");

    //Actions
    public void clickOnLoginPageButton()
    {
        driver.findElement(loginPageButton).click();
    }

    public void enterEmail(String email) {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(emailField))
                .sendKeys(email);
    }

    public void enterPassword(String password) {
        driver.findElement(passwordField).sendKeys(password);

    }

    public void clickOnLoginButton()
    {
        driver.findElement(loginButton).click();
    }


    public boolean isLoginImageDisplayed() {
        WebElement img = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(loginpageImage));
        return img.isDisplayed();
    }


}



