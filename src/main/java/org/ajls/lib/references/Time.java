package org.ajls.lib.references;

import org.ajls.lib.Lib;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitScheduler;

@Deprecated
public class Time {

    @Deprecated  //use Bukkit.getCurrentTick()
    public static void startTimer() {
    }

    @Deprecated //use Bukkit.getCurrentTick()
    public static int getTime() {
        return Bukkit.getCurrentTick();
    }
}
