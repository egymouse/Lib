package org.ajls.lib.collection;

import org.ajls.lib.queue.*;
import org.ajls.lib.scheduler.KeyedMergedLibTask;
import org.ajls.lib.scheduler.LibScheduler;
import org.ajls.lib.scheduler.LibTask;
import org.bukkit.Bukkit;

import java.util.HashMap;

public class TimestampMap<K> implements LibTask {
    public HashMap<K, KeyedMergedLibTask<K>> map = new HashMap<>();
    private final MergedLibTaskHeap<KeyedMergedLibTask<K>> heap = new MergedLibTaskHeap<>();
    private final HeapNode<TimestampMap<K>> timestampMapHeapNode = new HeapNode<>(this);

    public TimestampMap() {
        LibScheduler.getLibTaskHeap().insert(timestampMapHeapNode.widen());
    }


    public int getTimestamp(K key) {
        if (!map.containsKey(key)) {
            return -1;
        }
        return map.get(key).getInt();
    }
    public void remove(K key) {
        KeyedMergedLibTask<K> node = map.remove(key);
        if (node != null) {
            int index = node.getIndex();
            heap.remove(index);
            if (index == 0) {
                LibScheduler.getLibTaskHeap().update(timestampMapHeapNode.widen());
            }
        }
    }
    public void set(K key, int offset) {
        set(key, offset, new KeyedMergedLibTask<>());
    }
    public void set(K key, int offset, KeyedMergedLibTask<K> runnable) {
        if (offset < 0) {
            throw new IllegalArgumentException();
        }
        else if (offset == 0) {
            remove(key);
        }
        else {
            int currentTick = Bukkit.getCurrentTick();
            KeyedMergedLibTask<K> node = map.get(key);
            if (node == null) {
                runnable.setKey(key);
                runnable.setInt(currentTick+offset);
                heap.insert(runnable);
                map.put(key, runnable);
            }
            else {
                heap.updateElement(node, currentTick+offset);
            }

            LibScheduler.getLibTaskHeap().update(timestampMapHeapNode.widen());
        }
    }

    public void put(K key, int offset) {
        put(key, offset, new KeyedMergedLibTask<>());
    }
    public void put(K key, int offset, KeyedMergedLibTask<K> runnable) {
        if (offset < 0) {
            throw new IllegalArgumentException();
        }
        else if (offset == 0) {
            remove(key);
        }
        else {
            int currentTick = Bukkit.getCurrentTick();
            KeyedMergedLibTask<K> node = map.get(key);
            if (node == null || node.getInt() < currentTick + offset) {
                set(key, offset, runnable);
            }
        }


    }

    public MergedLibTaskHeap<KeyedMergedLibTask<K>> getHeap() {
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
        return heap.get(0).getInt();
    }

    @Override
    public void run() {
        int currentTick = Bukkit.getCurrentTick();
        boolean popped = false;
        while (!heap.isEmpty()) {
            KeyedMergedLibTask<K> node = heap.get(0);
            int timestamp = node.getInt();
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
            node.run();
        }

    }

}
