package org.ajls.lib.scheduler;

import org.ajls.lib.collections.TimestampMap;
import org.ajls.lib.scheduler.LibTask;
import org.ajls.lib.queue.HeapNode;
import org.ajls.lib.queue.IndexedBinaryHeap;
import org.ajls.lib.queue.IndexedIntBinaryHeap;
import org.ajls.lib.queue.IntHeapNode;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.Comparator;

public class LibScheduler {
    private static final IndexedBinaryHeap<LibTask> TIMESTAMP_MAP_HEAP = new IndexedBinaryHeap<>(
            new Comparator<LibTask>() {
                @Override
                public int compare(LibTask o1, LibTask o2) {
                    int left = o1.getTimestamp();
                    int right = o2.getTimestamp();
                    return Integer.compare(left, right);
                }
            }
    );
    //todo 维护一个堆的堆很麻烦 尤其是内部堆tick的时候你怎么知道这个堆是否注册，如果注册是否更新了顶部元素


    public static IndexedBinaryHeap<LibTask> getTimestampMapHeap() {
        return TIMESTAMP_MAP_HEAP;
    }


    public static void tick() {
        while (!TIMESTAMP_MAP_HEAP.isEmpty()) {
            HeapNode<LibTask> libTaskHeapNode = TIMESTAMP_MAP_HEAP.get(0);
            LibTask libTask = libTaskHeapNode.getElement();
            libTask.tick();
            if (libTaskHeapNode.getIndex() >= 0) {
                TIMESTAMP_MAP_HEAP.update(libTaskHeapNode);
            }

        }
    }


//    public static void cancelTask(LibTask libTask) {
//        TIMESTAMP_MAP_HEAP.remove();
//    }

}
