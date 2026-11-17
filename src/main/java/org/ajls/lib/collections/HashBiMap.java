package org.ajls.lib.collections;

import java.util.HashMap;
import java.util.Map;

public class HashBiMap<K, V> {
    private final Map<K, V> forward = new HashMap<>();
    private final Map<V, K> backward = new HashMap<>();

    public V get(K key) {
        return forward.get(key);
    }

    public V getByKey(K key) {
        return forward.get(key);
    }

    public K getByValue(V value) {
        return backward.get(value);
    }

    public void put(K key, V value) {
        V oldValue = forward.get(key);
        K oldKey = backward.get(value);

        // 如果 value 已绑定到别的 key，说明会破坏双射
        if (oldKey != null && !oldKey.equals(key)) {
            throw new IllegalArgumentException("value already mapped to another key: " + value);
        }

        // 如果 key 原来有旧 value，先清理旧的反向关系
        if (oldValue != null && !oldValue.equals(value)) {
            backward.remove(oldValue);
        }

        forward.put(key, value);
        backward.put(value, key);
    }

    public V removeByKey(K key) {
        V value = forward.remove(key);
        if (value != null) {
            backward.remove(value);
        }
        return value;
    }

    public V remove(K key) {
        V value = forward.remove(key);
        if (value != null) {
            backward.remove(value);
        }
        return value;
    }

    public K removeByValue(V value) {
        K key = backward.remove(value);
        if (key != null) {
            forward.remove(key);
        }
        return key;
    }

    public boolean containsKey(K key) {
        return forward.containsKey(key);
    }

    public boolean containsValue(V value) {
        return forward.containsValue(value);
    }

    public int size() {
        return forward.size();
    }
}
