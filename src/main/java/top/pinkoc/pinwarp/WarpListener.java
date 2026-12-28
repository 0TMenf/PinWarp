package top.pinkoc.pinwarp;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;

public class WarpListener implements Listener {
    private final PinWarp plugin;

    public WarpListener(PinWarp var1) {
        this.plugin = var1;
    }

    private int getPage(String var1) {
        String var2 = ChatColor.stripColor(var1);
        if (var2 == null) {
            return 0;
        } else {
            var2 = var2.trim();
            int var3 = var2.lastIndexOf(32);
            if (var3 >= 0) {
                try {
                    return Integer.parseInt(var2.substring(var3 + 1).trim()) - 1;
                } catch (NumberFormatException var5) {
                }
            }

            return 0;
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent var1) {
        if (var1.getWhoClicked() instanceof Player) {
            Player var2 = (Player) var1.getWhoClicked();
            ItemStack var3 = var1.getCurrentItem();
            if (var3 != null && !var3.getType().isAir()) {
                String var4 = var1.getView().getTitle();
                int var5 = var1.getRawSlot();
                if (var4.equals(ChatColor.BLUE + this.plugin.getLang().get("menu.rename.title"))) {
                    var1.setCancelled(true);
                    String var15 = MenuUtil.warpNameFromItem(this.plugin, var3);
                    if (var15 != null && this.plugin.getWarpManager().getWarp(var15) != null) {
                        this.plugin.getEditingName().put(var2, this.plugin.getWarpManager().getWarp(var15));
                        var2.closeInventory();
                        var2.sendMessage(ChatColor.YELLOW + this.plugin.getLang().get("listener.rename.input"));
                    }
                } else if (var4.equals(ChatColor.BLUE + this.plugin.getLang().get("menu.delete.title"))) {
                    var1.setCancelled(true);
                    String var14 = MenuUtil.warpNameFromItem(this.plugin, var3);
                    if (var14 != null && this.plugin.getWarpManager().getWarp(var14) != null) {
                        this.plugin.getDeletingWarp().put(var2, this.plugin.getWarpManager().getWarp(var14));
                        var2.closeInventory();
                        var2.sendMessage(ChatColor.RED + this.plugin.getLang().get("listener.delete.confirm"));
                    }
                } else if (var4.startsWith(ChatColor.BLUE + this.plugin.getLang().get("menu.icon.title"))) {
                    var1.setCancelled(true);
                    String var13 = MenuUtil.warpNameFromItem(this.plugin, var3);
                    if (var13 != null && this.plugin.getWarpManager().getWarp(var13) != null) {
                        this.plugin.getEditingIcon().put(var2, this.plugin.getWarpManager().getWarp(var13));
                        var2.closeInventory();
                        var2.sendMessage(ChatColor.YELLOW + this.plugin.getLang().get("listener.icon.input"));
                    }
                } else if (var4.equals(PayMenu.title(this.plugin, "create-cost"))) {
                    var1.setCancelled(true);
                    this.handlePay(var2, var3, "create-cost");
                } else if (var4.equals(PayMenu.title(this.plugin, "top"))) {
                    var1.setCancelled(true);
                    this.handlePay(var2, var3, "top");
                } else if (var4.equals(PayMenu.title(this.plugin, "heat-up"))) {
                    var1.setCancelled(true);
                    this.handleHeatPay(var2, var3, "heat-up");
                } else if (var4.equals(PayMenu.title(this.plugin, "heat-down"))) {
                    var1.setCancelled(true);
                    this.handleHeatPay(var2, var3, "heat-down");
                } else if (var4.startsWith(TopSelectMenu.titlePrefix(this.plugin))) {
                    var1.setCancelled(true);
                    int var12 = this.getPage(var4);
                    if (var5 == 49) {
                        this.plugin.openWarpMenu(var2);
                    } else if (var5 == 47 && var3.getType() == Material.PAPER) {
                        this.openTopSelectPage(var2, var12 - 1);
                    } else if (var5 == 51 && var3.getType() == Material.PAPER) {
                        this.openTopSelectPage(var2, var12 + 1);
                    } else {
                        String var17 = MenuUtil.warpNameFromItem(this.plugin, var3);
                        if (var17 != null) {
                            Warp var8 = this.plugin.getWarpManager().getWarp(var17);
                            if (var8 != null) {
                                if (var8.isTopped()) {
                                    var2.sendMessage(ChatColor.RED + this.plugin.getLang().get("top.already"));
                                    var2.closeInventory();
                                } else {
                                    Integer var9 = this.plugin.getPendingTopPosition().get(var2);
                                    if (var9 == null) {
                                        var2.closeInventory();
                                    } else {
                                        this.plugin.getPendingTop().put(var2, new PinWarp.TopRequest(var8, var9));
                                        new PayMenu(this.plugin, var2, "top").open(var2);
                                    }
                                }
                            }
                        }
                    }
                } else if (var4.startsWith(ChatColor.BLACK + this.plugin.getLang().get("menu.me.title"))) {
                    var1.setCancelled(true);
                    if (var5 == 49) {
                        this.plugin.openWarpMenu(var2);
                    } else if (var5 == 47 && var3.getType() == Material.PAPER) {
                        this.plugin.openMeMenu(var2, this.getPage(var4) - 1);
                    } else if (var5 == 51 && var3.getType() == Material.PAPER) {
                        this.plugin.openMeMenu(var2, this.getPage(var4) + 1);
                    } else {
                        String var11 = MenuUtil.warpNameFromItem(this.plugin, var3);
                        if (var11 != null) {
                            this.plugin.getWarpManager().teleportToWarp(var2, var11);
                            var2.closeInventory();
                        }
                    }
                } else if (var4.startsWith(ChatColor.BLACK + this.plugin.getLang().get("menu.main.title"))) {
                    var1.setCancelled(true);
                    if (var5 == 45 && var3.getType() == Material.NETHER_WART) {
                        var2.closeInventory();
                        var2.sendMessage(ChatColor.YELLOW + this.plugin.getLang().get("listener.create.help"));
                    } else if (var5 == 47 && var3.getType() == Material.PAPER) {
                        this.plugin.openWarpMenu(var2, this.getPage(var4) - 1);
                    } else if (var5 == 51 && var3.getType() == Material.PAPER) {
                        this.plugin.openWarpMenu(var2, this.getPage(var4) + 1);
                    } else if (var5 == 48 && var3.getType() == Material.OAK_SIGN) {
                        new RenameMenu(this.plugin, var2).open(var2);
                    } else if (var5 == 49 && var3.getType() == Material.ITEM_FRAME) {
                        new IconMenu(this.plugin, var2, 0).open(var2);
                    } else if (var5 == 50 && var3.getType() == Material.PLAYER_HEAD) {
                        this.plugin.openMeMenu(var2);
                    } else if (var5 == 53 && var3.getType() == Material.BARRIER) {
                        new DeleteMenu(this.plugin, var2).open(var2);
                    } else {
                        String var6 = MenuUtil.getAction(this.plugin, var3);
                        if (var6 != null && var6.startsWith("top.slot:")) {
                            try {
                                int var16 = Integer.parseInt(var6.substring("top.slot:".length()));
                                this.plugin.openTopSelect(var2, var16);
                            } catch (NumberFormatException var10) {
                            }
                        } else {
                            String var7 = MenuUtil.warpNameFromItem(this.plugin, var3);
                            if (var7 != null) {
                                Warp var18 = this.plugin.getWarpManager().getWarp(var7);
                                if (var18 != null) {
                                    // 1.4.2：左键直接传送，右键打开操作菜单
                                    if (var1.getClick().isRightClick()) {
                                        new WarpActionMenu(this.plugin, var2, var18).open(var2);
                                    } else {
                                        this.plugin.getWarpManager().teleportToWarp(var2, var18.getName());
                                        var2.closeInventory();
                                    }
                                }
                            }
                        }
                    }
                } else if (var4.startsWith(ChatColor.BLACK + this.plugin.getLang().get("menu.action.title"))) {
                    var1.setCancelled(true);
                    this.handleAction(var2, var3);
                } else if (var4.startsWith(ChatColor.BLACK + this.plugin.getLang().get("menu.rate.title"))) {
                    var1.setCancelled(true);
                    this.handleRate(var2, var3);
                } else if (var4.startsWith(ChatColor.BLACK + this.plugin.getLang().get("menu.confirm.title"))) {
                    var1.setCancelled(true);
                    this.handleConfirm(var2, var3);
                }
            }
        }
    }

    private void handleAction(Player var1, ItemStack var2) {
        String var3 = MenuUtil.getAction(this.plugin, var2);
        Warp var4 = this.findActionWarp(var1);
        if (var3 == null || var4 == null) {
            return;
        }

        switch (var3) {
            case "action.back":
                this.plugin.openWarpMenu(var1);
                break;
            case "action.teleport":
                var1.closeInventory();
                this.plugin.getWarpManager().teleportToWarp(var1, var4.getName());
                break;
            case "action.rate":
                new RateMenu(this.plugin, var1, var4).open(var1);
                break;
            case "action.heatup":
            case "action.heatdown":
                String var5 = var3.equals("action.heatup") ? "heat-up" : "heat-down";
                boolean var6 = this.plugin.getHookManager().isAvailable(PayType.VAULT);
                boolean var7 = this.plugin.getHookManager().isAvailable(PayType.POINT);
                boolean var8 = this.plugin.getSettings().heatPayEnabled(PayType.VAULT) || this.plugin.getSettings().heatPayEnabled(PayType.POINT);
                if (!this.plugin.getSettings().heatEnabled() || !var8 || (!var6 && !var7)) {
                    var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("heat.disabled"));
                    break;
                }
                this.plugin.getPendingHeat().put(var1, var4);
                new PayMenu(this.plugin, var1, var5).open(var1);
                break;
            case "action.offset":
                var1.closeInventory();
                this.plugin.getPendingOffset().put(var1, var4);
                var1.sendMessage(ChatColor.YELLOW + this.plugin.getLang().get("listener.offset.input"));
                break;
            case "action.price":
                var1.closeInventory();
                this.plugin.getPendingPrice().put(var1, var4);
                var1.sendMessage(ChatColor.YELLOW + this.plugin.getLang().get("listener.price.input"));
                break;
            default:
        }
    }

    private Warp findActionWarp(Player var1) {
        ItemStack var2 = var1.getOpenInventory().getTopInventory().getItem(13);
        String var3 = var2 == null ? null : MenuUtil.warpNameFromItem(this.plugin, var2);
        return var3 == null ? null : this.plugin.getWarpManager().getWarp(var3);
    }

    private void handleRate(Player var1, ItemStack var2) {
        String var3 = MenuUtil.getAction(this.plugin, var2);
        ItemStack var4 = var1.getOpenInventory().getTopInventory().getItem(16);
        String var5 = var4 == null ? null : MenuUtil.warpNameFromItem(this.plugin, var4);
        Warp var6 = var5 == null ? null : this.plugin.getWarpManager().getWarp(var5);
        if (var6 == null) {
            return;
        }

        if ("rate.back".equals(var3)) {
            new WarpActionMenu(this.plugin, var1, var6).open(var1);
        } else if ("rate.reset".equals(var3)) {
            if (!this.plugin.getSettings().ratingEnabled()) {
                var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("rating.disabled"));
                return;
            }
            this.plugin.getWarpManager().rateWarp(var1, var6, 0);
            var1.sendMessage(ChatColor.GREEN + this.plugin.getLang().get("rating.reset").replace("%warp%", var6.getName()));
            new RateMenu(this.plugin, var1, var6).open(var1);
        } else if (var3 != null && var3.startsWith("rate:")) {
            if (!this.plugin.getSettings().ratingEnabled()) {
                var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("rating.disabled"));
                return;
            }
            try {
                int var7 = Integer.parseInt(var3.substring("rate:".length()));
                this.plugin.getWarpManager().rateWarp(var1, var6, var7);
                var1.sendMessage(
                    ChatColor.GREEN
                        + this.plugin.getLang().get("rating.success")
                            .replace("%warp%", var6.getName())
                            .replace("%stars%", String.valueOf(var7))
                );
                new RateMenu(this.plugin, var1, var6).open(var1);
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private void handleConfirm(Player var1, ItemStack var2) {
        String var3 = MenuUtil.getAction(this.plugin, var2);
        ItemStack var4 = var1.getOpenInventory().getTopInventory().getItem(11);
        String var5 = var4 == null ? null : MenuUtil.warpNameFromItem(this.plugin, var4);
        Warp var6 = var5 == null ? null : this.plugin.getWarpManager().getWarp(var5);
        if (var6 == null) {
            return;
        }

        if ("tp.confirm".equals(var3)) {
            var1.closeInventory();
            if (this.plugin.getWarpManager().chargeTeleportForConfirm(var1, var6)) {
                this.plugin.getWarpManager().doTeleport(var1, var6);
            }
        } else {
            var1.closeInventory();
            this.plugin.openWarpMenu(var1);
        }
    }

    private void handleHeatPay(Player var1, ItemStack var2, String var3) {
        String var4 = MenuUtil.getAction(this.plugin, var2);
        if (var4 == null) {
            return;
        }

        if ("pay.back".equals(var4)) {
            var1.closeInventory();
            Warp var5 = this.plugin.getPendingHeat().remove(var1);
            if (var5 != null) {
                new WarpActionMenu(this.plugin, var1, var5).open(var1);
            } else {
                this.plugin.openWarpMenu(var1);
            }
            return;
        }

        PayType var6 = "pay.vault".equals(var4) ? PayType.VAULT : ("pay.point".equals(var4) ? PayType.POINT : null);
        if (var6 == null) {
            return;
        }

        Warp var7 = this.plugin.getPendingHeat().get(var1);
        if (var7 == null) {
            var1.closeInventory();
            return;
        }

        double var8 = var3.equals("heat-up") ? this.plugin.getSettings().heatUpPrice(var6) : this.plugin.getSettings().heatDownPrice(var6);
        if (!this.plugin.getHookManager().take(var1, var6, var8)) {
            var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("pay.notenough"));
            var1.closeInventory();
            return;
        }

        int var9 = var3.equals("heat-up") ? this.plugin.getSettings().heatUpAmount() : -this.plugin.getSettings().heatDownAmount();
        var7.addHeat(var9);
        this.plugin.getWarpManager().persist(var7);
        this.plugin.getPendingHeat().remove(var1);
        var1.sendMessage(
            ChatColor.GREEN
                + this.plugin
                    .getLang()
                    .get(var3.equals("heat-up") ? "heat.up-success" : "heat.down-success")
                    .replace("%warp%", var7.getName())
                    .replace("%amount%", String.valueOf(Math.abs(var9)))
                    .replace("%heat%", String.valueOf(var7.getHeat()))
        );
        var1.closeInventory();
        new WarpActionMenu(this.plugin, var1, var7).open(var1);
    }

    private void openTopSelectPage(Player var1, int var2) {
        Integer var3 = this.plugin.getPendingTopPosition().get(var1);
        if (var3 == null) {
            var1.closeInventory();
        } else {
            if (var2 < 0) {
                var2 = 0;
            }

            new TopSelectMenu(this.plugin, var1, var2).open(var1);
        }
    }

    private void handlePay(Player var1, ItemStack var2, String var3) {
        String var4 = MenuUtil.getAction(this.plugin, var2);
        if (var4 != null) {
            if ("pay.back".equals(var4)) {
                var1.closeInventory();
                this.plugin.openWarpMenu(var1);
            } else {
                PayType var5 = null;
                if ("pay.vault".equals(var4)) {
                    var5 = PayType.VAULT;
                } else if ("pay.point".equals(var4)) {
                    var5 = PayType.POINT;
                }

                if (var5 != null) {
                    double var6 = this.plugin.getSettings().price(var3, var5);
                    if (!this.plugin.getHookManager().take(var1, var5, var6)) {
                        var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("pay.notenough"));
                        var1.closeInventory();
                    } else if ("create-cost".equals(var3)) {
                        String var10 = this.plugin.getPendingCreate().remove(var1);
                        if (var10 == null) {
                            this.plugin.getHookManager().give(var1, var5, var6);
                            var1.closeInventory();
                        } else {
                            this.plugin.getWarpManager().createWarp(var1, var10);
                            var1.closeInventory();
                        }
                    } else {
                        PinWarp.TopRequest var8 = this.plugin.getPendingTop().remove(var1);
                        this.plugin.getPendingTopPosition().remove(var1);
                        if (var8 == null) {
                            this.plugin.getHookManager().give(var1, var5, var6);
                            var1.closeInventory();
                        } else {
                            int var9 = this.plugin.getSettings().topDays();
                            this.plugin.getWarpManager().pinWarp(var8.getWarp(), var8.getPosition(), var9);
                            var1.sendMessage(
                                ChatColor.GREEN
                                    + this.plugin
                                        .getLang()
                                        .get("top.success")
                                        .replace("%warp%", var8.getWarp().getName())
                                        .replace("%day%", String.valueOf(var9))
                                        .replace("%position%", String.valueOf(var8.getPosition()))
                            );
                            var1.closeInventory();
                            this.plugin.openWarpMenu(var1);
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent var1) {
        Player var2 = var1.getPlayer();
        String var3 = var1.getMessage();
        if (this.plugin.getEditingIcon().containsKey(var2)) {
            if (var3.equalsIgnoreCase("T")) {
                var1.setCancelled(true);
                Warp var7 = this.plugin.getEditingIcon().remove(var2);
                ItemStack var8 = var2.getInventory().getItemInMainHand();
                if (var8 != null && !var8.getType().isAir()) {
                    var7.setIcon(var8.getType().name());
                    this.plugin.getWarpManager().persist(var7);
                    var2.sendMessage(this.plugin.getLang().get("listener.icon.success"));
                } else {
                    var2.sendMessage(this.plugin.getLang().get("listener.icon.hand"));
                }
            }
        } else if (this.plugin.getEditingName().containsKey(var2)) {
            var1.setCancelled(true);
            Warp var6 = this.plugin.getEditingName().remove(var2);
            boolean var5 = this.plugin.getWarpManager().renameWarp(var6.getName(), var3);
            if (!var5) {
                var2.sendMessage(ChatColor.RED + this.plugin.getLang().get("listener.rename.exists"));
            } else {
                var2.sendMessage(this.plugin.getLang().get("listener.rename.success"));
            }
        } else if (this.plugin.getPendingOffset().containsKey(var2)) {
            var1.setCancelled(true);
            Warp var9 = this.plugin.getPendingOffset().remove(var2);
            if (var3.equalsIgnoreCase("cancel")) {
                var2.sendMessage(this.plugin.getLang().get("listener.offset.cancel"));
                return;
            }
            try {
                double var10 = Double.parseDouble(var3.trim());
                if (var10 < 0.0D) {
                    var10 = 0.0D;
                }
                if (var10 > this.plugin.getSettings().maxOffsetRadius()) {
                    var10 = this.plugin.getSettings().maxOffsetRadius();
                }
                var9.setOffsetRadius(var10);
                this.plugin.getWarpManager().persist(var9);
                var2.sendMessage(
                    ChatColor.GREEN
                        + this.plugin.getLang().get("listener.offset.success").replace("%radius%", String.valueOf(var10)).replace("%warp%", var9.getName())
                );
            } catch (NumberFormatException var12) {
                var2.sendMessage(ChatColor.RED + this.plugin.getLang().get("listener.offset.invalid"));
            }
        } else if (this.plugin.getPendingPrice().containsKey(var2)) {
            var1.setCancelled(true);
            Warp var13 = this.plugin.getPendingPrice().remove(var2);
            if (var3.equalsIgnoreCase("cancel")) {
                var2.sendMessage(this.plugin.getLang().get("listener.price.cancel"));
                return;
            }
            try {
                double var14 = Double.parseDouble(var3.trim());
                if (var14 < 0.0D) {
                    var14 = 0.0D;
                }
                var13.setPrice(var14);
                this.plugin.getWarpManager().persist(var13);
                var2.sendMessage(
                    ChatColor.GREEN
                        + this.plugin.getLang().get("listener.price.success").replace("%price%", WarpManager.trimForDisplay(var14)).replace("%warp%", var13.getName())
                );
            } catch (NumberFormatException var16) {
                var2.sendMessage(ChatColor.RED + this.plugin.getLang().get("listener.price.invalid"));
            }
        } else {
            if (this.plugin.getDeletingWarp().containsKey(var2)) {
                var1.setCancelled(true);
                if (!var3.equalsIgnoreCase("YES")) {
                    var2.sendMessage(this.plugin.getLang().get("listener.delete.cancel"));
                    this.plugin.getDeletingWarp().remove(var2);
                    return;
                }

                Warp var4 = this.plugin.getDeletingWarp().remove(var2);
                this.plugin.getWarpManager().deleteWarp(var4.getName());
                var2.sendMessage(this.plugin.getLang().get("listener.delete.success"));
            }
        }
    }
}
