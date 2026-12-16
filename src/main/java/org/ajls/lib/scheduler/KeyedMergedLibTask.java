package org.ajls.lib.scheduler;

public class KeyedMergedLibTask<K> extends MergedLibTask{
    public K getKey() {
        return key;
    }

    public void setKey(K key) {
        this.key = key;
    }

    public K key;

    public KeyedMergedLibTask() {

    }

    public KeyedMergedLibTask(int timestamp, K key) {
        super(timestamp);
        this.key = key;
    }


}
