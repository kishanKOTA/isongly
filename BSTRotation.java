/**
 * A BinarySearchTree extension that adds a rotate method.
 * Allows left or right rotations between a parent and its child
 * to restructure the tree without creating new nodes.
 *
 * @param <T> type of data stored in the tree
 */
public class BSTRotation<T extends Comparable<T>> extends BinarySearchTree<T> {   
    /**
     * No arguement constructor
     */
    public BSTRotation(){
        super();
    }
    /**
     * Rotates the given parent–child pair to maintain tree balance.
     * If the child is the left child of the parent, a right rotation is performed.
     * If the child is the right child of the parent, a left rotation is performed.
     * No new nodes are created; only existing links are updated.
     *
     * @param child  the node to move up
     * @param parent the node to move down
     * @throws NullPointerException if either node is null
     * @throws IllegalArgumentException if the child is not a direct child of the parent
     */
    protected void rotate(BinaryNode<T> child, BinaryNode<T> parent)
            throws NullPointerException, IllegalArgumentException {

        // child or parent should not be null                    
        if (child == null || parent == null) {
            throw new NullPointerException("Parent or Child can't be null");
        }

        // Check whether child is left or right of parent
        boolean isLeft = (parent.getLeft() == child);
        boolean isRight = (parent.getRight() == child);

        // checking that the given child is linked to the parent if not throw IllegalArgumentException
        if (!isLeft && !isRight) {
            throw new IllegalArgumentException("Nodes are not of parent-child relationship");
        }

        // Reference to grandparent node 
        BinaryNode<T> grand = parent.getParent();

        // Case of right rotation
        if (isLeft) {
            // store right subtree of child
            BinaryNode<T> rightChild = child.getRight(); 
            // move child’s right subtree to parent’s left
            parent.setLeft(rightChild);                  
            if (rightChild != null) {
             // update parent reference if subtree exists
                rightChild.setParent(parent);            
            }
            // parent becomes right child of node
            child.setRight(parent); 
            // update parent 
            parent.setParent(child);                     

            // Attach rotated subtree back to grandparent
            reAttachToGrandparent(grand, parent, child);

        } else { // Case of left rotation

            // store left subtree of child
            BinaryNode<T> leftChild = child.getLeft();   
            // move child’s left subtree to parent’s right
            parent.setRight(leftChild);                  
            if (leftChild != null) {
             // update parent reference if subtree exists
                leftChild.setParent(parent);             
            }
            // parent becomes left child of promoted node
            child.setLeft(parent);  
            // update parent reference
            parent.setParent(child);                     

            // Attach rotated subtree back to grandparent
            reAttachToGrandparent(grand, parent, child);
        }
    }

    /**
     * Reattaches the newly rotated subtree to its grandparent.
     * Handles the case when the rotated pair is at the root.
     *
     * @param grand      grandparent of the rotation pair (may be null if rotating at root)
     * @param oldSubRoot the original subtree root (parent before rotation)
     * @param newTop     the node promoted to the top of the rotated pair
     */
    private void reAttachToGrandparent(BinaryNode<T> grand,
                                       BinaryNode<T> oldSubRoot,
                                       BinaryNode<T> newTop) {

        if (grand == null) {
            // Rotation occurred at the root of the tree
            // update root reference
            this.root = newTop;          
            // update root reference
           // new root has no parent
            newTop.setParent(null);      
        } else {
            // Connect the rotated subtree to the correct side of grandparent
            if (grand.getLeft() == oldSubRoot) {
                grand.setLeft(newTop);
            } else {
                grand.setRight(newTop);
            }
            // update parent reference
            newTop.setParent(grand);     
        }
    }

    /**
     * Test 1: Right rotation at the root with one shared subtree.
     * Before rotation:
     *        30
     *       /  \
     *     20    40
     *       \
     *       25
     * After rotate(20,30):
     *        20
     *          \
     *          30
     *         /  \
     *       25    40
     */
    public boolean test1() {
        // Create all nodes with integer values
        BinaryNode<T> parent30    = new BinaryNode<>((T)(Integer)30);
        BinaryNode<T> left20      = new BinaryNode<>((T)(Integer)20);
        BinaryNode<T> leftRight25 = new BinaryNode<>((T)(Integer)25);
        BinaryNode<T> right40     = new BinaryNode<>((T)(Integer)40);

        // Build the tree: 30 is root, 20 is left child, 40 is right child,
        // and 25 is the right child of 20
        this.root = parent30;
        parent30.setLeft(left20);     left20.setParent(parent30);
        parent30.setRight(right40);   right40.setParent(parent30);
        left20.setRight(leftRight25); leftRight25.setParent(left20);

        // Perform a right rotation around parent30 and its left child left20
        rotate(left20, parent30);

        // Verify new root and relationships
        boolean okRoot   = (this.root == left20) && (left20.getParent() == null);
        boolean okRight  = (left20.getRight() == parent30) && (parent30.getParent() == left20);
        boolean okPLeft  = (parent30.getLeft() == leftRight25) && (leftRight25.getParent() == parent30);
        boolean okPRight = (parent30.getRight() == right40) && (right40.getParent() == parent30);

        // Return true only if all relationships are correct
        return okRoot && okRight && okPLeft && okPRight;
    }

    /**
     * Test 2: Left rotation below the root with two shared subtrees.
     * Before rotation:
     *           50
     *             \
     *             60
     *            /  \
     *          55    70
     *         /     / \
     *       52     65  75
     * After rotate(70,60):
     *           50
     *             \
     *             70
     *            /  \
     *          60    75
     *         / \
     *       55   65
     *      /
     *    52
     */
    public boolean test2() {
        // Create all nodes with integer values
        BinaryNode<T> grandParent50 = new BinaryNode<>((T)(Integer)50);
        BinaryNode<T> parent60      = new BinaryNode<>((T)(Integer)60);
        BinaryNode<T> child70       = new BinaryNode<>((T)(Integer)70);
        BinaryNode<T> left55        = new BinaryNode<>((T)(Integer)55);
        BinaryNode<T> leftLeft52    = new BinaryNode<>((T)(Integer)52);
        BinaryNode<T> childLeft65   = new BinaryNode<>((T)(Integer)65);
        BinaryNode<T> childRight75  = new BinaryNode<>((T)(Integer)75);

        // Build the tree structure
        this.root = grandParent50;
        grandParent50.setRight(parent60); parent60.setParent(grandParent50);
        parent60.setLeft(left55);         left55.setParent(parent60);
        parent60.setRight(child70);       child70.setParent(parent60);
        left55.setLeft(leftLeft52);       leftLeft52.setParent(left55);
        child70.setLeft(childLeft65);     childLeft65.setParent(child70);
        child70.setRight(childRight75);   childRight75.setParent(child70);

        // Perform a left rotation around parent60 and its right child child70
        rotate(child70, parent60);

        // Verify the new relationships
        boolean okGrand  = (grandParent50.getRight() == child70) && (child70.getParent() == grandParent50);
        boolean okLeft   = (child70.getLeft() == parent60) && (parent60.getParent() == child70);
        boolean okPRight = (parent60.getRight() == childLeft65) && (childLeft65.getParent() == parent60);
        boolean okPLeft  = (parent60.getLeft() == left55) && (left55.getParent() == parent60);
        boolean okCRight = (child70.getRight() == childRight75) && (childRight75.getParent() == child70);

        return okGrand && okLeft && okPRight && okPLeft && okCRight;
    }

    /**
     * Test 3: Exception handling and a simple left rotation with no shared children.
     * Checks both NullPointerException and IllegalArgumentException paths,
     * and then performs a simple left rotation to verify correct root changes.
     */
    public boolean test3() {
        boolean caughtNullException    = false;
        boolean caughtIllegalException = false;

        // Case 1: Null arguments should throw NullPointerException
        try {
            rotate(null, null);
        } catch (NullPointerException e) {
            caughtNullException = true;
        }

        // Case 2: Child is not actually a child of parent -> IllegalArgumentException
        BinaryNode<T> loneParent10 = new BinaryNode<>((T)(Integer)10);
        BinaryNode<T> unrelated20  = new BinaryNode<>((T)(Integer)20);
        this.root = loneParent10;
        try {
            rotate(unrelated20, loneParent10);
        } catch (IllegalArgumentException e) {
            caughtIllegalException = true;
        }

        // Case 3: Simple left rotation with no shared children
        // Build a minimal tree: 30 -> 40 (right child only)
        BinaryNode<T> parent30 = new BinaryNode<>((T)(Integer)30);
        BinaryNode<T> child40  = new BinaryNode<>((T)(Integer)40);
        this.root = parent30;
        parent30.setRight(child40); child40.setParent(parent30);

        // Perform the left rotation so 40 becomes the root
        rotate(child40, parent30);

        // Verify new root and linkage
        boolean correctRoot = (this.root == child40) && (child40.getParent() == null);
        boolean correctLink = (child40.getLeft() == parent30) && (parent30.getParent() == child40)
                           && (parent30.getLeft() == null) && (parent30.getRight() == null);

        return caughtNullException && caughtIllegalException && correctRoot && correctLink;
    }


 /** Runs all tests and prints the results. */
 public static void main(String[] args) {
     BSTRotation<Integer> rotationTester = new BSTRotation<>();
     System.out.println("Test1 (Right rotation at root): " + rotationTester.test1());
     System.out.println("Test2 (Left rotation with grandparent): " + rotationTester.test2());
     System.out.println("Test3 (Exceptions + simple left rotation): " + rotationTester.test3());
 }

}
