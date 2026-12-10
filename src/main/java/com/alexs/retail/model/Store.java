package com.alexs.retail.model;


public class Store extends Location {

    public Store(String id, String name) {
        super(id, name);

    }

    @Override
    public String getLocationType() {
        return "Store";
    }

    
    // this adds up everything the shop is missing so imagine walking round with a clipbord and
    // for every shelf you write down how many more you need and then at the end you add it
    // all up and thats the number you get
    public int getTotalShortfall() {
        int total_missing = 0;
        for (StockRecord item : getStockRecords()) {
            //System.out.println(item + " short by " + item.getShortfall());
            total_missing += item.getShortfall();
        }

        return  total_missing;
    }
}