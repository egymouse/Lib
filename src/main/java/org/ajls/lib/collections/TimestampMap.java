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

    public KeyedIntHeapNode<K> put(K key, int offset) {
        if (offset <= 0) {
            throw new IllegalArgumentException();
        }
        int currentTick = Bukkit.getCurrentTick();
        KeyedIntHeapNode<K> node = map.get(key);
        if (node == null) {
            node = new KeyedIntHeapNode<>(key, currentTick + offset);
            heap.insert(node);
            return map.put(key, node);
        }

        int index = node.getIndex();
        heap.updateElement(node, currentTick+offset);
        return node;

    }

    public boolean containsKey(K key) {
        return map.containsKey(key);
    }

    public void tick() {
        while (!heap.isEmpty()) {
            KeyedIntHeapNode<K> node = (KeyedIntHeapNode<K>) heap.get(0);
            int timestamp = node.getValue();
            int currentTick = Bukkit.getCurrentTick();
            if (timestamp > currentTick) {
                break;
            }
            heap.pop();
            map.remove(node.getKey());
        }
    }
}
