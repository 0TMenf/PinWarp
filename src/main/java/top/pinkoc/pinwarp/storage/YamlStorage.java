package top.pinkoc.pinwarp.storage;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;
import top.pinkoc.pinwarp.PinWarp;
import top.pinkoc.pinwarp.Warp;

/** 原有 YAML 存储（warps.yml + ratings.yml） */
public class YamlStorage implements Storage {
    private final PinWarp plugin;
    private final File dataFile;
    private final File ratingFile;

    public YamlStorage(PinWarp plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "warps.yml");
        this.ratingFile = new File(plugin.getDataFolder(), "ratings.yml");
    }

    @Override
    public String type() {
        return "yaml";
    }

    @Override
    public void loadAll(Map<String, Warp> warps, Map<String, Map<UUID, Integer>> ratings) throws Exception {
        if (this.dataFile.exists()) {
            YamlConfiguration var1 = YamlConfiguration.loadConfiguration(this.dataFile);

            for (String var3 : var1.getKeys(false)) {
                String var4 = var1.getString(var3 + ".owner");
                String var5 = var1.getString(var3 + ".ownerName");
                double var6 = var1.getDouble(var3 + ".x");
                double var8 = var1.getDouble(var3 + ".y");
                double var10 = var1.getDouble(var3 + ".z");
                String var12 = var1.getString(var3 + ".world");
                float var13 = (float) var1.getDouble(var3 + ".yaw");
                float var14 = (float) var1.getDouble(var3 + ".pitch");
                double var15 = var1.getDouble(var3 + ".price");
                String var17 = var1.getString(var3 + ".icon", "ENDER_PEARL");
                int var18 = var1.getInt(var3 + ".visits", 0);
                Warp var19 = new Warp(var3, var4, new Location(this.plugin.getServer().getWorld(var12), var6, var8, var10, var13, var14), var15);
                var19.setIcon(var17);
                var19.setVisits(var18);
                if (var5 != null && !var5.isEmpty()) {
                    var19.setOwnerName(var5);
                }

                var19.setTopIndex(var1.getInt(var3 + ".topIndex", 0));
                long var20 = 0L;
                String var22 = var1.getString(var3 + ".topTime");
                if (var22 != null && !var22.isEmpty()) {
                    try {
                        var20 = Long.parseLong(var22.trim());
                    } catch (NumberFormatException var24) {
                        var20 = 0L;
                    }
                } else {
                    var20 = (long) var1.getDouble(var3 + ".topTime", 0.0D);
                }

                var19.setTopTime(var20);
                var19.setServer(var1.getString(var3 + ".server", ""));
                var19.setUpvotes(var1.getInt(var3 + ".upvotes", 0));
                var19.setDownvotes(var1.getInt(var3 + ".downvotes", 0));
                var19.setBoostHeat(var1.getInt(var3 + ".boostHeat", 0));
                var19.setOffsetRadius(var1.getDouble(var3 + ".offsetRadius", 0.0D));
                var19.setPreCommands(var1.getStringList(var3 + ".preCommands"));
                warps.put(var3, var19);
            }
        }

        // 评分
        if (this.ratingFile.exists()) {
            YamlConfiguration var25 = YamlConfiguration.loadConfiguration(this.ratingFile);
            for (String var26 : var25.getKeys(false)) {
                Map<UUID, Integer> var27 = new LinkedHashMap<>();
                for (String var28 : var25.getConfigurationSection(var26).getKeys(false)) {
                    try {
                        var27.put(UUID.fromString(var28), var25.getInt(var26 + "." + var28, 0));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                if (!var27.isEmpty()) {
                    ratings.put(var26, var27);
                }
            }
        }
    }

    @Override
    public void save(Warp warp) {
        YamlConfiguration var1 = this.dataFile.exists() ? YamlConfiguration.loadConfiguration(this.dataFile) : new YamlConfiguration();
        this.writeWarp(var1, warp);
        try {
            var1.save(this.dataFile);
        } catch (IOException var5) {
            this.plugin.getLogger().severe(this.plugin.getLang().get("manager.save-failed").replace("%error%", String.valueOf(var5.getMessage())));
        }
    }

    private void writeWarp(YamlConfiguration var1, Warp var2) {
        String var3 = var2.getName();
        var1.set(var3 + ".owner", var2.getOwner());
        if (var2.getOwnerName() != null && !var2.getOwnerName().isEmpty()) {
            var1.set(var3 + ".ownerName", var2.getOwnerName());
        }

        var1.set(var3 + ".x", var2.getLocation().getX());
        var1.set(var3 + ".y", var2.getLocation().getY());
        var1.set(var3 + ".z", var2.getLocation().getZ());
        var1.set(var3 + ".world", var2.getLocation().getWorld() == null ? "" : var2.getLocation().getWorld().getName());
        var1.set(var3 + ".yaw", var2.getLocation().getYaw());
        var1.set(var3 + ".pitch", var2.getLocation().getPitch());
        var1.set(var3 + ".price", var2.getPrice());
        var1.set(var3 + ".icon", var2.getIcon());
        var1.set(var3 + ".visits", var2.getVisits());
        var1.set(var3 + ".topIndex", var2.getTopIndex());
        var1.set(var3 + ".topTime", String.valueOf(var2.getTopTime()));
        var1.set(var3 + ".server", var2.getServer());
        var1.set(var3 + ".upvotes", var2.getUpvotes());
        var1.set(var3 + ".downvotes", var2.getDownvotes());
        var1.set(var3 + ".boostHeat", var2.getBoostHeat());
        var1.set(var3 + ".offsetRadius", var2.getOffsetRadius());
        var1.set(var3 + ".preCommands", var2.getPreCommands());
    }

    @Override
    public void delete(String name) {
        YamlConfiguration var1 = this.dataFile.exists() ? YamlConfiguration.loadConfiguration(this.dataFile) : new YamlConfiguration();
        var1.set(name, null);
        try {
            var1.save(this.dataFile);
        } catch (IOException var5) {
            this.plugin.getLogger().severe("保存 warps.yml 失败: " + var5.getMessage());
        }
        // 清理评分
        YamlConfiguration var6 = this.ratingFile.exists() ? YamlConfiguration.loadConfiguration(this.ratingFile) : new YamlConfiguration();
        var6.set(name, null);
        try {
            var6.save(this.ratingFile);
        } catch (IOException ignored) {
        }
    }

    @Override
    public void rename(String oldName, String newName) {
        YamlConfiguration var1 = this.dataFile.exists() ? YamlConfiguration.loadConfiguration(this.dataFile) : new YamlConfiguration();
        if (var1.contains(oldName)) {
            var1.set(newName, var1.getConfigurationSection(oldName));
            var1.set(oldName, null);
            try {
                var1.save(this.dataFile);
            } catch (IOException var5) {
                this.plugin.getLogger().severe("保存 warps.yml 失败: " + var5.getMessage());
            }
        }

        YamlConfiguration var6 = this.ratingFile.exists() ? YamlConfiguration.loadConfiguration(this.ratingFile) : new YamlConfiguration();
        if (var6.contains(oldName)) {
            var6.set(newName, var6.getConfigurationSection(oldName));
            var6.set(oldName, null);
            try {
                var6.save(this.ratingFile);
            } catch (IOException ignored) {
            }
        }
    }

    @Override
    public void saveAll(Collection<Warp> warps) {
        if (!this.plugin.getDataFolder().exists()) {
            this.plugin.getDataFolder().mkdirs();
        }

        YamlConfiguration var1 = new YamlConfiguration();
        for (Warp var3 : warps) {
            this.writeWarp(var1, var3);
        }

        try {
            var1.save(this.dataFile);
        } catch (IOException var5) {
            this.plugin.getLogger().severe(this.plugin.getLang().get("manager.save-failed").replace("%error%", String.valueOf(var5.getMessage())));
        }
    }

    @Override
    public void saveRating(String warpName, UUID player, int stars) {
        YamlConfiguration var1 = this.ratingFile.exists() ? YamlConfiguration.loadConfiguration(this.ratingFile) : new YamlConfiguration();
        if (stars <= 0) {
            var1.set(warpName + "." + player, null);
        } else {
            var1.set(warpName + "." + player, stars);
        }

        try {
            var1.save(this.ratingFile);
        } catch (IOException var5) {
            this.plugin.getLogger().severe("保存 ratings.yml 失败: " + var5.getMessage());
        }
    }

    @Override
    public void markMigrated() {
        String var1 = new java.text.SimpleDateFormat("yyyyMMdd-HHmmss").format(new java.util.Date());
        if (this.dataFile.exists()) {
            if (!this.dataFile.renameTo(new File(this.plugin.getDataFolder(), "warps.yml.migrated-" + var1))) {
                this.plugin.getLogger().warning("[PinWarp] warps.yml 重命名失败，可能触发重复迁移。");
            }
        }
        if (this.ratingFile.exists()) {
            this.ratingFile.renameTo(new File(this.plugin.getDataFolder(), "ratings.yml.migrated-" + var1));
        }
    }

    @Override
    public void close() {
    }
}
