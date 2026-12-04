package mindovermarket;

import java.util.ArrayList;  // resizable list
import java.util.Comparator; // an object that says which of two items comes first
import java.util.List;

// our own Merge Sort: split the list in half, sort each half, then merge them
public class MergeSorter {

    // returns a NEW sorted list, so the original order is never destroyed
    public static List<Transaction> sort(List<Transaction> input, Comparator<Transaction> order) {
        if (input.size() <= 1) {            // base case: 0 or 1 item is already sorted
            return new ArrayList<>(input);  // return a copy
        }
        int middle = input.size() / 2;      // find the halfway point
        List<Transaction> left = sort(input.subList(0, middle), order);             // sort first half
        List<Transaction> right = sort(input.subList(middle, input.size()), order); // sort second half
        return merge(left, right, order);   // combine the two sorted halves
    }

    // merge two already-sorted lists into one sorted list
    private static List<Transaction> merge(List<Transaction> left, List<Transaction> right,
                                           Comparator<Transaction> order) {
        List<Transaction> merged = new ArrayList<>(); // the combined result
        int i = 0; // position in the left list
        int j = 0; // position in the right list
        while (i < left.size() && j < right.size()) { // while both lists still have items
            // compare() <= 0 means the left item goes first (ties keep their order = "stable")
            if (order.compare(left.get(i), right.get(j)) <= 0) {
                merged.add(left.get(i)); // take from the left
                i++;                     // move forward in the left list
            } else {
                merged.add(right.get(j)); // take from the right
                j++;                      // move forward in the right list
            }
        }
        while (i < left.size()) {  // copy anything remaining on the left
            merged.add(left.get(i));
            i++;
        }
        while (j < right.size()) { // copy anything remaining on the right
            merged.add(right.get(j));
            j++;
        }
        return merged;             // this list is fully sorted
    }
}
