package org.ajls.lib.collection;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;

public class TripleHashMap<A, B, C, V> {
    //https://chat.deepseek.com/a/chat/s/e4dcebb7-8f67-4fbe-b92b-f35278ae7186

    private final Map<A, Map<B, Map<C, V>>> root;

    public TripleHashMap() {
        this(new HashMap<>());
    }

    public TripleHashMap(Map<A, Map<B, Map<C, V>>> root) {
        this.root = root;
    }

    /** 多线程场景用这个工厂：ConcurrentHashMap 的 computeIfAbsent 是原子的 */
    public static <A, B, C, V> TripleHashMap<A, B, C, V> concurrent() {
        return new TripleHashMap<>(new ConcurrentHashMap<>());
    }

    // ---------- 写 ----------

    public V put(A a, B b, C c, V v) {
        return root.computeIfAbsent(a, k -> new HashMap<>())
                   .computeIfAbsent(b, k -> new HashMap<>())
                   .put(c, v);
    }

    public V computeIfAbsent(A a, B b, C c, Function<C, ? extends V> mappingFunction) {
        return root.computeIfAbsent(a, k -> new HashMap<>())
                   .computeIfAbsent(b, k -> new HashMap<>())
                   .computeIfAbsent(c, mappingFunction);
    }

    public V compute(A a, B b, C c,
                     BiFunction<? super C, ? super V, ? extends V> remappingFunction) {
        return root.computeIfAbsent(a, k -> new HashMap<>())
                   .computeIfAbsent(b, k -> new HashMap<>())
                   .compute(c, remappingFunction);
    }

    /** 会顺便清理变空的中间层 */
    public V remove(A a, B b, C c) {
        Map<B, Map<C, V>> m1 = root.get(a);
        if (m1 == null) return null;
        Map<C, V> m2 = m1.get(b);
        if (m2 == null) return null;
        V old = m2.remove(c);
        if (m2.isEmpty()) {
            m1.remove(b);
            if (m1.isEmpty()) {
                root.remove(a);
            }
        }
        return old;
    }

    // ---------- 读 ----------

    public Map<B, Map<C, V>> get(A a) {
        return root.get(a);
    }

    public V get(A a, B b, C c) {
        Map<B, Map<C, V>> m1 = root.get(a);
        if (m1 == null) return null;
        Map<C, V> m2 = m1.get(b);
        return m2 == null ? null : m2.get(c);
    }

    public Optional<V> getOptional(A a, B b, C c) {
        return Optional.ofNullable(get(a, b, c));
    }

    public V getOrDefault(A a, B b, C c, V defaultValue) {
        V v = get(a, b, c);
        return v != null ? v : defaultValue;
    }

    public boolean containsKey(A a, B b, C c) {
        Map<B, Map<C, V>> m1 = root.get(a);
        if (m1 == null) return false;
        Map<C, V> m2 = m1.get(b);
        return m2 != null && m2.containsKey(c);
    }

    public boolean isEmpty() {
        return root.isEmpty();
    }

    public void clear() {
        root.clear();
    }

    /** 所有最内层条目的总数 */
    public int size() {
        int size = 0;
        for (Map<B, Map<C, V>> m1 : root.values()) {
            for (Map<C, V> m2 : m1.values()) {
                size += m2.size();
            }
        }
        return size;
    }

    // ---------- 遍历 ----------

    public void forEach(TriConsumer<A, B, C, V> action) {
        root.forEach((a, m1) ->
            m1.forEach((b, m2) ->
                m2.forEach((c, v) -> action.accept(a, b, c, v))));
    }

    public List<Entry<A, B, C, V>> entries() {
        List<Entry<A, B, C, V>> list = new ArrayList<>();
        forEach((a, b, c, v) -> list.add(new Entry<>(a, b, c, v)));
        return list;
    }

    /** 需要底层裸 Map 时用（比如序列化、反射） */
    public Map<A, Map<B, Map<C, V>>> raw() {
        return root;
    }

    @FunctionalInterface
    public interface TriConsumer<A, B, C, V> {
        void accept(A a, B b, C c, V v);
    }

    /** Java 16+ 的 record；如果是 Java 8，改成普通 static 类即可 */
    public record Entry<A, B, C, V>(A a, B b, C c, V v) {}
}