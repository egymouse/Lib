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

    public IntHeapNode put(K key, int offset) {
        if (offset <= 0) {
            throw new IllegalArgumentException();
        }
        int currentTick = Bukkit.getCurrentTick();
        IntHeapNode node = map.get(key);
        if (node == null) {
            return map.put(key, new KeyedIntHeapNode<>(key, currentTick + offset));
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
            IntHeapNode node = heap.get(0);
            int timestamp = node.getValue();
            int currentTick = Bukkit.getCurrentTick();
            if (timestamp > currentTick) {
                break;
            }
            heap.pop();
            KeyedIntHeapNode<K> keyedIntHeapNode = (KeyedIntHeapNode<K>) node;
            map.remove(keyedIntHeapNode.getKey());
        }
    }
}
