package org.ajls.lib.queue;

import org.ajls.lib.scheduler.MergedLibNotifyTask;
import org.ajls.lib.scheduler.MergedLibTask;
import org.bukkit.Bukkit;

import java.util.Comparator;

public class MergedLibTaskHeap<E extends MergedLibTask> extends MergedLibNotifyTask{

    private final Comparator<? super E> comparator;

    public MergedLibTaskHeap(Comparator<? super E> comparator) {
        this.comparator = comparator;
    }

    public MergedLibTaskHeap() {
        this(new Comparator<MergedLibTask>() {
            @Override
            public int compare(MergedLibTask o1, MergedLibTask o2) {
                int int1 = o1.getInt();
                int int2 = o2.getInt();
                if (int1 == int2) return 0;
                if (int1 == -1) return 1;
                if (int2 == -1) return -1;
                return Integer.compare(int1, int2);
            }
        });
    }


    @Override
    public int getInt() {
        if (isEmpty()) {
            return -1;
        }
        return get(0).getInt();
    }

    @Override
    public void setInt(int timestamp) {
        //对不起这个不支持更改
    }

    @Override
    public void run() {
        int currentTick = Bukkit.getCurrentTick();
        while (!this.isEmpty()) {
            E mergedLibTask = this.get(0);
            int timestamp = mergedLibTask.getInt();
            if (timestamp <= currentTick && timestamp != -1) {
                mergedLibTask.run();
                if (mergedLibTask.getIndex() >= 0) {
                    this.update(mergedLibTask);
                }
            }
            else {
                break;
            }
        }
    }



    private E[] heapArray = (E[]) new MergedLibTask[128]; // CraftBukkit - reduce default size
    private int size;


    public E insert(E heapNode) {
        if (heapNode.getIndex() >= 0) {
            throw new IllegalStateException("OW KNOWS!");
        } else {
            if (this.size == this.heapArray.length) {
                E[] newHeap = (E[]) new MergedLibTask[this.size << 1];
                System.arraycopy(this.heapArray, 0, newHeap, 0, this.size);
                this.heapArray = newHeap;
            }

            this.heapArray[this.size] = heapNode;
            heapNode.setIndex(this.size);
            this.siftUp(this.size++);

            if (heapNode instanceof MergedLibNotifyTask mergedLibNotifyTask) {
                mergedLibNotifyTask.setHeapToNotify(this);
            }
            notifyHeap();
            return heapNode;
        }
    }

    public void remove(int index) {
        if (index >= this.size || index < 0) {
            throw new IndexOutOfBoundsException();
        }

        E removed = this.heapArray[index];

        if (index == this.size - 1) {
            this.heapArray[--this.size] = null;
            if (index == 0) {
                notifyHeap();
            }
        }
        else {
            E last = this.heapArray[--this.size];
            this.heapArray[this.size] = null;

            this.heapArray[index] = last;
            last.setIndex(index);
            if (comparator.compare(removed, last) >= 0) {
                siftUp(index);
            }
            else {
                this.siftDown(index);
            }
        }

        removed.setIndex(-1);
    }

    public void clear() {
        while (this.size > 0) {
            heapArray[--this.size] = null;
        }
        notifyHeap();
    }

    public E get(int index) {
        if (index < 0 || index >= this.size) {
            throw new IndexOutOfBoundsException();
        }
        return this.heapArray[index];
    }

    public E pop() {
        E minNode = this.heapArray[0];

        this.heapArray[0] = this.heapArray[--this.size];
        this.heapArray[this.size] = null;
        if (this.size > 0) {
            this.siftDown(0);
        }

        minNode.setIndex(-1);
        return minNode;
    }


    public void update(E heapNode) {
        this.siftUp(heapNode.getIndex());
        this.siftDown(heapNode.getIndex());
    }

    public void updateElement(E heapNode, int newValue) {
        int oldValue = heapNode.getInt();
        heapNode.setInt(newValue);
        if (oldValue >= newValue) {
            this.siftUp(heapNode.getIndex());
        } else {
            this.siftDown(heapNode.getIndex());
        }
    }

    private void siftUp(int index) {
        E heapNode = this.heapArray[index];

        int parentIdx;
        for (; index > 0; index = parentIdx) {
            parentIdx = (index - 1) >> 1;
            E parentNode = this.heapArray[parentIdx];

            if (comparator.compare(heapNode, parentNode) >= 0) {
                break;
            }

            this.heapArray[index] = parentNode;
            parentNode.setIndex(index);
        }

        this.heapArray[index] = heapNode;
        heapNode.setIndex(index);

        if (index == 0) {
            notifyHeap();
        }
    }

    private void siftDown(int index) {
        int originalIndex = index;
        E heapNode = this.heapArray[index];

        while (true) {
            int leftChildIdx = 1 + (index << 1);
            int rightChildIdx = leftChildIdx + 1;

            if (leftChildIdx >= this.size) {
                break;
            }

            E leftNode = this.heapArray[leftChildIdx];

            E rightNode;


            E childNode = leftNode;
            int childIdx = leftChildIdx;


            if (rightChildIdx < this.size) {
                rightNode = this.heapArray[rightChildIdx];
                if (comparator.compare(leftNode, rightNode) >= 0) {
                    childNode = rightNode;
                    childIdx = rightChildIdx;
                }
            }

            if (comparator.compare(childNode, heapNode) >= 0) {
                break;
            }
            this.heapArray[index] = childNode;
            childNode.setIndex(index);
            index = childIdx;
        }

        this.heapArray[index] = heapNode;
        heapNode.setIndex(index);

        if (originalIndex == 0) {
            notifyHeap();
        }
    }

    public boolean isEmpty() {
        return this.size == 0;
    }

}
