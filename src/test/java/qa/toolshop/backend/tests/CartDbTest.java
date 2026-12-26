package qa.toolshop.backend.tests;

import io.qameta.allure.TmsLink;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import qa.toolshop.api.CartApi;
import qa.toolshop.backend.LocalApiTestBase;
import qa.toolshop.backend.db.DbClient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CartDbTest extends LocalApiTestBase {

    private String createdCartId;
    private final CartApi cartApi = new CartApi(this::api);

    private static final String SELECT_CART_BY_ID = """
            SELECT id, additional_discount_percentage, lat, lng, created_at, updated_at
            FROM carts
            WHERE id = ?
            """;

    private static final String SELECT_PRODUCTS_IN_CART_BY_ID = """
            SELECT carts.id, cart_items.product_id, cart_items.quantity
            FROM carts
            INNER JOIN cart_items ON (cart_items.cart_id = carts.id)
            WHERE carts.id = ?
            """;

    //region Positive tests
    @Test
    @TmsLink("DB-CART-001")
    public void createCart() throws Exception {
        // Act
        Response createResponse = cartApi.createCart();
        assertThat(createResponse.statusCode())
                .as("Create response is: %s", createResponse.asString())
                .isEqualTo(201);

        createdCartId = createResponse.jsonPath().getString("id");
        assertThat(createdCartId).isNotBlank();

        // Assert
        try (Connection connection = DbClient.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_CART_BY_ID)) {
                statement.setString(1, createdCartId);
                try(ResultSet resultSet = statement.executeQuery()) {
                    assertThat(resultSet.next())
                        .as("Cart with id %s should exist in database", createdCartId)
                        .isTrue();
                    assertThat(resultSet.getString("id")).isEqualTo(createdCartId);
                }
            }
    }

    @Test
    @TmsLink("DB-CART-002")
    public void addItemToDb() throws Exception {
        // Arrange
        String productId = getSomeProductId();
        int productQuantity = 3;

        Response createResponse = cartApi.createCart();
        assertThat(createResponse.statusCode())
                .as("Create response is: %s", createResponse.asString())
                .isEqualTo(201);
        createdCartId = createResponse.jsonPath().getString("id");
        assertThat(createdCartId).isNotBlank();

        // Act
        Response addItemResponse = cartApi.addItem(createdCartId, productId, productQuantity);
        assertThat(addItemResponse.statusCode())
                .as("Add item response is: %s", addItemResponse.asString())
                .isEqualTo(200);

        assertThat(addItemResponse.jsonPath().getString("result"))
                .isEqualTo("item added or updated");

        // Assert
        try (Connection connection = DbClient.getConnection();
        PreparedStatement statement = connection.prepareStatement(SELECT_PRODUCTS_IN_CART_BY_ID)) {
            statement.setString(1, createdCartId);
            try (ResultSet resultSet = statement.executeQuery()) {
                assertThat(resultSet.next())
                        .as("Cart with id %s should exist in database", createdCartId)
                        .isTrue();

                assertThat(resultSet.getString("id")).isEqualTo(createdCartId);
                assertThat(resultSet.getString("product_id")).isEqualTo(productId);
                assertThat(resultSet.getInt("quantity")).isEqualTo(productQuantity);
            }
        }
    }

    @Test
    @TmsLink("DB-CART-003")
    public void addCoupleItemsToCart() throws Exception {
        // Arrange: create list of two products id that will add to created cart
        List<String> allProducts = getAllProductsId();
        assertThat(allProducts.size()).isGreaterThanOrEqualTo(2);
        List<String> productsIdSlice = allProducts.subList(0, 2);
        int productQuantity = 3;

        Response createResponse = cartApi.createCart();
        assertThat(createResponse.statusCode())
                .as("Create response is: %s", createResponse.asString())
                .isEqualTo(201);
        createdCartId = createResponse.jsonPath().getString("id");
        assertThat(createdCartId).isNotBlank();

        // Act: add two products to cart. First item quantity is 3, second is 2
        for (int i = 0; i < productsIdSlice.size(); ++i) {
            Response addItemResponse = cartApi.addItem(createdCartId, productsIdSlice.get(i), productQuantity - i);
            assertThat(addItemResponse.statusCode())
                    .as("Add item response is: %s", addItemResponse.asString())
                    .isEqualTo(200);

            assertThat(addItemResponse.jsonPath().getString("result"))
                    .isEqualTo("item added or updated");
        }

        // Assert
        Map<String, Integer> selectFromDbResult = new HashMap<>();
        try (Connection connection = DbClient.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_PRODUCTS_IN_CART_BY_ID)) {
            statement.setString(1, createdCartId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    assertThat(resultSet.getString("id")).isEqualTo(createdCartId);
                    selectFromDbResult.put(
                            resultSet.getString("product_id"),
                            resultSet.getInt("quantity"));
                }
            }
        }

        assertThat(selectFromDbResult.keySet())
                .as("Cart should contain all added products")
                .containsExactlyInAnyOrderElementsOf(productsIdSlice);

        assertThat(selectFromDbResult)
                .containsEntry(productsIdSlice.get(0), productQuantity)
                .containsEntry(productsIdSlice.get(1), productQuantity - 1);
    }

    @Test
    @TmsLink("DB-CART-004")
    public void updateProductQuantityInCart() throws Exception {
        // Act
        String productId = getSomeProductId();
        int oldQuantity = 5;
        int newQuantity = 2;
        createdCartId =  createCartWithItem(productId, oldQuantity);

        // Act
        Response updateResponse = cartApi.updateQuantity(createdCartId, productId, newQuantity);

        assertThat(updateResponse.statusCode())
                .as("Update quantity response is: %s", updateResponse.asString())
                .isEqualTo(200);

        assertThat(updateResponse.jsonPath().getString("result")).isEqualTo("item added or updated");

        // Assert
        try (Connection connection = DbClient.getConnection();
        PreparedStatement statement = connection.prepareStatement(SELECT_PRODUCTS_IN_CART_BY_ID)) {
            statement.setString(1, createdCartId);
            try (ResultSet resultSet = statement.executeQuery()) {
                assertThat(resultSet.next())
                        .as("Cart with id %s should exist in database", createdCartId)
                        .isTrue();
                assertThat(resultSet.getString("product_id")).isEqualTo(productId);
                assertThat(resultSet.getInt("quantity")).isEqualTo(newQuantity);
            }
        }
    }

    @Test
    @TmsLink("DB-CART-005")
    public void deleteProductFromCart() throws Exception {
        // Arrange
        String productId = getSomeProductId();
        createdCartId = createCartWithItem(productId, 1);

        // Act
        Response deleteResponse = cartApi.deleteItem(createdCartId, productId);
        assertThat(deleteResponse.statusCode())
                .as("Delete response is: %s", deleteResponse.asString())
                .isEqualTo(204);

        // Assert
        try (Connection connection = DbClient.getConnection();
        PreparedStatement statement = connection.prepareStatement(SELECT_PRODUCTS_IN_CART_BY_ID)) {
            statement.setString(1, createdCartId);
            try (ResultSet resultSet = statement.executeQuery()) {
                assertThat(resultSet.next())
                        .as("Cart shouldn't contain product with id %s", productId)
                        .isFalse();
            }
        }

        try (Connection connection = DbClient.getConnection();
        PreparedStatement statement = connection.prepareStatement(SELECT_CART_BY_ID)) {
            statement.setString(1, createdCartId);
            try (ResultSet resultSet = statement.executeQuery()) {
                assertThat(resultSet.next())
                        .as("Cart with id %s should exist in database", createdCartId)
                        .isTrue();
                assertThat(resultSet.getString("id")).isEqualTo(createdCartId);
            }
        }

    }

    @Test
    @TmsLink("DB-CART-006")
    public void addSameItemToCartIncreasesItsQuantity() throws Exception {
        // Arrange
        String productId = getSomeProductId();
        Response createResponse = cartApi.createCart();

        assertThat(createResponse.statusCode())
                .as("Create response is: %s", createResponse.asString())
                .isEqualTo(201);

        createdCartId = createResponse.jsonPath().getString("id");
        assertThat(createdCartId).isNotBlank();

        // Act: add one, two and three items to cart
        int counter = 0;
        for (int i = 1; i <= 3; ++i) {
            counter += i;
            Response addItemResponse = cartApi.addItem(createdCartId, productId, i);
            assertThat(addItemResponse.statusCode())
                    .as("Add item response is: %s", addItemResponse.asString())
                    .isEqualTo(200);
            assertThat(addItemResponse.jsonPath().getString("result"))
                    .isEqualTo("item added or updated");
        }

        //Assert
        try (Connection connection = DbClient.getConnection();
        PreparedStatement statement = connection.prepareStatement(SELECT_PRODUCTS_IN_CART_BY_ID)) {
            statement.setString(1, createdCartId);
            try(ResultSet resultSet = statement.executeQuery()) {
                assertThat(resultSet.next())
                        .as("Product with id %s should exist in cart", productId)
                        .isTrue();
                assertThat(resultSet.getInt("quantity")).isEqualTo(counter);
                assertThat(resultSet.getString("product_id")).isEqualTo(productId);
                assertThat(resultSet.getString("id")).isEqualTo(createdCartId);
                assertThat(resultSet.next()).isFalse();
            }
        }
    }

    @Test
    @TmsLink("DB-CART-007")
    public void deleteOneOfTwoItemsInCartRemovesOnlyOne() throws Exception {
        // Arrange: create list of two products id that will add to created cart
        List<String> allProducts = getAllProductsId();
        assertThat(allProducts.size()).isGreaterThanOrEqualTo(2);
        List<String> productsIdSlice = allProducts.subList(0, 2);
        int productQuantity = 3;

        Response createResponse = cartApi.createCart();
        assertThat(createResponse.statusCode())
                .as("Create response is: %s", createResponse.asString())
                .isEqualTo(201);
        createdCartId = createResponse.jsonPath().getString("id");
        assertThat(createdCartId).isNotBlank();

        // Add two products to cart. First item quantity is 3, second is 2
        for (int i = 0; i < productsIdSlice.size(); ++i) {
            Response addItemResponse = cartApi.addItem(createdCartId, productsIdSlice.get(i), productQuantity - i);
            assertThat(addItemResponse.statusCode())
                    .as("Add item response is: %s", addItemResponse.asString())
                    .isEqualTo(200);

            assertThat(addItemResponse.jsonPath().getString("result"))
                    .isEqualTo("item added or updated");
        }

        // Act
        Response deleteResponse = cartApi.deleteItem(createdCartId, productsIdSlice.getFirst());
        assertThat(deleteResponse.statusCode())
                .as("Delete response is: %s", deleteResponse.asString())
                .isEqualTo(204);

        // Assert
        Map<String, Integer> result = new HashMap<>();
        try (Connection connection = DbClient.getConnection();
        PreparedStatement statement = connection.prepareStatement(SELECT_PRODUCTS_IN_CART_BY_ID)) {
            statement.setString(1, createdCartId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    result.put(resultSet.getString("product_id"), resultSet.getInt("quantity"));
                }
            }
        }

        assertThat(result).containsOnlyKeys(productsIdSlice.getLast());
        assertThat(result.get(productsIdSlice.getLast())).isEqualTo(2);
        assertThat(result.keySet()).doesNotContain(productsIdSlice.getFirst());
    }

    @Test
    @TmsLink("DB-CART-008")
    public void deleteCartWithItemsRemovesCartFromDb() throws Exception {
        // Arrange
        createdCartId = createCartWithItem(getSomeProductId(), 2);

        // Act
        Response deleteResponse = cartApi.deleteCart(createdCartId);
        assertThat(deleteResponse.statusCode())
                .as("Delete response is: %s", deleteResponse.asString())
                .isEqualTo(204);

        // Assert
        try (Connection connection = DbClient.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_CART_BY_ID)) {
            statement.setString(1, createdCartId);
            try (ResultSet resultSet = statement.executeQuery()) {
                assertThat(resultSet.next())
                        .as("Cart with id %s shouldn`t exist in database", createdCartId)
                        .isFalse();
            }
        }

        try (Connection connection = DbClient.getConnection();
        PreparedStatement statement = connection.prepareStatement(SELECT_PRODUCTS_IN_CART_BY_ID)) {
            statement.setString(1, createdCartId);
            try (ResultSet resultSet = statement.executeQuery()) {
                assertThat(resultSet.next()).isFalse();
            }
        }
        createdCartId = null;
    }

    //endregion

    //region Negative tests
    @Test
    @TmsLink("DB-CART-009")
    public void addItemWithZeroQuantityDoesntCreateDbEntry() throws Exception {
        // Arrange
        String productId = getSomeProductId();
        Response createResponse = cartApi.createCart();
        assertThat(createResponse.statusCode())
                .as("Create response is: %s", createResponse.asString())
                .isEqualTo(201);
        createdCartId = createResponse.jsonPath().getString("id");
        assertThat(createdCartId).isNotBlank();

        // Act
        Response addResponse = cartApi.addItem(createdCartId, productId, 0);
        assertThat(addResponse.statusCode()).isEqualTo(422);

        // Assert
        try (Connection connection = DbClient.getConnection();
        PreparedStatement statement = connection.prepareStatement(SELECT_PRODUCTS_IN_CART_BY_ID)) {
            statement.setString(1, createdCartId);
            try (ResultSet resultSet = statement.executeQuery()) {
                assertThat(resultSet.next()).isFalse();
            }
        }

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

    private List<String> getAllProductsId() {
        Response products = api()
                .get("/products");

        assertThat(products.statusCode())
                .as("Get products response is: %s", products.asString())
                .isEqualTo(200);

        assertThat(products.jsonPath().getList("data")).isNotEmpty();
        assertThat(products.jsonPath().getList("data.id").getFirst().toString()).isNotBlank();

        return products.jsonPath().getList("data.id");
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

    @BeforeMethod
    public void resetCartIdValue() {
        createdCartId = null;
    }

    @AfterMethod(alwaysRun = true)
    public void deleteCreatedCart() throws Exception {
        if (createdCartId == null || createdCartId.isBlank()) {
            return;
        }

        try (Connection connection = DbClient.getConnection()) {
             try (PreparedStatement deleteItems = connection.prepareStatement(
                     "DELETE FROM cart_items WHERE cart_id = ?");
             PreparedStatement deleteCart = connection.prepareStatement(
                     "DELETE FROM carts WHERE id = ?")) {
                 deleteItems.setString(1, createdCartId);
                 deleteItems.executeUpdate();
                 deleteCart.setString(1, createdCartId);
                 deleteCart.executeUpdate();
             }
        }
    }
}
