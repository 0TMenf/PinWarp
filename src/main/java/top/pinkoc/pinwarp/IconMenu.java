package top.pinkoc.pinwarp;

import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class IconMenu {
    private final PinWarp plugin;
    private final Inventory inventory;

    public IconMenu(PinWarp var1, Player var2, int var3) {
        this.plugin = var1;
        this.inventory = Bukkit.createInventory(var2, 54, ChatColor.BLUE + var1.getLang().get("menu.icon.title") + " " + (var3 + 1));
        this.populate(var2);
    }

    private void populate(Player var1) {
        this.inventory.clear();
        MenuUtil.fillPanes(this.inventory);
        List<Warp> var2 = this.plugin.getWarpManager().getMyWarps(var1);
        int var3 = 0;

        for (Warp var5 : var2) {
            if (var3 >= MenuUtil.WARP_SLOTS.length) {
                break;
            }

            ItemStack var6 = MenuUtil.warpItem(this.plugin, var5, this.plugin.getLang().color("menu.icon.click"));
            this.inventory.setItem(MenuUtil.WARP_SLOTS[var3], var6);
            var3++;
        }
    }

    public void open(Player var1) {
        var1.openInventory(this.inventory);
    }
}
