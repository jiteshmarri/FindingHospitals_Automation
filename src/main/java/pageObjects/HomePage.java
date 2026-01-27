package pageObjects;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class HomePage extends BasePage {

    //Constructor
    public HomePage(WebDriver driver)
    {
        super(driver);
    }

    //locators
    By locationSearchBox = By.xpath("//input[@placeholder='Search location']");
    By suggestionForLocation = By.xpath("//div[text()='Bangalore']");
    By searchHospitals = By.xpath("//input[@placeholder='Search doctors, clinics, hospitals, etc.']");
    By suggestionForHospital = By.xpath("//div[text()='Hospital']");
    By clickOnCardiologyHospitalsFilter = By.xpath("//div[@class='u-spacer--medium-top']//a[10]");
    By hospitalCards = By.xpath("//div[contains(@class,'c-estb-card')]");
    By nameInCard = By.cssSelector(".c-estb-info h2");
    By ratingInCard = By.xpath("//div[@class='text-1']//span");
    By hospital = By.xpath("//h2[normalize-space()='Brains Super Speciality Hospital']");

    //Actions
    public Boolean enterLocation(String location) {
        driver.findElement(locationSearchBox).clear();
        driver.findElement(locationSearchBox).sendKeys(location);
        return true;
    }

    public boolean selectSuggestion() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(suggestionForLocation))
                .click();
        return true;
    }

    public void enterHospitalName(String hospitalName) {
        driver.findElement(searchHospitals).clear();
        driver.findElement(searchHospitals).sendKeys(hospitalName);
    }

    public boolean selectHospitalSuggestion() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(suggestionForHospital))
                .click();
        return true;
    }

    //Actions
    public List<String> getHospitalsOpen247WithRatingAbove35()
    {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(hospitalCards));
        List<WebElement> cards = driver.findElements(hospitalCards);
        List<String> qualified = new ArrayList<>();

        for (int i = 0; i < cards.size(); i++) {
            WebElement card = cards.get(i);
            WebElement rating = card.findElement(ratingInCard);
            WebElement nameEl = card.findElement(nameInCard);
            String hospitalName = nameEl.getText().trim();
            String rate = rating.getText().trim();
            double val = Double.parseDouble(rate);
            if (val > 3.5) {
                qualified.add(hospitalName);
            }
        }
        return qualified;
    }

    public void clickOnCardiologyHospitalsFilter()
    {
        driver.findElement(clickOnCardiologyHospitalsFilter).click();
    }

    public void isHospitalShowing()
    {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        for (int i = 0; i < 12; i++) {
            js.executeScript("window.scrollBy(0,600);");
            try {
                Thread.sleep(700); // allow lazy load
            } catch (InterruptedException ignored) {
            }
        }

        wait.until(ExpectedConditions.presenceOfElementLocated(hospital));
        WebElement el = driver.findElement(hospital);
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        wait.until(ExpectedConditions.elementToBeClickable(hospital)).click();
    }

    public void backToPreviousPage() {
        Set<String> s = driver.getWindowHandles();
        List<String> li = new ArrayList<>(s);
        driver.switchTo().window(li.get(1));
        driver.close();
        driver.switchTo().window(li.get(0));
    }

    public void writeHospitalNamesToExcel() throws IOException {
        List<String> hospitalNames = getHospitalsOpen247WithRatingAbove35();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = "HospitalsList_" + timestamp + ".xlsx";
        FileOutputStream file = new FileOutputStream("C:\\Users\\2457235\\OneDrive - Cognizant\\Desktop\\Major\\"+fileName);
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("Sheet1");
        for(int i=0;i<hospitalNames.size();i++){
            sheet.createRow(i).createCell(0).setCellValue(hospitalNames.get(i));
        }
        workbook.write(file);
        workbook.close();
        file.close();
    }
}
