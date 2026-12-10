
package com.alexs.retail.model;


public class DistributionCentre extends Location {

    public DistributionCentre(String id, String name) {
        // super just means give these to the Location class and let that deal with it
        super(id, name);
    }

    @Override
    public String getLocationType() {

        return "Distribution Centre";
    }

    
    // this checks if the big warehouse can actualy send the stuff we want so first it looks
    // if we even have a record of the product then it checks if the product is availble and
    // then it checks if theres enough of it and if even one of them is a no then the whole
    // thing is a no
    public boolean canSupply(String productCode, int amount) {
        StockRecord stock_Recrd = getRecord(productCode);
        //System.out.println("record = " + stock_recrd);
        if (stock_Recrd == null) {
            return false;
        }


        return stock_Recrd != null
                && stock_Recrd.getProduct().isAvailable()
                && stock_Recrd.getQuantity() >=amount;

    }
}