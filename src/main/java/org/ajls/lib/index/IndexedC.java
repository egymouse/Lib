package org.ajls.lib.index;

public class IndexedC implements Indexed{
    int index = -1;

    @Override
    public int getIndex() {
        return index;
    }

    @Override
    public void setIndex(int index) {
        this.index = index;
    }
}
