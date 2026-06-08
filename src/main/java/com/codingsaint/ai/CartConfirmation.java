package com.codingsaint.ai;

public class CartConfirmation {
        public CartConfirmation(String productId, int quantity, String message) {
            this.productId = productId;
            this.quantity = quantity;
            this.message = message;
        }

    private String productId;
    private int quantity;

    private String message;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
