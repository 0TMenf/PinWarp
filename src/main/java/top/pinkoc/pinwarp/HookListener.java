package top.pinkoc.pinwarp;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginEnableEvent;

public class HookListener implements Listener {
    private final PinWarp plugin;

    public HookListener(PinWarp var1) {
        this.plugin = var1;
    }

    @EventHandler
    public void onPluginEnable(PluginEnableEvent var1) {
        this.plugin.getHookManager().setup();
        String var2 = var1.getPlugin().getName();
        if ("PlaceholderAPI".equalsIgnoreCase(var2)) {
            this.plugin.setupPlaceholderAPI();
        } else {
            if ("floodgate".equalsIgnoreCase(var2) && this.plugin.getBedrockForm() == null && this.plugin.getSettings().bedrockEnabled()) {
                this.plugin.tryEnableBedrockForm();
            }
        }
    }
}
