package org.ajls.lib.queue;

import org.ajls.lib.index.Indexed;

public class IntHeapNode implements Indexed {
    int value;
    int index = -1;

    public final int getValue() {
        return value;
    }

    public final void setValue(int value) {
        this.value = value;
    }

    @Override
    public final int getIndex() {
        return index;
    }

    @Override
    public final void setIndex(int index) {
        this.index = index;
    }


    public IntHeapNode(int value) {
        this.value = value;
    }
}
