package top.pinkoc.pinwarp;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class MeMenu {
    private static final int PAGE_SIZE = MenuUtil.WARP_SLOTS.length;
    private final PinWarp plugin;
    private final Player player;
    private final Inventory inventory;
    private final int page;

    public MeMenu(PinWarp var1, Player var2, int var3) {
        this.plugin = var1;
        this.player = var2;
        this.page = var3;
        this.inventory = Bukkit.createInventory(var2, 54, ChatColor.BLACK + var1.getLang().get("menu.me.title") + " " + (var3 + 1));
        this.populate();
    }

    private void populate() {
        this.inventory.clear();
        MenuUtil.fillPanes(this.inventory);
        List var1 = this.plugin.getWarpManager().getMyWarps(this.player);
        int var2 = this.page * PAGE_SIZE;
        int var3 = Math.min(var2 + PAGE_SIZE, var1.size());
        int var4 = 0;

        for (int var5 = var2; var5 < var3 && var4 < MenuUtil.WARP_SLOTS.length; var5++) {
            this.inventory.setItem(MenuUtil.WARP_SLOTS[var4], MenuUtil.warpItem(this.plugin, (Warp)var1.get(var5)));
            var4++;
        }

        int var6 = (int)Math.ceil((double)var1.size() / (double)PAGE_SIZE);
        if (var6 < 1) {
            var6 = 1;
        }

        if (this.page > 0) {
            this.inventory.setItem(47, this.navButton(Material.PAPER, this.plugin.getLang().color("menu.main.previous"), this.page + 1, var6));
        }

        if (var3 < var1.size()) {
            this.inventory.setItem(51, this.navButton(Material.PAPER, this.plugin.getLang().color("menu.main.next"), this.page + 1, var6));
        }

        this.inventory.setItem(49, MenuUtil.button(Material.PLAYER_HEAD, this.plugin.getLang().color("menu.me.back")));
    }

    private ItemStack navButton(Material var1, String var2, int var3, int var4) {
        ArrayList var5 = new ArrayList();
        var5.add(ChatColor.translateAlternateColorCodes('&', "&8▪ &7当前页码 &a" + var3));
        var5.add(ChatColor.translateAlternateColorCodes('&', "&8▪ &7总页码数 &a" + var4));
        return MenuUtil.button(var1, var2, var5);
    }

    public void open(Player var1) {
        var1.openInventory(this.inventory);
    }
}
