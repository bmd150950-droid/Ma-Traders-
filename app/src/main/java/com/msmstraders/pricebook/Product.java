
package com.msmstraders.pricebook;

public class Product {
    public int id;
    public String name;
    public String brand;
    public String size;
    public String unit;
    public double price;

    public Product(int id, String name, String brand,
                   String size, String unit, double price) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.size = size;
        this.unit = unit;
        this.price = price;
    }
}
