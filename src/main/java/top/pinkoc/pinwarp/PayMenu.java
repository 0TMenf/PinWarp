package top.pinkoc.pinwarp;

import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class PayMenu {
    public static final String SECTION_CREATE = "create-cost";
    public static final String SECTION_TOP = "top";
    private static final int[] PANE_SLOTS = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 17, 18, 19, 20, 21, 23, 24, 25, 26};
    private static final int SLOT_POINT = 11;
    private static final int SLOT_VAULT = 15;
    private static final int SLOT_BACK = 22;
    private final PinWarp plugin;
    private final Player player;
    private final String section;
    private final Inventory inventory;

    public PayMenu(PinWarp var1, Player var2, String var3) {
        this.plugin = var1;
        this.player = var2;
        this.section = var3;
        this.inventory = Bukkit.createInventory(var2, 27, title(var1, var3));
        this.populate();
    }

    public static String title(PinWarp var0, String var1) {
        if ("create-cost".equals(var1)) {
            return ChatColor.BLACK + var0.getLang().get("menu.pay.create.title");
        } else if ("top".equals(var1)) {
            return ChatColor.BLACK + var0.getLang().get("menu.pay.top.title");
        } else {
            return ChatColor.BLACK + var0.getLang().get("menu.pay." + var1 + ".title");
        }
    }

    private void populate() {
        this.inventory.clear();

        for (int var4 : PANE_SLOTS) {
            this.inventory.setItem(var4, MenuUtil.paneItem());
        }

        if (this.plugin.getSettings().payEnabled(this.section, PayType.POINT)) {
            this.inventory.setItem(11, this.payButton(PayType.POINT, Material.DIAMOND));
        }

        if (this.plugin.getSettings().payEnabled(this.section, PayType.VAULT)) {
            this.inventory.setItem(15, this.payButton(PayType.VAULT, Material.GOLD_INGOT));
        }

        ItemStack var5 = MenuUtil.button(Material.PLAYER_HEAD, this.plugin.getLang().color("menu.pay.back"));
        this.inventory.setItem(22, MenuUtil.setAction(this.plugin, var5, "pay.back"));
    }

    private ItemStack payButton(PayType var1, Material var2) {
        double var3 = this.plugin.getSettings().price(this.section, var1);
        double var5 = this.plugin.getHookManager().getBalance(this.player, var1);
        boolean var7 = var5 >= var3;
        String var8 = var1 == PayType.POINT ? this.plugin.getLang().color("menu.pay.point") : this.plugin.getLang().color("menu.pay.vault");
        String var9 = var1 == PayType.POINT ? this.plugin.getLang().get("menu.pay.unit.point") : this.plugin.getLang().get("menu.pay.unit.vault");
        ArrayList var10 = new ArrayList();

        for (String var12 : this.plugin.getLang().getList("menu.pay.lore")) {
            var10.add(
                ChatColor.translateAlternateColorCodes('&', var12)
                    .replace("%price%", trim(var3))
                    .replace("%money%", trim(var5))
                    .replace("%unit%", var9)
                    .replace("%button%", this.plugin.getLang().get(var7 ? "menu.pay.yes" : "menu.pay.no"))
            );
        }

        ItemStack var14 = new ItemStack(var2);
        ItemMeta var15 = var14.getItemMeta();
        var15.setDisplayName(var8);
        var15.setLore(var10);
        var14.setItemMeta(var15);
        String var13 = var1 == PayType.POINT ? "pay.point" : "pay.vault";
        return MenuUtil.setAction(this.plugin, var14, var13);
    }

    private static String trim(double var0) {
        return Math.abs(var0 - (double)Math.round(var0)) < 1.0E-6 ? String.valueOf(Math.round(var0)) : String.valueOf(var0);
    }

    public static boolean isPointSlot(int var0) {
        return var0 == 11;
    }

    public static boolean isVaultSlot(int var0) {
        return var0 == 15;
    }

    public static boolean isBackSlot(int var0) {
        return var0 == 22;
    }

    public void open(Player var1) {
        var1.openInventory(this.inventory);
    }
}
