/**
 * A generic Binary Search Tree (BST) implementation that stores elements in sorted order.
 * Provides insertion, search, size, clear methods
 * Duplicates are allowed and inserted into the left subtree.
 *
 * @param <T> - the type of elements stored in the BST (must be Comparable)
 */
public class BinarySearchTree<T extends Comparable<T>> implements SortedCollection<T> {
 // The root node of the tree and it remains null until the first insertion
   protected BinaryNode<T> root;
   /**
    * Constructs an empty binary search tree and also initializes root to null
    */
   public BinarySearchTree() {
       // tree starts empty
       this.root = null;
   }

/**
 * This method inserts a new value into the BST.
 * @param data the value to insert; must not be null
 * @throws NullPointerException if data is null
 */
@Override
public void insert(T data) throws NullPointerException {
   // null values are not allowed
   if(data == null) {
     throw new NullPointerException("Cannot insert null into BST");
    }
  // create a new node
    BinaryNode<T> newNode = new BinaryNode<>(data);
    if(this.root == null) {
     // if tree empty, new node becomes root
        this.root = newNode;
    }
    else {
     // otherwise, insert recursively
        insertHelper(newNode,this.root);
    }
}

/**
 * This method is recursive helper method for insertion
 * and Places the new node in the correct position based on BST ordering.
 * 
 * @param newNode the node to insert
 * @param subTree the subtree to insert under
 */
protected void insertHelper(BinaryNode<T> newNode, BinaryNode<T> subTree) {
    // null check, shouldn't happen
    if(subTree == null) {
        return;
    }
   // compare values
   int comparison = newNode.getData().compareTo(subTree.getData());
   // if newNode is <= subtree.data, go left
    if(comparison <= 0) {
        if(subTree.getLeft() == null) { // left spot is open
         // insert here
         subTree.setLeft(newNode);
         // link the parent
         newNode.setParent(subTree);
        }
        else {
         // keep going left
         insertHelper(newNode , subTree.getLeft());
        }
    }
    // otherwise, go right
    else {
        if(subTree.getRight() == null) { // right spot is open
         // insert here
         subTree.setRight(newNode);
         // link the parent
         newNode.setParent(subTree);
        }
        else {
         // keep going right
         insertHelper(newNode , subTree.getRight());
        }
    }
}

/**
 * This method returns true if the given value exists in the BST.
 * 
 * @param data value to search for; must not be null
 * @return true if value is found, false otherwise
 * @throws NullPointerException if data is null
 */
@Override
public boolean contains(Comparable<T> data) throws NullPointerException {
    // null search not allowed
    if(data == null) {
        throw new NullPointerException("Can't search for null in BST");
    }
    // start from root
    return containsHelper(this.root , data);
}

/**
 * This method is recursive helper for searching.
 * 
 * @param node subtree root to start search
 * @param data value to search for
 * @return true if found, false otherwise
 */
protected boolean containsHelper(BinaryNode<T> node , Comparable<T> data) {
    if(node == null) {
      // Not found in this branch
        return false;
    }
    // compare target with node value
    int comparison = data.compareTo(node.getData());
    if(comparison == 0) {
        // found match
        return true;
    }
    else if(comparison < 0){
        // search left side
        return containsHelper(node.getLeft(),data);
    }
    else {
        // search right side
        return containsHelper(node.getRight() , data);
    }
}

/**
 * This method returns the total number of nodes in the BST.
 * 
 * @return size of the tree
 */
@Override
public int size() {
    // count recursively
    return sizeHelper(this.root);
}

/**
 * This is helper function for size.
 * 
 * @param node subtree root
 * @return count of nodes in subtree
 */
private int sizeHelper(BinaryNode<T> node) {
    if(node == null) {
        // empty tree has zero nodes
        return 0;
    }
    // counting this node + left subtree + right subtree
    return 1 + sizeHelper(node.getLeft())+sizeHelper(node.getRight());
}

/**
 * This method checks if the BST is empty.
 * 
 * @return true if tree is empty, false otherwise
 */
@Override
public boolean isEmpty() {
    // true if root not set
    return this.root == null; // Tree is empty if root is null
}

/**
 * This method clears the tree by removing all nodes.
 */
@Override
public void clear() {
    // Just set root to null, garbage collector handles the rest
    this.root = null;
}

/**
 * Tests insertion, searching, and general functionality of the BST.
 * Validates:
 * - Empty tree behavior
 * - Single-node tree
 * - Multiple nodes insertion
 * - Duplicate insertion (duplicates go left)
 * - Null insertion throws exception
 * - Unbalanced tree structure
 * 
 * @return true if all checks pass, false otherwise
 */
public boolean test1() {
    try {
        // Empty Tree
        BinarySearchTree<Integer> bst = new BinarySearchTree<>();
        // Tree is empty: root = null
        boolean emptyCheck = bst.isEmpty() && bst.size() == 0;

        // Single Node
        bst.insert(10);
        // Shape:
        //    10
        boolean singleNodeLevel = bst.root.toLevelOrderString().equals("[ 10 ]");
        boolean singleNodeInorder = bst.root.toInOrderString().equals("[ 10 ]");
        boolean singleNodeCheck = bst.size() == 1 && bst.contains(10);

        // Multiple Nodes
        bst.insert(5);
        bst.insert(15);
        bst.insert(3);
        bst.insert(7);
        // Shape:
        //          10
        //        /    \
        //       5      15
        //      / \
        //     3   7
        String multiLevel = bst.root.toLevelOrderString(); // "[ 10, 5, 15, 3, 7 ]"
        String multiInorder = bst.root.toInOrderString();  // "[ 3, 5, 7, 10, 15 ]"
        boolean multiCheck = multiLevel.equals("[ 10, 5, 15, 3, 7 ]") &&
                             multiInorder.equals("[ 3, 5, 7, 10, 15 ]") &&
                             bst.size() == 5 &&
                             bst.contains(7) && bst.contains(15);
        //Adding Duplicates
        bst.insert(3); // duplicate goes left
        bst.insert(7); // duplicate goes left
        // Shape:
        //          10
        //        /    \
        //       5      15
        //      / \
        //     3   7
        //    /   /
        //   3   7
        String duplicateLevel = bst.root.toLevelOrderString(); // "[ 10, 5, 15, 3, 7, 3, 7 ]"
        String duplicateInorder = bst.root.toInOrderString();  // "[ 3, 3, 5, 7, 7, 10, 15 ]"
        boolean duplicateCheck = duplicateLevel.equals("[ 10, 5, 15, 3, 7, 3, 7 ]") &&
                                 duplicateInorder.equals("[ 3, 3, 5, 7, 7, 10, 15 ]") &&
                                 bst.size() == 7;

        // Null insertion (should throw exception)
        boolean nullCheck = false;
        try {
            bst.insert(null);
        } catch (NullPointerException e) {
         // expected behavior
            nullCheck = true; 
        }

        // -----------------------
        // 6. Unbalanced Tree
        // -----------------------
        BinarySearchTree<Integer> bst2 = new BinarySearchTree<>();
        bst2.insert(1);
        bst2.insert(2);
        bst2.insert(3);
        bst2.insert(4);
        // Shape (right skewed / unbalanced):
        // 1
        //  \
        //   2
        //    \
        //     3
        //      \
        //       4
        String unbalancedLevel = bst2.root.toLevelOrderString(); // "[ 1, 2, 3, 4 ]"
        String unbalancedInorder = bst2.root.toInOrderString();  // "[ 1, 2, 3, 4 ]"
        boolean unbalancedCheck = unbalancedLevel.equals("[ 1, 2, 3, 4 ]") &&
                                  unbalancedInorder.equals("[ 1, 2, 3, 4 ]") &&
                                  bst2.size() == 4;
        return emptyCheck &&
               singleNodeCheck && singleNodeLevel && singleNodeInorder &&
               multiCheck &&
               duplicateCheck &&
               nullCheck &&
               unbalancedCheck;

    } catch (Exception e) {
        return false;
    }
}

/**
 * Tests size-related functionality of the BST.
 * Validates:
 * - Size of empty tree
 * - Size after single-node insertion
 * - Size after multiple-node insertion
 * - Size after adding duplicates
 * - Size unchanged after null insertion
 * - Size after clearing tree
 * - Size of unbalanced (right-skewed) tree
 * 
 * @return true if all checks pass, false otherwise
 */
public boolean test2() {
    try {
        // Size check of Empty Tree
        BinarySearchTree<Integer> bst = new BinarySearchTree<>();
        // Tree is empty: root = null
        boolean emptySizeCheck = bst.size() == 0;

        // -----------------------
        // 2. Size check of Single Node
        // -----------------------
        bst.insert(10);
        // Shape:
        //    10
        boolean singleNodeSize = bst.size() == 1; // size = 1

        // Size check of Multiple Nodes
        bst.insert(5);
        bst.insert(15);
        bst.insert(3);
        bst.insert(7);
        // Shape:
        //          10
        //        /    \
        //       5      15
        //      / \
        //     3   7
        boolean multiNodeSize = bst.size() == 5; // size = 5

        // Size check after Adding Duplicates
        bst.insert(3); // duplicate
        bst.insert(7); // duplicate
        // Shape:
        //          10
        //        /    \
        //       5      15
        //      / \
        //     3   7
        //    /   /
        //   3   7
        boolean duplicateSize = bst.size() == 7; // size increases with duplicates

        // Size check of Null insertion (size should NOT change)
        int sizeBeforeNull = bst.size(); // size before attempting null insertion
        boolean nullCheck = false;
        try {
            // should throw NullPointerException
            bst.insert(null);
        } catch (NullPointerException e) {
            nullCheck = true; // expected
        }
        // size after attempting null insertion
        int sizeAfterNull = bst.size(); 
        boolean nullSizeUnchanged = (sizeBeforeNull == sizeAfterNull); 
        // This ensures that inserting null did not modify the tree

        // Clearing the Tree
        bst.clear();
        // After clearing:
        // Tree is empty: root = null
        boolean clearSize = bst.size() == 0; // size should be 0

        // Size check of Unbalanced Tree
        BinarySearchTree<Integer> bst2 = new BinarySearchTree<>();
        bst2.insert(1);
        bst2.insert(2);
        bst2.insert(3);
        bst2.insert(4);
        // Shape (right-skewed / unbalanced):
        // 1
        //  \
        //   2
        //    \
        //     3
        //      \
        //       4
        boolean unbalancedSize = bst2.size() == 4;

        return emptySizeCheck && singleNodeSize &&
               multiNodeSize &&
               duplicateSize &&
               nullCheck && nullSizeUnchanged && clearSize &&
               unbalancedSize;

    } catch (Exception e) {
        return false;
    }
}

/**
 * Tests the isEmpty() method of the BST.
 * Validates:
 * - Empty tree returns true
 * - Single-node tree returns false
 * - Multiple-node tree returns false
 * - Duplicate insertions do not change isEmpty() status
 * - Clearing the tree sets it to empty
 * - Unbalanced tree returns false for isEmpty()
 * 
 * @return true if all checks pass, false otherwise
 */
public boolean test3() {
    try {
        // Empty Tree
        BinarySearchTree<Integer> bst = new BinarySearchTree<>();
        boolean emptyCheck = bst.isEmpty(); // true when no nodes

        // Single Node
        bst.insert(10);
        boolean singleNodeCheck = !bst.isEmpty(); // should be false now

        // Multiple Nodes
        bst.insert(5);
        bst.insert(15);
        bst.insert(3);
        bst.insert(7);
        // still false
        boolean multiNodeCheck = !bst.isEmpty(); 
        // Adding Duplicates
        bst.insert(3); // duplicate
        bst.insert(7); // duplicate
        // should remain false
        boolean duplicateCheck = !bst.isEmpty(); 

        // Clearing the Tree
        bst.clear();
     // true after clearing
        boolean clearCheck = bst.isEmpty(); 

        // -----------------------
        // Unbalanced Tree (right-skewed)
        // -----------------------
        BinarySearchTree<Integer> bst2 = new BinarySearchTree<>();
        bst2.insert(1);
        bst2.insert(2);
        bst2.insert(3);
        bst2.insert(4);
        boolean unbalancedCheck = !bst2.isEmpty(); // should be false
        return emptyCheck && singleNodeCheck && multiNodeCheck &&
               duplicateCheck && clearCheck && unbalancedCheck;

    } 
    catch (Exception e) {
        return false;
    }
}

/**
 * Tests the structure of the BST using in-order and level-order strings.
 * Validates:
 * - Empty tree structure
 * - Single-node tree structure
 * - Multiple-node tree structure
 * - Unbalanced (right-skewed) tree structure
 * 
 * @return true if all checks pass, false otherwise
 */
public boolean test4() {
    try {
        BinarySearchTree<Integer> bst = new BinarySearchTree<>();
        // Empty tree
        boolean emptyInorder = bst.root == null || bst.root.toInOrderString().equals("[]");
        boolean emptyLevel = bst.root == null || bst.root.toLevelOrderString().equals("[]");

        // Single node
        bst.insert(10);
        // Shape:
        //    10
        
        // inorder: left->root->right
        boolean singleInorder = bst.root.toInOrderString().equals("[ 10 ]");     
        // level order: top-down
        boolean singleLevel = bst.root.toLevelOrderString().equals("[ 10 ]");     
        
        // Multiple nodes
        bst.insert(5);
        bst.insert(15);
        bst.insert(3);
        bst.insert(7);
        // Shape:
        //          10
        //        /    \
        //       5      15
        //      / \
        //     3   7
       // sorted order
        boolean multiInorder = bst.root.toInOrderString().equals("[ 3, 5, 7, 10, 15 ]");   
       // top-down level order
        boolean multiLevel = bst.root.toLevelOrderString().equals("[ 10, 5, 15, 3, 7 ]");     

        // Unbalanced tree (right skewed)
        BinarySearchTree<Integer> bst2 = new BinarySearchTree<>();
        bst2.insert(1);
        bst2.insert(2);
        bst2.insert(3);
        bst2.insert(4);
        // Shape:
        // 1
        //  \
        //   2
        //    \
        //     3
        //      \
        //       4
        boolean unbalancedInorder = bst2.root.toInOrderString().equals("[ 1, 2, 3, 4 ]");
        boolean unbalancedLevel = bst2.root.toLevelOrderString().equals("[ 1, 2, 3, 4 ]");
        
        return emptyInorder && emptyLevel &&
               singleInorder && singleLevel &&
               multiInorder && multiLevel &&
               unbalancedInorder && unbalancedLevel;

    } catch (Exception e) {
        return false;
    }
}

/**
 * Tests the contains() method of the BST.
 * Validates:
 * - Searching in an empty tree returns false
 * - Searching for single-node returns true
 * - Searching for multiple nodes returns correct results
 * - Searching for duplicates returns true
 * - Searching for null throws NullPointerException
 * - Searching in unbalanced tree returns correct results
 * 
 * @return true if all checks pass, false otherwise
 */
public boolean test5() {
    try {
        BinarySearchTree<Integer> bst = new BinarySearchTree<>();

        // Empty tree
        // Shape: root = null
        
     // searching in empty tree should return false
        boolean emptyCheck = !bst.contains(10); 

        // Single node
        bst.insert(10);
        // Shape:
        //    10
        
       // should be true
        boolean singleCheck1 = bst.contains(10);  
       // not in tree
        boolean singleCheck2 = !bst.contains(5);  

        // Multiple nodes
        bst.insert(5);
        bst.insert(15);
        bst.insert(3);
        bst.insert(7);
        // Shape:
        //          10
        //        /    \
        //       5      15
        //      / \
        //     3   7
        boolean multiCheck1 = bst.contains(3);   // true, left-most
        boolean multiCheck2 = bst.contains(7);   // true, right child of 5
        boolean multiCheck3 = bst.contains(15);  // true, right-most
        boolean multiCheck4 = !bst.contains(20); // false, not present

        // -----------------------
        // 4. Duplicates
        // -----------------------
        bst.insert(5);  // duplicate
        bst.insert(10); // duplicate
        // Shape:
        //          10
        //        /    \
        //       5      15
        //      / \ 
        //     5   7
        //    /
        //   3
        
        // true, duplicates exist
        boolean duplicateCheck1 = bst.contains(5);  
       // true, duplicates exist
        boolean duplicateCheck2 = bst.contains(10);  

        // Null search (should throw exception)
        boolean nullCheck = false;
        try {
            bst.contains(null);
        } catch (NullPointerException e) {
           // expected
            nullCheck = true; 
        }

        // Unbalanced tree (right-skewed)
        BinarySearchTree<Integer> bst2 = new BinarySearchTree<>();
        bst2.insert(1);
        bst2.insert(2);
        bst2.insert(3);
        bst2.insert(4);
        // Shape:
        // 1
        //  \
        //   2
        //    \
        //     3
        //      \
        //       4
        boolean unbalancedCheck1 = bst2.contains(1);
        boolean unbalancedCheck2 = bst2.contains(4);
        boolean unbalancedCheck3 = !bst2.contains(5);
        return emptyCheck &&
               singleCheck1 && singleCheck2 &&
               multiCheck1 && multiCheck2 && multiCheck3 && multiCheck4 &&
               duplicateCheck1 && duplicateCheck2 &&
               nullCheck &&
               unbalancedCheck1 && unbalancedCheck2 && unbalancedCheck3;

    } catch (Exception e) {
        return false;
    }
}


public static void main(String[] args) {
    BinarySearchTree<Integer> bst = new BinarySearchTree<>();
    System.out.println("Test1: " + (bst.test1() ? "PASS" : "FAIL"));
    System.out.println("Test2: " + (bst.test2() ? "PASS" : "FAIL"));
    System.out.println("Test3: " + (bst.test3() ? "PASS" : "FAIL"));
    System.out.println("Test4: " + (bst.test4() ? "PASS" : "FAIL"));
    System.out.println("Test5: " + (bst.test5() ? "PASS" : "FAIL"));
}
}
