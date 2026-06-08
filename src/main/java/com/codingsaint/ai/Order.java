package com.codingsaint.ai;

import java.util.List;

public class Order {

    private String orderId;
    private List<String> products;
    private String orderDate;

    public Order(String orderId, List<String> products, String orderDate) {
        this.orderId = orderId;
        this.products = products;
        this.orderDate = orderDate;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public List<String> getProducts() {
        return products;
    }

    public void setProducts(List<String> products) {
        this.products = products;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }
}
