package org.ajls.lib.queue;

import org.ajls.lib.advanced.index.Indexed;

public class HeapNode<E> implements Indexed {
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


    public HeapNode(E element) {
        this.element = element;
    }
}
