package qa.toolshop.ui.tests;

import io.qameta.allure.TmsLink;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;
import qa.toolshop.ui.BaseUiTest;
import qa.toolshop.ui.pages.ProductPage;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

public class ProductsUiTest extends BaseUiTest {

    @Test
    @TmsLink("UI-PRODUCTS-001")
    public void productsCatalogShowProducts() {
        ProductPage productPage = new ProductPage(driver).open();

        assertThat(productPage.getProductCardsCount()).isPositive();
        assertThat(productPage.getFirstProductName()).isNotBlank();
    }

    @Test
    @TmsLink("UI-PRODUCTS-002")
    public void searchProductByName() {
        // Arrange
        ProductPage productPage = new ProductPage(driver).open();
        String productName = productPage.getFirstProductName();

        // Act
        ProductPage result = productPage.searchByName(productName);

        // Assert
        assertThat(productPage.getSearchResult()).isNotBlank();
        assertThat(productPage.getSearchResult().toLowerCase(Locale.ROOT)).contains(productName.toLowerCase(Locale.ROOT));
    }
}
