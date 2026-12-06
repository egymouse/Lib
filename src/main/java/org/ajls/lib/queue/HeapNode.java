package org.ajls.lib.queue;

import org.ajls.lib.advanced.index.Index;

public class HeapNode<E> implements Index{
    E element;
    int index = -1;

    public E getElement() {
        return element;
    }

    public void setElement(E element) {
        this.element = element;
    }

    @Override
    public int getIndex() {
        return index;
    }

    @Override
    public void setIndex(int index) {
        this.index = index;
    }


    public HeapNode(E element, int index) {
        this.element = element;
        this.index = index;
    }
}
