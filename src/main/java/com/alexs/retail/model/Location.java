package com.alexs.retail.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public abstract class Location {

    private final String id;
    private final String name;

    // a map is like a big wall of lockers where the product code is the number on the locker
    // and the stock record is the thing inside so you dont have to open evry locker to find it
    private final Map<String, StockRecord> stock = new HashMap<>();

    protected Location(String id, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Location id cannot be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Location name cannot be blank");

        }
        this.id = id;
        this.name= name;
    }

    public abstract String getLocationType();

    public String getId() {
        return id;
    }
    // gives you the name
    public String getName() {
        return name;
    }


    public void addProduct(Product product, int initialQuantity, int minimumLevel) {
        Objects.requireNonNull(product, "Product cannot be null");
        // if its already in here we dont want to add it agian because it would wipe the old one
        // and then all the stock numbers would be gone and wed be in trouble
        if (stock.containsKey(product.getCode())) {
            throw new IllegalStateException(name + " already stocks " + product.getCode());
        }
        stock.put(product.getCode(), new StockRecord(product, initialQuantity, minimumLevel));
        //System.out.println("added " + product.getCode() + " size is now " + stock.size());
    }

    public boolean removeProduct(String productCode) {
        // remove gives you back the thing it removed so if it gives back nothing then there was
        // nothing there to remove in the first place and thats how we know if it worked
        return stock.remove(productCode) != null;
    }

    public boolean stocks(String productCode) {
        return stock.containsKey(productCode);
    }

    public int getQuantity(String productCode) {
        StockRecord stock_rec = stock.get(productCode);
        //return stock_rec.getQuantity();
        // that one crashed when the product wasnt there so now it just says 0
        return stock_rec == null ? 0 : stock_rec.getQuantity();
    }

    public void addStock(String productCode, int amount) {
        getRecordOrThrow(productCode).addStock(amount);
    }
    public void removeStock(String productCode, int amount) {
        getRecordOrThrow(productCode).removeStock( amount);
    }

    public Collection<StockRecord> getStockRecords() {
        // this is look but dont touch so other code can see the list but cant add or remove stuff
        return Collections.unmodifiableCollection(stock.values());
    }

    public List<StockRecord> getRecordsBelowMinimum() {
        List<StockRecord> low_stock_itms = new ArrayList<>();
        if (stock.size() == 0) {
            return low_stock_itms;
        }

        // go through every single record one by one and if its runing low chuck it in the list
        for (StockRecord rec : stock.values()) {
            if (rec.isBelowMinimum()) {
                low_stock_itms.add(rec);
            }

        }
        return low_stock_itms;
    }

    protected StockRecord getRecord(String productCode) {
        return stock.get(productCode);
    }

    private StockRecord getRecordOrThrow(String productCode) {
        StockRecord foundRecrd = stock.get(productCode);
        if (foundRecrd == null) {
            throw new IllegalArgumentException(name + " does not stock " + productCode);
        }


        return foundRecrd;
    }

    @Override
    public String toString() {
        return getLocationType() + " " + id + " - " + name;
    }
}