package org.ajls.lib.scheduler;

import org.ajls.lib.index.Indexed;
import org.ajls.lib.integer.Int;
import org.ajls.lib.integer.IntC;
import org.ajls.lib.queue.IndexedIntGetI;
import org.ajls.lib.queue.IndexedIntGetRunnableI;
import org.ajls.lib.queue.IndexedIntI;
import org.checkerframework.checker.units.qual.K;

public class MergedLibTask implements IndexedIntI, Runnable {
    IntC intC = new IntC();
    int index = -1;
    boolean cancel = false;

    //所有对MergedLibTask的调用都可以写成对IndexedIntGetRunnableI的调用(LibScheduler)

    @Override
    public int getInt() {
        return intC.getInt();
    }


    //todo 以堆顶元素作为任务的不需要这个，也不需要timestamp，建议吧MergedLibTask抽象成interface
    @Override
    public void setInt(int timestamp) {
        intC.setInt(timestamp);
    }

    public IntC getIntHandle() {
        return intC;
    }

    @Override
    public int getIndex() {
        return index;
    }

    @Override
    public void setIndex(int index) {
        this.index = index;
    }

    public MergedLibTask() {
        setInt(-1);
    }
    public MergedLibTask(int timestamp){
        setInt(timestamp);
    }

    @Override
    public void run() {

    }
//
//    public void cancel() {
//        this.cancel = true;
//    }
//
//    public boolean isCancelled() {
//        return this.cancel;
//    }
}
