package org.ajls.lib.queue;

public class KeyedIntHeapNode<K> extends IntHeapNode {
    public K getKey() {
        return key;
    }

    public void setKey(K key) {
        this.key = key;
    }

    K key;
    public KeyedIntHeapNode(K key, int value) {
        super(value);
        this.key = key;
    }
}
