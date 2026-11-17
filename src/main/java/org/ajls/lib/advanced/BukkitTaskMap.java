package org.ajls.lib.advanced;

import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;

public class BukkitTaskMap<K> {
    HashMap<K, BukkitTask> tasks;
    public BukkitTaskMap() {
        tasks = new HashMap<>();
    }

    public BukkitTask put(K key, BukkitTask task, boolean override) {
        if (tasks.containsKey(key)) {
            BukkitTask removedTask = tasks.get(key);
            if (override) {
                if (removedTask != null) {
                    removedTask.cancel();
                }
                tasks.put(key, task);
            }
            return removedTask;
        }
        else {
            tasks.put(key, task);
            return null;
        }
    }

    public BukkitTask put(K key, BukkitTask task) {
        return put(key, task, true);
    }

    public BukkitTask get(K key) {
        return tasks.get(key);
    }

    public BukkitTask remove(K key) {
        BukkitTask removedTask = tasks.remove(key);
        if (removedTask != null) {
            removedTask.cancel();
        }
        return removedTask;
    }

    public BukkitTask migrate(K key, K newKey) {
        if (!tasks.containsKey(key)) {
            return null;
        }
        BukkitTask task = tasks.remove(key);
        put(newKey, task, true);
        return task;
    }

    public boolean contains(K key) {
        return tasks.containsKey(key);
    }

}
