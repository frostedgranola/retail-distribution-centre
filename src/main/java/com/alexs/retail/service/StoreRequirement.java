package com.alexs.retail.service;
import com.alexs.retail.model.Store;
public record StoreRequirement(Store store, int totalShortfall) {}