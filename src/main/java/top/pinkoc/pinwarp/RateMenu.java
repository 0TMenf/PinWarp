package top.pinkoc.pinwarp;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/** 评分菜单：1-5 星 */
public class RateMenu {
    private final PinWarp plugin;
    private final Warp warp;
    private final Inventory inventory;

    public RateMenu(PinWarp var1, Player var2, Warp var3) {
        this.plugin = var1;
        this.warp = var3;
        this.inventory = Bukkit.createInventory(var2, 27, ChatColor.BLACK + var1.getLang().get("menu.rate.title"));
        this.populate();
    }

    private void populate() {
        this.inventory.clear();
        int[] var1 = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 15, 17, 18, 19, 20, 21, 23, 24, 25, 26};
        for (int var5 : var1) {
            this.inventory.setItem(var5, MenuUtil.paneItem());
        }

        Player var2 = (Player) this.inventory.getHolder();
        Integer var6 = this.plugin.getWarpManager().ratingOf(this.warp, var2.getUniqueId());
        double var3 = this.plugin.getWarpManager().averageRating(this.warp);
        int var7 = this.plugin.getWarpManager().ratingCount(this.warp);

        // 5 星按钮（槽位 10-14 对应 1-5 星）
        int var8 = this.plugin.getSettings().maxStars();
        for (int var9 = 1; var9 <= 5; var9++) {
            ItemStack var10 = new ItemStack(var9 <= var8 ? Material.NETHER_STAR : Material.COAL);
            ItemMeta var11 = var10.getItemMeta();
            StringBuilder var12 = new StringBuilder();
            for (int var13 = 1; var13 <= 5; var13++) {
                var12.append(var13 <= var9 ? this.plugin.getLang().get("menu.rate.star-on") : this.plugin.getLang().get("menu.rate.star-off"));
            }
            var11.setDisplayName(this.plugin.getLang().color("menu.rate.stars").replace("%stars%", String.valueOf(var9)).replace("%display%", var12.toString()));
            ArrayList<String> var14 = new ArrayList<>();
            List<String> var15 = this.plugin.getLang().getList("menu.rate.lore");
            for (String var16 : var15) {
                var14.add(
                    ChatColor.translateAlternateColorCodes('&', var16)
                        .replace("%avg%", String.format("%.1f", var3))
                        .replace("%count%", String.valueOf(var7))
                        .replace("%stars%", String.valueOf(var9))
                        .replace("%mine%", var6 == null ? this.plugin.getLang().get("menu.rate.none") : String.valueOf(var6))
                );
            }
            var11.setLore(var14);
            var10.setItemMeta(var11);
            this.inventory.setItem(9 + var9, MenuUtil.setAction(this.plugin, var10, "rate:" + var9));
        }

        // 撤销评分（同时带 warpKey 供监听器识别地标）
        ItemStack var17 = MenuUtil.setWarpKey(this.plugin,
            MenuUtil.button(Material.GRAY_DYE, this.plugin.getLang().color("menu.rate.reset")), this.warp.getName());
        this.inventory.setItem(16, MenuUtil.setAction(this.plugin, var17, "rate.reset"));

        // 返回
        ItemStack var18 = MenuUtil.setWarpKey(this.plugin,
            MenuUtil.button(Material.PLAYER_HEAD, this.plugin.getLang().color("menu.rate.back")), this.warp.getName());
        this.inventory.setItem(22, MenuUtil.setAction(this.plugin, var18, "rate.back"));
    }

    public Warp getWarp() {
        return this.warp;
    }

    public void open(Player var1) {
        var1.openInventory(this.inventory);
    }
}
