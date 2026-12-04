package shop.exception;

public class ProductNotFoundException extends ShopException {
    public ProductNotFoundException(String id) {
        super("Product not found: " + id);
    }
}
