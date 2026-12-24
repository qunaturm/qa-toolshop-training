package qa.toolshop.api;

import io.restassured.specification.RequestSpecification;
import io.restassured.response.Response;

import java.util.Locale;
import java.util.function.Supplier;

public final class ProductApi {
    private final Supplier<RequestSpecification> requestSpecificationSupplier;

    public ProductApi(Supplier<RequestSpecification> requestSpecificationSupplier) {
        this.requestSpecificationSupplier = requestSpecificationSupplier;
    }

    public Response getProducts() {
        return requestSpecificationSupplier.get()
                .get("/products");
    }

    public Response getProductById(String id) {
        return requestSpecificationSupplier.get()
                .pathParam("productId", id)
                .get("/products/{productId}");
    }

    public Response filterProductsByBrand(String brandId) {
        return requestSpecificationSupplier.get()
                .param("by_brand", brandId)
                .get("/products");
    }

    public Response filterProductsByCategory(String categoryId) {
        return requestSpecificationSupplier.get()
                .param("by_category", categoryId)
                .get("/products");
    }

    public Response sortProductsByPriceAsc() {
        return requestSpecificationSupplier.get()
                .param("sort", "price,asc")
                .get("/products");
    }

    public Response sortProductsByPriceDesc() {
        return requestSpecificationSupplier.get()
                .param("sort", "price,desc")
                .get("/products");
    }

    public Response sortProductsByNameAsc() {
        return requestSpecificationSupplier.get()
                .param("sort", "name,asc")
                .get("/products");
    }

    public Response sortProductsByNameDesc() {
        return requestSpecificationSupplier.get()
                .param("sort", "name,desc")
                .get("/products");
    }

    public Response filterProductsByPrice(double minPrice, double maxPrice) {
        String betweenStr = String.format(
                Locale.ROOT,
                "price,%.2f,%.2f",
                minPrice,
                maxPrice
        );
        return requestSpecificationSupplier.get()
                .param("between", betweenStr)
                .get("/products");
    }

    public Response filterProductsByRent(boolean isRental) {
        return requestSpecificationSupplier.get()
                .param("is_rental", isRental)
                .get("/products");
    }

}
