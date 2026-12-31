package org.ajls.lib.scheduler;

import org.ajls.lib.queue.MergedLibTaskHeap;

public class MergedLibNotifyTask extends MergedLibTask{
//    public MergedLibTaskHeap<?> getHeapToNotify() {
//        return heapToNotify;
//    }

    public void setHeapToNotify(MergedLibTaskHeap<?> heapToNotify) {
        this.heapToNotify = heapToNotify;
    }

    MergedLibTaskHeap<?> heapToNotify;


    @Override
    public void setInt(int timestamp) {
        this.timestamp = timestamp;
        notifyHeap();
    }

    // 1. 新增一个泛型私有方法，用于“捕获”通配符
    private <T extends MergedLibTask> void notifyHelper(MergedLibTaskHeap<T> heap) {
        heap.update(heap.get(getIndex())); // 在这里，编译器知道 get 和 update 操作的是同一个 T 类型
    }

    // 2. 在原方法中调用这个辅助方法
    protected void notifyHeap() {
        if (this.heapToNotify != null) {
            notifyHelper(this.heapToNotify);
        }
    }


    public void cancel() {
        heapToNotify.remove(getIndex());
    }
}
