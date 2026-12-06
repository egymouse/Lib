package org.ajls.lib.queue;

import org.ajls.lib.advanced.index.Indexed;

public class IntHeapNode implements Indexed {
    int value;
    int index = -1;

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    @Override
    public int getIndex() {
        return index;
    }

    @Override
    public void setIndex(int index) {
        this.index = index;
    }


    public IntHeapNode(int value) {
        this.value = value;
    }
}
