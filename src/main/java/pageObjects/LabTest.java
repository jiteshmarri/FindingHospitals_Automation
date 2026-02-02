
package pageObjects;

import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;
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

public class LabTest extends BasePage {

    private final WebDriverWait wait;

    //Constructor
    public LabTest(WebDriver driver)
    {
        super(driver);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    //Locators
    By clickOnLogo = By.xpath("//span[@class='practo-logo']//a");
    By clickOnLabTests = By.xpath("//a[@href='https://www.practo.com/tests']");

    //Actions
    public void clickOnLogo()
    {
        wait.until(ExpectedConditions.elementToBeClickable(clickOnLogo)).click();
    }

    public void clickOnLabTests()
    {
        wait.until(ExpectedConditions.elementToBeClickable(clickOnLabTests)).click();
    }

    public List<String> storingCityNamesIntoList() {
        // Wait for the section that contains the cities to be present/visible before iterating
        // (kept minimal — uses the first city container as an anchor)
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//div[@class='u-margintb--std--half o-f-color--subtle u-font-bold']")));

        List<String> cityNames = new ArrayList<>();
        for (int i = 1; i < 100; i++) {
            By cityLocator = By.xpath("//div[@class='u-margintb--std--half o-f-color--subtle u-font-bold']//following-sibling::div[" + i + "]");
            // Use a safe probe: if element not present, stop the loop
            List<WebElement> found = driver.findElements(cityLocator);
            if (found.isEmpty()) {
                break;
            }
            // Ensure visibility before reading text
            wait.until(ExpectedConditions.visibilityOf(found.get(0)));
            String cityName = found.get(0).getText();
            System.out.println(cityName);
            cityNames.add(cityName);
        }
        return cityNames;
    }

    public void pushingNamesIntoExcel() throws IOException {
        List<String> cities = storingCityNamesIntoList();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = "LabTest" + timestamp + ".xlsx";

        try (FileOutputStream file = new FileOutputStream("C:\\Users\\2457235\\OneDrive - Cognizant\\Desktop\\Major\\" + fileName);
             XSSFWorkbook workbook = new XSSFWorkbook()) {

            XSSFSheet sheet = workbook.createSheet("CityNames");
            for (int i = 0; i < cities.size(); i++) {
                XSSFRow row = sheet.createRow(i);
                row.createCell(0).setCellValue(cities.get(i));
            }
            sheet.autoSizeColumn(0);
            workbook.write(file);
        }
    }
}
