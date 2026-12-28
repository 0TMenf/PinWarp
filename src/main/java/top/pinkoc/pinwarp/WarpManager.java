package top.pinkoc.pinwarp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import top.pinkoc.pinwarp.storage.Storage;
import top.pinkoc.pinwarp.storage.SqlStorage;
import top.pinkoc.pinwarp.storage.YamlStorage;

public class WarpManager {
    private final PinWarp plugin;
    private final Map<String, Warp> warps;
    private final Map<String, UUID> nameIndex = new HashMap<>();
    private final Random random = new Random();

    // 评分缓存：warpName -> (playerUUID -> stars)
    private final Map<String, Map<UUID, Integer>> ratings = new HashMap<>();

    private Storage storage;

    public WarpManager(PinWarp var1) {
        this.plugin = var1;
        this.warps = new LinkedHashMap<>();
    }

    /** 按配置创建存储后端 */
    public void initStorage() {
        this.storage = this.createStorage(this.plugin.getSettings().storageType());
        this.plugin.getLogger().info("[PinWarp] 存储后端：" + this.storage.type().toUpperCase());
    }

    /** 存储工厂 */
    private Storage createStorage(String var1) {
        if ("MYSQL".equals(var1) || "SQLITE".equals(var1)) {
            try {
                return new SqlStorage(this.plugin, var1);
            } catch (Throwable var6) {
                this.plugin.getLogger().severe("[PinWarp] " + var1 + " 存储初始化失败，回退到 YAML：" + var6.getMessage());
                return new YamlStorage(this.plugin);
            }
        }
        return new YamlStorage(this.plugin);
    }

    public Storage getStorage() {
        return this.storage;
    }

    public void deleteWarp(String var1) {
        this.warps.remove(var1);
        this.ratings.remove(var1);
        this.storage.delete(var1);
        this.rebuildNameIndex();
    }

    public void loadWarps() {
        try {
            this.warps.clear();
            this.ratings.clear();
            this.storage.loadAll(this.warps, this.ratings);
        } catch (Throwable var8) {
            this.plugin.getLogger().severe("[PinWarp] 加载地标数据失败：" + var8.getMessage());
        }

        // 目标存储为空时，探测其他存储中的数据并自动迁移
        this.migrateIfNeeded();

        this.rebuildNameIndex();
        this.plugin.getLogger().info(this.plugin.getLang().get("manager.load").replace("%count%", String.valueOf(this.warps.size())));
    }

    /**
     * 自由迁移（1.4.1）：目标存储没有地标时，按 MySQL → SQLite → YAML 的顺序
     * 探测其他存储后端；找到数据后全量导入当前存储，并把源存储标记为已迁移
     * （YAML 重命名文件、SQLite 重命名数据库文件、MySQL 重命名表），可任意方向切换。
     */
    private void migrateIfNeeded() {
        if (!this.plugin.getSettings().autoMigrate()) {
            return;
        }
        if (!this.warps.isEmpty()) {
            return;
        }

        String[] var1 = new String[]{"MYSQL", "SQLITE", "YAML"};

        for (String var2 : var1) {
            if (var2.equalsIgnoreCase(this.storage.type())) {
                continue;
            }
            // 前置检查，避免凭空创建空的 SQLite 数据库文件
            if ("SQLITE".equals(var2)) {
                java.io.File var3 = new java.io.File(this.plugin.getDataFolder(),
                    this.plugin.getConfig().getString("storage.sqlite.file", "pinwarp.db"));
                if (!var3.exists()) {
                    continue;
                }
            } else if ("YAML".equals(var2)) {
                java.io.File var4 = new java.io.File(this.plugin.getDataFolder(), "warps.yml");
                if (!var4.exists()) {
                    continue;
                }
            }

            Storage var5;
            try {
                var5 = this.createStorage(var2);
            } catch (Throwable var18) {
                continue;
            }

            Map<String, Warp> var6 = new LinkedHashMap<>();
            Map<String, Map<UUID, Integer>> var7 = new HashMap<>();
            boolean var8 = false;
            try {
                var5.loadAll(var6, var7);
                var8 = true;
            } catch (Throwable var19) {
                this.plugin.getLogger().warning("[PinWarp] 从 " + var2 + " 读取数据失败：" + var19.getMessage());
            }
            try {
                var5.close();
            } catch (Throwable ignored) {
            }

            if (!var8 || var6.isEmpty()) {
                continue;
            }

            // 导入到当前存储
            this.warps.putAll(var6);
            for (Map.Entry<String, Map<UUID, Integer>> var9 : var7.entrySet()) {
                this.ratings.put(var9.getKey(), var9.getValue());
                for (Map.Entry<UUID, Integer> var10 : var9.getValue().entrySet()) {
                    this.storage.saveRating(var9.getKey(), var10.getKey(), var10.getValue());
                }
            }
            this.storage.saveAll(this.warps.values());

            // 标记源存储已迁移，避免重复
            var5.markMigrated();

            this.plugin.getLogger().info(
                this.plugin.getLang().get("manager.migrate.done")
                    .replace("%source%", var2)
                    .replace("%count%", String.valueOf(var6.size()))
                    .replace("%type%", this.storage.type().toUpperCase())
            );
            return;
        }
    }

    /** 全量保存 */
    public void saveWarps() {
        this.storage.saveAll(this.warps.values());
    }

    /** 单个地标落库（异步） */
    public void persist(final Warp var1) {
        this.plugin.runAsync(new Runnable() {
            @Override
            public void run() {
                WarpManager.this.storage.save(var1);
            }
        });
    }

    public void createWarp(Player var1, String var2) {
        if (this.warps.containsKey(var2)) {
            var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("manager.create.exists"));
        } else {
            Warp var3 = new Warp(var2, var1.getUniqueId().toString(), var1.getLocation(), 0.0D);
            var3.setIcon("ENDER_PEARL");
            var3.setOwnerName(var1.getName());
            var3.setServer(this.plugin.getSettings().serverName());
            double var4 = this.plugin.getSettings().defaultOffsetRadius();
            if (var4 > 0.0D) {
                var3.setOffsetRadius(var4);
            }

            this.warps.put(var2, var3);
            this.nameIndex.put(var1.getName().toLowerCase(), var1.getUniqueId());
            this.persist(var3);
            var1.sendMessage(ChatColor.GREEN + this.plugin.getLang().get("manager.create.success").replace("%warp%", var2));
        }
    }

    public void listWarps(Player var1) {
        this.listWarps(var1, 1);
    }

    public void listWarps(Player var1, int var2) {
        List<Warp> var3 = this.getAllSortedWarps();
        if (var3.isEmpty()) {
            var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("manager.list.empty"));
        } else {
            int var4 = this.plugin.getSettings().pageSize();
            int var5 = (int) Math.ceil((double) var3.size() / (double) var4);
            if (var5 < 1) {
                var5 = 1;
            }

            if (var2 < 1) {
                var2 = 1;
            }

            if (var2 > var5) {
                var2 = var5;
            }

            int var6 = (var2 - 1) * var4;
            int var7 = Math.min(var6 + var4, var3.size());
            var1.sendMessage(this.plugin.getLang().color("manager.list.title").replace("%page%", String.valueOf(var2)).replace("%total%", String.valueOf(var5)));

            for (int var8 = var6; var8 < var7; var8++) {
                Warp var9 = var3.get(var8);
                String var10 = this.plugin
                    .getLang()
                    .color("manager.list.item")
                    .replace("%warp%", var9.getName())
                    .replace("%owner%", this.getOwnerName(var9))
                    .replace("%visits%", String.valueOf(var9.getVisits()))
                    .replace("%heat%", String.valueOf(var9.getHeat()))
                    .replace("%rating%", String.format("%.1f", this.averageRating(var9)))
                    .replace("%top%", var9.isTopped() ? this.plugin.getLang().get("manager.list.topped") : "");
                var1.sendMessage(var10);
            }

            int var11 = var2 < var5 ? var2 + 1 : var2;
            int var12 = var2 > 1 ? var2 - 1 : var2;
            var1.sendMessage(
                this.plugin
                    .getLang()
                    .color("manager.list.footer")
                    .replace("%page%", String.valueOf(var2))
                    .replace("%total%", String.valueOf(var5))
                    .replace("%next%", String.valueOf(var11))
                    .replace("%prev%", String.valueOf(var12))
            );
        }
    }

    /** 传送入口：收费地标先弹确认 GUI，跨服地标走代理 */
    public void teleportToWarp(Player var1, String var2) {
        Warp var3 = this.warps.get(var2);
        if (var3 == null || var3.getLocation().getWorld() == null) {
            var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("manager.teleport.notfound"));
        } else if (this.plugin.getSettings().crossServerEnabled() && !var3.getServer().isEmpty()
            && !var3.getServer().equalsIgnoreCase(this.plugin.getSettings().serverName())) {
            // 跨服传送
            this.plugin.getCrossServer().connectAndTeleport(var1, var3);
        } else if (this.needsConfirm(var1, var3)) {
            new TeleportConfirmMenu(this.plugin, var1, var3).open(var1);
        } else if (this.chargeTeleport(var1, var3)) {
            this.doTeleport(var1, var3);
        }
    }

    /** 是否需要弹出付费确认 GUI */
    private boolean needsConfirm(Player var1, Warp var2) {
        if (!this.plugin.getSettings().teleportCostEnabled()) {
            return false;
        }
        double var3 = var2.getPrice();
        if (var3 <= 0.0D) {
            return false;
        }
        if (var1.hasPermission("pinwarp.free")) {
            return false;
        }
        if (this.isWhitelisted(var1)) {
            return false;
        }
        boolean var5 = var2.getOwner().equals(var1.getUniqueId().toString());
        return !var5 || this.plugin.getSettings().teleportChargeOwner();
    }

    /** 是否在免费白名单中 */
    public boolean isWhitelisted(Player var1) {
        for (String var3 : this.plugin.getSettings().teleportFreeWhitelist()) {
            if (var3 == null || var3.isEmpty()) {
                continue;
            }
            String var4 = var3.trim();
            if (var4.equalsIgnoreCase(var1.getName()) || var4.equalsIgnoreCase(var1.getUniqueId().toString())) {
                return true;
            }
        }
        return false;
    }

    /** 实际执行传送（含偏移随机落点、传送前指令、计次） */
    public void doTeleport(Player var1, Warp var2) {
        Location var3 = this.randomizedTarget(var2);
        if (var3 == null) {
            var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("manager.teleport.notfound"));
            return;
        }

        // 传送前指令（全局 + 地标自带），%player% / %warp% 占位符
        this.runPreCommands(var1, var2);
        if (!this.chargeTeleport(var1, var2)) {
            return;
        }

        var1.teleport(var3);
        var2.incrementVisits();
        this.persist(var2);
        var1.sendMessage(ChatColor.GREEN + this.plugin.getLang().get("manager.teleport.success").replace("%warp%", var2.getName()));
    }

    /** 偏移量随机传送目标点（安全 Y） */
    private Location randomizedTarget(Warp var1) {
        Location var2 = var1.getLocation().clone();
        double var3 = var1.getOffsetRadius();
        if (var3 <= 0.0D) {
            return var2;
        }

        World var4 = var2.getWorld();
        if (var4 == null) {
            return null;
        }

        int var5 = Math.max(1, (int) Math.ceil(var3));
        Location var6 = null;

        for (int var7 = 0; var7 < 16; var7++) {
            double var8 = (this.random.nextDouble() * 2.0D - 1.0D) * var3;
            double var10 = (this.random.nextDouble() * 2.0D - 1.0D) * var3;
            double var12 = var2.getX() + var8;
            double var14 = var2.getZ() + var10;
            Block var16 = var4.getHighestBlockAt((int) Math.floor(var12), (int) Math.floor(var14));
            if (var16.getType() != Material.AIR && var16.getType() != Material.LAVA && var16.getType() != Material.VOID_AIR) {
                Location var17 = new Location(var4, var12, (double) (var16.getY() + 1), var14, var2.getYaw(), var2.getPitch());
                if (var6 == null) {
                    var6 = var17;
                }
                // 距离原点近的优先
                if (Math.abs(var8) + Math.abs(var10) < var3 * 0.6D) {
                    return var17;
                }
            }
        }

        if (var6 != null) {
            return var6;
        }

        // 全部失败则回退原点
        int var18 = var2.getBlockY() + 1;
        while (var18 < var4.getMaxHeight() - 1 && var4.getBlockAt(var2.getBlockX(), var18, var2.getBlockZ()).getType() != Material.AIR) {
            var18++;
        }
        return new Location(var4, var2.getX(), (double) var18, var2.getZ(), var2.getYaw(), var2.getPitch());
    }

    private void runPreCommands(Player var1, Warp var2) {
        List<String> var3 = new ArrayList<>(this.plugin.getSettings().teleportCommands());
        var3.addAll(var2.getPreCommands());
        for (final String var5 : var3) {
            if (var5 == null || var5.trim().isEmpty()) {
                continue;
            }
            final String var6 = var5.replace("%player%", var1.getName()).replace("%warp%", var2.getName());
            if (var6.toLowerCase().startsWith("say ")) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), var6);
            } else {
                this.plugin.runAsync(new Runnable() {
                    @Override
                    public void run() {
                        Bukkit.getScheduler().runTask(WarpManager.this.plugin, new Runnable() {
                            @Override
                            public void run() {
                                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), var6);
                            }
                        });
                    }
                });
            }
        }
    }

    /** 确认 GUI 用的扣费入口（不做确认判断，直接收费） */
    public boolean chargeTeleportForConfirm(Player var1, Warp var2) {
        return this.chargeTeleport(var1, var2);
    }

    private boolean chargeTeleport(Player var1, Warp var2) {
        double var3 = var2.getPrice();
        if (var3 <= 0.0D) {
            return true;
        } else if (!this.plugin.getSettings().teleportCostEnabled()) {
            return true;
        } else if (var1.hasPermission("pinwarp.free")) {
            return true;
        } else if (this.isWhitelisted(var1)) {
            var1.sendMessage(this.plugin.getLang().color("manager.teleport.whitelist-free").replace("%warp%", var2.getName()));
            return true;
        } else {
            boolean var5 = var2.getOwner().equals(var1.getUniqueId().toString());
            if (var5 && !this.plugin.getSettings().teleportChargeOwner()) {
                return true;
            } else {
                HookManager var6 = this.plugin.getHookManager();
                if (!var6.isVaultAvailable()) {
                    var1.sendMessage(ChatColor.YELLOW + this.plugin.getLang().get("manager.teleport.novault"));
                    return true;
                } else if (!var6.vaultHas(var1, var3)) {
                    var1.sendMessage(
                        ChatColor.RED
                            + this.plugin.getLang().get("manager.teleport.notenough").replace("%price%", trim(var3)).replace("%warp%", var2.getName())
                    );
                    return false;
                } else {
                    var6.vaultWithdraw(var1, var3);
                    OfflinePlayer var7 = this.getOwnerPlayer(var2);
                    if (var7 != null && this.plugin.getSettings().teleportPayOwner()) {
                        var6.vaultDeposit(var7, var3);
                        Player var8 = var7.getPlayer();
                        if (var8 != null && !var8.equals(var1)) {
                            var8.sendMessage(
                                this.plugin
                                    .getLang()
                                    .color("manager.teleport.income")
                                    .replace("%money%", trim(var3))
                                    .replace("%warp%", var2.getName())
                                    .replace("%player%", var1.getName())
                            );
                        }
                    }

                    var1.sendMessage(
                        this.plugin
                            .getLang()
                            .color("manager.teleport.cost")
                            .replace("%price%", trim(var3))
                            .replace("%warp%", var2.getName())
                            .replace("%owner%", this.getOwnerName(var2))
                    );
                    return true;
                }
            }
        }
    }

    private static String trim(double var0) {
        return Math.abs(var0 - (double) Math.round(var0)) < 1.0E-6D ? String.valueOf(Math.round(var0)) : String.valueOf(var0);
    }

    /** 供其他类展示价格 */
    public static String trimForDisplay(double var0) {
        return trim(var0);
    }

    public void setWarpPrice(Player var1, String var2, double var3) {
        Warp var5 = this.warps.get(var2);
        if (var5 == null) {
            var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("manager.price.notfound"));
        } else if (!var5.getOwner().equals(var1.getUniqueId().toString())) {
            var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("manager.price.notowner"));
        } else {
            var5.setPrice(var3);
            this.persist(var5);
            var1.sendMessage(ChatColor.GREEN + this.plugin.getLang().get("manager.price.success"));
        }
    }

    public boolean renameWarp(String var1, String var2) {
        if (var1.equalsIgnoreCase(var2)) {
            return true;
        } else if (this.warps.containsKey(var2)) {
            return false;
        } else {
            Warp var3 = this.warps.remove(var1);
            if (var3 == null) {
                return false;
            } else {
                Warp var4 = new Warp(var2, var3.getOwner(), var3.getLocation(), var3.getPrice());
                var4.setIcon(var3.getIcon());
                var4.setVisits(var3.getVisits());
                var4.setOwnerName(var3.getOwnerName());
                var4.setTopIndex(var3.getTopIndex());
                var4.setTopTime(var3.getTopTime());
                var4.setServer(var3.getServer());
                var4.setUpvotes(var3.getUpvotes());
                var4.setDownvotes(var3.getDownvotes());
                var4.setBoostHeat(var3.getBoostHeat());
                var4.setOffsetRadius(var3.getOffsetRadius());
                var4.setPreCommands(var3.getPreCommands());
                this.warps.put(var2, var4);
                Map<UUID, Integer> var5 = this.ratings.remove(var1);
                if (var5 != null) {
                    this.ratings.put(var2, var5);
                }
                this.storage.rename(var1, var2);
                return true;
            }
        }
    }

    public List<Warp> getToppedWarps() {
        ArrayList<Warp> var1 = new ArrayList<>();
        for (Warp var3 : this.warps.values()) {
            if (var3.isTopped()) {
                var1.add(var3);
            }
        }
        return var1;
    }

    public Warp getToppedAt(int var1) {
        for (Warp var3 : this.warps.values()) {
            if (var3.isTopped() && var3.getTopIndex() == var1) {
                return var3;
            }
        }
        return null;
    }

    public int getTopSlotCount() {
        return this.plugin.getSettings().topSlots().length;
    }

    public void pinWarp(Warp var1, int var2, int var3) {
        var1.setTopIndex(var2);
        var1.setTopTime(System.currentTimeMillis() + (long) var3 * 24L * 60L * 60L * 1000L);
        this.persist(var1);
    }

    public void unpinWarp(Warp var1) {
        var1.clearTop();
        this.persist(var1);
    }

    public List<Warp> getSortedWarps() {
        ArrayList<Warp> var1 = new ArrayList<>(this.warps.values());
        var1.sort(new Comparator<Warp>() {
            public int compare(Warp var1, Warp var2) {
                if (var2.isTopped() != var1.isTopped()) {
                    return var2.isTopped() ? 1 : -1;
                }
                String var3 = WarpManager.this.plugin.getConfig().getString("list.sort", "heat");
                String var4 = var3 == null ? "heat" : var3.trim().toLowerCase();
                int var5;
                switch (var4) {
                    case "visits":
                        var5 = Integer.compare(var2.getVisits(), var1.getVisits());
                        break;
                    case "rating":
                        var5 = Double.compare(WarpManager.this.averageRating(var2), WarpManager.this.averageRating(var1));
                        break;
                    case "name":
                        var5 = var1.getName().compareToIgnoreCase(var2.getName());
                        break;
                    default:
                        var5 = Integer.compare(var2.getHeat(), var1.getHeat());
                }
                return var5 != 0 ? var5 : var1.getName().compareToIgnoreCase(var2.getName());
            }
        });
        return var1;
    }

    public List<Warp> getListWarps() {
        ArrayList<Warp> var1 = new ArrayList<>();
        for (Warp var3 : this.getSortedWarps()) {
            if (!var3.isTopped()) {
                var1.add(var3);
            }
        }
        return var1;
    }

    public List<Warp> getAllSortedWarps() {
        return this.getSortedWarps();
    }

    public List<Warp> getMyWarps(Player var1) {
        String var2 = var1.getUniqueId().toString();
        ArrayList<Warp> var3 = new ArrayList<>();
        for (Warp var5 : this.getSortedWarps()) {
            if (var2.equals(var5.getOwner())) {
                var3.add(var5);
            }
        }
        return var3;
    }

    // ---------------- 评分 ----------------

    /** 玩家给地标评分（0 = 撤销） */
    public void rateWarp(Player var1, Warp var2, int var3) {
        UUID var4 = var1.getUniqueId();
        Map<UUID, Integer> var5 = this.ratings.computeIfAbsent(var2.getName(), k -> new LinkedHashMap<>());
        Integer var6 = var5.get(var4);
        int var7 = var3 <= 0 ? 0 : Math.min(Math.max(var3, 1), this.plugin.getSettings().maxStars());

        // 统计增减
        if (var6 != null) {
            if (var6 >= 4) {
                var2.setUpvotes(var2.getUpvotes() - 1);
            } else {
                var2.setDownvotes(var2.getDownvotes() - 1);
            }
        }

        if (var7 == 0) {
            var5.remove(var4);
        } else {
            var5.put(var4, var7);
            if (var7 >= 4) {
                var2.setUpvotes(var2.getUpvotes() + 1);
            } else {
                var2.setDownvotes(var2.getDownvotes() + 1);
            }
        }

        this.storage.saveRating(var2.getName(), var4, var7);
        this.persist(var2);
    }

    public Integer ratingOf(Warp var1, UUID var2) {
        Map<UUID, Integer> var3 = this.ratings.get(var1.getName());
        return var3 == null ? null : var3.get(var2);
    }

    public double averageRating(Warp var1) {
        Map<UUID, Integer> var2 = this.ratings.get(var1.getName());
        if (var2 == null || var2.isEmpty()) {
            return 0.0D;
        }
        double var3 = 0.0D;
        for (int var6 : var2.values()) {
            var3 += (double) var6;
        }
        return var3 / (double) var2.size();
    }

    public int ratingCount(Warp var1) {
        Map<UUID, Integer> var2 = this.ratings.get(var1.getName());
        return var2 == null ? 0 : var2.size();
    }

    // ---------------- 名称索引 ----------------

    public String getOwnerName(Warp var1) {
        String var2 = var1.getOwnerName();
        if (var2 != null && !var2.isEmpty()) {
            return var2;
        } else {
            String var3 = this.resolveOwnerName(var1);
            if (var3 != null) {
                var1.setOwnerName(var3);
                return var3;
            } else {
                return "未知";
            }
        }
    }

    private String resolveOwnerName(Warp var1) {
        try {
            UUID var2 = UUID.fromString(var1.getOwner());
            Player var3 = Bukkit.getPlayer(var2);
            if (var3 != null) {
                return var3.getName();
            }

            OfflinePlayer var4 = this.plugin.getServer().getOfflinePlayer(var2);
            if (var4 != null && var4.getName() != null) {
                return var4.getName();
            }
        } catch (IllegalArgumentException var5) {
        }

        return null;
    }

    public OfflinePlayer getOwnerPlayer(Warp var1) {
        try {
            return this.plugin.getServer().getOfflinePlayer(UUID.fromString(var1.getOwner()));
        } catch (IllegalArgumentException var3) {
            return null;
        }
    }

    public void rebuildNameIndex() {
        this.nameIndex.clear();
        LinkedHashSet<String> var1 = new LinkedHashSet<>();
        for (Warp var3 : this.warps.values()) {
            var1.add(var3.getOwner());
        }

        for (String var10 : var1) {
            try {
                UUID var4 = UUID.fromString(var10);
                String var5 = null;
                for (Warp var7 : this.warps.values()) {
                    if (var10.equals(var7.getOwner())) {
                        var5 = var7.getOwnerName();
                        if (var5 == null || var5.isEmpty()) {
                            var5 = null;
                        }
                        break;
                    }
                }

                if (var5 == null) {
                    Player var11 = Bukkit.getPlayer(var4);
                    if (var11 != null) {
                        var5 = var11.getName();
                    } else {
                        OfflinePlayer var12 = this.plugin.getServer().getOfflinePlayer(var4);
                        if (var12 != null) {
                            var5 = var12.getName();
                        }
                    }
                }

                if (var5 != null && !var5.isEmpty()) {
                    this.nameIndex.put(var5.toLowerCase(), var4);
                }
            } catch (IllegalArgumentException var8) {
            }
        }
    }

    public int countWarpsOfName(String var1) {
        if (var1 != null && !var1.isEmpty()) {
            UUID var2 = this.nameIndex.get(var1.toLowerCase());
            if (var2 == null) {
                Player var3 = Bukkit.getPlayerExact(var1);
                if (var3 != null) {
                    var2 = var3.getUniqueId();
                }
            }

            if (var2 == null) {
                return 0;
            } else {
                String var7 = var2.toString();
                int var4 = 0;
                for (Warp var6 : this.warps.values()) {
                    if (var7.equals(var6.getOwner())) {
                        var4++;
                    }
                }
                return var4;
            }
        } else {
            return 0;
        }
    }

    public void reload() {
        this.warps.clear();
        this.ratings.clear();
        this.loadWarps();
    }

    public Warp getWarp(String var1) {
        return this.warps.get(var1);
    }

    public Map<String, Warp> getWarps() {
        return this.warps;
    }
}
