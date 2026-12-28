package top.pinkoc.pinwarp;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * 地标操作菜单：传送 / 评分 / 顶 / 踩 / 偏移设置 / 定价
 * 左键点地标进入此菜单，全程 GUI。
 */
public class WarpActionMenu {
    private final PinWarp plugin;
    private final Warp warp;
    private final Inventory inventory;

    public WarpActionMenu(PinWarp var1, Player var2, Warp var3) {
        this.plugin = var1;
        this.warp = var3;
        this.inventory = Bukkit.createInventory(var2, 54, ChatColor.BLACK + var1.getLang().get("menu.action.title"));
        this.populate();
    }

    private void populate() {
        this.inventory.clear();
        MenuUtil.fillPanes(this.inventory);
        Player var1 = (Player) this.inventory.getHolder();

        // 中央：地标信息
        this.inventory.setItem(13, MenuUtil.warpItem(this.plugin, this.warp, this.plugin.getLang().color("menu.action.hint")));

        // 传送
        this.inventory.setItem(32, MenuUtil.setAction(this.plugin,
            MenuUtil.button(Material.LIME_DYE, this.plugin.getLang().color("menu.action.teleport")), "action.teleport"));

        // 评分
        if (this.plugin.getSettings().ratingEnabled()) {
            this.inventory.setItem(12, MenuUtil.setAction(this.plugin,
                MenuUtil.button(Material.NETHER_STAR, this.plugin.getLang().color("menu.action.rate")), "action.rate"));
        }

        // 顶 / 踩（注意：不能占用中央 13 号槽位的地标信息物品）
        if (this.plugin.getSettings().heatEnabled()) {
            ArrayList<String> var2 = new ArrayList<>();
            for (String var5 : this.plugin.getLang().getList("menu.action.heatupLore")) {
                var2.add(this.fill(var5));
            }
            this.inventory.setItem(14, MenuUtil.setAction(this.plugin,
                MenuUtil.button(Material.SUNFLOWER, this.plugin.getLang().color("menu.action.heatup"), var2), "action.heatup"));

            ArrayList<String> var3 = new ArrayList<>();
            for (String var6 : this.plugin.getLang().getList("menu.action.heatdownLore")) {
                var3.add(this.fill(var6));
            }
            this.inventory.setItem(15, MenuUtil.setAction(this.plugin,
                MenuUtil.button(Material.REDSTONE, this.plugin.getLang().color("menu.action.heatdown"), var3), "action.heatdown"));
        }

        // 地标主人：偏移设置 / 定价
        if (this.warp.getOwner().equals(var1.getUniqueId().toString()) || var1.hasPermission("pinwarp.admin")) {
            ArrayList<String> var7 = new ArrayList<>();
            for (String var8 : this.plugin.getLang().getList("menu.action.offsetLore")) {
                var7.add(ChatColor.translateAlternateColorCodes('&', var8)
                    .replace("%radius%", String.valueOf(this.warp.getOffsetRadius())));
            }
            this.inventory.setItem(16, MenuUtil.setAction(this.plugin,
                MenuUtil.button(Material.CLOCK, this.plugin.getLang().color("menu.action.offset"), var7), "action.offset"));

            this.inventory.setItem(10, MenuUtil.setAction(this.plugin,
                MenuUtil.button(Material.EMERALD, this.plugin.getLang().color("menu.action.price")), "action.price"));
        }

        // 返回
        this.inventory.setItem(49, MenuUtil.setAction(this.plugin,
            MenuUtil.button(Material.PLAYER_HEAD, this.plugin.getLang().color("menu.pay.back")), "action.back"));
    }

    private String fill(String var1) {
        return ChatColor.translateAlternateColorCodes('&', var1)
            .replace("%vault-up%", WarpManager.trimForDisplay(this.plugin.getSettings().heatUpPrice(PayType.VAULT)))
            .replace("%vault-down%", WarpManager.trimForDisplay(this.plugin.getSettings().heatDownPrice(PayType.VAULT)))
            .replace("%point-up%", WarpManager.trimForDisplay(this.plugin.getSettings().heatUpPrice(PayType.POINT)))
            .replace("%point-down%", WarpManager.trimForDisplay(this.plugin.getSettings().heatDownPrice(PayType.POINT)))
            .replace("%amount-up%", String.valueOf(this.plugin.getSettings().heatUpAmount()))
            .replace("%amount-down%", String.valueOf(this.plugin.getSettings().heatDownAmount()))
            .replace("%heat%", String.valueOf(this.warp.getHeat()))
            .replace("%up%", String.valueOf(this.warp.getUpvotes()))
            .replace("%down%", String.valueOf(this.warp.getDownvotes()));
    }

    public Warp getWarp() {
        return this.warp;
    }

    public void open(Player var1) {
        var1.openInventory(this.inventory);
    }
}
