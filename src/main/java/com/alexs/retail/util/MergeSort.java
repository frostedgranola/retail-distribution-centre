

package com.alexs.retail.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class MergeSort {

    // nobody needs to make one of these you just use the sort method
    private MergeSort() {}
    public static <T> List<T> sort(List<T> items, Comparator<T> comparator) {
        Objects.requireNonNull(items, "Items cannot be null");
        Objects.requireNonNull(comparator, "Comparator cannot be null");

        //if (items.size() == 1) {
        // forgot about empty lists and it went crazy
        if (items.size() <= 1) {
            return new ArrayList<>(items);
        }


        int midle = items.size() / 2;
        
        List<T> left = sort(items.subList(0, midle), comparator);
        List<T> right = sort(items.subList(midle, items.size()), comparator);
        //System.out.println(left + " | " + right);

        return merge(left, right, comparator);
    }

    private static <T> List<T> merge(List<T> left, List<T> right, Comparator<T> comparator) {
        if (left.isEmpty()) {
            return right;
        }
        List<T> sorted = new ArrayList<>(left.size() + right.size());
        int i = 0;
        int j =0;

        //  then move that finger along one
        while (i < left.size() && j < right.size()) {
            if (comparator.compare(left.get(i), right.get(j)) <= 0) {
                sorted.add(left.get(i));
                i++;
            } else {
                sorted.add(right.get(j));
                j++;
            }

        }

        // one pile always runs out first so just chuck whatevers left of the other one on the end
        // and its allready in order so you dont need to check it
        while (i < left.size()) {
            sorted.add(left.get(i));
            i++;
        }
        while (j < right.size()) {
            sorted.add( right.get(j));
            j++;
        }
        return sorted;
    }
}