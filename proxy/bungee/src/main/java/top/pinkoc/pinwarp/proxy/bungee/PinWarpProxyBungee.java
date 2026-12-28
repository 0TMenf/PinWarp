package top.pinkoc.pinwarp.proxy.bungee;

import java.nio.charset.StandardCharsets;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.event.EventHandler;

/**
 * PinWarp-Proxy（BungeeCord 端）
 * 负责转发 PinWarp 子服之间的自定义消息通道 pinwarp:proxy：
 * - connect <玩家> <目标服>  ：把玩家切换到目标服（跨服传送）
 * - 其他消息（如 tp 通知）    ：广播给除来源服外的所有子服
 */
public class PinWarpProxyBungee extends Plugin implements Listener {
    public static final String CHANNEL = "pinwarp:proxy";

    @Override
    public void onEnable() {
        this.getProxy().registerChannel(CHANNEL);
        this.getProxy().getPluginManager().registerListener(this, this);
        this.getLogger().info("[PinWarp-Proxy] 已启用，跨服通道 " + CHANNEL + " 就绪");
    }

    @EventHandler
    public void onPluginMessage(PluginMessageEvent event) {
        if (!CHANNEL.equals(event.getTag())) {
            return;
        }
        // 拦截，避免消息被转发到玩家客户端
        event.setCancelled(true);
        if (!(event.getSender() instanceof Server)) {
            return;
        }

        Server var1 = (Server) event.getSender();
        byte[] var2 = event.getData();
        String var3 = new String(var2, StandardCharsets.UTF_8);

        if (var3.startsWith("connect ")) {
            String[] var4 = var3.substring(8).trim().split(" ");
            if (var4.length >= 2) {
                ProxiedPlayer var5 = this.getProxy().getPlayer(var4[0]);
                ServerInfo var6 = this.getProxy().getServerInfo(var4[1]);
                if (var5 != null && var6 != null) {
                    ServerInfo var7 = var5.getServer() != null ? var5.getServer().getInfo() : null;
                    if (!var6.equals(var7)) {
                        var5.connect(var6);
                    }
                }
            }
            return;
        }

        // 广播到其他所有子服
        for (ServerInfo var8 : this.getProxy().getServers().values()) {
            if (!var8.equals(var1.getInfo())) {
                var8.sendData(CHANNEL, var2);
            }
        }
    }
}
