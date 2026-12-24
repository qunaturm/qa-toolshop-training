package qa.toolshop.api.tests;

import io.qameta.allure.TmsLink;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;
import qa.toolshop.api.BaseApiTest;
import qa.toolshop.api.CartApi;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CartApiTest extends BaseApiTest {
    private final CartApi cartApi = new CartApi(this::api);
    private String createdCartId;

    @AfterMethod(alwaysRun = true)
    public void deleteCreatedCart() {

        if (createdCartId == null || createdCartId.isBlank()) return;

        Response deleteResponse = cartApi.deleteCart(createdCartId);
        assertThat(deleteResponse.statusCode()).isIn(204, 404);
        createdCartId = null;
    }

    //region Positive tests
    @Test
    @TmsLink("API-CART-001")
    public void createCart() {
        // Act
        Response createCartResponse = cartApi.createCart();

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
        String productId = getSomeProductId();
        int productQuantity = 3;

        Response createCartResponse = cartApi.createCart();
        assertThat(createCartResponse.statusCode())
                .as("Create response is: %s", createCartResponse.asString())
                .isEqualTo(201);

        assertThat(createCartResponse.jsonPath().getString("id")).isNotBlank();
        createdCartId = createCartResponse.jsonPath().getString("id");

        // Act
        Response addItemResponse = cartApi.addItem(createdCartId, productId, productQuantity);

        assertThat(addItemResponse.statusCode())
                .as("Add item response is: %s", addItemResponse.asString())
                .isEqualTo(200);

        assertThat(addItemResponse.jsonPath().getString("result"))
                .isEqualTo("item added or updated");

        // Assert
        Response getCartResponse = cartApi.getCart(createdCartId);

        assertThat(getCartResponse.statusCode())
                .isEqualTo(200);

        assertThat(getCartResponse.jsonPath().getString("id")).isEqualTo(createdCartId);
        assertThat(getCartResponse.jsonPath().getList("cart_items")).hasSize(1);
        assertThat(getCartResponse.jsonPath().getString("cart_items[0].product_id")).isEqualTo(productId);
        assertThat(getCartResponse.jsonPath().getInt("cart_items[0].quantity")).isEqualTo(productQuantity);
    }

    @Test
    @TmsLink("API-CART-003")
    public void addSameItemToCartIncreasesItsQuantity() {
        // Arrange
        String productId = getSomeProductId();
        int productQuantity = 3;

        Response createCartResponse = cartApi.createCart();
        assertThat(createCartResponse.statusCode())
                .as("Create response is: %s", createCartResponse.asString())
                .isEqualTo(201);

        assertThat(createCartResponse.jsonPath().getString("id")).isNotBlank();
        createdCartId = createCartResponse.jsonPath().getString("id");

        // Act
        for (int i = 0; i < productQuantity; ++i) {
            Response addItemResponse = cartApi.addItem(createdCartId, productId, 1);
            assertThat(addItemResponse.statusCode())
                    .as("Add item response is: %s", addItemResponse.asString())
                    .isEqualTo(200);
        }

        // Assert
        Response getCartResponse = cartApi.getCart(createdCartId);

        assertThat(getCartResponse.statusCode())
                .isEqualTo(200);

        assertThat(getCartResponse.jsonPath().getString("id")).isEqualTo(createdCartId);
        assertThat(getCartResponse.jsonPath().getList("cart_items")).hasSize(1);
        assertThat(getCartResponse.jsonPath().getString("cart_items[0].product_id")).isEqualTo(productId);
        assertThat(getCartResponse.jsonPath().getInt("cart_items[0].quantity")).isEqualTo(productQuantity);
    }

    @Test
    @TmsLink("API-CART-004")
    public void changeItemQuantityInCart() {
        // Arrange
        String productId = getSomeProductId();
        int productQuantity = 3;
        String cartId = createCartWithItem(productId, productQuantity);

        // Act
        int changedProductQuantity = 5;

        Response responseChangeItemQuantity = cartApi.updateQuantity(cartId, productId, changedProductQuantity);

        assertThat(responseChangeItemQuantity.statusCode())
                .as("Change item quantity response is: %s", responseChangeItemQuantity.asString())
                .isEqualTo(200);
        assertThat(responseChangeItemQuantity.jsonPath().getString("result")).isEqualTo("item added or updated");

        // Assert
        Response getCartResponse = cartApi.getCart(cartId);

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
        String productId = getSomeProductId();
        int productQuantity = 2;
        String cartId = createCartWithItem(productId, productQuantity);

        // Act
        Response deleteResponse = cartApi.deleteItem(cartId, productId);

        assertThat(deleteResponse.statusCode())
                .as("Delete response is: %s", deleteResponse.asString())
                .isEqualTo(204);

        // Assert
        Response getCartResponse = cartApi.getCart(cartId);

        assertThat(getCartResponse.statusCode())
                .as("Get cart response is: %s", getCartResponse.asString())
                .isEqualTo(200);

        assertThat(getCartResponse.jsonPath().getString("id")).isEqualTo(cartId);
        assertThat(getCartResponse.jsonPath().getList("cart_items")).isEmpty();
    }
    //endregion


    //region Negative teste
    @Test
    @TmsLink("API-CART-006")
    public void addItemToCartWithZeroQuantityReturns422() {
        // Arrange
        Response createCartResponse = cartApi.createCart();
        assertThat(createCartResponse.statusCode())
                .as("Create cart response is: %s", createCartResponse.asString())
                .isEqualTo(201);

        createdCartId = createCartResponse.jsonPath().getString("id");
        assertThat(createdCartId).isNotBlank();

        String productId = getSomeProductId();
        assertThat(productId).isNotBlank();

        // Act
        Response addItemResponse = cartApi.addItem(createdCartId, productId, 0);

        assertThat(addItemResponse.statusCode())
                .as("Add item response is: %s", addItemResponse.asString())
                .isEqualTo(422);
        assertThat(addItemResponse.jsonPath().getMap("errors")).containsKey("quantity");

        // Assert
        Response getCartResponse = cartApi.getCart(createdCartId);
        assertThat(getCartResponse.statusCode())
                .as("Get cart response is: %s", getCartResponse.asString())
                .isEqualTo(200);
        assertThat(getCartResponse.jsonPath().getList("cart_items")).isEmpty();
    }

    @Test
    @TmsLink("API-CART-007")
    public void addItemToCartWithQuantity100Returns422() {
        // Arrange
        Response createCartResponse = cartApi.createCart();
        assertThat(createCartResponse.statusCode())
                .as("Create cart response is: %s", createCartResponse.asString())
                .isEqualTo(201);

        createdCartId = createCartResponse.jsonPath().getString("id");
        assertThat(createdCartId).isNotBlank();

        String productId = getSomeProductId();
        assertThat(productId).isNotBlank();

        // Act
        Response addItemResponse = cartApi.addItem(createdCartId, productId, 100);

        assertThat(addItemResponse.statusCode())
                .as("Add item response is: %s", addItemResponse.asString())
                .isEqualTo(422);
        assertThat(addItemResponse.jsonPath().getMap("errors")).containsKey("quantity");

        // Assert
        Response getCartResponse = cartApi.getCart(createdCartId);
        assertThat(getCartResponse.statusCode())
                .as("Get cart response is: %s", getCartResponse.asString())
                .isEqualTo(200);
        assertThat(getCartResponse.jsonPath().getList("cart_items")).isEmpty();
    }

    @Test
    @TmsLink("API-CART-008")
    public void addProductWithoutProductIdReturns422() {
        // Arrange
        Response createCartResponse = cartApi.createCart();
        assertThat(createCartResponse.statusCode())
                .as("Create cart response is: %s", createCartResponse.asString())
                .isEqualTo(201);

        createdCartId = createCartResponse.jsonPath().getString("id");
        assertThat(createdCartId).isNotBlank();

        // Act
        Response addItemResponse = api()
                .body(Map.of("quantity", 2))
                .pathParam("id", createdCartId)
                .post("/carts/{id}");

        assertThat(addItemResponse.statusCode())
                .as("Add item response is: %s", addItemResponse.asString())
                .isEqualTo(422);
        assertThat(addItemResponse.jsonPath().getMap("errors")).containsKey("product_id");

        // Assert
        Response getCartResponse = cartApi.getCart(createdCartId);
        assertThat(getCartResponse.statusCode())
                .as("Get cart response is: %s", getCartResponse.asString())
                .isEqualTo(200);
        assertThat(getCartResponse.jsonPath().getList("cart_items")).isEmpty();
    }

    @Test
    @TmsLink("API-CART-009")
    public void addItemWithInvalidIdReturns422() {
        // Arrange
        Response createCartResponse = cartApi.createCart();
        assertThat(createCartResponse.statusCode())
                .as("Create cart response is: %s", createCartResponse.asString())
                .isEqualTo(201);

        createdCartId = createCartResponse.jsonPath().getString("id");
        assertThat(createdCartId).isNotBlank();

        // Act
        Response addItemResponse = cartApi.addItem(createdCartId, "invalidProductId", 1);

        assertThat(addItemResponse.statusCode())
                .as("Add item response is: %s", addItemResponse.asString())
                .isEqualTo(422);
        assertThat(addItemResponse.jsonPath().getMap("errors")).containsKey("product_id");

        // Assert
        Response getCartResponse = cartApi.getCart(createdCartId);
        assertThat(getCartResponse.statusCode())
                .as("Get cart response is: %s", getCartResponse.asString())
                .isEqualTo(200);
        assertThat(getCartResponse.jsonPath().getList("cart_items")).isEmpty();
    }

    @Test
    @TmsLink("API-CART-010")
    public void addProductWithoutQuantityReturns422() {
        // Arrange
        Response createCartResponse = cartApi.createCart();
        assertThat(createCartResponse.statusCode())
                .as("Create cart response is: %s", createCartResponse.asString())
                .isEqualTo(201);

        createdCartId = createCartResponse.jsonPath().getString("id");
        assertThat(createdCartId).isNotBlank();

        String productId = getSomeProductId();

        // Act
        Response addItemResponse = api()
                .body(Map.of(
                        "product_id", productId
                ))
                .pathParam("id", createdCartId)
                .post("/carts/{id}");

        assertThat(addItemResponse.statusCode())
                .as("Add item response is: %s", addItemResponse.asString())
                .isEqualTo(422);
        assertThat(addItemResponse.jsonPath().getMap("errors")).containsKey("quantity");

        // Assert
        Response getCartResponse = cartApi.getCart(createdCartId);
        assertThat(getCartResponse.statusCode())
                .as("Get cart response is: %s", getCartResponse.asString())
                .isEqualTo(200);
        assertThat(getCartResponse.jsonPath().getList("cart_items")).isEmpty();
    }

    @Test
    @TmsLink("API-CART-011")
    public void addItemToInvalidCart() {
        // Arrange
        String productId = getSomeProductId();

        // Act
        String cartId = "invalidCartId";
        Response addItemResponse = cartApi.addItem(cartId, productId, 3);

        assertThat(addItemResponse.statusCode())
                .as("Add item response is: %s", addItemResponse.asString())
                .isEqualTo(404);
        assertThat(addItemResponse.jsonPath().getString("message")).isEqualTo("Cart not found");

        // Assert
        Response getCartResponse = cartApi.getCart(cartId);
        assertThat(getCartResponse.statusCode())
                .as("Get cart response is: %s", getCartResponse.asString())
                .isEqualTo(404);
        assertThat(getCartResponse.jsonPath().getString("message")).isEqualTo("Requested item not found");
    }

    @Test
    @TmsLink("API-CART-012")
    public void addItemWithInvalidQuantity() {
        // Arrange
        Response createCartResponse = cartApi.createCart();
        assertThat(createCartResponse.statusCode())
                .as("Create cart response is: %s", createCartResponse.asString())
                .isEqualTo(201);

        createdCartId = createCartResponse.jsonPath().getString("id");
        assertThat(createdCartId).isNotBlank();

        String productId = getSomeProductId();
        assertThat(productId).isNotBlank();

        // Act
        Response addItemResponse = api()
                .body(Map.of(
                        "product_id", productId,
                        "quantity", "abc"
                ))
                .pathParam("id", createdCartId)
                .post("/carts/{id}");

        assertThat(addItemResponse.statusCode())
                .as("Add item response is: %s", addItemResponse.asString())
                .isEqualTo(422);
        assertThat(addItemResponse.jsonPath().getMap("errors")).containsKey("quantity");

        // Assert
        Response getCartResponse = cartApi.getCart(createdCartId);
        assertThat(getCartResponse.statusCode())
                .as("Get cart response is: %s", getCartResponse.asString())
                .isEqualTo(200);
        assertThat(getCartResponse.jsonPath().getList("cart_items")).isEmpty();
    }

    @Test
    @TmsLink("API-CART-013")
    public void changeItemQuantityToZeroReturns422() {

        // Arrange
        String productId = getSomeProductId();
        int productQuantity = 2;
        String cartId = createCartWithItem(productId, productQuantity);

        // Act
        int changedProductQuantity = 0;

        Response responseChangeItemQuantity = cartApi.updateQuantity(cartId, productId, changedProductQuantity);

        assertThat(responseChangeItemQuantity.statusCode())
                .as("Change item quantity response is: %s", responseChangeItemQuantity.asString())
                .isEqualTo(422);
        assertThat(responseChangeItemQuantity.jsonPath().getMap("errors")).containsKey("quantity");

        // Assert
        Response getCartResponse = cartApi.getCart(cartId);

        assertThat(getCartResponse.statusCode())
                .as("Get cart response is: %s", getCartResponse.asString())
                .isEqualTo(200);

        assertThat(getCartResponse.jsonPath().getString("id")).isEqualTo(cartId);
        assertThat(getCartResponse.jsonPath().getList("cart_items")).hasSize(1);
        assertThat(getCartResponse.jsonPath().getString("cart_items[0].product_id")).isEqualTo(productId);
        assertThat(getCartResponse.jsonPath().getInt("cart_items[0].quantity")).isEqualTo(productQuantity);
    }

    @Test
    @TmsLink("API-CART-014")
    public void changeItemQuantityInUnexistedCartReturns404() {
        // Arrange
        String productId = getSomeProductId();

        // Act
        Response responseChangeItemQuantity = cartApi.updateQuantity("unexistedCartId", productId, 3);

        // Assert
        assertThat(responseChangeItemQuantity.statusCode())
                .as("Change item quantity response is: %s", responseChangeItemQuantity.asString())
                .isEqualTo(404);
        assertThat(responseChangeItemQuantity.jsonPath().getString("message")).isEqualTo("Cart doesn't exist");
    }

    @Test
    @TmsLink("API-CART-015")
    public void getUnexistedCartReturns404() {
        // Act
        Response getCartResponse = cartApi.getCart("unexistedCartId");

        // Assert
        assertThat(getCartResponse.statusCode())
                .as("Get cart response is: %s", getCartResponse.asString())
                .isEqualTo(404);
        assertThat(getCartResponse.jsonPath().getString("message")).isEqualTo("Requested item not found");
    }

    @Test
    @TmsLink("API-CART-016")
    public void deleteUnexistedCartReturns404() {
        // Act
        Response deleteCartResponse = cartApi.deleteCart("unexistedCartId");

        // Assert
        assertThat(deleteCartResponse.statusCode())
                .as("Delete cart response is: %s", deleteCartResponse.asString())
                .isEqualTo(404);
        assertThat(deleteCartResponse.jsonPath().getString("message")).isEqualTo("Cart doesnt exists");
    }

    @Test
    @TmsLink("API-CART-017")
    public void deleteItemFromUnexistedCartReturns404() {
        // Arrange
        String productId = getSomeProductId();

        // Act
        Response deleteItemResponse = cartApi.deleteItem("unexistedCart", productId);

        // Assert
        assertThat(deleteItemResponse.statusCode())
                .as("Delete item response is: %s", deleteItemResponse.asString())
                .isEqualTo(404);
        assertThat(deleteItemResponse.jsonPath().getString("message")).isEqualTo("Cart doesnt exists");
    }

    //endregion

    //region Helpers
    private String getSomeProductId() {
        Response products = api()
                .get("/products");

        assertThat(products.statusCode())
                .as("Get products response is: %s", products.asString())
                .isEqualTo(200);

        assertThat(products.jsonPath().getList("data")).isNotEmpty();
        assertThat(products.jsonPath().getList("data.id").getFirst().toString()).isNotBlank();

        return products.jsonPath().getList("data.id").getFirst().toString();
    }

    private String createCartWithItem(String productId, int productQuantity) {
        Response createCartResponse = cartApi.createCart();

        assertThat(createCartResponse.statusCode())
                .as("Create cart response: %s", createCartResponse.asString())
                .isEqualTo(201);

        String cartId = createCartResponse.jsonPath().getString("id");
        assertThat(cartId).isNotBlank();

        createdCartId = cartId;

        Response addItemResponse = cartApi.addItem(cartId, productId, productQuantity);

        assertThat(addItemResponse.statusCode())
                .as("Add item response: %s", addItemResponse.asString())
                .isEqualTo(200);

        assertThat(addItemResponse.jsonPath().getString("result"))
                .isEqualTo("item added or updated");

        return cartId;
    }
    //endregion
}
