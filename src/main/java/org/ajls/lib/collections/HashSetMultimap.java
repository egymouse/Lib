package org.ajls.lib.collections;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 基于 HashMap + HashSet 的 SetMultimap 实现。
 *
 * 非线程安全。
 *
 * 支持 null key 和 null value，因为底层 HashMap / HashSet 支持。
 */
public class HashSetMultimap<K, V> {  // implements SetMultimap<K, V>

    private final HashMap<K, HashSet<V>> map;
    private int size;

    public HashSetMultimap() {
        this.map = new HashMap<>();
        this.size = 0;
    }

    public boolean put(K key, V value) {
        Set<V> values = map.computeIfAbsent(key, k -> new HashSet<>());

        boolean added = values.add(value);
        if (added) {
            size++;
        }

        return added;
    }

    public HashSet<V> get(K key) {
        HashSet<V> values = map.get(key);
        if (values == null) {
            return new HashSet<>();
        }
        return values;
    }

    public boolean remove(K key, V value) {
        Set<V> values = map.get(key);
        if (values == null) {
            return false;
        }

        boolean removed = values.remove(value);
        if (!removed) {
            return false;
        }

        size--;

        if (values.isEmpty()) {
            map.remove(key);
        }

        return true;
    }

    public HashSet<V> remove(K key) {
        return removeAll(key);
    }

    public HashSet<V> removeAll(K key) {
        Set<V> removed = map.remove(key);
        if (removed == null) {
            Collections.emptySet();
            return new HashSet<>();
        }

        size -= removed.size();

        return new HashSet<>(removed);
    }

    public boolean containsEntry(K key, V value) {
        Set<V> values = map.get(key);
        return values != null && values.contains(value);
    }

    public boolean containsKey(K key) {
        return map.containsKey(key);
    }

    public boolean containsValue(V value) {
        for (Set<V> values : map.values()) {
            if (values.contains(value)) {
                return true;
            }
        }
        return false;
    }

    public Set<K> keySet() {
        return Collections.unmodifiableSet(map.keySet());
    }

    public Set<Map.Entry<K, V>> entries() {
        Set<Map.Entry<K, V>> result = new HashSet<>();

        for (Map.Entry<K, HashSet<V>> entry : map.entrySet()) {
            K key = entry.getKey();
            for (V value : entry.getValue()) {
                result.add(new AbstractMap.SimpleImmutableEntry<>(key, value));
            }
        }

        return Collections.unmodifiableSet(result);
    }

    public HashMap<K, HashSet<V>> asMap() {
        return map;
    }

    public int size() {
        return size;
    }

    public int keySize() {
        return map.size();
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        map.clear();
        size = 0;
    }

    @Override
    public String toString() {
        return asMap().toString();
    }

    private static <K, V> Map<K, Set<V>> immutableMapCopy(Map<K, Set<V>> source) {
        Map<K, Set<V>> result = new HashMap<>();

        for (Map.Entry<K, Set<V>> entry : source.entrySet()) {
            result.put(
                    entry.getKey(),
                    Collections.unmodifiableSet(new HashSet<>(entry.getValue()))
            );
        }

        return Collections.unmodifiableMap(result);
    }
}
