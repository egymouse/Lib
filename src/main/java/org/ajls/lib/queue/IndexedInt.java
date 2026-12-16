package org.ajls.lib.queue;

import org.ajls.lib.index.Indexed;
import org.ajls.lib.integer.Int;
import org.checkerframework.checker.units.qual.K;

public class IndexedInt implements IndexedIntI {
    private int value;
    private int index = -1;
    @Override
    public int getIndex() {
        return index;
    }

    @Override
    public void setIndex(int index) {
        this.index = index;
    }

    @Override
    public int getInt() {
        return value;
    }

    @Override
    public void setInt(int intValue) {
        this.value = intValue;
    }

    public IndexedInt(int value) {
        this.value = value;
    }
}
