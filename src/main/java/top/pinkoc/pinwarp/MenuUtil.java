package top.pinkoc.pinwarp;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class MenuUtil {
    public static final int[] WARP_SLOTS = new int[]{20, 21, 22, 23, 24, 29, 30, 31, 32, 33};
    public static final int[] PANE_SLOTS = new int[]{0, 1, 2, 3, 5, 6, 7, 8, 9, 17, 18, 26, 27, 35, 36, 44, 46, 52};

    private MenuUtil() {
    }

    public static ItemStack paneItem() {
        ItemStack var0 = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta var1 = var0.getItemMeta();
        var1.setDisplayName(" ");
        var0.setItemMeta(var1);
        return var0;
    }

    public static void fillPanes(Inventory var0) {
        for (int var4 : PANE_SLOTS) {
            var0.setItem(var4, paneItem());
        }
    }

    public static ItemStack button(Material var0, String var1) {
        return button(var0, var1, null);
    }

    public static ItemStack button(Material var0, String var1, List<String> var2) {
        ItemStack var3 = new ItemStack(var0);
        ItemMeta var4 = var3.getItemMeta();
        var4.setDisplayName(var1);
        if (var2 != null && !var2.isEmpty()) {
            var4.setLore(var2);
        }

        var3.setItemMeta(var4);
        return var3;
    }

    public static Material iconMaterial(Warp var0) {
        Material var1;
        try {
            var1 = Material.valueOf(var0.getIcon());
        } catch (Exception var3) {
            var1 = Material.ENDER_PEARL;
        }

        if (var1 == Material.AIR) {
            var1 = Material.ENDER_PEARL;
        }

        return var1;
    }

    public static ItemStack warpItem(PinWarp var0, Warp var1) {
        return warpItem(var0, var1, var0.getLang().color("menu.main.hint"));
    }

    public static ItemStack warpItem(PinWarp var0, Warp var1, String var2) {
        ItemStack var3 = new ItemStack(iconMaterial(var1));
        ItemMeta var4 = var3.getItemMeta();
        var4.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&a" + var1.getName()));
        var4.getPersistentDataContainer().set(var0.warpKey(), PersistentDataType.STRING, var1.getName());
        ArrayList<String> var5 = new ArrayList<>();
        var5.add("");
        if (var1.isTopped()) {
            var5.add(var0.getLang().color("menu.main.topped").replace("%day%", formatRemain(var1.topRemainMillis())));
        }
        if (var0.getSettings().ratingEnabled()) {
            var5.add(
                var0.getLang()
                    .color("menu.main.rating")
                    .replace("%rating%", String.format("%.1f", var0.getWarpManager().averageRating(var1)))
                    .replace("%count%", String.valueOf(var0.getWarpManager().ratingCount(var1)))
                    .replace("%up%", String.valueOf(var1.getUpvotes()))
                    .replace("%down%", String.valueOf(var1.getDownvotes()))
            );
        }
        if (var0.getSettings().heatEnabled()) {
            var5.add(var0.getLang().color("menu.main.heat").replace("%heat%", String.valueOf(var1.getHeat())));
        }
        var5.add(var0.getLang().color("menu.main.visits") + var1.getVisits());
        var5.add(var0.getLang().color("menu.main.owner") + var0.getWarpManager().getOwnerName(var1));
        var5.add(var0.getLang().color("menu.main.price") + var1.getPrice());
        if (var0.getSettings().crossServerEnabled() && !var1.getServer().isEmpty()) {
            var5.add(var0.getLang().color("menu.main.server").replace("%server%", var1.getServer()));
        }
        var5.add("");
        var5.add(var2);
        var4.setLore(var5);
        var3.setItemMeta(var4);
        return var3;
    }

    public static String formatRemain(long var0) {
        if (var0 <= 0L) {
            return "0天";
        } else {
            long var2 = var0 / 60000L;
            long var4 = var2 / 1440L;
            long var6 = var2 / 60L % 24L;
            if (var4 > 0L) {
                return var4 + "天" + var6 + "小时";
            } else {
                long var8 = var2 % 60L;
                return var6 > 0L ? var6 + "小时" + var8 + "分" : var8 + "分";
            }
        }
    }

    public static ItemStack setAction(PinWarp var0, ItemStack var1, String var2) {
        ItemMeta var3 = var1.getItemMeta();
        if (var3 == null) {
            return var1;
        } else {
            var3.getPersistentDataContainer().set(var0.actionKey(), PersistentDataType.STRING, var2);
            var1.setItemMeta(var3);
            return var1;
        }
    }

    public static String getAction(PinWarp var0, ItemStack var1) {
        return var1 != null && var1.hasItemMeta()
            ? (String)var1.getItemMeta().getPersistentDataContainer().get(var0.actionKey(), PersistentDataType.STRING)
            : null;
    }

    /** 给物品打上地标名标签（用于菜单间识别） */
    public static ItemStack setWarpKey(PinWarp var0, ItemStack var1, String var2) {
        ItemMeta var3 = var1.getItemMeta();
        if (var3 != null) {
            var3.getPersistentDataContainer().set(var0.warpKey(), PersistentDataType.STRING, var2);
            var1.setItemMeta(var3);
        }
        return var1;
    }

    public static String warpNameFromItem(PinWarp var0, ItemStack var1) {
        if (var1 != null && var1.hasItemMeta()) {
            String var2 = (String)var1.getItemMeta().getPersistentDataContainer().get(var0.warpKey(), PersistentDataType.STRING);
            if (var2 == null) {
                String var3 = var1.getItemMeta().getDisplayName();
                if (var3 != null) {
                    var2 = ChatColor.stripColor(var3);
                }
            }

            return var2;
        } else {
            return null;
        }
    }
}
