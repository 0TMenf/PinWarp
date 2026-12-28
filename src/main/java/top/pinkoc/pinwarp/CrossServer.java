package top.pinkoc.pinwarp;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.NotNull;

/**
 * Bungee/Velocity 跨服传送：
 * - 自定义通道 pinwarp:proxy（需要代理端 PinWarp-Proxy 插件转发）
 * - 同时通过标准 BungeeCord 通道发送 Connect 作为兜底（Velocity 需开启 bungee-plugin-channel）
 * - 到达目标服后收到 tp 请求的玩家会在进服/收到消息时被传送到地标
 */
public class CrossServer implements Listener, PluginMessageListener {
    public static final String CHANNEL = "pinwarp:proxy";
    private final PinWarp plugin;
    // 玩家 -> 待传送的地标名
    private final Map<UUID, String> pendingTeleport = new HashMap<>();

    public CrossServer(PinWarp plugin) {
        this.plugin = plugin;
    }

    public void register() {
        org.bukkit.plugin.messaging.Messenger var1 = this.plugin.getServer().getMessenger();
        var1.registerOutgoingPluginChannel(this.plugin, CHANNEL);
        var1.registerOutgoingPluginChannel(this.plugin, "BungeeCord");
        var1.registerIncomingPluginChannel(this.plugin, CHANNEL, this);
        this.plugin.getServer().getPluginManager().registerEvents(this, this.plugin);
        this.plugin.getLogger().info("[PinWarp] 跨服传送：已启用（本服名称 " + this.plugin.getSettings().serverName() + "）");
    }

    /** 让玩家切换到地标所在服，然后传送 */
    public void connectAndTeleport(Player var1, Warp var2) {
        String var3 = var2.getServer();
        String var4 = var1.getName();
        String var5 = var2.getName();

        if (this.needsConfirm(var1, var2)) {
            new TeleportConfirmMenu(this.plugin, var1, var2).open(var1);
            return;
        }

        // 先在本服收费，再送出去
        if (!this.chargeOnSource(var1, var2)) {
            return;
        }

        this.pendingTeleport.put(var1.getUniqueId(), var5);
        // 自定义通道：代理端插件负责连接与转发 tp 通知
        this.sendProxy("connect " + var4 + " " + var3);
        this.sendProxy("tp " + var4 + " " + var5 + " " + var3);
        // 兜底：标准 BungeeCord Connect
        try {
            ByteArrayOutputStream var6 = new ByteArrayOutputStream();
            DataOutputStream var7 = new DataOutputStream(var6);
            var7.writeUTF("Connect");
            var7.writeUTF(var3);
            var1.sendPluginMessage(this.plugin, "BungeeCord", var6.toByteArray());
        } catch (IOException ignored) {
        }

        var1.sendMessage(this.plugin.getLang().color("manager.teleport.cross").replace("%warp%", var5).replace("%server%", var3));
    }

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
        if (this.plugin.getWarpManager().isWhitelisted(var1)) {
            return false;
        }
        boolean var5 = var2.getOwner().equals(var1.getUniqueId().toString());
        return !var5 || this.plugin.getSettings().teleportChargeOwner();
    }

    private boolean chargeOnSource(Player var1, Warp var2) {
        double var3 = var2.getPrice();
        if (var3 <= 0.0D || !this.plugin.getSettings().teleportCostEnabled() || var1.hasPermission("pinwarp.free")
            || this.plugin.getWarpManager().isWhitelisted(var1)) {
            return true;
        }
        boolean var5 = var2.getOwner().equals(var1.getUniqueId().toString());
        if (var5 && !this.plugin.getSettings().teleportChargeOwner()) {
            return true;
        }
        HookManager var6 = this.plugin.getHookManager();
        if (!var6.isVaultAvailable()) {
            return true;
        }
        if (!var6.vaultHas(var1, var3)) {
            var1.sendMessage(
                ChatColor.RED + this.plugin.getLang().get("manager.teleport.notenough").replace("%price%", WarpManager.trimForDisplay(var3)).replace("%warp%", var2.getName())
            );
            return false;
        }
        var6.vaultWithdraw(var1, var3);
        return true;
    }

    public boolean hasPending(Player var1) {
        return this.pendingTeleport.containsKey(var1.getUniqueId());
    }

    /** 收到 tp 通知：等玩家进服后传送 */
    public void queueTeleport(String var1, String var2) {
        Player var3 = Bukkit.getPlayerExact(var1);
        if (var3 != null && var3.isOnline()) {
            this.doPendingTeleport(var3, var2);
        } else {
            this.pendingTeleport.put(this.uuidFromName(var1), var2);
        }
    }

    private UUID uuidFromName(String var1) {
        Player var2 = Bukkit.getPlayerExact(var1);
        return var2 != null ? var2.getUniqueId() : java.util.UUID.nameUUIDFromBytes(("OfflinePlayer:" + var1).getBytes());
    }

    private void doPendingTeleport(Player var1, String var2) {
        Warp var3 = this.plugin.getWarpManager().getWarp(var2);
        if (var3 == null) {
            var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("manager.teleport.notfound"));
            return;
        }
        Location var4 = var3.getLocation();
        if (var4.getWorld() == null) {
            var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("manager.teleport.notfound"));
            return;
        }
        Bukkit.getScheduler().runTaskLater(this.plugin, new Runnable() {
            @Override
            public void run() {
                if (var1.isOnline()) {
                    var1.teleport(var4);
                    var3.incrementVisits();
                    CrossServer.this.plugin.getWarpManager().persist(var3);
                    var1.sendMessage(ChatColor.GREEN + CrossServer.this.plugin.getLang().get("manager.teleport.success").replace("%warp%", var3.getName()));
                }
            }
        }, 10L);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent var1) {
        String var2 = this.pendingTeleport.remove(var1.getPlayer().getUniqueId());
        if (var2 != null) {
            this.doPendingTeleport(var1.getPlayer(), var2);
        }
    }

    private void sendProxy(String var1) {
        try {
            this.plugin.getServer().sendPluginMessage(this.plugin, CHANNEL, var1.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onPluginMessageReceived(@NotNull String channel, @NotNull Player var2, byte[] var3) {
        if (!CHANNEL.equals(channel)) {
            return;
        }
        try {
            String var4 = new String(var3, java.nio.charset.StandardCharsets.UTF_8);
            if (var4.startsWith("tp ")) {
                String[] var5 = var4.substring(3).trim().split(" ");
                if (var5.length >= 2) {
                    this.queueTeleport(var5[0], var5[1]);
                }
            }
        } catch (Throwable var6) {
            this.plugin.getLogger().warning("[PinWarp] 跨服消息解析失败：" + var6.getMessage());
        }
    }
}
