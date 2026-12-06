package org.ajls.lib.scheduler;

import org.ajls.lib.queue.IndexedIntBinaryHeap;
import org.ajls.lib.queue.IntHeapNode;
import org.bukkit.Bukkit;

public class LibScheduler {
    private static final IndexedIntBinaryHeap TIMESTAMP_HEAP = new IndexedIntBinaryHeap();


    public static IndexedIntBinaryHeap getTimestampHeap() {
        return TIMESTAMP_HEAP;
    }

    public static void tick() {
        while (!LibScheduler.getTimestampHeap().isEmpty()) {
            IntHeapNode node = LibScheduler.getTimestampHeap().get(0);
            int timestamp = node.getValue();
            int currentTick = Bukkit.getCurrentTick();
            if (timestamp > currentTick) {
                break;
            }
            LibScheduler.getTimestampHeap().pop();
        }
    }

}
