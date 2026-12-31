package org.ajls.lib.queue;

import org.ajls.lib.scheduler.LibTask;
import org.ajls.lib.scheduler.MergedLibTask;

import java.util.Comparator;

public class MergedLibTaskHeap<E extends MergedLibTask> extends MergedLibTask{

    private final Comparator<? super E> comparator;

    public MergedLibTaskHeap(Comparator<? super E> comparator) {
        this.comparator = comparator;
    }

    public MergedLibTaskHeap() {
        this(new Comparator<MergedLibTask>() {
            @Override
            public int compare(MergedLibTask o1, MergedLibTask o2) {
                return Integer.compare(o1.getInt(), o2.getInt());
            }
        });
    }


    @Override
    public int getInt() {
        if (isEmpty()) {
            return Integer.MAX_VALUE;
        }
        return get(0).getInt();
    }

    public void setInt(int timestamp) {
        //对不起这个不支持更改
    }


    private E[] heap = (E[]) new MergedLibTask[128]; // CraftBukkit - reduce default size
    private int size;


    public E insert(E heapNode) {
        if (heapNode.getIndex() >= 0) {
            throw new IllegalStateException("OW KNOWS!");
        } else {
            if (this.size == this.heap.length) {
                E[] newHeap = (E[]) new MergedLibTask[this.size << 1];
                System.arraycopy(this.heap, 0, newHeap, 0, this.size);
                this.heap = newHeap;
            }

            this.heap[this.size] = heapNode;
            heapNode.setIndex(this.size);
            this.siftUp(this.size++);
            return heapNode;
        }
    }

    public void remove(int index) {
        if (index >= this.size || index < 0) {
            throw new IndexOutOfBoundsException();
        }

        E removed = this.heap[index];

        if (index == this.size - 1) {
            this.heap[--this.size] = null;
        }
        else {
            E last = this.heap[--this.size];
            this.heap[this.size] = null;

            this.heap[index] = last;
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
            heap[--this.size] = null;
        }
    }

    public E get(int index) {
        if (index < 0 || index >= this.size) {
            throw new IndexOutOfBoundsException();
        }
        return this.heap[index];
    }

    public E pop() {
        E minNode = this.heap[0];

        this.heap[0] = this.heap[--this.size];
        this.heap[this.size] = null;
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
        E heapNode = this.heap[index];

        int parentIdx;
        for (; index > 0; index = parentIdx) {
            parentIdx = (index - 1) >> 1;
            E parentNode = this.heap[parentIdx];

            if (comparator.compare(heapNode, parentNode) >= 0) {
                break;
            }

            this.heap[index] = parentNode;
            parentNode.setIndex(index);
        }

        this.heap[index] = heapNode;
        heapNode.setIndex(index);
    }

    private void siftDown(int index) {
        E heapNode = this.heap[index];

        while (true) {
            int leftChildIdx = 1 + (index << 1);
            int rightChildIdx = leftChildIdx + 1;

            if (leftChildIdx >= this.size) {
                break;
            }

            E leftNode = this.heap[leftChildIdx];

            E rightNode;


            E childNode = leftNode;
            int childIdx = leftChildIdx;


            if (rightChildIdx < this.size) {
                rightNode = this.heap[rightChildIdx];
                if (comparator.compare(leftNode, rightNode) >= 0) {
                    childNode = rightNode;
                    childIdx = rightChildIdx;
                }
            }

            if (comparator.compare(childNode, heapNode) >= 0) {
                break;
            }
            this.heap[index] = childNode;
            childNode.setIndex(index);
            index = childIdx;
        }

        this.heap[index] = heapNode;
        heapNode.setIndex(index);
    }

    public boolean isEmpty() {
        return this.size == 0;
    }

}
