package qa.toolshop.api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;
import java.util.function.Supplier;

public final class CartApi {

    private final Supplier<RequestSpecification> requestSpecification;

    public CartApi(Supplier<RequestSpecification> requestSpecification)  {
        this.requestSpecification = requestSpecification;
    }

    public Response createCart() {
        return requestSpecification.get()
                .post("/carts");
    }

    public Response addItem(String cartId, String productId, int productQuantity) {
        return requestSpecification.get()
                .body(Map.of(
                        "product_id", productId,
                        "quantity", productQuantity
                ))
                .pathParam("id", cartId)
                .post("/carts/{id}");
    }

    public Response getCart(String cartId) {
        return requestSpecification.get()
                .pathParam("cartId", cartId)
                .get("/carts/{cartId}");
    }

    public Response updateQuantity(String cartId, String productId, int quantity) {
        return requestSpecification.get()
                .pathParam("cartId", cartId)
                .body(Map.of(
                        "product_id", productId,
                        "quantity", quantity
                ))
                .put("/carts/{cartId}/product/quantity");
    }

    public Response deleteItem(String cartId, String productId) {
        return requestSpecification.get()
                .pathParams(
                        "cartId", cartId,
                        "productId", productId
                )
                .delete("/carts/{cartId}/product/{productId}");
    }

    public Response deleteCart(String cartId) {
        return requestSpecification.get()
                .pathParams("cartId", cartId)
                .delete("/carts/{cartId}");
    }
}
