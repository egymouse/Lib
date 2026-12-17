package org.ajls.lib.scheduler;

import org.ajls.lib.index.Indexed;
import org.ajls.lib.integer.Int;
import org.ajls.lib.queue.IndexedIntI;
import org.checkerframework.checker.units.qual.K;

public class MergedLibTask implements IndexedIntI {
    int timestamp;
    int index = -1;

    @Override
    public int getInt() {
        return timestamp;
    }

    public void setInt(int timestamp) {
        this.timestamp = timestamp;
    }


    public int getIndex() {
        return index;
    }


    public void setIndex(int index) {
        this.index = index;
    }

    public MergedLibTask() {

    }
    public MergedLibTask(int timestamp){
        this.timestamp = timestamp;
    }

    public void run() {

    }
}
