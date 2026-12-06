package org.ajls.lib.collections;

import org.ajls.lib.queue.*;
import org.bukkit.Bukkit;

import java.util.Comparator;
import java.util.HashMap;

public class TimestampMap<K> {
    public HashMap<K, KeyedIntHeapNode<K>> map = new HashMap<>();
    private final IndexedIntBinaryHeap heap = new IndexedIntBinaryHeap();

    public TimestampMap() {

    }

    public void remove(K key) {
        KeyedIntHeapNode<K> node = map.remove(key);
        if (node != null) {
            heap.remove(node.getIndex());
        }
    }
    public void set(K key, int offset) {
        if (offset < 0) {
            throw new IllegalArgumentException();
        }
        else if (offset == 0) {
            remove(key);
        }
        else {
            int currentTick = Bukkit.getCurrentTick();
            KeyedIntHeapNode<K> node = map.get(key);
            if (node == null) {
                node = new KeyedIntHeapNode<>(key, currentTick + offset);
                heap.insert(node);
                map.put(key, node);
            }

            heap.updateElement(node, currentTick+offset);
        }
    }

    public void put(K key, int offset) {
        if (offset < 0) {
            throw new IllegalArgumentException();
        }
        else if (offset == 0) {
            remove(key);
        }
        else {
            int currentTick = Bukkit.getCurrentTick();
            KeyedIntHeapNode<K> node = map.get(key);
            if (node == null || node.getValue() < offset) {
                set(key, offset);
            }
        }


    }

    public boolean containsKey(K key) {
        return map.containsKey(key);
    }

    public void tick() {
        int currentTick = Bukkit.getCurrentTick();
        while (!heap.isEmpty()) {
            KeyedIntHeapNode<K> node = (KeyedIntHeapNode<K>) heap.get(0);
            int timestamp = node.getValue();
            if (timestamp > currentTick) {
                break;
            }
            heap.pop();
            map.remove(node.getKey());
        }
    }
}
