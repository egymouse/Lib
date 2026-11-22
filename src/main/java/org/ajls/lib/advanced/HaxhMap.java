package org.ajls.lib.advanced;

import org.bukkit.Bukkit;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class HaxhMap<K, V> {  //BiMultiMap<K, V>
    HashMap<K, HashSet<V>> hashMap = new HashMap<>();
    HashMap<V, HashSet<K>> mirroredHashMap = new HashMap<>();
    public HaxhMap() {
    }

    //todo 所有返回Null的都给我返回emptySet

    public HashMap<K, HashSet<V>> getHashMap() {
        return hashMap;
    }
    public HashMap<V, HashSet<K>> getMirroredHashMap() { return mirroredHashMap; }


    public boolean put(K key, V value) {
        HashSet<V> hashSet = new HashSet<>();
        if (hashMap.containsKey(key)) {
            hashSet = hashMap.get(key);
        }
        boolean success = hashSet.add(value);
        hashMap.put(key, hashSet);


        HashSet<K> mirroredHashSet = new HashSet<>();
        if (mirroredHashMap.containsKey(value)) {
            mirroredHashSet = mirroredHashMap.get(value);
        }
        boolean mirroredSuccess = mirroredHashSet.add(key);
        mirroredHashMap.put(value, mirroredHashSet);

        if (mirroredSuccess != success) {
            Bukkit.broadcastMessage("HaxhMap两个map不同步");
        }

        return success;
    }

    public HashSet<V> put(K key, HashSet<V> values) {
        return hashMap.put(key, values);
    }

    public boolean contains(K key, V value) {
        if (hashMap.containsKey(key)) {
            return hashMap.get(key).contains(value);
        }
        return false;
    }

    public boolean containsKey(K key) {
        return hashMap.containsKey(key);
    }

    public boolean containsValue(V value) {
        return mirroredHashMap.containsKey(value);
//        return hashMap.containsValue(value);  //要遍历hashset了悲 还是改成维护两个map吧
    }

    public HashSet<V> getValues(K key, boolean notNull) {
//        HashSet<V> values;
//        if (notNull) {
//            values = new HashSet<>();
//        }
        HashSet<V> values = hashMap.get(key);
        if (notNull && (values == null) ) {
            values = new HashSet<>();
        }
        return values;
    }

    public HashSet<V> getValues(K key) {
        return getValues(key, false);
    }

    //todo 新增getByKey和getByValue

    public V get(K key) {
        HashSet<V> values = hashMap.get(key);
        if (values == null) return null;
        return values.iterator().next();
    }

    public HashSet<K> getKeys(V value, boolean notNull) {

        HashSet<K> keys = mirroredHashMap.get(value);
        if (notNull && (keys == null) ) {
            keys = new HashSet<>();
        }
        return keys;


//        HashSet<K> keys = new HashSet<>();
//        for (K key : hashMap.keySet()) {
//            HashSet<V> hashSet = hashMap.get(key);
//            if (hashSet.contains(value)) {
//                keys.add(key);
//            }
//        }
//        if (keys.isEmpty() && !notNull) {
//            return null;
//        }
//        return keys;
    }


    //todo 一样新增removeBy

    public V remove(K key) {
        HashSet<V> values = removeValues(key);
        if (values == null) return null;
        return values.iterator().next();
    }

    public HashSet<V> removeValues(K key) {
        HashSet<V> values =  hashMap.remove(key);
        if (values != null) {
            for (V value : values) {
                if (!removeMirrored(key, value)) {
                    Bukkit.broadcastMessage("HaxhMap两个map不同步 removeValues");
                };
            }
        }
        return values;
    }

    public HashSet<K> removeKeys(V value) {

        HashSet<K> keys =  mirroredHashMap.remove(value);
        if (keys != null) {
            for (K key : keys) {
                if (!remove(key, value)) {
                    Bukkit.broadcastMessage("HaxhMap两个map不同步 removeKeys");
                }
            }
        }

        return keys;


//        HashSet<K> keys = new HashSet<>();
//        for (K key : hashMap.keySet()) {
//            HashSet<V> hashSet = hashMap.get(key);
//            if (hashSet.contains(value)) {
//                keys.add(key);
//                hashSet.remove(value);
//                if (hashSet.isEmpty()) {
//                    hashMap.remove(key);
//                }
//            }
//        }
//        if (keys.isEmpty()) {
//            return null;
//        }
//        return keys;
    }

    public Set<K> keySet() {
        return hashMap.keySet();
    }

    public Set<V> valueSet() {
        return mirroredHashMap.keySet();
    }

//    public Collection<V> values() {
//        return hashMap.values();
//    }

    public boolean remove(K key, V value) {
        boolean removed = removeForward(key, value);
        boolean mirroredRemoved = removeMirrored(key, value);


        if (removed != mirroredRemoved) {
            Bukkit.broadcastMessage("HaxhMap两个map不同步");
        }

        return removed;
    }


    private boolean removeForward(K key, V value) {
        HashSet<V> hashSet = hashMap.get(key);
        if (hashSet == null) {return false;}
        boolean removed = hashSet.remove(value);
        if (hashSet.isEmpty()) {
            hashMap.remove(key);
        }
        else {
            hashMap.put(key, hashSet);
        }

        return removed;
    }

    private boolean removeMirrored(K key, V value) {
        HashSet<K> mirroredHashSet = mirroredHashMap.get(value);
        if (mirroredHashSet == null) {return false;}
        boolean mirroredRemoved = mirroredHashSet.remove(key);
        if (mirroredHashSet.isEmpty()) {
            mirroredHashMap.remove(value);
        }
        else {
            mirroredHashMap.put(value, mirroredHashSet);
        }

        return mirroredRemoved;

    }


    public void clear() {
        hashMap.clear();
        mirroredHashMap.clear();
    }




}
