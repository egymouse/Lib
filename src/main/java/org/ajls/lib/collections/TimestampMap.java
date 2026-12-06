package org.ajls.lib.collections;

import org.ajls.lib.queue.HeapNode;
import org.ajls.lib.queue.IndexedBinaryHeap;
import org.ajls.lib.queue.IndexedIntBinaryHeap;
import org.ajls.lib.queue.IntHeapNode;
import org.bukkit.Bukkit;

import java.util.Comparator;
import java.util.HashMap;

public class TimestampMap<K> {
    public HashMap<K, IntHeapNode> map = new HashMap<>();
    public IndexedIntBinaryHeap heap = new IndexedIntBinaryHeap();

    public TimestampMap() {

    }

    public IntHeapNode put(K key, int offset) {
        if (offset <= 0) {
            throw new IllegalArgumentException();
        }
        int currentTick = Bukkit.getCurrentTick();
        IntHeapNode node = map.get(key);
        if (node == null) {
            return map.put(key, new IntHeapNode(currentTick+offset));
        }

        int index = node.getIndex();
        heap.updateElement(node, currentTick+offset);
        return node;

    }

    public boolean containsKey(K key) {
        return map.containsKey(key);
    }

    public void tick() {
        while (true) {
            IntHeapNode node = heap.get(0);
            int timestamp = node.getValue();
            int currentTick = Bukkit.getCurrentTick();
            if (timestamp > currentTick) {
                break;
            }
            heap.pop();
        }
    }
}
