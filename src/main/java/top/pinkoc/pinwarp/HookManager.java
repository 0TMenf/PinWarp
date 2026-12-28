package top.pinkoc.pinwarp;

import net.milkbowl.vault.economy.Economy;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicesManager;

public class HookManager {
    private final PinWarp plugin;
    private Economy economy;
    private PlayerPointsAPI points;
    private boolean floodgate;

    public HookManager(PinWarp var1) {
        this.plugin = var1;
    }

    public void setup() {
        Economy var1 = this.economy;
        PlayerPointsAPI var2 = this.points;
        this.setup0();
        if (var1 != this.economy) {
            this.plugin.getLogger().info("[PinWarp] 金币(Vault)：" + (this.economy != null ? "已接入" : "未接入"));
        }

        if (var2 != this.points) {
            this.plugin.getLogger().info("[PinWarp] 点券(PlayerPoints)：" + (this.points != null ? "已接入" : "未接入"));
        }
    }

    private void setup0() {
        this.economy = null;

        try {
            if (Bukkit.getPluginManager().getPlugin("Vault") != null) {
                ServicesManager var1 = Bukkit.getServicesManager();
                RegisteredServiceProvider var2 = var1.getRegistration(Economy.class);
                if (var2 != null) {
                    this.economy = (Economy)var2.getProvider();
                }
            }
        } catch (Throwable var4) {
            this.economy = null;
            this.plugin.getLogger().warning("[PinWarp] Vault 挂钩失败（可能未安装 Vault）：" + var4.getMessage());
        }

        this.points = null;

        try {
            if (Bukkit.getPluginManager().getPlugin("PlayerPoints") != null) {
                PlayerPoints var5 = (PlayerPoints)Bukkit.getPluginManager().getPlugin("PlayerPoints");
                this.points = var5.getAPI();
            }
        } catch (Throwable var3) {
            this.points = null;
            this.plugin.getLogger().warning("[PinWarp] PlayerPoints 挂钩失败（可能未安装 PlayerPoints）：" + var3.getMessage());
        }

        this.floodgate = Bukkit.getPluginManager().getPlugin("floodgate") != null;
    }

    public boolean isVaultAvailable() {
        return this.economy != null;
    }

    public boolean isPointsAvailable() {
        return this.points != null;
    }

    public boolean isFloodgateAvailable() {
        return this.floodgate;
    }

    public boolean isAvailable(PayType var1) {
        return var1 == PayType.VAULT ? this.economy != null : this.points != null;
    }

    public double getBalance(Player var1, PayType var2) {
        if (var2 == PayType.VAULT) {
            if (this.economy == null) {
                return 0.0;
            } else {
                try {
                    return this.economy.getBalance(var1);
                } catch (Throwable var4) {
                    return 0.0;
                }
            }
        } else if (this.points == null) {
            return 0.0;
        } else {
            try {
                return (double)this.points.look(var1.getUniqueId());
            } catch (Throwable var5) {
                return 0.0;
            }
        }
    }

    public boolean take(Player var1, PayType var2, double var3) {
        if (var3 <= 0.0) {
            return true;
        } else if (var2 == PayType.VAULT) {
            if (this.economy == null) {
                return false;
            } else {
                try {
                    if (!this.economy.has(var1, var3)) {
                        return false;
                    } else {
                        this.economy.withdrawPlayer(var1, var3);
                        return true;
                    }
                } catch (Throwable var6) {
                    return false;
                }
            }
        } else if (this.points == null) {
            return false;
        } else {
            try {
                int var5 = (int)Math.ceil(var3);
                return this.points.look(var1.getUniqueId()) < var5 ? false : this.points.take(var1.getUniqueId(), var5);
            } catch (Throwable var7) {
                return false;
            }
        }
    }

    public boolean vaultHas(Player var1, double var2) {
        if (this.economy != null && !(var2 <= 0.0)) {
            try {
                return this.economy.has(var1, var2);
            } catch (Throwable var5) {
                return false;
            }
        } else {
            return var2 <= 0.0;
        }
    }

    public boolean vaultWithdraw(Player var1, double var2) {
        if (this.economy != null && !(var2 <= 0.0)) {
            try {
                this.economy.withdrawPlayer(var1, var2);
                return true;
            } catch (Throwable var5) {
                return false;
            }
        } else {
            return var2 <= 0.0;
        }
    }

    public boolean vaultDeposit(OfflinePlayer var1, double var2) {
        if (this.economy != null && var1 != null && !(var2 <= 0.0)) {
            try {
                this.economy.depositPlayer(var1, var2);
                return true;
            } catch (Throwable var5) {
                return false;
            }
        } else {
            return false;
        }
    }

    public void give(Player var1, PayType var2, double var3) {
        if (!(var3 <= 0.0)) {
            if (var2 == PayType.VAULT) {
                if (this.economy == null) {
                    return;
                }

                try {
                    this.economy.depositPlayer(var1, var3);
                } catch (Throwable var7) {
                }
            } else {
                if (this.points == null) {
                    return;
                }

                try {
                    this.points.give(var1.getUniqueId(), (int)Math.ceil(var3));
                } catch (Throwable var6) {
                }
            }
        }
    }
}
