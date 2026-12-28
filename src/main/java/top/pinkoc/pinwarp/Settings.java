package top.pinkoc.pinwarp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

public class Settings {
    private final PinWarp plugin;

    public Settings(PinWarp var1) {
        this.plugin = var1;
    }

    public void addDefaults(FileConfiguration var1) {
        var1.addDefault("create-cost.vault.enable", true);
        var1.addDefault("create-cost.vault.price", 10000);
        var1.addDefault("create-cost.point.enable", true);
        var1.addDefault("create-cost.point.price", 150);
        var1.addDefault("top.enable", true);
        var1.addDefault("top.index", "11,12,13,14,15");
        var1.addDefault("top.name", "    &8[&c置顶位&8]");
        var1.addDefault("top.material", "OAK_SIGN");
        var1.addDefault("top.time", 7);
        var1.addDefault("top.vault.enable", true);
        var1.addDefault("top.vault.price", 10000);
        var1.addDefault("top.point.enable", true);
        var1.addDefault("top.point.price", 150);
        var1.addDefault("list.page-size", 10);
        var1.addDefault("list.sort", "heat");
        var1.addDefault("teleport-cost.enable", true);
        var1.addDefault("teleport-cost.pay-owner", true);
        var1.addDefault("teleport-cost.charge-owner", false);
        var1.addDefault("bedrock.enable", true);
        // 1.4.0
        var1.addDefault("storage.type", "YAML");
        var1.addDefault("storage.migrate", true);
        var1.addDefault("storage.sqlite.file", "pinwarp.db");
        var1.addDefault("storage.table-prefix", "pinwarp_");
        var1.addDefault("storage.mysql.host", "127.0.0.1");
        var1.addDefault("storage.mysql.port", 3306);
        var1.addDefault("storage.mysql.database", "pinwarp");
        var1.addDefault("storage.mysql.username", "root");
        var1.addDefault("storage.mysql.password", "");
        var1.addDefault("storage.mysql.use-ssl", false);
        var1.addDefault("minimessage.enable", false);
        var1.addDefault("rating.enable", true);
        var1.addDefault("rating.max-stars", 5);
        var1.addDefault("heat.enable", true);
        var1.addDefault("heat.vault.enable", true);
        var1.addDefault("heat.vault.up-price", 500);
        var1.addDefault("heat.vault.down-price", 500);
        var1.addDefault("heat.point.enable", true);
        var1.addDefault("heat.point.up-price", 50);
        var1.addDefault("heat.point.down-price", 50);
        var1.addDefault("heat.up-amount", 10);
        var1.addDefault("heat.down-amount", 10);
        var1.addDefault("cross-server.enable", false);
        var1.addDefault("cross-server.server-name", "server1");
        var1.addDefault("backup.enable", true);
        var1.addDefault("backup.on-enable", true);
        var1.addDefault("backup.keep", 10);
        var1.addDefault("offset.default-radius", 0.0D);
        var1.addDefault("offset.max-radius", 50.0D);
        var1.addDefault("teleport.commands", new ArrayList<>());
    }

    public int pageSize() {
        int var1 = this.plugin.getConfig().getInt("list.page-size", 10);
        return var1 <= 0 ? 10 : var1;
    }

    public boolean bedrockEnabled() {
        return this.plugin.getConfig().getBoolean("bedrock.enable", true);
    }

    public boolean payEnabled(String var1, PayType var2) {
        String var3 = var1 + "." + var2.getNode() + ".enable";
        boolean var4 = this.plugin.getConfig().getBoolean(var3, true);
        return !var4 ? false : this.plugin.getHookManager().isAvailable(var2);
    }

    public double price(String var1, PayType var2) {
        return !this.payEnabled(var1, var2) ? 0.0D : this.plugin.getConfig().getDouble(var1 + "." + var2.getNode() + ".price", 0.0D);
    }

    public boolean anyPayEnabled(String var1) {
        return this.payEnabled(var1, PayType.VAULT) || this.payEnabled(var1, PayType.POINT);
    }

    public boolean teleportCostEnabled() {
        return this.plugin.getConfig().getBoolean("teleport-cost.enable", true);
    }

    public boolean teleportPayOwner() {
        return this.plugin.getConfig().getBoolean("teleport-cost.pay-owner", true);
    }

    public boolean teleportChargeOwner() {
        return this.plugin.getConfig().getBoolean("teleport-cost.charge-owner", false);
    }

    public boolean topEnabled() {
        return this.plugin.getConfig().getBoolean("top.enable", true);
    }

    public int[] topSlots() {
        String var1 = this.plugin.getConfig().getString("top.index", "11,12,13,14,15");
        if (var1 != null && !var1.trim().isEmpty()) {
            String[] var2 = var1.split(",");
            ArrayList<Integer> var3 = new ArrayList<>();

            for (String var7 : var2) {
                String var8 = var7.trim();
                if (!var8.isEmpty()) {
                    try {
                        int var9 = Integer.parseInt(var8);
                        if (var9 >= 0 && var9 < 54) {
                            var3.add(var9);
                        }
                    } catch (NumberFormatException var10) {
                    }
                }
            }

            if (var3.isEmpty()) {
                return new int[]{11, 12, 13, 14, 15};
            } else {
                int[] var11 = new int[var3.size()];

                for (int var12 = 0; var12 < var11.length; var12++) {
                    var11[var12] = (Integer) var3.get(var12);
                }

                return var11;
            }
        } else {
            return new int[]{11, 12, 13, 14, 15};
        }
    }

    public int topDays() {
        int var1 = this.plugin.getConfig().getInt("top.time", 7);
        return var1 <= 0 ? 7 : var1;
    }

    public Material topMaterial() {
        String var1 = this.plugin.getConfig().getString("top.material", "OAK_SIGN");
        if (var1 == null) {
            return Material.OAK_SIGN;
        } else {
            try {
                Material var2 = Material.valueOf(var1.trim().toUpperCase());
                if (var2 != Material.AIR) {
                    return var2;
                }
            } catch (IllegalArgumentException var3) {
            }

            return Material.OAK_SIGN;
        }
    }

    public String topName() {
        return Msg.render(this.plugin, this.plugin.getConfig().getString("top.name", "    &8[&c置顶位&8]"));
    }

    public List<String> topLore() {
        List<String> var1 = this.plugin.getConfig().getStringList("top.lore");
        if (var1 == null || var1.isEmpty()) {
            var1 = new ArrayList<>();
            var1.add("&f- &7可以花费金币或点券置顶地标");
            var1.add("&f- &7置顶时长 &a${day} &7天");
            var1.add("&f- &7点击租用此置顶位");
            var1.add("&f- &7一个地标只能占用一个置顶位");
        }

        ArrayList<String> var2 = new ArrayList<>();
        for (String var4 : var1) {
            var2.add(Msg.render(this.plugin, var4.replace("${day}", String.valueOf(this.topDays()))));
        }

        return var2;
    }

    // ---------------- 1.4.0 ----------------

    /** 存储类型：YAML / SQLITE / MYSQL */
    public String storageType() {
        String var1 = this.plugin.getConfig().getString("storage.type", "YAML");
        if (var1 == null) {
            return "YAML";
        }
        String var2 = var1.trim().toUpperCase(Locale.ROOT);
        if ("MYSQL".equals(var2) || "SQLITE".equals(var2) || "YAML".equals(var2)) {
            return var2;
        }
        return "YAML";
    }

    /** 是否启用存储自动迁移（目标为空时从其他存储导入） */
    public boolean autoMigrate() {
        return this.plugin.getConfig().getBoolean("storage.migrate", true);
    }

    public boolean minimessageEnabled() {
        return Msg.miniMessageEnabled(this.plugin);
    }

    public boolean ratingEnabled() {
        return this.plugin.getConfig().getBoolean("rating.enable", true);
    }

    public int maxStars() {
        int var1 = this.plugin.getConfig().getInt("rating.max-stars", 5);
        return var1 < 1 ? 5 : Math.min(var1, 5);
    }

    public boolean heatEnabled() {
        return this.plugin.getConfig().getBoolean("heat.enable", true);
    }

    /** 顶/踩付费是否启用（两种方向共用 heat.<node>.enable 开关） */
    public boolean heatPayEnabled(PayType var1) {
        return this.plugin.getConfig().getBoolean("heat." + var1.getNode() + ".enable", true) && this.plugin.getHookManager().isAvailable(var1);
    }

    public double heatUpPrice(PayType var1) {
        return this.plugin.getConfig().getDouble("heat." + var1.getNode() + ".up-price", 0.0D);
    }

    public double heatDownPrice(PayType var1) {
        return this.plugin.getConfig().getDouble("heat." + var1.getNode() + ".down-price", 0.0D);
    }

    public int heatUpAmount() {
        int var1 = this.plugin.getConfig().getInt("heat.up-amount", 10);
        return var1 <= 0 ? 10 : var1;
    }

    public int heatDownAmount() {
        int var1 = this.plugin.getConfig().getInt("heat.down-amount", 10);
        return var1 <= 0 ? 10 : var1;
    }

    public boolean crossServerEnabled() {
        return this.plugin.getConfig().getBoolean("cross-server.enable", false);
    }

    /** 本服务器在代理端的名称 */
    public String serverName() {
        String var1 = this.plugin.getConfig().getString("cross-server.server-name", "server1");
        return var1 == null || var1.isEmpty() ? "server1" : var1;
    }

    public boolean backupEnabled() {
        return this.plugin.getConfig().getBoolean("backup.enable", true);
    }

    public boolean backupOnEnable() {
        return this.plugin.getConfig().getBoolean("backup.on-enable", true);
    }

    public int backupKeep() {
        int var1 = this.plugin.getConfig().getInt("backup.keep", 10);
        return var1 <= 0 ? 10 : var1;
    }

    public double defaultOffsetRadius() {
        return Math.max(0.0D, this.plugin.getConfig().getDouble("offset.default-radius", 0.0D));
    }

    public double maxOffsetRadius() {
        return Math.max(0.0D, this.plugin.getConfig().getDouble("offset.max-radius", 50.0D));
    }

    /** 全局传送前指令（%player% / %warp% 占位符） */
    public List<String> teleportCommands() {
        List<String> var1 = this.plugin.getConfig().getStringList("teleport.commands");
        return var1 == null ? new ArrayList<String>() : var1;
    }

    /** 传送免费白名单（玩家名或 UUID） */
    public List<String> teleportFreeWhitelist() {
        List<String> var1 = this.plugin.getConfig().getStringList("teleport-cost.free-whitelist");
        return var1 == null ? new ArrayList<String>() : var1;
    }

    public boolean listSortByHeat() {
        String var1 = this.plugin.getConfig().getString("list.sort", "heat");
        return var1 == null || var1.trim().toLowerCase(Locale.ROOT).equals("heat");
    }
}
