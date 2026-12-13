package org.ajls.lib.queue;

import org.checkerframework.checker.units.qual.K;

public class KeyedRunnableIntHeapNode<K> extends KeyedIntHeapNode<K> implements Runnable {
    Runnable runnable;
    public KeyedRunnableIntHeapNode(K key, int value, Runnable runnable) {
        super(key, value);
        this.runnable = runnable;
    }

    public Runnable getRunnable() {
        return runnable;
    }
    @Override
    public void run() {
        runnable.run();
    }
}
