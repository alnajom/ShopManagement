package shop.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Sale implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int saleNo;
    private final String customerName;
    private final String dateTime;
    private final List<CartItem> items;
    private final String paymentMethod;

    public Sale(int saleNo, String customerName, List<CartItem> items) { this(saleNo, customerName, items, "Cash"); }
    public Sale(int saleNo, String customerName, List<CartItem> items, String paymentMethod) {
        this(saleNo, customerName, items, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), paymentMethod);
    }
    public Sale(int saleNo, String customerName, List<CartItem> items, String dateTime, String paymentMethod) {
        this.saleNo=saleNo; this.customerName=customerName; this.items=new ArrayList<>(items);
        this.dateTime=dateTime; this.paymentMethod=paymentMethod == null ? "Cash" : paymentMethod;
    }
    public void addItem(CartItem item) { items.add(item); }


    public int getSaleNo() { return saleNo; }
    public String getCustomerName() { return customerName; }
    public String getDateTime() { return dateTime; }
    public String getPaymentMethod() { return paymentMethod == null ? "Cash" : paymentMethod; }
    public List<CartItem> getItems() { return items; }

    public double getTotal() {
        double sum = 0;
        for (CartItem item : items) sum += item.getTotal();
        return sum;
    }

    public String toReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("========== RECEIPT #").append(saleNo).append(" ==========\n");
        sb.append("Customer: ").append(customerName).append('\n');
        sb.append("Date:     ").append(dateTime).append("\n");
        sb.append("Payment:  ").append(getPaymentMethod()).append("\n\n");
        for (CartItem i : items) {
            sb.append(String.format("%-18s %3d x %8.2f = %9.2f%n",
                    i.getProductName(), i.getQuantity(), i.getUnitPrice(), i.getTotal()));
        }
        sb.append("-----------------------------------------\n");
        sb.append(String.format("TOTAL: %33.2f%n", getTotal()));
        sb.append("=========================================\n");
        return sb.toString();
    }
}
