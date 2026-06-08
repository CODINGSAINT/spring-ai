package com.codingsaint.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;


public class ShipmentTools {

    private static final Logger log = LoggerFactory.getLogger(ShipmentTools.class);

    @Tool(name = "trackShipment", description = "Track a package using its tracking number and get the current status and estimated delivery time.")
    public String trackShipment(

            @ToolParam(description = "Carrier Tracking number ,e.g. TRK-88291") String trackingNumber) {

        //Add your service call to the shipment tracking API here and return the result
        return "Shipment with tracking number " + trackingNumber + " is in transit and expected to be delivered in 3 days.";
    }

    @Tool(name = "addToCart", description = "Add a product to the shopping cart with the specified quantity.")
    public CartConfirmation addToCart(
            @ToolParam(description = "Product ID to add to cart") String productId,
            @ToolParam(description = "Quantity of the product to add") int quantity) {
        //Add your service call to add the product to the cart here and return the result
        return new CartConfirmation(productId, quantity, "Product added to cart successfully.");
    }

    @Tool(name = "getOrderHistory", description = "Get a user's order history by their user ID.")
    List<Order> getRecentOrders(ToolContext toolContext) {
        String userId = (String)toolContext.getContext().get("userId");
        log.info("Retrieving order history for user ID: {}", userId);
        //Add your service call to retrieve the user's order history here and return the result
        return List.of(
                new Order("ORD-12345", List.of("Product A", "Product B"), "2024-05-01"),
                new Order("ORD-67890", List.of("Product C"), "2024-06-15")
        );
    }
}
