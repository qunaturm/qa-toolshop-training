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
