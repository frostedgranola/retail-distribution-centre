package com.alexs.retail.service;
import com.alexs.retail.model.Product;
public record ProductDemand(Product product, int totalRequested) {}