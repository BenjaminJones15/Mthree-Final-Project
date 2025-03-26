package com.example.restaurant.service;

public interface ItemService {

    String createItem(String itemName, double itemPrice, boolean Gluten, boolean Seafood, boolean Eggs, boolean Nuts, boolean Dairy);

    String deleteItem(Integer itemId);
}
