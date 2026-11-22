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


    public HashSet<K> removeByValue(V value) {
        HashSet<K> keys = backward.remove(value);
        for (K key : keys) {
           forward.remove(key);
        }
        return keys;
    }



    public Set<V> unmodifiableValueSet() {
        return backward.keySet();
    }

    public Set<K> unmodifiableKeySet() {
        return Collections.unmodifiableSet(forward.keySet());
    }

    public Set<Map.Entry<K, V>> unmodifiableEntrySet() {
        return Collections.unmodifiableSet(forward.entrySet());
    }

    public Collection<V> unmodifiableValues() {
        return Collections.unmodifiableCollection(forward.values());
    }


    public Set<Map.Entry<K, V>> entrySet() {
        return new AbstractSet<>() {
            @Override
            public Iterator<Map.Entry<K, V>> iterator() {
                Iterator<Map.Entry<K, V>> it = forward.entrySet().iterator();
                return new Iterator<>() {
                    Map.Entry<K, V> last;
                    @Override public boolean hasNext() { return it.hasNext(); }
                    @Override public Map.Entry<K, V> next() { last = it.next(); return last; }
                    @Override public void remove() {
                        it.remove();
                        backward.remove(last.getValue(), last.getKey());
                    }
                };
            }
            @Override public int size() { return forward.size(); }
        };
    }

    public Collection<V> values() {
        return new AbstractCollection<>() {
            @Override
            public Iterator<V> iterator() {
                Iterator<Map.Entry<K, V>> it = forward.entrySet().iterator();
                return new Iterator<>() {
                    Map.Entry<K, V> last;
                    @Override public boolean hasNext() { return it.hasNext(); }
                    @Override public V next() { last = it.next(); return last.getValue(); }
                    @Override public void remove() {
                        it.remove();
                        backward.remove(last.getValue(), last.getKey());
                    }
                };
            }
            @Override public int size() { return forward.size(); }
        };
    }

    public Collection<V> valueSet() {
        return new AbstractCollection<>() {
            @Override
            public Iterator<V> iterator() {
                Iterator<V> it = backward.keySet().iterator();
                return new Iterator<>() {
                    V last;
                    @Override public boolean hasNext() { return it.hasNext(); }
                    @Override public V next() { last = it.next(); return last; }
                    @Override public void remove() {
                        HashSet<K> keys = backward.get(last);
                        it.remove();

                        for (K key : keys) {
                            forward.remove(key);
                        }
                    }
                };
            }
            @Override public int size() { return forward.size(); }
        };
    }



    public Set<K> keySet() {
        return new AbstractSet<>() {
            @Override
            public Iterator<K> iterator() {
                Iterator<K> it = forward.keySet().iterator();
                return new Iterator<>() {
                    K last;
                    @Override public boolean hasNext() { return it.hasNext(); }
                    @Override public K next() { last = it.next(); return last; }
                    @Override public void remove() {
                        V v = forward.get(last);
                        it.remove();
                        backward.remove(v, last);
                    }
                };
            }
            @Override public int size() { return forward.size(); }
        };
    }

}
