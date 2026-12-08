package org.ajls.lib.collections;

import org.ajls.lib.queue.*;
import org.ajls.lib.scheduler.LibScheduler;
import org.bukkit.Bukkit;

import java.util.HashMap;

public class TimestampMap<K> {
    public HashMap<K, KeyedIntHeapNode<K>> map = new HashMap<>();
    private final IndexedIntBinaryHeap heap = new IndexedIntBinaryHeap();
    private final HeapNode<IndexedIntBinaryHeap> heapHeapNode = new HeapNode<>(heap);

    public TimestampMap() {
        LibScheduler.getTimestampHeapHeap().insert(heapHeapNode);
        LibScheduler.registerHeapToTick(heap);
    }

    public void remove(K key) {
        KeyedIntHeapNode<K> node = map.remove(key);
        if (node != null) {
            int index = node.getIndex();
            heap.remove(index);
            if (index == 0) {
                LibScheduler.getTimestampHeapHeap().update(heapHeapNode);
            }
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
            else {
                heap.updateElement(node, currentTick+offset);
            }

            LibScheduler.getTimestampHeapHeap().update(heapHeapNode);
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
