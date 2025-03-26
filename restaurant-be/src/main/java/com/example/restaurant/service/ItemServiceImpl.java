package com.example.restaurant.service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.restaurant.dao.AllergenDao;
import com.example.restaurant.dao.ItemDao;
import com.example.restaurant.model.allergen;
import com.example.restaurant.model.item;

@Service
public class ItemServiceImpl implements ItemService {

    @Autowired
    private ItemDao itemDao;

    @Autowired
    private AllergenDao allergenDao;

    @Override
    public String createItem(String itemName, double itemPrice, boolean Gluten, boolean Seafood, boolean Eggs,
            boolean Nuts, boolean Dairy) {

        if (itemDao.findItemByName(itemName).isPresent()) {
            return "An item with that name already exists";
        }

        item newItem = new item();

        newItem.setItemName(itemName);
        newItem.setItemPrice(itemPrice);

        Set<allergen> allergens = new HashSet<>();

        if (Gluten) {
            Optional<allergen> glutenAllergen = allergenDao.findByAllergenName("Gluten");
            glutenAllergen.ifPresent(allergens::add);
            glutenAllergen.get().getMyItems().add(newItem);
        }
        if (Seafood) {
            Optional<allergen> seafoodAllergen = allergenDao.findByAllergenName("Seafood");
            seafoodAllergen.ifPresent(allergens::add);
            seafoodAllergen.get().getMyItems().add(newItem);
        }
        if (Eggs) {
            Optional<allergen> eggsAllergen = allergenDao.findByAllergenName("Eggs");
            eggsAllergen.ifPresent(allergens::add);
            eggsAllergen.get().getMyItems().add(newItem);
        }
        if (Nuts) {
            Optional<allergen> nutsAllergen = allergenDao.findByAllergenName("Nuts");
            nutsAllergen.ifPresent(allergens::add);
            nutsAllergen.get().getMyItems().add(newItem);
        }
        if (Dairy) {
            Optional<allergen> dairyAllergen = allergenDao.findByAllergenName("Dairy");
            dairyAllergen.ifPresent(allergens::add);
            dairyAllergen.get().getMyItems().add(newItem);
        }

        newItem.setCurrentAllergen(allergens);

        itemDao.save(newItem);
        return "Item successfully added";

    }

    @Override
    public String deleteItem(Integer itemId) {

        Optional<item> optionalItem = itemDao.findById(itemId);

        if (optionalItem.isEmpty()) {
            return "Item not found.";
        }

        item itemToDelete = optionalItem.get();

        for(allergen a : itemToDelete.getCurrentAllergen()){
            a.getMyItems().remove(itemToDelete);
        }

        itemToDelete.getCurrentAllergen().clear();

        itemDao.save(itemToDelete);

        itemDao.delete(itemToDelete);

        return "Item deleted successfully";
    }

}
