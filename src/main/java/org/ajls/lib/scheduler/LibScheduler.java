package org.ajls.lib.scheduler;

import org.ajls.lib.queue.IndexedBinaryHeap;
import org.ajls.lib.queue.IndexedIntBinaryHeap;
import org.ajls.lib.queue.IntHeapNode;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.Comparator;

public class LibScheduler {
    private static final IndexedBinaryHeap<IndexedIntBinaryHeap> TIMESTAMP_HEAP_HEAP = new IndexedBinaryHeap<>(
            new Comparator<IndexedIntBinaryHeap>() {
                @Override
                public int compare(IndexedIntBinaryHeap o1, IndexedIntBinaryHeap o2) {
                    int left = o1.get(0).getValue();
                    int right = o2.get(0).getValue();
                    return Integer.compare(left, right);
                }
            }
    );
    //todo 维护一个堆的堆很麻烦 尤其是内部堆tick的时候你怎么知道这个堆是否注册，如果注册是否更新了顶部元素


    public static IndexedBinaryHeap<IndexedIntBinaryHeap> getTimestampHeapHeap() {
        return TIMESTAMP_HEAP_HEAP;
    }

    public static ArrayList<IndexedIntBinaryHeap> heapsToTick = new ArrayList<>();

    public static void registerHeapToTick(IndexedIntBinaryHeap heap) {
        heapsToTick.add(heap);
    }

    public static void tick() {
        int currentTick = Bukkit.getCurrentTick();
        for (IndexedIntBinaryHeap heap : heapsToTick) {
            while (!heap.isEmpty()) {
                IntHeapNode node = heap.get(0);
                int timestamp = node.getValue();
                if (timestamp > currentTick) {
                    break;
                }
                heap.pop();
            }
        }
//        while (!LibScheduler.getTimestampHeapHeap().isEmpty()) {
//            IndexedIntBinaryHeap heap = LibScheduler.getTimestampHeapHeap().get(0).getElement();
//            IntHeapNode node = heap.get(0);
//            int timestamp = node.getValue();
//            int currentTick = Bukkit.getCurrentTick();
//            if (timestamp > currentTick) {
//                break;
//            }
//            LibScheduler.getTimestampHeapHeap().pop();
//        }
    }

}
