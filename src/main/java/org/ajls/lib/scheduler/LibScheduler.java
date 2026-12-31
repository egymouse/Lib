package org.ajls.lib.scheduler;

import org.ajls.lib.queue.HeapNode;
import org.ajls.lib.queue.IndexedBinaryHeap;
import org.ajls.lib.queue.MergedLibTaskHeap;
import org.bukkit.Bukkit;

import java.util.Comparator;

public class LibScheduler {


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
        mergedLibTaskHeap.run();
    }


//    public static void cancelTask(LibTask libTask) {
//        TIMESTAMP_MAP_HEAP.remove();
//    }

}
