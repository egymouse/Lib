package org.ajls.lib.scheduler;


public interface LibTask {
    public int getTimestamp();

    public void tick();
}
