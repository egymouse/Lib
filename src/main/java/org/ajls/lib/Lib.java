package org.ajls.lib;

import org.ajls.lib.advanced.inventory.InventoryA;
import org.ajls.lib.advanced.inventory.InventoryListener;
import org.ajls.lib.command.D;
import org.ajls.lib.command.Rl;
import org.ajls.lib.internal.dispatcher.EventDispatcher;
import org.ajls.lib.internal.registry.BukkitEventBinder;
import org.ajls.lib.listeners.GeneralListener;
import org.ajls.lib.references.Time;
import org.ajls.lib.scheduler.LibScheduler;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;

public final class Lib extends JavaPlugin {
    static Lib plugin;
    private EventDispatcher dispatcher;
    private BukkitEventBinder binder;
    public static Lib getLib() {return plugin;}

    @Override
    public void onEnable() {
        // Plugin startup logic
        plugin = this;
        dispatcher = new EventDispatcher();
        binder = new BukkitEventBinder(this, dispatcher);

        getServer().getPluginManager().registerEvents(new GeneralListener(), this);
        getServer().getPluginManager().registerEvents(new InventoryListener(), this);
        getCommand("d").setExecutor(new D());
        getCommand("rl").setExecutor(new Rl());


//        BukkitScheduler bukkitScheduler = Bukkit.getServer().getScheduler();
//        bukkitScheduler.runTaskTimer(Lib.getLib(), () -> {
//            LibScheduler.
//        },1 ,1);


    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public EventDispatcher getDispatcher() {
        return dispatcher;
    }

    public BukkitEventBinder getBinder() {
        return binder;
    }
}
