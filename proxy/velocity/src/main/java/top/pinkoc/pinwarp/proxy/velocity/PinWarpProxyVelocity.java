package top.pinkoc.pinwarp.proxy.velocity;

import java.nio.charset.StandardCharsets;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import javax.inject.Inject;
import org.slf4j.Logger;

/**
 * PinWarp-Proxy（Velocity 端）
 * 负责转发 PinWarp 子服之间的自定义消息通道 pinwarp:proxy：
 * - connect <玩家> <目标服>  ：把玩家切换到目标服（跨服传送）
 * - 其他消息（如 tp 通知）    ：广播给除来源服外的所有子服
 */
@Plugin(
    id = "pinwarp-proxy",
    name = "PinWarp-Proxy",
    version = "1.4.2",
    description = "Proxy-side companion for PinWarp - relays cross-server teleport messages",
    authors = {"_Menf_"}
)
public class PinWarpProxyVelocity {
    public static final MinecraftChannelIdentifier CHANNEL = MinecraftChannelIdentifier.create("pinwarp", "proxy");

    private final ProxyServer proxy;
    private final Logger logger;

    @Inject
    public PinWarpProxyVelocity(ProxyServer proxy, Logger logger) {
        this.proxy = proxy;
        this.logger = logger;
    }

    @Subscribe
    public void onProxyInitialize(ProxyInitializeEvent event) {
        this.proxy.getChannelRegistrar().register(CHANNEL);
        this.logger.info("[PinWarp-Proxy] 已启用，跨服通道 pinwarp:proxy 就绪");
    }

    @Subscribe
    public void onPluginMessage(PluginMessageEvent event) {
        if (!CHANNEL.equals(event.getIdentifier())) {
            return;
        }
        // 拦截，避免消息被转发到玩家客户端
        event.setResult(PluginMessageEvent.ForwardResult.handled());
        if (!(event.getSource() instanceof ServerConnection)) {
            return;
        }

        ServerConnection var1 = (ServerConnection) event.getSource();
        byte[] var2 = event.getData();
        String var3 = new String(var2, StandardCharsets.UTF_8);

        if (var3.startsWith("connect ")) {
            String[] var4 = var3.substring(8).trim().split(" ");
            if (var4.length >= 2) {
                this.proxy.getPlayer(var4[0]).ifPresent(var5 -> {
                    String var6 = var5.getCurrentServer().map(var7 -> var7.getServerInfo().getName()).orElse("");
                    if (!var6.equals(var4[1])) {
                        this.proxy.getServer(var4[1]).ifPresent(var7 -> var5.createConnectionRequest(var7).fireAndForget());
                    }
                });
            }
            return;
        }

        // 广播到其他所有子服
        for (Player var5 : this.proxy.getAllPlayers()) {
            var5.getCurrentServer().ifPresent(var6 -> {
                if (!var6.equals(var1)) {
                    var6.sendPluginMessage(CHANNEL, var2);
                }
            });
        }
    }
}
