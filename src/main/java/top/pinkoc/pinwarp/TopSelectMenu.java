package top.pinkoc.pinwarp;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class TopSelectMenu {
    private static final int PAGE_SIZE = MenuUtil.WARP_SLOTS.length;
    private final PinWarp plugin;
    private final Player player;
    private final Inventory inventory;
    private final int page;

    public TopSelectMenu(PinWarp var1, Player var2, int var3) {
        this.plugin = var1;
        this.player = var2;
        this.page = var3;
        this.inventory = Bukkit.createInventory(var2, 54, ChatColor.BLACK + var1.getLang().get("menu.top.select.title") + " " + (var3 + 1));
        this.populate();
    }

    public static String titlePrefix(PinWarp var0) {
        return ChatColor.BLACK + var0.getLang().get("menu.top.select.title");
    }

    private void populate() {
        this.inventory.clear();
        MenuUtil.fillPanes(this.inventory);
        List var1 = this.plugin.getWarpManager().getMyWarps(this.player);
        int var2 = this.page * PAGE_SIZE;
        int var3 = Math.min(var2 + PAGE_SIZE, var1.size());
        int var4 = 0;

        for (int var5 = var2; var5 < var3 && var4 < MenuUtil.WARP_SLOTS.length; var5++) {
            Warp var6 = (Warp)var1.get(var5);
            String var7 = var6.isTopped() ? this.plugin.getLang().color("menu.top.select.topped") : this.plugin.getLang().color("menu.top.select.select");
            this.inventory.setItem(MenuUtil.WARP_SLOTS[var4], MenuUtil.warpItem(this.plugin, var6, var7));
            var4++;
        }

        int var8 = (int)Math.ceil((double)var1.size() / (double)PAGE_SIZE);
        if (var8 < 1) {
            var8 = 1;
        }

        if (this.page > 0) {
            this.inventory.setItem(47, this.nav(Material.PAPER, this.plugin.getLang().color("menu.main.previous"), this.page + 1, var8));
        }

        if (var3 < var1.size()) {
            this.inventory.setItem(51, this.nav(Material.PAPER, this.plugin.getLang().color("menu.main.next"), this.page + 1, var8));
        }

        ItemStack var9 = MenuUtil.button(Material.PLAYER_HEAD, this.plugin.getLang().color("menu.pay.back"));
        this.inventory.setItem(49, MenuUtil.setAction(this.plugin, var9, "topselect.back"));
    }

    private ItemStack nav(Material var1, String var2, int var3, int var4) {
        ArrayList var5 = new ArrayList();
        var5.add(ChatColor.translateAlternateColorCodes('&', "&8▪ &7当前页码 &a" + var3));
        var5.add(ChatColor.translateAlternateColorCodes('&', "&8▪ &7总页码数 &a" + var4));
        return MenuUtil.button(var1, var2, var5);
    }

    public void open(Player var1) {
        var1.openInventory(this.inventory);
    }
}
