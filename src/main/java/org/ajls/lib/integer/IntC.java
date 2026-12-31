package org.ajls.lib.integer;

public class IntC implements Int{

    int integer;
    @Override
    public int getInt() {
        return integer;
    }

    @Override
    public void setInt(int intValue) {
        this.integer = intValue;
    }
}
