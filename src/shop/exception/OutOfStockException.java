package shop.exception;

public class OutOfStockException extends ShopException {
    public OutOfStockException(String productName, int available, int requested) {
        super("Not enough stock for " + productName + ": available " + available + ", requested " + requested);
    }
}
