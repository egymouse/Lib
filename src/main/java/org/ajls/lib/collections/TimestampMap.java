package org.ajls.lib.collections;

import org.ajls.lib.queue.HeapNode;
import org.ajls.lib.queue.IndexedBinaryHeap;
import org.ajls.lib.queue.IndexedIntBinaryHeap;
import org.ajls.lib.queue.IntHeapNode;
import org.ajls.lib.scheduler.LibScheduler;
import org.bukkit.Bukkit;

import java.util.Comparator;
import java.util.HashMap;

public class TimestampMap<K> {
    public HashMap<K, IntHeapNode> map = new HashMap<>();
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
        LibScheduler.getTimestampHeap().updateElement(node, currentTick+offset);
        return node;

    }

    public boolean containsKey(K key) {
        return map.containsKey(key);
    }

}
