package qa.toolshop.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class ProductPage extends BasePage {

    private static final By PRODUCT_CARDS = By.xpath("//a[starts-with(@data-test, 'product-')]");
    private static final By PRODUCT_NAME = By.xpath(".//h5[contains(@data-test, 'product-name')]");
    private static final By SEARCH_INPUT = By.xpath("//input[@data-test='search-query']");
    private static final By SEARCH_BUTTON = By.xpath("//button[@data-test='search-submit']");
    private static final By SEARCH_COMPLETED = By.xpath("//*[@data-test='search_completed']");
    private static final By SORT_SELECTOR = By.xpath("//select[@data-test='sort']");


    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public ProductPage open() {
        openPath("/");
        return this;
    }

    public List<WebElement> getProductCards() {
        return waitVisibleAll(PRODUCT_CARDS);
    }

    public int getProductCardsCount() {
        return  getProductCards().size();
    }

    public String getFirstProductName() {
        return getProductCards().getFirst().findElement(PRODUCT_NAME).getText().trim();
    }

    public ProductPage searchByName(String name) {
        WebElement inputField = waitVisible(SEARCH_INPUT);
        inputField.clear();
        inputField.sendKeys(name);
        click(SEARCH_BUTTON);

        wait.until(ExpectedConditions.presenceOfElementLocated(SEARCH_COMPLETED));
        return this;
    }

    public String getSearchResult() {
        return getText(SEARCH_COMPLETED).trim();
    }
}
