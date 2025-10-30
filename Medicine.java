// Medicine.java
public class Medicine {
    private String name;
    private double price; // price per unit
    private int quantity; // available stock

    public Medicine(String name, double price, int quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }

    public void setPrice(double price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public boolean reduceStock(int qty) {
        if (qty <= 0) return false;
        if (quantity >= qty) {
            quantity -= qty;
            return true;
        }
        return false;
    }

    public void increaseStock(int qty) {
        if (qty > 0) quantity += qty;
    }
}
