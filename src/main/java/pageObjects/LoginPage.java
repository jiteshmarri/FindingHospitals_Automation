
package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage extends BasePage {

    private final WebDriverWait wait;

    //Constructor
    public LoginPage(WebDriver driver)
    {
        super(driver);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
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
        wait.until(ExpectedConditions.elementToBeClickable(loginPageButton)).click();
    }

    public void enterEmail(String email) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(emailField));
        wait.until(ExpectedConditions.elementToBeClickable(emailField));
        driver.findElement(emailField).clear();
        driver.findElement(emailField).sendKeys(email);
    }

    public void enterPassword(String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(passwordField));
        wait.until(ExpectedConditions.elementToBeClickable(passwordField));
        driver.findElement(passwordField).clear();
        driver.findElement(passwordField).sendKeys(password);
    }

    public void clickOnLoginButton()
    {
        wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
    }

    public boolean isLoginImageDisplayed() {
        WebElement img = wait.until(ExpectedConditions.visibilityOfElementLocated(loginpageImage));
        return img.isDisplayed();
    }
}
