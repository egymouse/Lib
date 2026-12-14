package org.ajls.lib.collections;

import java.util.*;
import java.util.function.BiConsumer;

public class NestedMap<K1, K2, V> {
    //https://chat.deepseek.com/a/chat/s/7d0e69b9-2aea-4633-92ee-683b0921bb5b

    private final Map<K1, Map<K2, V>> outer;

    public NestedMap() {
        this(new HashMap<>());
    }

    public NestedMap(Map<K1, Map<K2, V>> outer) {
        this.outer = Objects.requireNonNull(outer, "outer");
    }

    // ---------- 写 ----------

    /** 两层 key 写入，内层不存在时自动创建 */
    public V put(K1 k1, K2 k2, V value) {
        return outer.computeIfAbsent(k1, k -> new HashMap<>()).put(k2, value);
    }

    public void putAll(K1 k1, Map<? extends K2, ? extends V> inner) {
        outer.computeIfAbsent(k1, k -> new HashMap<>()).putAll(inner);
    }

    public V putIfAbsent(K1 k1, K2 k2, V value) {
        return outer.computeIfAbsent(k1, k -> new HashMap<>()).putIfAbsent(k2, value);
    }

    // ---------- 读 ----------

    public V get(K1 k1, K2 k2) {
        Map<K2, V> inner = outer.get(k1);
        return inner == null ? null : inner.get(k2);
    }

    public V getOrDefault(K1 k1, K2 k2, V defaultValue) {
        Map<K2, V> inner = outer.get(k1);
        return inner == null ? defaultValue : inner.getOrDefault(k2, defaultValue);
    }

    public boolean containsKey(K1 k1, K2 k2) {
        Map<K2, V> inner = outer.get(k1);
        return inner != null && inner.containsKey(k2);
    }

    public boolean containsKey1(K1 k1) {
        return outer.containsKey(k1);
    }

    // ---------- 删 ----------

    public V remove(K1 k1, K2 k2) {
        Map<K2, V> inner = outer.get(k1);
        if (inner == null) return null;
        V prev = inner.remove(k2);
        if (inner.isEmpty()) outer.remove(k1);   // 关键：清理空内层，防止内存膨胀
        return prev;
    }

    public Map<K2, V> removeAll(K1 k1) {
        return outer.remove(k1);
    }

    // ---------- 视图 / 遍历 ----------

    /** 返回内层只读视图，不存在时返回空 Map，调用方无需判空 */
    public Map<K2, V> inner(K1 k1) {
        Map<K2, V> inner = outer.get(k1);
        return inner == null ? Collections.emptyMap()
                             : Collections.unmodifiableMap(inner);
    }

    public Set<K1> keySet() {
        return Collections.unmodifiableSet(outer.keySet());
    }

    public Map<K1, Map<K2, V>> asMap() {
        return Collections.unmodifiableMap(outer);
    }

    /** 遍历所有 (k1, k2, v) */
    public void forEachEntry(BiConsumer<K1, Map.Entry<K2, V>> action) {
        outer.forEach((k1, inner) ->
                inner.entrySet().forEach(e -> action.accept(k1, e)));
    }

    public int size() {
        int n = 0;
        for (Map<K2, V> inner : outer.values()) n += inner.size();
        return n;
    }

    public boolean isEmpty() { return outer.isEmpty(); }

    public void clear() { outer.clear(); }

    @Override public String toString() { return outer.toString(); }

    @Override public boolean equals(Object o) {
        return this == o || (o instanceof NestedMap<?, ?, ?> that
                && outer.equals(that.outer));
    }

    @Override public int hashCode() { return outer.hashCode(); }
}