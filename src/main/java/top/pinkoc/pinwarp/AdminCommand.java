package top.pinkoc.pinwarp;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class AdminCommand {
    private final PinWarp plugin;

    public AdminCommand(PinWarp var1) {
        this.plugin = var1;
    }

    public boolean handle(CommandSender var1, String[] var2) {
        if (!var1.hasPermission("pinwarp.admin")) {
            this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.noperm"));
            return true;
        } else if (var2.length < 2) {
            this.help(var1);
            return true;
        } else {
            String var3 = normalize(var2[1]);
            if (var3 == null) {
                this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.unknown").replace("%sub%", var2[1]));
                this.help(var1);
                return true;
            } else if (!"help".equals(var3) && !var1.hasPermission("pinwarp.admin." + var3)) {
                this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.noperm"));
                return true;
            } else if ("help".equals(var3)) {
                this.help(var1);
                return true;
            } else if ("delete".equals(var3)) {
                this.doDelete(var1, var2);
                return true;
            } else if ("seticon".equals(var3)) {
                this.doSetIcon(var1, var2);
                return true;
            } else if ("setprice".equals(var3)) {
                this.doSetPrice(var1, var2);
                return true;
            } else if ("info".equals(var3)) {
                this.doInfo(var1, var2);
                return true;
            } else if ("untop".equals(var3)) {
                this.doUnTop(var1, var2);
                return true;
            } else if ("reload".equals(var3)) {
                this.doReload(var1);
                return true;
            } else if ("backup".equals(var3)) {
                java.io.File var4 = BackupUtil.backup(this.plugin);
                if (var4 != null) {
                    this.send(var1, ChatColor.GREEN + this.plugin.getLang().get("admin.backup.success").replace("%file%", var4.getName()));
                } else {
                    this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.backup.failed"));
                }
                return true;
            } else if ("offset".equals(var3)) {
                this.doOffset(var1, var2);
                return true;
            } else {
                this.help(var1);
                return true;
            }
        }
    }

    private static String normalize(String var0) {
        String var1 = var0.toLowerCase();
        if ("delete".equals(var1) || "del".equals(var1) || "remove".equals(var1)) {
            return "delete";
        } else if ("seticon".equals(var1) || "icon".equals(var1)) {
            return "seticon";
        } else if ("setprice".equals(var1) || "price".equals(var1)) {
            return "setprice";
        } else if ("info".equals(var1) || "show".equals(var1)) {
            return "info";
        } else if ("untop".equals(var1) || "unpin".equals(var1)) {
            return "untop";
        } else if ("reload".equals(var1)) {
            return "reload";
        } else if ("backup".equals(var1)) {
            return "backup";
        } else if ("offset".equals(var1)) {
            return "offset";
        } else {
            return "help".equals(var1) ? "help" : null;
        }
    }

    private void doDelete(CommandSender var1, String[] var2) {
        if (var2.length < 3) {
            this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.delete.usage"));
        } else {
            Warp var3 = this.plugin.getWarpManager().getWarp(var2[2]);
            if (var3 == null) {
                this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.notfound").replace("%warp%", var2[2]));
            } else {
                String var4 = this.plugin.getWarpManager().getOwnerName(var3);
                this.plugin.getWarpManager().deleteWarp(var3.getName());
                this.send(var1, this.plugin.getLang().color("admin.delete.success").replace("%warp%", var3.getName()).replace("%owner%", var4));
                this.plugin.getLogger().info("[PinWarp] " + var1.getName() + " 强制删除了地标 " + var3.getName() + "（原主人：" + var4 + "）");
            }
        }
    }

    private void doSetIcon(CommandSender var1, String[] var2) {
        if (var2.length < 3) {
            this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.icon.usage"));
        } else {
            Warp var3 = this.plugin.getWarpManager().getWarp(var2[2]);
            if (var3 == null) {
                this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.notfound").replace("%warp%", var2[2]));
            } else {
                String var4 = var2.length >= 4 ? var2[3] : "hand";
                Material var5;
                if (!"hand".equalsIgnoreCase(var4) && !"item".equalsIgnoreCase(var4)) {
                    var5 = parseMaterial(var4);
                    if (var5 == null) {
                        this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.icon.invalid").replace("%material%", var4));
                        return;
                    }
                } else {
                    if (!(var1 instanceof Player)) {
                        this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.icon.console"));
                        return;
                    }

                    ItemStack var6 = ((Player)var1).getInventory().getItemInMainHand();
                    if (var6 == null || var6.getType().isAir()) {
                        this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.icon.emptyhand"));
                        return;
                    }

                    var5 = var6.getType();
                }

                var3.setIcon(var5.name());
                this.plugin.getWarpManager().saveWarps();
                this.send(var1, this.plugin.getLang().color("admin.icon.success").replace("%warp%", var3.getName()).replace("%material%", var5.name()));
                this.plugin.getLogger().info("[PinWarp] " + var1.getName() + " 把地标 " + var3.getName() + " 的图标改为 " + var5.name());
            }
        }
    }

    private void doSetPrice(CommandSender var1, String[] var2) {
        if (var2.length < 3) {
            this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.price.usage"));
        } else {
            Warp var3 = this.plugin.getWarpManager().getWarp(var2[2]);
            if (var3 == null) {
                this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.notfound").replace("%warp%", var2[2]));
            } else if (var2.length < 4) {
                this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.price.usage"));
            } else {
                double var4;
                try {
                    var4 = Double.parseDouble(var2[3]);
                } catch (NumberFormatException var7) {
                    this.send(var1, ChatColor.RED + this.plugin.getLang().get("pinwarp.inputprice"));
                    return;
                }

                if (var4 < 0.0) {
                    this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.price.negative"));
                } else {
                    var3.setPrice(var4);
                    this.plugin.getWarpManager().saveWarps();
                    this.send(var1, this.plugin.getLang().color("admin.price.success").replace("%warp%", var3.getName()).replace("%price%", trim(var4)));
                    this.plugin.getLogger().info("[PinWarp] " + var1.getName() + " 把地标 " + var3.getName() + " 的传送价格改为 " + trim(var4));
                }
            }
        }
    }

    private void doInfo(CommandSender var1, String[] var2) {
        if (var2.length < 3) {
            this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.info.usage"));
        } else {
            Warp var3 = this.plugin.getWarpManager().getWarp(var2[2]);
            if (var3 == null) {
                this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.notfound").replace("%warp%", var2[2]));
            } else {
                Location var4 = var3.getLocation();
                ArrayList<String> var5 = new ArrayList<String>();

                for (String var7 : this.plugin.getLang().getList("admin.info.lines")) {
                    var5.add(
                        ChatColor.translateAlternateColorCodes('&', var7)
                            .replace("%warp%", var3.getName())
                            .replace("%owner%", this.plugin.getWarpManager().getOwnerName(var3))
                            .replace("%uuid%", var3.getOwner())
                            .replace("%world%", var4.getWorld() == null ? "?" : var4.getWorld().getName())
                            .replace("%x%", trim(var4.getX()))
                            .replace("%y%", trim(var4.getY()))
                            .replace("%z%", trim(var4.getZ()))
                            .replace("%price%", trim(var3.getPrice()))
                            .replace("%icon%", var3.getIcon())
                            .replace("%visits%", String.valueOf(var3.getVisits()))
                            .replace(
                                "%top%",
                                var3.isTopped()
                                    ? var3.getTopIndex() + " 号位，剩余 " + MenuUtil.formatRemain(var3.topRemainMillis())
                                    : this.plugin.getLang().get("admin.info.notopped")
                            )
                    );
                }

                for (String var9 : var5) {
                    this.send(var1, var9);
                }
            }
        }
    }

    private void doUnTop(CommandSender var1, String[] var2) {
        if (var2.length < 3) {
            this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.untop.usage"));
        } else {
            Warp var3 = this.plugin.getWarpManager().getWarp(var2[2]);
            if (var3 == null) {
                this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.notfound").replace("%warp%", var2[2]));
            } else if (!var3.isTopped()) {
                this.send(var1, ChatColor.YELLOW + this.plugin.getLang().get("admin.untop.nottopped").replace("%warp%", var3.getName()));
            } else {
                this.plugin.getWarpManager().unpinWarp(var3);
                this.send(var1, this.plugin.getLang().color("admin.untop.success").replace("%warp%", var3.getName()));
            }
        }
    }

    private void doOffset(CommandSender var1, String[] var2) {
        if (var2.length < 4) {
            this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.offset.usage"));
            return;
        }
        Warp var3 = this.plugin.getWarpManager().getWarp(var2[2]);
        if (var3 == null) {
            this.send(var1, ChatColor.RED + this.plugin.getLang().get("admin.notfound").replace("%warp%", var2[2]));
            return;
        }
        double var4;
        try {
            var4 = Double.parseDouble(var2[3]);
        } catch (NumberFormatException var7) {
            this.send(var1, ChatColor.RED + this.plugin.getLang().get("listener.offset.invalid"));
            return;
        }
        if (var4 < 0.0D) {
            var4 = 0.0D;
        }
        if (var4 > this.plugin.getSettings().maxOffsetRadius()) {
            var4 = this.plugin.getSettings().maxOffsetRadius();
        }
        var3.setOffsetRadius(var4);
        this.plugin.getWarpManager().persist(var3);
        this.send(var1, this.plugin.getLang().color("listener.offset.success").replace("%radius%", String.valueOf(var4)).replace("%warp%", var3.getName()));
    }

    private void doReload(CommandSender var1) {
        this.plugin.reloadConfig();
        this.plugin.getSettings().addDefaults(this.plugin.getConfig());
        this.plugin.getConfig().options().copyDefaults(true);
        this.plugin.saveConfig();
        this.plugin.getLang().load();
        this.plugin.getWarpManager().reload();
        this.send(var1, this.plugin.getLang().color("admin.reload.success").replace("%count%", String.valueOf(this.plugin.getWarpManager().getWarps().size())));
    }

    private void help(CommandSender var1) {
        for (String var3 : this.plugin.getLang().getList("admin.help")) {
            this.send(var1, ChatColor.translateAlternateColorCodes('&', var3));
        }
    }

    private void send(CommandSender var1, String var2) {
        var1.sendMessage(var2);
    }

    static Material parseMaterial(String var0) {
        if (var0 != null && !var0.trim().isEmpty()) {
            String var1 = var0.trim().toUpperCase();
            if (var1.startsWith("MINECRAFT:")) {
                var1 = var1.substring("MINECRAFT:".length());
            }

            try {
                Material var2 = Material.valueOf(var1);
                return var2 == Material.AIR ? null : var2;
            } catch (IllegalArgumentException var3) {
                return null;
            }
        } else {
            return null;
        }
    }

    private static String trim(double var0) {
        return Math.abs(var0 - (double)Math.round(var0)) < 1.0E-6 ? String.valueOf(Math.round(var0)) : String.valueOf(var0);
    }

    public static List<String> tabComplete(PinWarp var0, String[] var1) {
        ArrayList var2 = new ArrayList();
        if (var1.length == 2) {
            var2.add("delete");
            var2.add("seticon");
            var2.add("setprice");
            var2.add("info");
            var2.add("untop");
            var2.add("backup");
            var2.add("offset");
            var2.add("reload");
            var2.add("help");
            return var2;
        } else if (var1.length == 3) {
            String var7 = var1[1].toLowerCase();
            if ("delete".equals(var7) || "seticon".equals(var7) || "setprice".equals(var7) || "info".equals(var7) || "untop".equals(var7) || "offset".equals(var7)) {
                var2.addAll(var0.getWarpManager().getWarps().keySet());
            }

            return var2;
        } else {
            if (var1.length == 4 && "seticon".equalsIgnoreCase(var1[1])) {
                var2.add("hand");

                for (Material var6 : Material.values()) {
                    if (!var6.isAir() && var6.isItem()) {
                        var2.add(var6.name());
                    }
                }
            }

            return var2;
        }
    }
}
