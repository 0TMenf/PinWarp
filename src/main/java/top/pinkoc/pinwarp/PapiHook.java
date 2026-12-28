package top.pinkoc.pinwarp;

import java.util.ArrayList;
import java.util.List;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

public class PapiHook extends PlaceholderExpansion {
    private static final String SUFFIX = "_warpnum";
    private final PinWarp plugin;

    public PapiHook(PinWarp var1) {
        this.plugin = var1;
    }

    public String getIdentifier() {
        return "pinwarp";
    }

    public String getAuthor() {
        return "_Menf_";
    }

    public String getVersion() {
        return this.plugin.getDescription().getVersion();
    }

    public boolean persist() {
        return true;
    }

    public List<String> getPlaceholders() {
        ArrayList var1 = new ArrayList();
        var1.add("%pinwarp_<玩家名>_warpnum%");
        var1.add("%pinwarp_warpnum%");
        return var1;
    }

    public String onRequest(OfflinePlayer var1, String var2) {
        if (var2 == null) {
            return "0";
        } else {
            String var3 = var2.toLowerCase();
            String var4;
            if (var3.equals("warpnum")) {
                if (var1 == null || var1.getName() == null) {
                    return "0";
                }

                var4 = var1.getName();
            } else {
                if (!var3.endsWith("_warpnum")) {
                    return null;
                }

                var4 = var2.substring(0, var2.length() - "_warpnum".length());
                if (var4.isEmpty()) {
                    if (var1 == null || var1.getName() == null) {
                        return "0";
                    }

                    var4 = var1.getName();
                }
            }

            try {
                return String.valueOf(this.plugin.getWarpManager().countWarpsOfName(var4));
            } catch (Throwable var6) {
                return "0";
            }
        }
    }

    public static void register(PinWarp var0) {
        new PapiHook(var0).register();
    }
}
