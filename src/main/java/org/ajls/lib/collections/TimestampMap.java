package org.ajls.lib.collections;

import org.ajls.lib.compare.IntComparable;
import org.ajls.lib.queue.*;
import org.ajls.lib.scheduler.LibScheduler;
import org.ajls.lib.scheduler.LibTask;
import org.bukkit.Bukkit;

import java.util.HashMap;

public class TimestampMap<K> implements LibTask {
    public HashMap<K, KeyedIntHeapNode<K>> map = new HashMap<>();
    private final IndexedIntBinaryHeap heap = new IndexedIntBinaryHeap();
    private final HeapNode<TimestampMap<K>> timestampMapHeapNode = new HeapNode<>(this);

    public TimestampMap() {
        LibScheduler.getTimestampMapHeap().insert(timestampMapHeapNode.widen());
    }

    public void remove(K key) {
        KeyedIntHeapNode<K> node = map.remove(key);
        if (node != null) {
            int index = node.getIndex();
            heap.remove(index);
            if (index == 0) {
                LibScheduler.getTimestampMapHeap().update(timestampMapHeapNode.widen());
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

            LibScheduler.getTimestampMapHeap().update(timestampMapHeapNode.widen());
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

    public IndexedIntBinaryHeap getHeap() {
        return heap;
    }

    public boolean containsKey(K key) {
        return map.containsKey(key);
    }

    public boolean tick() {
        int currentTick = Bukkit.getCurrentTick();
        boolean popped = false;
        while (!heap.isEmpty()) {
            KeyedIntHeapNode<K> node = (KeyedIntHeapNode<K>) heap.get(0);
            int timestamp = node.getValue();
            if (timestamp > currentTick) {
                break;
            }
            heap.pop();
            popped = true;
            map.remove(node.getKey());
        }
        if (popped) {
            LibScheduler.getTimestampMapHeap().update(timestampMapHeapNode.widen());
        }
        return popped;
    }

    @Override
    public int getIntValue() {
        if (heap.isEmpty()) {
            return Integer.MAX_VALUE;
        }
        return heap.get(0).getValue();
    }
}
