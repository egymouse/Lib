package org.ajls.lib.collections;

import org.bukkit.Bukkit;

import java.util.HashMap;

public class TimestampMap<K> {
    public HashMap<K, Integer> map = new HashMap<K, Integer>();

    public TimestampMap() {

    }

    public Integer put(K key, int offset) {
        if (offset <= 0) {
            throw new IllegalArgumentException();
        }
        int currentTick = Bukkit.getCurrentTick();
        return map.put(key, currentTick + offset);
    }

    public boolean containsKey(K key) {
        return map.containsKey(key);
    }
}
