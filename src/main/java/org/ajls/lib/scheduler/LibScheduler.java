package org.ajls.lib.scheduler;

import org.ajls.lib.queue.HeapNode;
import org.ajls.lib.queue.IndexedBinaryHeap;
import org.ajls.lib.queue.MergedLibTaskHeap;
import org.bukkit.Bukkit;

import java.util.Comparator;

public class LibScheduler {
    //这个不支持查询index
    private static final IndexedBinaryHeap<LibTask> LibTaskHeap = new IndexedBinaryHeap<>(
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


    private static final MergedLibTaskHeap<MergedLibTask> mergedLibTaskHeap = new MergedLibTaskHeap<>(
            new Comparator<MergedLibTask>() {
                @Override
                public int compare(MergedLibTask o1, MergedLibTask o2) {
                    return Integer.compare(o1.getInt(), o2.getInt());
                }
            }
    );

    public static MergedLibTaskHeap<MergedLibTask> getMergedLibTaskHeap() {
        return mergedLibTaskHeap;
    }

    public static IndexedBinaryHeap<LibTask>  getLibTaskHeap() {
        return LibTaskHeap;
    }


    public static void registerTask(LibTask libTask) {
        HeapNode<LibTask> heapNode = new HeapNode<>(libTask);
        LibTaskHeap.insert(heapNode);
    }

    public static void registerTask(MergedLibTask mergedLibTask) {
        mergedLibTaskHeap.insert(mergedLibTask);
    }


    public static void updateTask(MergedLibTask mergedLibTask) {
        mergedLibTaskHeap.update(mergedLibTask);
    }

    public static void updateTask(MergedLibTask mergedLibTask, int timestamp) {
        mergedLibTaskHeap.updateElement(mergedLibTask, timestamp);
    }

    public static void unregisterTask(MergedLibTask mergedLibTask) {
        mergedLibTaskHeap.remove(mergedLibTask.getIndex());
    }


    public static void tick() {
        int currentTick = Bukkit.getCurrentTick();
        while (!LibTaskHeap.isEmpty()) {
            HeapNode<LibTask> libTaskHeapNode = LibTaskHeap.get(0);
            LibTask libTask = libTaskHeapNode.getElement();
            int timestamp = libTask.getTimestamp();
            if (timestamp <= currentTick) {
                libTask.run();
                if (libTaskHeapNode.getIndex() >= 0) {
                    LibTaskHeap.update(libTaskHeapNode);
                }
            }
            else {
                break;
            }



        }

        while (!mergedLibTaskHeap.isEmpty()) {
            MergedLibTask mergedLibTask = mergedLibTaskHeap.get(0);
            int timestamp = mergedLibTask.getInt();
            if (timestamp <= currentTick) {
                mergedLibTask.run();
                if (mergedLibTask.getIndex() >= 0) {
                    mergedLibTaskHeap.update(mergedLibTask);
                }
            }
            else {
                break;
            }
        }
    }


//    public static void cancelTask(LibTask libTask) {
//        TIMESTAMP_MAP_HEAP.remove();
//    }

}
