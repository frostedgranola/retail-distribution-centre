package com.alexs.retail.util;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MergeSortTest {

    private final Comparator<Integer> ascending = Comparator.naturalOrder();

    @Test
    void sortsUnorderedNumbers() {
        List<Integer> sorted_nums = MergeSort.sort(List.of(38, 27, 43, 3, 9, 82, 10), ascending);

        assertEquals(List.of(3, 9, 10, 27, 38, 43, 82), sorted_nums);
    }

    @Test
    void handlesEmptyAndSingleItemLists() {
        assertEquals(List.of(), MergeSort.sort(List.of(), ascending));
        assertEquals(List.of(7), MergeSort.sort(List.of(7), ascending));
    }


    @Test
    void handlesAlreadySortedAndReversedInput() {
        assertEquals(List.of(1, 2, 3, 4, 5), MergeSort.sort(List.of(1, 2, 3, 4, 5), ascending));
        assertEquals(List.of(1,2,3,4,5), MergeSort.sort(List.of(5, 4, 3, 2, 1), ascending));
    }

    @Test
    void keepsDuplicates() {
        assertEquals(List.of(1, 2, 2, 2, 3), MergeSort.sort(List.of(2, 3, 2, 1, 2), ascending));
    }

    @Test

    void isStableForEqualItems() {
        record Item(String name, int score) { }
        List<Item> itemList = List.of(
                new Item("a", 2), new Item("b", 1), new Item("c", 2), new Item("d", 1));

        List<Item> sorted = MergeSort.sort(itemList, Comparator.comparingInt(Item::score));

        // b and d both got 1 and b was infront of d at the start so b has to stay infront
        // same with a and c they both got 2 so nobody is allowed to push in the que
        assertEquals(List.of("b", "d", "a", "c"),
                sorted.stream().map(Item::name).toList());
    }

    @Test
    void doesNotModifyTheOriginalList() {
        List<Integer> orignal_list = new ArrayList<>(List.of(3, 1, 2));
        MergeSort.sort(orignal_list, ascending);

        assertEquals( List.of(3, 1, 2), orignal_list);
    }
}