package org.ajls.lib.queue;

import org.ajls.lib.advanced.index.Index;

import java.util.Comparator;

public class IndexedBinaryHeap<E extends Index> {

    private final Comparator<? super E> comparator;

    public IndexedBinaryHeap(Comparator<? super E> comparator) {
        this.comparator = comparator;
    }





    private HeapNode<E>[] heap = new HeapNode[128]; // CraftBukkit - reduce default size
    private int size;


    public HeapNode<E> insert(HeapNode<E> heapNode) {
        if (heapNode.getIndex() >= 0) {
            throw new IllegalStateException("OW KNOWS!");
        } else {
            if (this.size == this.heap.length) {
                HeapNode[] newHeap = new HeapNode[this.size << 1];
                System.arraycopy(this.heap, 0, newHeap, 0, this.size);
                this.heap = newHeap;
            }

            this.heap[this.size] = heapNode;
            heapNode.setIndex(this.size);
            this.siftUp(this.size++);
            return heapNode;
        }
    }

    public void clear() {
        this.size = 0;
    }

    public HeapNode<E> pop() {
        HeapNode minNode = this.heap[0];

        this.heap[0] = this.heap[--this.size];
        this.heap[this.size] = null;
        if (this.size > 0) {
            this.siftDown(0);
        }

        minNode.setIndex(-1);
        return minNode;
    }

    public void updateElement(HeapNode<E> heapNode, E newElement) {
        E oldElement = heapNode.getElement();
        heapNode.setElement(newElement);
        int cmp = comparator.compare(oldElement, newElement);
        if (cmp <= 0) {
            this.siftUp(heapNode.getIndex());
        } else {
            this.siftDown(heapNode.getIndex());
        }
    }

    private void siftUp(int index) {
        HeapNode<E> heapNode = this.heap[index];
        E element = heapNode.getElement();

        int parentIdx;
        for (; index > 0; index = parentIdx) {
            parentIdx = (index - 1) >> 1;
            HeapNode<E> parentNode = this.heap[parentIdx];

            if (comparator.compare(element, parentNode.getElement()) >= 0) {
                break;
            }

            this.heap[index] = parentNode;
            parentNode.setIndex(index);
        }

        this.heap[index] = heapNode;
        heapNode.setIndex(index);
    }

    private void siftDown(int index) {
        HeapNode<E> heapNode = this.heap[index];
        E element = heapNode.getElement();

        while (true) {
            int leftChildIdx = 1 + (index << 1);
            int rightChildIdx = leftChildIdx + 1;

            if (leftChildIdx >= this.size) {
                break;
            }

            HeapNode<E> leftNode = this.heap[leftChildIdx];
            E leftElement = leftNode.getElement();

            HeapNode<E> rightNode;
            E rightElement;


            HeapNode<E> childNode = leftNode;
            E childElement = leftElement;
            int childIdx = leftChildIdx;


            if (rightChildIdx < this.size) {
                rightNode = this.heap[rightChildIdx];
                rightElement = rightNode.getElement();
                if (comparator.compare(leftElement, rightElement) >= 0) {
                    childNode = rightNode;
                    childElement = rightElement;
                    childIdx = rightChildIdx;
                }
            }

            if (comparator.compare(childElement, element) >= 0) {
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
