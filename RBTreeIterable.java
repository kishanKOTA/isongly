import java.util.Iterator;
import java.util.Stack;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

/**
 * This class extends RedBlackTree into a tree that supports iterating over the values it
 * stores in sorted, ascending order.
 */
public class RBTreeIterable<T extends Comparable<T>>
        extends RedBlackTree<T> implements IterableSortedCollection<T> {

    // minimum for new iterators, null means no min
    private Comparable<T> iteratorMin = null;
    // maximum for new iterators, null means no max
    private Comparable<T> iteratorMax = null;
    /**
     * Allows setting the start (minimum) value of the iterator. When this method is called,
     * every iterator created after it will use the minimum set by this method until this method
     * is called again to set a new minimum value.
     *
     * @param min the minimum for iterators created for this tree, or null for no minimum
     */
    public void setIteratorMin(Comparable<T> min) {
        this.iteratorMin = min;
    }

    /**
     * Allows setting the stop (maximum) value of the iterator. When this method is called,
     * every iterator created after it will use the maximum set by this method until this method
     * is called again to set a new maximum value.
     *
     * @param max the maximum for iterators created for this tree, or null for no maximum
     */
    public void setIteratorMax(Comparable<T> max) {
       this.iteratorMax = max;
    }

    /**
     * Returns an iterator over the values stored in this tree. The iterator uses the
     * start (minimum) value set by a previous call to setIteratorMin, and the stop (maximum)
     * value set by a previous call to setIteratorMax. If setIteratorMin has not been called
     * before, or if it was called with a null argument, the iterator uses no minimum value
     * and starts with the lowest value that exists in the tree. If setIteratorMax has not been
     * called before, or if it was called with a null argument, the iterator uses no maximum
     * value and finishes with the highest value that exists in the tree.
     */
    public Iterator<T> iterator() {
        // Return the iterator
        return new TreeIterator<>(this.root, this.iteratorMin, this.iteratorMax);
    }

    /**
     * Nested class for Iterator objects created for this tree and returned by the iterator method.
     * This iterator follows an in-order traversal of the tree and returns the values in sorted,
     * ascending order.
     */
    protected static class TreeIterator<R extends Comparable<R>> implements Iterator<R> {

        // stores the minimum for the iterator
        Comparable<R> iterMin = null;
        // stores the maximum for the iterator
        Comparable<R> iterMax = null;
        // stores the stack that keeps track of the inorder traversal
        Stack<BinaryNode<R>> stack = null;

        /**
         * Constructor for a new iterator if the tree with root as its root node, and
         * min as the start (minimum) value (or null if no start value) and max as the
         * stop (maximum) value (or null if no stop value) of the new iterator.<br/>
         * Time complexity should be <b>O(log n)</b>
         *
         * @param root root node of the tree to traverse
         * @param min  the minimum value that the iterator will return
         * @param max  the maximum value that the iterator will return
         */
        public TreeIterator(BinaryNode<R> root, Comparable<R> min, Comparable<R> max) {
            this.iterMin = min;
            this.iterMax = max;
            this.stack = new Stack<>(); // Initialize a new stack
            updateStack(root);
        }

        /**
         * Helper method for initializing and updating the stack. This method both<br/>
         * - finds the next data value stored in the tree (or subtree) that is between
         * start(minimum) and stop(maximum) point (including start and stop points
         * themselves), and<br/>
         * - builds up the stack of ancestor nodes that contain values between
         * start(minimum) and stop(maximum) values (including start and stop values
         * themselves) so that those nodes can be visited in the future.
         *
         * @param node the root node of the subtree to process
         */
        private void updateStack(BinaryNode<R> node) {
            // Base case: if node is null
            if (node == null) {
                return;
            }
            // Store node data in variable
            R value = node.getData();

            // If a minimum and node < iterMin, we must skip left and go right
            if (iterMin != null && iterMin.compareTo(value) > 0) {
                updateStack(node.getRight());
                return;
            }
            // Skip nodes larger than the upper bound — only explore left subtree
           if (iterMax != null && iterMax.compareTo(value) < 0) {
               updateStack(node.getLeft());
               return;
           }
                // for node.value >= iterMin (or no min)
            stack.push(node);
            updateStack(node.getLeft());
        }

        /**
         * Returns true if the iterator has another value to return, and false otherwise.
         */
        public boolean hasNext() {
           while (!stack.isEmpty()) {
                R top = stack.peek().getData();
                if (iterMax != null && iterMax.compareTo(top) < 0) {
                    stack.pop(); // discard values > max
                    continue;
                }
                return true;
           }
           return false;
        }

        /**
         * Returns the next value of the iterator.<br/>
         * Amortized time complexity should be <b>O(1)</b><br/>
         * Worst case time complexity <b>O(log n)</b><br/>
         * <p><b>Do not</b> implement this method by linearly walking through the
         * entire tree from the smallest element until the start bound is reached.
         * That process should occur <b>only once</b> during construction of the
         * iterator object.</p>
         *
         * @throws NoSuchElementException if the iterator has no more values to return
         */
        public R next() {
              if (!hasNext()){
                throw new NoSuchElementException();
             }
            // Pop next node, left subtree is processed
            BinaryNode<R> node = stack.pop();
            R result = node.getData();

            // Don't change min, it must remain the same, remaining nodes > min
            updateStack(node.getRight());

            // Ensure max bound
            if (iterMax != null && iterMax.compareTo(result) < 0) {
                throw new NoSuchElementException();
            }
            return result;
        }
    }
    /**
     * iteratorTest 1 — Integers with duplicates; min-only bound.
     * Verifies ascending order, duplicates included, and that values < min are skipped.
     */
    @Test
    public void iteratorTest1() {
        RBTreeIterable<Integer> iterObject = new RBTreeIterable<>();
        // Inserting values with duplicates
        int[] values = {12, 5, 15, 5, 8, 10, 3, 18, 8};
        for (int v : values){
           iterObject.insert(v);
        }
        // Set min = 8 (inclusive) and leave max = null
        iterObject.setIteratorMin(8);
        iterObject.setIteratorMax(null);

        Iterator<Integer> iter = iterObject.iterator();
        // Sorted values: [3,5,5,8,8,10,12,15,18]
        // Values >= 8 → [8,8,10,12,15,18]
        // Expected: all values >= 8 in ascending order, with duplicates
        java.util.ArrayList<Integer> result = new java.util.ArrayList<>();
        while (iter.hasNext()){
           result.add(iter.next());
        }
        Assertions.assertEquals(
                java.util.List.of(8, 8, 10, 12, 15, 18),
                result,
                "Iterator should return values >= 8 in ascending order with duplicates"
        );
    }

    /**
     * iteratorTest2 — Strings without duplicates; max-only bound.
     * Verifies that iteration stops at max (inclusive) and order is ascending.
     */
    @Test
    public void iteratorTest2() {
        RBTreeIterable<String> iterObject = new RBTreeIterable<>();
        for (String s : new String[]{"pear", "apple", "mango", "cherry", "grape", "orange"}){
           iterObject.insert(s);
        }
        // min = null (no lower bound), max = "mango" (inclusive)
        iterObject.setIteratorMin(null);
        iterObject.setIteratorMax("mango");

        Iterator<String> iter = iterObject.iterator();
        java.util.ArrayList<String> result = new java.util.ArrayList<>();
        while (iter.hasNext()){
          result.add(iter.next());
       }
        // Sorted: apple, cherry, grape, mango, orange, pear → stop at mango
        Assertions.assertEquals(
                java.util.List.of("apple", "cherry", "grape", "mango"),
                result,
                "Iterator should include all <= \"mango\" in ascending order"
        );
    }

    /**
     * iteratorTest3 — Integers; both min and max set; includes duplicates inside/outside range.
     * Ensures inclusive bounds [min, max] and amortized traversal.
     */
    @Test
    public void iteratorTest3() {
        RBTreeIterable<Integer> iterObject = new RBTreeIterable<>();
        int[] values = {20, 9, 25, 4, 12, 11, 14, 10, 9, 18, 22, 24};
        for (int v : values){
           iterObject.insert(v);
        }
        // Choose [min,max] = [10, 20] inclusive
        iterObject.setIteratorMin(10);
        iterObject.setIteratorMax(20);

        Iterator<Integer> iter = iterObject.iterator();
        java.util.ArrayList<Integer> result = new java.util.ArrayList<>();
        while (iter.hasNext()){
            result.add(iter.next());
        }
        // Sorted input: [4,9,9,10,11,12,14,18,20,22,24,25]
        // Within [10,20]: [10,11,12,14,18,20]
        Assertions.assertEquals(
                java.util.List.of(10, 11, 12, 14, 18, 20),
                result,
                "Iterator should return all values within [10,20], duplicates included"
        );
    }

    /**
     * Tests the case where the iterator's minimum and maximum are the same value.
     * Only that single value should be returned by the iterator.
     */
    @Test
    public void iteratorTest4() {
         // Create a tree and insert a few integer values
         RBTreeIterable<Integer> t = new RBTreeIterable<>();
         for (int v : new int[]{5, 10, 15, 20}){
              // Insert each number into the tree
              t.insert(v);
         }
         // Set both minimum and maximum bounds to 10
        // Iterator should only include elements equal to 10
         t.setIteratorMin(10);
         t.setIteratorMax(10);
         // Create an iterator with the specified bounds
         Iterator<Integer> iter = t.iterator();
         // Store all values returned by the iterator
         java.util.ArrayList<Integer> result = new java.util.ArrayList<>();
        while (iter.hasNext()){
            // Collect next value
            result.add(iter.next());
        }
       // Check that only 10 was returned
       Assertions.assertEquals(
            java.util.List.of(10),
            result,
            "Iterator should return only the element equal to both min and max"
    );
}

     /**
      * iteratorTest5 — Strings with both min and max as null.
      * Verifies that iterator returns all values in ascending order with no filtering.
      */
     @Test
     public void iteratorTest5() {
           RBTreeIterable<String> t = new RBTreeIterable<>();

           // Insert unsorted string values
           String[] values = {"pear", "apple", "mango", "cherry", "grape", "banana", "kiwi"};
           for (String s : values){
                t.insert(s);
           }
           // Both min and max are null → should traverse the full tree
           t.setIteratorMin(null);
           t.setIteratorMax(null);

           Iterator<String> it = t.iterator();
           java.util.ArrayList<String> result = new java.util.ArrayList<>();
           while (it.hasNext()){
               result.add(it.next());
           }
           // Expected sorted lexicographical order (A → Z)
           Assertions.assertEquals(
            java.util.List.of("apple", "banana", "cherry", "grape", "kiwi", "mango", "pear"),
            result,
            "Iterator should return all strings in ascending (alphabetical) order when min and max are null"
    );
}


}
