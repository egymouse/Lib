package org.ajls.lib.collections;

import org.ajls.lib.queue.*;
import org.ajls.lib.scheduler.LibScheduler;
import org.ajls.lib.scheduler.LibTask;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class TimestampMap<K> implements LibTask {
    public HashMap<K, KeyedRunnableIntHeapNode<K>> map = new HashMap<>();
    private final IndexedIntBinaryHeap heap = new IndexedIntBinaryHeap();
    private final HeapNode<TimestampMap<K>> timestampMapHeapNode = new HeapNode<>(this);

    public TimestampMap() {
        LibScheduler.getLibTaskHeap().insert(timestampMapHeapNode.widen());
    }


    public int getTimestamp(K key) {
        if (!map.containsKey(key)) {
            return -1;
        }
        return map.get(key).getValue();
    }
    public void remove(K key) {
        KeyedRunnableIntHeapNode<K> node = map.remove(key);
        if (node != null) {
            int index = node.getIndex();
            heap.remove(index);
            if (index == 0) {
                LibScheduler.getLibTaskHeap().update(timestampMapHeapNode.widen());
            }
        }
    }
    public void set(K key, int offset) {
        set(key, offset, null);
    }
    public void set(K key, int offset, KeyedRunnableIntHeapNodeRunnable<K> runnable) {
        if (offset < 0) {
            throw new IllegalArgumentException();
        }
        else if (offset == 0) {
            remove(key);
        }
        else {
            int currentTick = Bukkit.getCurrentTick();
            KeyedRunnableIntHeapNode<K> node = map.get(key);
            if (node == null) {
                node = new KeyedRunnableIntHeapNode<>(key, currentTick + offset, runnable);
                heap.insert(node);
                map.put(key, node);
            }
            else {
                heap.updateElement(node, currentTick+offset);
            }

            LibScheduler.getLibTaskHeap().update(timestampMapHeapNode.widen());
        }
    }

    public void put(K key, int offset) {
        put(key, offset, null);
    }
    public void put(K key, int offset, KeyedRunnableIntHeapNodeRunnable<K> runnable) {
        if (offset < 0) {
            throw new IllegalArgumentException();
        }
        else if (offset == 0) {
            remove(key);
        }
        else {
            int currentTick = Bukkit.getCurrentTick();
            KeyedRunnableIntHeapNode<K> node = map.get(key);
            if (node == null || node.getValue() < currentTick + offset) {
                set(key, offset, runnable);
            }
        }


    }

    public IndexedIntBinaryHeap getHeap() {
        return heap;
    }

    public boolean containsKey(K key) {
        return map.containsKey(key);
    }

    @Override
    public int getTimestamp() {
        if (heap.isEmpty()) {
            return Integer.MAX_VALUE;
        }
        return heap.get(0).getValue();
    }

    @Override
    public void run() {
        int currentTick = Bukkit.getCurrentTick();
        boolean popped = false;
        while (!heap.isEmpty()) {
            KeyedRunnableIntHeapNode<K> node = (KeyedRunnableIntHeapNode<K>) heap.get(0);
            int timestamp = node.getValue();
            if (timestamp > currentTick) {
                break;
            }
            heap.pop();
            popped = true;
            K key = node.getKey();
            map.remove(key);
            if (key instanceof Runnable) {
                Runnable runnable = (Runnable) key;
                runnable.run();
            }
            if (node.getRunnable() != null) {
                node.getRunnable().run(node);
            }
        }

    }

}
