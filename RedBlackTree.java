/**
 * RedBlackTree implementation extending BSTRotation.
 * Supports insertion of elements while maintaining Red-Black Tree properties.
 * Ensures logarithmic time complexity for insert and search by balancing
 * the tree via rotations and recoloring when needed.
 *
 * @param <T> generic type that must be Comparable
 */

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RedBlackTree<T extends Comparable<T>> extends BSTRotation<T> {

/**
 * No-args constructor for RedBlackTree.
 */
  public RedBlackTree(){
    super();
  }

  /**
   * Checks if a new red node in the RedBlackTree violates RBT properties like 
   * having a red parent and also if root node is not black. If it satisfies these cases, then the method
   * ends without making any changes to the tree. If a property violation is observed, then
   * the method repairs this violation and any additional red property violations
   * that are generated as a result of the applied repair operation.
   * Using this method might cause nodes with a value equal to the value of one of
   * their ancestors to appear within the left and the right subtree of that ancestor,
   * even if the original insertion procedure consistently inserts such nodes into only
   * the left or the right subtree. But it will preserve the ordering of nodes within
   * the tree.
   * @param newNode a newly inserted red node, or a node turned red by previous repair
   */
  protected void ensureRedProperty(RedBlackNode<T> newNode) {
     if(newNode == null || newNode == this.root){
      return; // root or null nodes do not violate red property
     }
     RedBlackNode<T> parent = newNode.getParent();
     // if parent is black, no violation
     if (parent == null || parent.isBlackNode()) {
        return;  
    }
    // Case: red parent detected (violation)
    if(newNode != this.root && !parent.isBlackNode()) {
        RedBlackNode<T> grandParent = parent.getParent();
        if(grandParent == null){
          // no grandparent means no further violation
          return;
         }
        // Identify aunt (sibling of parent)
        RedBlackNode<T> aunt = (grandParent.getLeft() == parent) ? grandParent.getRight() :
        grandParent.getLeft();
        // Case 1: Aunt is red → recolor parent, aunt, and grandparent
        if(aunt != null && !aunt.isBlackNode()) {
            // recoloring
         aunt.flipColor();
         parent.flipColor();
         grandParent.flipColor();
         // recurse upwards
         ensureRedProperty(grandParent);
        }
        // Case 2: Aunt is black or null → rotations required
        else if(grandParent.getLeft() == parent) { // parent is left child
            // Left-Right case: rotate left around parent
          if(parent.getRight() == newNode) {
        super.rotate(newNode,parent);
        // adjust reference for next step
        parent = newNode;
        }
        // Left-Left case: recolour and rotate right around grandparent
        parent.flipColor();
        grandParent.flipColor();
        super.rotate(parent,grandParent);
        }
        else if(!(grandParent.getLeft() == parent)) {// parent is right child
            // Right-Left case: rotate right around parent
          if(parent.getLeft() == newNode) {
        super.rotate(newNode,parent);
        // adjust reference for next step
        parent = newNode;
       }
         // Right-Right case: rotate left around grandparent
         parent.flipColor();
         grandParent.flipColor();
         super.rotate(parent,grandParent);
        }
    }
  }

  /**
   * Inserts a new element into the Red-Black Tree.
   * Newly inserted nodes are red by default.
   * After insertion, repairs violations using ensureRedProperty
   * and ensures that the root is black.
   *
   * @param data the value to insert
   * @throws NullPointerException if data is null
   */
  @Override
  public void insert(T data) throws NullPointerException{
  // if data is null then it will throw null pointer exception  
  if (data == null)
      throw new NullPointerException("data cannot be null");
    
    // Create new node (red by default)
    RedBlackNode<T> newNode = new RedBlackNode<>(data);
    if (root == null) { // if there is no elements present in the tree
    // First node becomes root    
    root = newNode;
    }
    else{
      // Standard BST insertion
      super.insertHelper(newNode, root);
      // Fix potential red property violation
      ensureRedProperty(newNode);
    }
    // Root should always be black
    ((RedBlackNode<T>)this.root).isBlackNode = true; // set root node to black
 }

/* ========================================================
     JUnit Tests
     ======================================================== */
/**
 * Case 1: Insert a single node (12).
 * 
 * Expectation:
 * - Root must always be black.
 *
 * Final tree:
 *    12.b
 */
@Test
public void testInsertRootOnly() {
    RedBlackTree<Integer> t = new RedBlackTree<>();
    // Insert the first node (12).
    // Node is red by default but recolored black since it's the root.
    t.insert(12);
    // Access root for validation
    RedBlackNode<Integer> root = (RedBlackNode<Integer>) t.root;
    // Root should hold the value 12
    assertEquals(12, root.getData());
    // Root must always be black in a Red-Black Tree
    assertTrue(root.isBlackNode);
    // Verify tree structure: single black node [12.b]
    assertEquals("[ 12.b ]", root.toLevelOrderString());
}

 /**
  * Case 2: Insert 12, then 9, then 16.
  *
  * Steps:
  *  - Insert 12 (root → black).
  *  - Insert 9 (red, left child).
  *  - Insert 16 (red, right child).
  *
  * Since the root is black and both children are red, no rotations are needed.
  *
  * Final tree:
  *        12.b
  *       /    \
  *    9.r     16.r
  */
@Test
public void testInsertBalanced() {
    RedBlackTree<Integer> t = new RedBlackTree<>();
    // Root insertion
    t.insert(12); 
    // Insert 9 (goes to left of 12)
    t.insert(9); 
    // Insert 16 (goes to right of 12)
    t.insert(16);
    RedBlackNode<Integer> root = (RedBlackNode<Integer>) t.root;
    // Root should still be 12
    assertEquals(12, root.getData());
    // Root remains black
    assertTrue(root.isBlackNode);
    // Expected: root (12.b), left child (9.r), right child (16.r)
    assertEquals("[ 12.b, 9.r, 16.r ]", root.toLevelOrderString());
}

/**
 * Case 3: Insert 12, 9, 16, then 6.
 *
 * Steps:
 *  - 12 becomes root (black).
 *  - 9 (red, left child), 16 (red, right child).
 *  - Insert 6 under 9 (red).
 * 
 * Now parent (9) and aunt (16) are both red → recoloring occurs.
 * Recolor 9 and 16 black, grandparent 12 red. Root corrected to black.
 *
 * Final tree:
 *         12.b
 *       /      \
 *    9.b       16.b
 *   /
 *  6.r
 *
 */
@Test
public void testInsertRecolor() {
    RedBlackTree<Integer> t = new RedBlackTree<>();
    // root
    t.insert(12);
    // left child 
    t.insert(9); 
    // right child
    t.insert(16); 
    // left child of 9 → recolor case
    t.insert(6);  
    RedBlackNode<Integer> root = (RedBlackNode<Integer>) t.root;
    // Root should still be 12
    assertEquals(12, root.getData());
    // Root recolored back to black
    assertTrue(root.isBlackNode);
    // Verify recoloring result in tree structure
    assertEquals("[ 12.b, 9.b, 16.b, 6.r ]", root.toLevelOrderString());
}

/**
 * Case 4: Insert 12, 9, 16, 6, 3 → Left-Left (LL) rotation.
 *
 * Steps:
 *  - Insert 12, 9, 16, 6 (balanced after recolor).
 *  - Insert 3 under 6 → parent (6) and new node (3) are red, violation.
 *  - Aunt is null/black → LL rotation around grandparent 9 and 12.
 *
 * Final tree:
 *         12.b
 *       /      \
 *    6.b       16.b
 *   /   \
 * 3.r   9.r
 *
 */
@Test
public void testInsertLeftAlignedRotation() {
     RedBlackTree<Integer> t = new RedBlackTree<>();
     // root
     t.insert(12);
     // left child 
     t.insert(9);
     // right child
     t.insert(16); 
     // left child of 9
     t.insert(6);
     // left child of 6 -> LL rotation triggered
     t.insert(3);  

     RedBlackNode<Integer> root = (RedBlackNode<Integer>) t.root;

     // Root still 12 after rotation
     assertEquals(12, root.getData());

     // Root remains black
     assertTrue(root.isBlackNode);

    // Expected: root (12.b), left child (6.b), right child (16.b), 3.r and 9.r
    assertEquals("[ 12.b, 6.b, 16.b, 3.r, 9.r ]", root.toLevelOrderString());    
}

/**
 * Case 5: Insert 12, 9, 16, 20, 25 → Right-Right (RR) rotation.
 *
 * Steps:
 *  - Insert 12, 9, 16 (balanced).
 *  - Insert 20 under 16, then 25 under 20.
 *  - Parent (20) and new node (25) are red, aunt is black.
 *  - RR rotation around grandparent 16 and 12.
 *
 * Final tree:
 *         12.b
 *       /      \
 *    9.b       20.b
 *            /     \
 *         16.r     25.r
 *
 */
@Test
public void testInsertRightAlignedRotation() {
    RedBlackTree<Integer> t = new RedBlackTree<>();
    // root
    t.insert(12);
    // left child
    t.insert(9);
    // right child
    t.insert(16);
    // right child of 16
    t.insert(20);
    // right child of 20 → RR rotation triggered
    t.insert(25);
    RedBlackNode<Integer> root = (RedBlackNode<Integer>) t.root;
    // Root still 12
    assertEquals(12, root.getData());
    // Root remains black
    assertTrue(root.isBlackNode);
    // Expected: root (12.b), left child (9.b), right child (20.b),
    // with children 16.r and 25.r
    assertEquals("[ 12.b, 9.b, 20.b, 16.r, 25.r ]", root.toLevelOrderString());
}

/**
 * Case 6: Insert 12, 9, 16, 6, 8 → Left-Right (LR) rotation.
 *
 * Steps:
 *  - Insert 12, 9, 16, 6.
 *  - Insert 8 as right child of 6.
 *  - Parent (6) is red, aunt is black → LR case.
 *  - Perform left rotation around 6, then right rotation around 9.
 *
 * Final tree:
 *         12.b
 *       /      \
 *    8.b       16.b
 *   /   \
 * 6.r   9.r
 *
 */
@Test
public void testInsertLeftRightRotation() {
    RedBlackTree<Integer> t = new RedBlackTree<>();
    // root
    t.insert(12);
    // left child
    t.insert(9);
    // right child
    t.insert(16);
    // left child of 9
    t.insert(6);
    // right child of 6 -> LR rotation triggered
    t.insert(8);
    RedBlackNode<Integer> root = (RedBlackNode<Integer>) t.root;
    // Root still 12
    assertEquals(12, root.getData());
    // Root remains black
    assertTrue(root.isBlackNode);
    // Expected: root (12.b), left child (8.b), right child (16.b),
    // with children 6.r and 9.r
    assertEquals("[ 12.b, 8.b, 16.b, 6.r, 9.r ]", root.toLevelOrderString());
}

/**
 * Case 7: Insert 12, 9, 16, 20, 18 → Right-Left (RL) rotation.
 *
 * Steps:
 *  - Insert 12, 9, 16, 20.
 *  - Insert 18 as left child of 20.
 *  - Parent (20) is red, aunt is black → RL case.
 *  - Perform right rotation around 20, then left rotation around 16.
 *
 * Final tree:
 *         12.b
 *       /      \
 *    9.b       18.b
 *             /    \
 *          16.r    20.r
 *
 */
@Test
public void testInsertRightLeftRotation() {
    RedBlackTree<Integer> t = new RedBlackTree<>();
    // root
    t.insert(12);
    // left child
    t.insert(9);
    // right child
    t.insert(16);
    // right child of 16
    t.insert(20);
    // left child of 20 → RL rotation triggered
    t.insert(18);
    RedBlackNode<Integer> root = (RedBlackNode<Integer>) t.root;
    // Root still 12
    assertEquals(12, root.getData());
    // Root remains black
    assertTrue(root.isBlackNode);
    // Expected: root (12.b), left child (9.b), right child (18.b),
    // with children 16.r and 20.r
    assertEquals("[ 12.b, 9.b, 18.b, 16.r, 20.r ]", root.toLevelOrderString());
}

/**
 * Quiz Case: Insert B into the given RBT structure (N-root example).
 *
 * Initial tree before inserting B:
 *
 *             N.b
 *           /     \
 *        G.r       T.b
 *       /   \     /   \
 *    D.b     I.b R.r   W.r
 *   /   \
 * C.r   F.r
 *
 * After inserting B and performing repairs:
 *
 *             G.b
 *           /     \
 *        D.r       N.r
 *       /   \     /   \
 *    C.b   F.b  I.b    T.b
 *   /                  /   \
 *  B.r               R.r   W.r
 *
 * Final expected level-order:
 * [ G.b, D.r, N.r, C.b, F.b, I.b, T.b, B.r, R.r, W.r ]
 */
@Test
public void testQuizCase_InsertB() {
    RedBlackTree<Character> t = new RedBlackTree<>();
    // Build initial tree from quiz figure
    for (char c : new char[]{'N','G','T','D','I','R','W','C','F'}) {
        t.insert(c);
    }
    // Now lets insert 'B'
    t.insert('B');
    RedBlackNode<Character> root = (RedBlackNode<Character>) t.root;
    // Root must be "G" after repair operations
    assertEquals('G', root.getData(), "Root must be G");
    // root must be black
    assertTrue(root.isBlackNode, "Root must be black");

    // Direct level-order comparison
    assertEquals(
        "[ G.b, D.r, N.r, C.b, F.b, I.b, T.b, B.r, R.r, W.r ]",
        root.toLevelOrderString(),
        "Level-order after inserting B must match expected"
    );
}


}



