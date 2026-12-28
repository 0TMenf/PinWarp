package top.pinkoc.pinwarp;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class WarpMenu {
    private static final int PAGE_SIZE = MenuUtil.WARP_SLOTS.length;
    private final PinWarp plugin;
    private final Inventory inventory;
    private final int page;

    public WarpMenu(PinWarp var1, Player var2, int var3) {
        this.plugin = var1;
        this.page = var3;
        this.inventory = Bukkit.createInventory(var2, 54, ChatColor.BLACK + var1.getLang().get("menu.main.title") + " " + (var3 + 1));
        this.populate();
    }

    private void populate() {
        this.inventory.clear();
        MenuUtil.fillPanes(this.inventory);
        ItemStack var1 = MenuUtil.button(
            Material.PAINTING, this.plugin.getLang().color("menu.main.info"), this.plugin.getLang().colorList("menu.main.infoLore")
        );
        this.inventory.setItem(4, var1);
        if (this.plugin.getSettings().topEnabled()) {
            int[] var2 = this.plugin.getSettings().topSlots();

            for (int var3 = 0; var3 < var2.length; var3++) {
                Warp var4 = this.plugin.getWarpManager().getToppedAt(var3 + 1);
                if (var4 != null) {
                    this.inventory.setItem(var2[var3], MenuUtil.warpItem(this.plugin, var4, this.plugin.getLang().color("menu.main.hint")));
                } else {
                    this.inventory.setItem(var2[var3], this.topSlotButton(var3 + 1));
                }
            }
        }

        List var7 = this.plugin.getWarpManager().getListWarps();
        int var8 = this.page * PAGE_SIZE;
        int var9 = Math.min(var8 + PAGE_SIZE, var7.size());
        int var5 = 0;

        for (int var6 = var8; var6 < var9 && var5 < MenuUtil.WARP_SLOTS.length; var6++) {
            this.inventory.setItem(MenuUtil.WARP_SLOTS[var5], MenuUtil.warpItem(this.plugin, (Warp)var7.get(var6)));
            var5++;
        }

        int var10 = (int)Math.ceil((double)var7.size() / (double)PAGE_SIZE);
        if (var10 < 1) {
            var10 = 1;
        }

        if (this.page > 0) {
            this.inventory.setItem(47, this.navButton(Material.PAPER, this.plugin.getLang().color("menu.main.previous"), this.page + 1, var10));
        }

        if (var9 < var7.size()) {
            this.inventory.setItem(51, this.navButton(Material.PAPER, this.plugin.getLang().color("menu.main.next"), this.page + 1, var10));
        }

        this.inventory.setItem(45, MenuUtil.button(Material.NETHER_WART, this.plugin.getLang().color("menu.main.create")));
        this.inventory.setItem(48, MenuUtil.button(Material.OAK_SIGN, this.plugin.getLang().color("menu.main.rename")));
        this.inventory.setItem(49, MenuUtil.button(Material.ITEM_FRAME, this.plugin.getLang().color("menu.main.icon")));
        this.inventory.setItem(50, MenuUtil.button(Material.PLAYER_HEAD, this.plugin.getLang().color("menu.main.me")));
        this.inventory.setItem(53, MenuUtil.button(Material.BARRIER, this.plugin.getLang().color("menu.main.delete")));
    }

    private ItemStack topSlotButton(int var1) {
        ItemStack var2 = MenuUtil.button(this.plugin.getSettings().topMaterial(), this.plugin.getSettings().topName(), this.plugin.getSettings().topLore());
        return MenuUtil.setAction(this.plugin, var2, "top.slot:" + var1);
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
