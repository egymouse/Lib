package org.ajls.lib.queue;

import java.util.Comparator;
import java.util.NoSuchElementException;

public class IndexedIntBinaryHeap {
    

    public IndexedIntBinaryHeap() {
    }





    private IntHeapNode[] heap = new IntHeapNode[128]; // CraftBukkit - reduce default size
    private int size;


    public IntHeapNode insert(IntHeapNode heapNode) {
        if (heapNode.getIndex() >= 0) {
            throw new IllegalStateException("OW KNOWS!");
        } else {
            if (this.size == this.heap.length) {
                IntHeapNode[] newHeap = new IntHeapNode[this.size << 1];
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
        IntHeapNode last = this.heap[--size];
        this.heap[index] = last;
        last.setIndex(index);
        this.siftDown(index);
    }

    public void clear() {
        this.size = 0;
    }

    public IntHeapNode get(int index) {
        if (index < 0 || index >= this.size) {
            throw new IndexOutOfBoundsException();
        }
        return this.heap[index];
    }

    public IntHeapNode pop() {
        if (this.size == 0) {
            throw new NoSuchElementException();
        }
        IntHeapNode minNode = this.heap[0];

        this.heap[0] = this.heap[--this.size];
        this.heap[this.size] = null;
        if (this.size > 0) {
            this.siftDown(0);
        }

        minNode.setIndex(-1);
        return minNode;
    }

    public void updateElement(IntHeapNode heapNode, int newValue) {
        int oldValue = heapNode.getValue();
        heapNode.setValue(newValue);
        if (oldValue >= newValue) {
            this.siftUp(heapNode.getIndex());
        } else {
            this.siftDown(heapNode.getIndex());
        }
    }

    private void siftUp(int index) {
        IntHeapNode heapNode = this.heap[index];
        int element = heapNode.getValue();

        int parentIdx;
        for (; index > 0; index = parentIdx) {
            parentIdx = (index - 1) >> 1;
            IntHeapNode parentNode = this.heap[parentIdx];

            if (element >= parentNode.getValue()) {
                break;
            }

            this.heap[index] = parentNode;
            parentNode.setIndex(index);
        }

        this.heap[index] = heapNode;
        heapNode.setIndex(index);
    }

    private void siftDown(int index) {
        IntHeapNode heapNode = this.heap[index];
        int value = heapNode.getValue();

        while (true) {
            int leftChildIdx = 1 + (index << 1);
            int rightChildIdx = leftChildIdx + 1;

            if (leftChildIdx >= this.size) {
                break;
            }

            IntHeapNode leftNode = this.heap[leftChildIdx];
            int leftValue = leftNode.getValue();

            IntHeapNode rightNode;
            int rightValue;


            IntHeapNode childNode = leftNode;
            int childValue = leftValue;
            int childIdx = leftChildIdx;


            if (rightChildIdx < this.size) {
                rightNode = this.heap[rightChildIdx];
                rightValue = rightNode.getValue();
                if (leftValue >= rightValue) {
                    childNode = rightNode;
                    childValue = rightValue;
                    childIdx = rightChildIdx;
                }
            }

            if (childValue >= value) {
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
