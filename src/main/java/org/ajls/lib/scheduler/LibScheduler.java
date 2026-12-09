package org.ajls.lib.scheduler;

import org.ajls.lib.collections.TimestampMap;
import org.ajls.lib.queue.HeapNode;
import org.ajls.lib.queue.IndexedBinaryHeap;
import org.ajls.lib.queue.IndexedIntBinaryHeap;
import org.ajls.lib.queue.IntHeapNode;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.Comparator;

public class LibScheduler {
    private static final IndexedBinaryHeap<HeapNode<? extends TimestampMap<?>>, ? extends TimestampMap<?>> TIMESTAMP_MAP_HEAP
            = new IndexedBinaryHeap<HeapNode<? extends TimestampMap<?>>, TimestampMap<?>>(
            new Comparator<TimestampMap<?>>() {
                @Override
                public int compare(TimestampMap o1, TimestampMap o2) {
                    int left = o1.getHeap().get(0).getValue();
                    int right = o2.getHeap().get(0).getValue();
                    return Integer.compare(left, right);
                }
            }
    );
    //todo 维护一个堆的堆很麻烦 尤其是内部堆tick的时候你怎么知道这个堆是否注册，如果注册是否更新了顶部元素


    public static IndexedBinaryHeap<HeapNode<? extends TimestampMap<?>>, ? extends TimestampMap<?>> getTimestampMapHeap() {
        return TIMESTAMP_MAP_HEAP;
    }

    public static ArrayList<TimestampMap<?>> timestampMapsToTick = new ArrayList<>();

    public static void registerTimestampMap(TimestampMap<?> timestampMap) {
        timestampMapsToTick.add(timestampMap);
    }

    public static void tick() {
//        for (IndexedIntBinaryHeap heap : timestampMapsToTick) {
//            while (!heap.isEmpty()) {
//                IntHeapNode node = heap.get(0);
//                int timestamp = node.getValue();
//                if (timestamp > currentTick) {
//                    break;
//                }
//                heap.pop();
//            }
//        }
        while (!TIMESTAMP_MAP_HEAP.isEmpty()) {
            HeapNode<? extends TimestampMap<?>> test = TIMESTAMP_MAP_HEAP.get(0);
            TimestampMap<?> test2 = test.getElement();
            TimestampMap<?> timestampMap = TIMESTAMP_MAP_HEAP.get(0).getElement();
            if (!timestampMap.tick()) {
                break;
            }
        }
    }

}
