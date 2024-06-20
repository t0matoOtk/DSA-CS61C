package bstmap;

import com.sun.source.tree.Tree;

import java.util.Set;
import java.util.Iterator;

public class BSTMap<K extends Comparable<K>,V> implements Map61B<K,V>{
    private class TreeNode {
        private final K key;
        private V value;
        private TreeNode left;
        private TreeNode right;

        private TreeNode(K k, V v) {
            this.key = k;
            this.value = v;
        }
    }

    /*Represent an TreeNode pair which record child and parent*/
    private class TreeNodePair{
        private final TreeNode node;
        private final TreeNode parent;

        public TreeNodePair(TreeNode node, TreeNode parent) {
            this.node = node;
            this.parent = parent;
        }

        public TreeNode getNode() {
            return node;
        }

        public TreeNode getParent() {
            return parent;
        }
    }

    private TreeNode root = null;
    private int size = 0;

    private TreeNodePair searchTree(K k){
    /* Searches the binary tree for a node containing the specified key.
    *  @return the TreeNode containing the key, or null if the key is not found in the tree.
    */
        TreeNode parent = null;
        TreeNode x = this.root;

        while (x != null) {
            if (k.compareTo(x.key) == 0) {
                break;
            } else if (k.compareTo(x.key) < 0) {
                parent = x;
                x = x.left;
            } else {
                parent = x;
                x = x.right;
            }
        }
        return new TreeNodePair(x,parent);
    }

    @Override
    public void clear() {
        /* Removes all of the mappings from this map. */
        root = null;
        size = 0;
    }

    @Override
    public boolean containsKey(K key) {
        /* Returns true if this map contains a mapping for the specified key. */
        return searchTree(key).getNode() != null;
    }

    @Override
    public V get(K key) {
        /* Returns the value to which the specified key is mapped, or null if this
         * map contains no mapping for the key.
         */
        TreeNodePair nodePair = searchTree(key);
        if (nodePair.getNode() == null) {
            return null;
        }
        else {
            return nodePair.getNode().value;
        }
    }

    @Override
    public int size() {
        /* Returns the number of key-value mappings in this map. */
        return size;
    }

    @Override
    public void put(K key, V value) {
        /* Associates the specified value with the specified key in this map. */
        TreeNodePair nodePair = searchTree(key);
        //if exist then replace
        if (nodePair.getNode() != null) {
            nodePair.getNode().value = value;
        }
        else {//if not exist then insert
            TreeNode child = new TreeNode(key,value);
            if (nodePair.getParent() == null) { // the tree is empty
                root = child;
            } else if (key.compareTo(nodePair.getParent().key) < 0) {
                nodePair.getParent().left = child;
            } else {
                nodePair.getParent().right = child;
            }
            size++;
        }
    }

    @Override
    public Set<K> keySet() {
        /* Returns a Set view of the keys contained in this map. Not required for Lab 7.
         * If you don't implement this, throw an UnsupportedOperationException. */
        //Todo
        throw new UnsupportedOperationException("This operation is not supported");
    }

    @Override
    public V remove (K key) {
        /* Removes the mapping for the specified key from this map if present.
         * Not required for Lab 7. If you don't implement this, throw an
         * UnsupportedOperationException. */
        //Todo
        TreeNodePair nodePair = searchTree(key);
        if (nodePair.getNode() == null){
            return null;
        }
        else {
            TreeNode nodeDeleted = nodePair.getNode();
            TreeNode nodeVictim = null;
            TreeNode nodeVictimParent = null;
            if (nodeDeleted.left != null) {
                nodeVictim = nodeDeleted.left;
                while (nodeVictim.right != null) {
                    nodeVictim = nodeVictim.right;
                }
            }
            else if (nodeDeleted.right != null){

            }
            else {
                nodePair.getParent().
            }
            size--;
        }
        /*
        1.search for key
            1.key not found: return null
            2.key found: replace key with biggest left or smallest right
        * */
        throw new UnsupportedOperationException("This operation is not supported");
    }

    @Override
    public V remove(K key, V value) {
        /* Removes the entry for the specified key only if it is currently mapped to
         * the specified value. Not required for Lab 7. If you don't implement this,
         * throw an UnsupportedOperationException.*/
        //Todo
        throw new UnsupportedOperationException("This operation is not supported");
    }

    @Override
    public Iterator<K> iterator() {
        throw new UnsupportedOperationException("This operation is not supported");
    }
}
