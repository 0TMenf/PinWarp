package top.pinkoc.pinwarp;

import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/** 付费地标传送确认 GUI */
public class TeleportConfirmMenu {
    private final PinWarp plugin;
    private final Warp warp;
    private final Inventory inventory;

    public TeleportConfirmMenu(PinWarp var1, Player var2, Warp var3) {
        this.plugin = var1;
        this.warp = var3;
        this.inventory = Bukkit.createInventory(var2, 27, ChatColor.BLACK + var1.getLang().get("menu.confirm.title"));
        this.populate();
    }

    private void populate() {
        int[] var1 = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 13, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26};
        for (int var5 : var1) {
            this.inventory.setItem(var5, MenuUtil.paneItem());
        }

        // 确认
        ArrayList<String> var6 = new ArrayList<>();
        double var2 = this.warp.getPrice();
        for (String var7 : this.plugin.getLang().getList("menu.confirm.confirmLore")) {
            var6.add(
                ChatColor.translateAlternateColorCodes('&', var7)
                    .replace("%price%", WarpManager.trimForDisplay(var2))
                    .replace("%money%", WarpManager.trimForDisplay(this.plugin.getHookManager().getBalance(this.playerOf(), PayType.VAULT)))
                    .replace("%warp%", this.warp.getName())
            );
        }
        ItemStack var8 = MenuUtil.button(Material.LIME_DYE, this.plugin.getLang().color("menu.confirm.confirm"), var6);
        // 用 warpKey 标记，方便监听器识别目标地标
        ItemStack var11 = MenuUtil.setWarpKey(this.plugin, var8, this.warp.getName());
        this.inventory.setItem(11, MenuUtil.setAction(this.plugin, var11, "tp.confirm"));

        // 取消
        ItemStack var9 = MenuUtil.button(Material.RED_DYE, this.plugin.getLang().color("menu.confirm.cancel"));
        this.inventory.setItem(15, MenuUtil.setAction(this.plugin, var9, "tp.cancel"));
    }

    private Player playerOf() {
        return (Player) this.inventory.getHolder();
    }

    public Warp getWarp() {
        return this.warp;
    }

    public void open(Player var1) {
        var1.openInventory(this.inventory);
    }
}
