package org.ajls.lib.queue;

import java.util.Comparator;

public class IndexedBinaryHeap<N extends HeapNode<E>, E> {

    private final Comparator<? super E> comparator;

    public IndexedBinaryHeap(Comparator<? super E> comparator) {
        this.comparator = comparator;
    }





    private N[] heap = (N[]) new Object[128]; // CraftBukkit - reduce default size
    private int size;


    public N insert(N heapNode) {
        if (heapNode.getIndex() >= 0) {
            throw new IllegalStateException("OW KNOWS!");
        } else {
            if (this.size == this.heap.length) {
                N[] newHeap = (N[]) new Object[this.size << 1];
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

        N removed = this.heap[index];

        if (index == this.size - 1) {
            this.heap[--this.size] = null;
        }
        else {
            N last = this.heap[--this.size];
            this.heap[this.size] = null;

            this.heap[index] = last;
            last.setIndex(index);
            if (comparator.compare(removed.getElement(), last.getElement()) >= 0) {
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

    public N get(int index) {
        if (index < 0 || index >= this.size) {
            throw new IndexOutOfBoundsException();
        }
        return this.heap[index];
    }

    public N pop() {
        N minNode = this.heap[0];

        this.heap[0] = this.heap[--this.size];
        this.heap[this.size] = null;
        if (this.size > 0) {
            this.siftDown(0);
        }

        minNode.setIndex(-1);
        return minNode;
    }

    public void updateElement(N heapNode, E newElement) {
        E oldElement = heapNode.getElement();
        heapNode.setElement(newElement);
        int cmp = comparator.compare(oldElement, newElement);
        if (cmp >= 0) {
            this.siftUp(heapNode.getIndex());
        } else {
            this.siftDown(heapNode.getIndex());
        }
    }

    public void update(N heapNode) {
        this.siftUp(heapNode.getIndex());
        this.siftDown(heapNode.getIndex());
    }

    private void siftUp(int index) {
        N heapNode = this.heap[index];
        E element = heapNode.getElement();

        int parentIdx;
        for (; index > 0; index = parentIdx) {
            parentIdx = (index - 1) >> 1;
            N parentNode = this.heap[parentIdx];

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
        N heapNode = this.heap[index];
        E element = heapNode.getElement();

        while (true) {
            int leftChildIdx = 1 + (index << 1);
            int rightChildIdx = leftChildIdx + 1;

            if (leftChildIdx >= this.size) {
                break;
            }

            N leftNode = this.heap[leftChildIdx];
            E leftElement = leftNode.getElement();

            N rightNode;
            E rightElement;


            N childNode = leftNode;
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
