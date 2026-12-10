package com.alexs.retail.service;




import com.alexs.retail.model.Category;
import com.alexs.retail.model.DistributionCentre;
import com.alexs.retail.model.Location;
import com.alexs.retail.model.Product;
import com.alexs.retail.model.StockRecord;

import com.alexs.retail.model.Store;
import com.alexs.retail.util.MergeSort;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import java.util.Optional;
import java.util.Set;

public class InventoryManager {

    private final Map<String, Product> products = new HashMap<>();
    private final Map<String, Store> stores = new HashMap<>();
    private final Map<String, DistributionCentre> distributionCentres = new HashMap<>();
    // same products as the first one but sorted into piles so all the dairy is in one pile and all
    // the frozen is in another pile and then you dont have to dig through everything to find the milk
    private final Map<Category, Set<Product>> productsByCategory = new EnumMap<>(Category.class);

    public InventoryManager() {
        // make an empty pile for every catagory first otherwise theres nowhere to put anything
        for (Category category : Category.values()) {
            productsByCategory.put(category, new HashSet<>());
        }

    }

    public void addProduct(Product product) {
        Objects.requireNonNull(product, "Product cannot be null");
        if (products.containsKey(product.getCode())) {
            throw new IllegalStateException("Product " + product.getCode() + " already exists");
        }
        products.put(product.getCode(), product);
        productsByCategory.get(product.getCategory()).add(product);
    }

    public boolean removeProduct(String productCode) {
        Product removed = products.remove(productCode);
        if (removed == null) {
            return false;
        }
        // it lives in loads of places so we have to go round and take it out of all of them or
        // youd have a shop selling somthing that doesnt exist
        productsByCategory.get(removed.getCategory()).remove(removed);
        for (Store s : stores.values()) {
            s.removeProduct(productCode);
        }
        for (DistributionCentre dc : distributionCentres.values()) {
            dc.removeProduct(productCode);
        }


        return true;
    }

    public void addStore(Store store) {
        Objects.requireNonNull(store, "Store cannot be null");
        requireUnusedLocationId(store.getId());
        stores.put(store.getId(), store);
    }
    public boolean removeStore(String storeId) {
        return stores.remove(storeId) != null;
    }

    public void addDistributionCentre(DistributionCentre dc) {
        Objects.requireNonNull(dc, "Distribution centre cannot be null");
        requireUnusedLocationId(dc.getId());
        distributionCentres.put(dc.getId(), dc);
        //System.out.println("dcs: " + distributionCentres.size());
    }




    public boolean removeDistributionCentre(String dcId) {
        return distributionCentres.remove(dcId) != null;
    }

    public Optional<Store> findStore(String storeId) {
        return Optional.ofNullable(stores.get(storeId));


    }


    public Optional<DistributionCentre> findDistributionCentre(String dcId) {
        return Optional.ofNullable( distributionCentres.get(dcId));
    }




    public Collection<Store> getStores() {
        return Collections.unmodifiableCollection(stores.values());
    }

    public Collection<DistributionCentre> getDistributionCentres() {
        return Collections.unmodifiableCollection(distributionCentres.values());
    }

    public void stockProductAt(String locationId, String productCode,
            int initialQuantity, int minimumLevel) {
        Location loc = getLocationOrThrow(locationId);
        Product product = getProductOrThrow(productCode);

        loc.addProduct(product, initialQuantity, minimumLevel);
    }

    public void recordDelivery(String locationId, String productCode, int amount) {
        getLocationOrThrow(locationId).addStock(productCode, amount);
    }

    // only shops can sell things so this one doesnt look in the warehouses
    public void recordSale(String storeId, String productCode, int amount) {
        Store store = findStore(storeId)
             .orElseThrow(() -> new IllegalArgumentException("No store " + storeId));
        store.removeStock(productCode, amount);
    }

    public Optional<Product> findProductByCode(String code) {
        return Optional.ofNullable(products.get(code));
    }

    public List<Product> findProductsByCategory(Category category) {
        Objects.requireNonNull(category, "Category cannot be null");
        return new ArrayList<>(productsByCategory.get(category));
    }

    public List<Product> findProductsByName(String keyword) {
        // make everything small letters so MILK and Milk and milk all count as the same thing
        String serch_word = keyword.toLowerCase();
        List<Product> matches = new ArrayList<>();
        for (Product p : products.values()) {
            //if (p.getName().equals(keyword)) {
            // only worked if you typed the whole name exactly right
            if (p.getName().toLowerCase().contains(serch_word)) {
                matches.add(p);
            }
        }
        return matches;
    }


    public List<StockRecord> findLowStock(String locationId, int threshold) {
        Location location = getLocationOrThrow(locationId);
        List<StockRecord> low_ones = new ArrayList<>();
        for (StockRecord record : location.getStockRecords()) {
            if (record.getQuantity() <threshold) {
                low_ones.add(record);
            }
        }
        return low_ones;
    }

    public List<DistributionCentre> findDistributionCentresHolding(String productCode) {
        List<DistributionCentre> holding = new ArrayList<>();
        for (DistributionCentre dc : distributionCentres.values()) {
            if (dc != null && dc.getQuantity(productCode) > 0) {
                holding.add(dc);
            }

        }
        return holding;
    }

    public List<StoreRequirement> rankStoresByShortfall() {
        List<StoreRequirement> store_list = new ArrayList<>();
        for (Store store : stores.values()) {
            store_list.add(new StoreRequirement(store, store.getTotalShortfall()));
        }

        // this bit tells the sort who goes first and b is before a on purpose because we want the
        // biggest number at the top and if you swap them round it goes smallest first insted and
        // then if two shops are missing the same amount we just go by the id so its always the
        // same order every time
        return MergeSort.sort(store_list, (a, b) -> {
            int diff = Integer.compare(b.totalShortfall(), a.totalShortfall());
            if (diff != 0) {
                return diff;
            }
            return a.store().getId().compareTo(b.store().getId());
        });
    }

    private Location getLocationOrThrow(String locationId) {
        // look in the shops first and if its not there look in the warehouses and if its not there
        // either then it doesnt exist and we give up
        Location loc = stores.get(locationId);
        if (loc == null) {
            loc = distributionCentres.get(locationId);
        }
        if (loc == null) {
            throw new IllegalArgumentException("No location with id " + locationId);
        }
        return loc;
    }

    private Product getProductOrThrow(String productCode) {
        return findProductByCode(productCode)
                .orElseThrow(() -> new IllegalArgumentException("No product " + productCode));
    }

    private void requireUnusedLocationId(String id) {
        if (stores.containsKey(id) || distributionCentres.containsKey(id)) {
            throw new IllegalStateException("Location id " + id + " is already in use");
        }
    }

}