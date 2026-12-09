package org.ajls.lib.queue;

import org.ajls.lib.index.Indexed;

public class HeapNode<E> implements Indexed {
    E element;
    int index = -1;

    public final E getElement() {
        return element;
    }

    public final void setElement(E element) {
        this.element = element;
    }

    @SuppressWarnings("unchecked")
    public <T> HeapNode<T> widen() {
        return (HeapNode<T>) this;
    }

    @Override
    public final int getIndex() {
        return index;
    }

    @Override
    public final void setIndex(int index) {
        this.index = index;
    }


    public HeapNode(E element) {
        this.element = element;
    }
}
