package qa.toolshop.api.tests;

import io.qameta.allure.TmsLink;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;
import qa.toolshop.api.BaseApiTest;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CartApiTest extends BaseApiTest {

    private String createdCartId;

    @AfterMethod(alwaysRun = true)
    public void deleteCreatedCart() {
        if (createdCartId == null || createdCartId.isBlank()) return;

        api()
                .pathParam("id", createdCartId)
                .delete("/carts/{id}");

        createdCartId = null;
    }

    @Test
    @TmsLink("API-CART-001")
    public void createCart() {
        // Act
        Response createCartResponse = api()
                .post("/carts");

        // Assert
        assertThat(createCartResponse.statusCode())
                .as("Create response is: %s", createCartResponse.asString())
                .isEqualTo(201);

        assertThat(createCartResponse.jsonPath().getString("id")).isNotBlank();
        createdCartId = createCartResponse.jsonPath().getString("id");
    }

    @Test
    @TmsLink("API-CART-002")
    public void addItemToCart() {
        // Arrange
        Response products = api()
                .get("/products");

        assertThat(products.statusCode())
                .as("Get products response is: %s", products.asString())
                .isEqualTo(200);
        assertThat(products.jsonPath().getList("data")).isNotEmpty();

        String productId = products.jsonPath().getList("data.id").getFirst().toString();
        int productQuantity = 3;
        assertThat(productId).isNotBlank();

        Response createCartResponse = api()
                .post("/carts");
        assertThat(createCartResponse.statusCode())
                .as("Create response is: %s", createCartResponse.asString())
                .isEqualTo(201);

        assertThat(createCartResponse.jsonPath().getString("id")).isNotBlank();
        createdCartId = createCartResponse.jsonPath().getString("id");

        String cartId = createCartResponse.jsonPath().getString("id");

        // Act
        Response addItemResponse = api()
                .body(Map.of(
                        "product_id", productId,
                        "quantity", productQuantity
                ))
                .pathParam("id", cartId)
                .post("/carts/{id}");

        assertThat(addItemResponse.statusCode())
                .as("Add item response is: %s", addItemResponse.asString())
                .isEqualTo(200);

        // Assert
        Response getCartResponse = api()
                .pathParam("cartId", cartId)
                .get("/carts/{cartId}");

        assertThat(getCartResponse.statusCode())
                .isEqualTo(200);
        assertThat(getCartResponse.jsonPath().getString("id")).isEqualTo(cartId);
        assertThat(getCartResponse.jsonPath().getList("cart_items")).hasSize(1);
        assertThat(getCartResponse.jsonPath().getString("cart_items[0].product_id")).isEqualTo(productId);
        assertThat(getCartResponse.jsonPath().getInt("cart_items[0].quantity")).isEqualTo(productQuantity);
    }

    @Test
    @TmsLink("API-CART-003")
    public void addSameItemToCartIncreasesItsQuantity() {
        // Arrange
        Response products = api()
                .get("/products");

        assertThat(products.statusCode())
                .as("Get products response is: %s", products.asString())
                .isEqualTo(200);
        assertThat(products.jsonPath().getList("data")).isNotEmpty();

        String productId = products.jsonPath().getList("data.id").getFirst().toString();
        int productQuantity = 3;
        assertThat(productId).isNotBlank();

        Response createCartResponse = api()
                .post("/carts");
        assertThat(createCartResponse.statusCode())
                .as("Create response is: %s", createCartResponse.asString())
                .isEqualTo(201);

        assertThat(createCartResponse.jsonPath().getString("id")).isNotBlank();
        createdCartId = createCartResponse.jsonPath().getString("id");

        String cartId = createCartResponse.jsonPath().getString("id");

        // Act
        for (int i = 0; i < productQuantity; ++i) {
            Response addItemResponse = api()
                    .body(Map.of(
                            "product_id", productId,
                            "quantity", 1
                    ))
                    .pathParam("id", cartId)
                    .post("/carts/{id}");
            assertThat(addItemResponse.statusCode())
                    .as("Add item response is: %s", addItemResponse.asString())
                    .isEqualTo(200);
        }

        // Assert
        Response getCartResponse = api()
                .pathParam("cartId", cartId)
                .get("/carts/{cartId}");

        assertThat(getCartResponse.statusCode())
                .isEqualTo(200);
        assertThat(getCartResponse.jsonPath().getString("id")).isEqualTo(cartId);
        assertThat(getCartResponse.jsonPath().getList("cart_items")).hasSize(1);
        assertThat(getCartResponse.jsonPath().getString("cart_items[0].product_id")).isEqualTo(productId);
        assertThat(getCartResponse.jsonPath().getInt("cart_items[0].quantity")).isEqualTo(productQuantity);
    }

    @Test
    @TmsLink("API-CART-004")
    public void changeItemQuantityInCart() {
        // Arrange
        Response products = api()
                .get("/products");

        assertThat(products.statusCode())
                .as("Get products response is: %s", products.asString())
                .isEqualTo(200);
        assertThat(products.jsonPath().getList("data")).isNotEmpty();

        String productId = products.jsonPath().getList("data.id").getFirst().toString();
        int productQuantity = 3;
        assertThat(productId).isNotBlank();

        Response createCartResponse = api()
                .post("/carts");
        assertThat(createCartResponse.statusCode())
                .as("Create response is: %s", createCartResponse.asString())
                .isEqualTo(201);

        assertThat(createCartResponse.jsonPath().getString("id")).isNotBlank();
        createdCartId = createCartResponse.jsonPath().getString("id");

        String cartId = createCartResponse.jsonPath().getString("id");

        Response addItemResponse = api()
                .body(Map.of(
                        "product_id", productId,
                        "quantity", productQuantity
                ))
                .pathParam("id", cartId)
                .post("/carts/{id}");

        assertThat(addItemResponse.statusCode())
                .as("Add item response is: %s", addItemResponse.asString())
                .isEqualTo(200);

        // Act
        int changedProductQuantity = 5;

        Response responseChangeItemQuantity = api()
                .body(Map.of(
                        "product_id", productId,
                        "quantity", changedProductQuantity
                ))
                .pathParam("cartId", cartId)
                .put("/carts/{cartId}/product/quantity");

        assertThat(responseChangeItemQuantity.statusCode())
                .as("Change item quantity response is: %s", responseChangeItemQuantity.asString())
                .isEqualTo(200);
        assertThat(responseChangeItemQuantity.jsonPath().getString("result")).isEqualTo("item added or updated");

        // Assert
        Response getCartResponse = api()
                .pathParam("cartId", cartId)
                .get("/carts/{cartId}");

        assertThat(getCartResponse.statusCode())
                .as("Get cart response is: %s", getCartResponse.asString())
                .isEqualTo(200);

        assertThat(getCartResponse.jsonPath().getString("id")).isEqualTo(cartId);
        assertThat(getCartResponse.jsonPath().getList("cart_items")).hasSize(1);
        assertThat(getCartResponse.jsonPath().getString("cart_items[0].product_id")).isEqualTo(productId);
        assertThat(getCartResponse.jsonPath().getInt("cart_items[0].quantity")).isEqualTo(changedProductQuantity);
    }

    @Test
    @TmsLink("API-CART-005")
    public void deleteItemFromCart() {
        // Arrange
        Response products = api()
                .get("/products");

        assertThat(products.statusCode())
                .as("Get products response is: %s", products.asString())
                .isEqualTo(200);
        assertThat(products.jsonPath().getList("data")).isNotEmpty();

        String productId = products.jsonPath().getList("data.id").getFirst().toString();
        int productQuantity = 2;
        assertThat(productId).isNotBlank();

        Response createCartResponse = api()
                .post("/carts");
        assertThat(createCartResponse.statusCode())
                .as("Create response is: %s", createCartResponse.asString())
                .isEqualTo(201);

        assertThat(createCartResponse.jsonPath().getString("id")).isNotBlank();
        createdCartId = createCartResponse.jsonPath().getString("id");

        String cartId = createCartResponse.jsonPath().getString("id");

        Response addItemResponse = api()
                .body(Map.of(
                        "product_id", productId,
                        "quantity", productQuantity
                ))
                .pathParam("id", cartId)
                .post("/carts/{id}");

        assertThat(addItemResponse.statusCode())
                .as("Add item response is: %s", addItemResponse.asString())
                .isEqualTo(200);
        // Act
        Response deleteResponse = api()
                .pathParams(
                        "cartId", cartId,
                        "productId", productId
                )
                .delete("/carts/{cartId}/product/{productId}");

        assertThat(deleteResponse.statusCode())
                .as("Delete response is: %s", deleteResponse.asString())
                .isEqualTo(204);

        // Assert
        Response getCartResponse = api()
                .pathParam("cartId", cartId)
                .get("/carts/{cartId}");

        assertThat(getCartResponse.statusCode())
                .as("Get cart response is: %s", getCartResponse.asString())
                .isEqualTo(200);

        assertThat(getCartResponse.jsonPath().getString("id")).isEqualTo(cartId);
        assertThat(getCartResponse.jsonPath().getList("cart_items")).hasSize(0);
    }

}
