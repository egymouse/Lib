package org.ajls.lib.collections;

import org.bukkit.Bukkit;

import java.util.*;

public class HashManyToOneMap<K, V> {  //todo implements ManyToOneMap
    public HashMap<K, V> forward = new HashMap<>();
    public HashSetMultimap<V, K> backward = new HashSetMultimap<>();




    public boolean containsKey(K key) {
        return forward.containsKey(key);
    }

    public boolean containsValue(V value) {
        return backward.containsKey(value);
    }

    public V put(K key, V value) {
        V oldValue = forward.put(key, value);
        if (!backward.put(value, key)) {
            Bukkit.broadcastMessage("HashManyToOneMap两个map不同步 put");
        }
        return oldValue;
    }

    public V get(K key) {
        return forward.get(key);
    }


    public V remove(K key) {
        if (!forward.containsKey(key)) return null;
        V value = forward.remove(key);
        if (!backward.remove(value, key)) {
            Bukkit.broadcastMessage("HashManyToOneMap两个map不同步 remove");
        }
        return value;


    }


    public Collection<V> values() {
        return forward.values();
    }

    public Set<V> valueSet() {
        return backward.keySet();
    }

    public Set<K> keySet() {
        return forward.keySet();
    }

}
