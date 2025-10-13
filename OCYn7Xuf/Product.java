package OCYn7Xuf;

import java.io.Serializable;

public class Product implements Serializable {
    private static final long serialVersionUID = 20231107;
    private int id, discount;
    private double price;
    private String name;

    public int getDiscount() {
        return discount;
    }

    public void setDiscount(int discount) {
        this.discount = discount;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return "Product [id=" + id + ", name=" + name + ", price=" + price + ", discount=" + discount + "]";
    }
}
