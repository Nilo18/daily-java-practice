package org.example.practice.warehouse;

import java.util.Objects;

public class Product {
    private String name;
    private int quantity;
    private int totalSold;

    public Product(String name, int quantity) {
        this.name = name;
        this.quantity = quantity;
    }

    public Product(Product other) {
        this.name = other.name;
        this.quantity = other.quantity;
        this.totalSold = other.totalSold;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setStock(int stock) {
        this.quantity = stock;
    }

    public void decreaseStock(int amount) {
        quantity -= amount;
    }

    public int getTotalSold() {
        return totalSold;
    }

    public void increaseTotalSold(int amount) {
        totalSold += amount;
    }

    @Override
    public String toString() {
        return "Product{" +
                "name='" + name + '\'' +
                ", quantity=" + quantity +
                ", totalSold=" + totalSold +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(name, product.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
