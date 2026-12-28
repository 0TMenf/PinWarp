package top.pinkoc.pinwarp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class PinWarp extends JavaPlugin implements TabCompleter {
    private WarpManager warpManager;
    private final Map<Player, Warp> editingIcon = new HashMap<>();
    private final Map<Player, Warp> editingName = new HashMap<>();
    private final Map<Player, Warp> deletingWarp = new HashMap<>();
    private final Map<Player, String> pendingCreate = new HashMap<>();
    private final Map<Player, PinWarp.TopRequest> pendingTop = new HashMap<>();
    private final Map<Player, Warp> pendingHeat = new HashMap<>();
    private final Map<Player, Warp> pendingOffset = new HashMap<>();
    private final Map<Player, Warp> pendingPrice = new HashMap<>();
    private CrossServer crossServer;
    private LangManager langManager;
    private Settings settings;
    private HookManager hookManager;
    private BedrockForm bedrockForm;
    private boolean papiRegistered;
    private final Map<Player, Integer> pendingTopPosition = new HashMap<>();

    public PinWarp() {
    }

    public Map<Player, Warp> getEditingName() {
        return this.editingName;
    }

    public Map<Player, Warp> getDeletingWarp() {
        return this.deletingWarp;
    }

    public Map<Player, Warp> getEditingIcon() {
        return this.editingIcon;
    }

    public Map<Player, String> getPendingCreate() {
        return this.pendingCreate;
    }

    public Map<Player, PinWarp.TopRequest> getPendingTop() {
        return this.pendingTop;
    }

    public Map<Player, Warp> getPendingHeat() {
        return this.pendingHeat;
    }

    public Map<Player, Warp> getPendingOffset() {
        return this.pendingOffset;
    }

    public Map<Player, Warp> getPendingPrice() {
        return this.pendingPrice;
    }

    public CrossServer getCrossServer() {
        return this.crossServer;
    }

    /** 异步执行任务 */
    public void runAsync(Runnable var1) {
        if (this.getServer().isPrimaryThread()) {
            this.getServer().getScheduler().runTaskAsynchronously(this, var1);
        } else {
            var1.run();
        }
    }

    public LangManager getLang() {
        return this.langManager;
    }

    public Settings getSettings() {
        return this.settings;
    }

    public HookManager getHookManager() {
        return this.hookManager;
    }

    public BedrockForm getBedrockForm() {
        return this.bedrockForm;
    }

    public WarpManager getWarpManager() {
        return this.warpManager;
    }

    public NamespacedKey warpKey() {
        return new NamespacedKey(this, "warp");
    }

    public NamespacedKey actionKey() {
        return new NamespacedKey(this, "action");
    }

    public void onEnable() {
        this.saveDefaultConfig();
        FileConfiguration var1 = this.getConfig();
        this.settings = new Settings(this);
        this.settings.addDefaults(var1);
        var1.options().copyDefaults(true);
        this.saveConfig();
        Msg.init(this);
        this.langManager = new LangManager(this);
        this.langManager.load();
        this.hookManager = new HookManager(this);
        this.hookManager.setup();
        this.tryEnableBedrockForm();
        this.warpManager = new WarpManager(this);
        this.warpManager.initStorage();
        this.warpManager.loadWarps();
        if (this.getSettings().crossServerEnabled()) {
            this.crossServer = new CrossServer(this);
            this.crossServer.register();
        }
        if (this.getCommand("pinwarp") != null) {
            this.getCommand("pinwarp").setExecutor(this);
            this.getCommand("pinwarp").setTabCompleter(this);
        }

        this.getServer().getPluginManager().registerEvents(new WarpListener(this), this);
        this.getServer().getPluginManager().registerEvents(new HookListener(this), this);
        this.setupPlaceholderAPI();
        if (this.getSettings().backupEnabled() && this.getSettings().backupOnEnable()) {
            BackupUtil.backupAsync(this);
        }
        this.getLogger().info(this.getLang().get("pinwarp.loadon"));
    }

    public void tryEnableBedrockForm() {
        try {
            this.bedrockForm = new BedrockForm(this);
            this.getLogger().info("[PinWarp] 基岩版(floodgate)：已接入");
        } catch (Throwable var2) {
            this.bedrockForm = null;
            this.getLogger().warning("[PinWarp] 基岩版表单功能未启用（缺少 floodgate）：" + var2.getMessage());
        }
    }

    public void setupPlaceholderAPI() {
        if (this.getServer().getPluginManager().getPlugin("PlaceholderAPI") == null) {
            this.getLogger().info("[PinWarp] 变量接口(PlaceholderAPI)：未接入");
        } else if (!this.papiRegistered) {
            try {
                Class var1 = Class.forName("top.pinkoc.pinwarp.PapiHook");
                var1.getMethod("register", PinWarp.class).invoke(null, this);
                this.papiRegistered = true;
                this.getLogger().info("[PinWarp] 变量接口(PlaceholderAPI)：已接入");
            } catch (Throwable var2) {
                this.getLogger().warning("[PinWarp] PlaceholderAPI 挂钩失败：" + var2.getMessage());
            }
        }
    }

    public void onDisable() {
        this.pendingCreate.clear();
        this.pendingTop.clear();
        this.pendingHeat.clear();
        this.pendingOffset.clear();
        this.pendingPrice.clear();
        if (this.warpManager != null) {
            this.warpManager.saveWarps();
            if (this.warpManager.getStorage() != null) {
                this.warpManager.getStorage().close();
            }
        }
        Msg.shutdown();
        this.getLogger().info(this.getLang() != null ? this.getLang().get("pinwarp.loadoff") : "[PinWarp] 已卸载");
    }

    public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
        if (var4.length > 0 && "admin".equalsIgnoreCase(var4[0])) {
            return new AdminCommand(this).handle(var1, var4);
        } else if (!(var1 instanceof Player)) {
            var1.sendMessage(this.getLang().get("pinwarp.onlyplayersend"));
            return true;
        } else {
            Player var5 = (Player)var1;
            if (var4.length == 0) {
                this.openWarpMenu(var5);
                return true;
            } else {
                String var6 = var4[0].toLowerCase();
                switch (var6) {
                    case "create":
                        if (var4.length < 2) {
                            if (this.useBedrockForm(var5)) {
                                this.bedrockForm.openCreateInput(var5);
                            } else {
                                var5.sendMessage(this.getLang().get("pinwarp.createwarps"));
                            }

                            return true;
                        }

                        this.startCreateFlow(var5, var4[1]);
                        break;
                    case "list":
                        int var8 = 1;
                        if (var4.length >= 2) {
                            try {
                                var8 = Integer.parseInt(var4[1]);
                            } catch (NumberFormatException var13) {
                                var8 = 1;
                            }
                        }

                        this.warpManager.listWarps(var5, var8);
                        break;
                    case "me":
                        this.openMeMenu(var5);
                        break;
                    case "tp":
                        if (var4.length < 2) {
                            var5.sendMessage(this.getLang().get("pinwarp.teleportwarps"));
                            return true;
                        }

                        this.warpManager.teleportToWarp(var5, var4[1]);
                        break;
                    case "setprice":
                        if (var4.length < 3) {
                            var5.sendMessage(this.getLang().get("pinwarp.setprice"));
                            return true;
                        }

                        try {
                            String var9 = var4[1];
                            double var10 = Double.parseDouble(var4[2]);
                            this.warpManager.setWarpPrice(var5, var9, var10);
                        } catch (NumberFormatException var12) {
                            var5.sendMessage(this.getLang().get("pinwarp.inputprice"));
                        }
                        break;
                    case "top":
                        this.openTopFlow(var5);
                        break;
                    default:
                        var5.sendMessage(this.getLang().get("pinwarp.unknown"));
                }

                return true;
            }
        }
    }

    public boolean useBedrockForm(Player var1) {
        return this.bedrockForm != null && this.bedrockForm.isBedrock(var1);
    }

    public void startCreateFlow(final Player var1, String var2) {
        final String var3 = var2 == null ? "" : var2.trim();
        if (var3.isEmpty()) {
            var1.sendMessage(this.getLang().get("pinwarp.createwarps"));
        } else if (this.warpManager.getWarps().containsKey(var3)) {
            var1.sendMessage(ChatColor.RED + this.getLang().get("manager.create.exists"));
        } else if (!this.settings.anyPayEnabled("create-cost")) {
            this.warpManager.createWarp(var1, var3);
        } else if (this.useBedrockForm(var1)) {
            this.bedrockForm.openPay(var1, "create-cost", new Runnable() {
                @Override
                public void run() {
                    PinWarp.this.warpManager.createWarp(var1, var3);
                }
            });
        } else {
            this.pendingCreate.put(var1, var3);
            new PayMenu(this, var1, "create-cost").open(var1);
        }
    }

    public void openTopFlow(Player var1) {
        if (!this.settings.topEnabled()) {
            var1.sendMessage(ChatColor.RED + this.getLang().get("top.disabled"));
        } else {
            int[] var2 = this.settings.topSlots();
            int var3 = -1;

            for (int var4 = 0; var4 < var2.length; var4++) {
                if (this.warpManager.getToppedAt(var4 + 1) == null) {
                    var3 = var4 + 1;
                    break;
                }
            }

            if (var3 < 0) {
                var1.sendMessage(ChatColor.RED + this.getLang().get("top.full"));
            } else {
                this.openTopSelect(var1, var3);
            }
        }
    }

    public void openTopSelect(Player var1, int var2) {
        if (this.useBedrockForm(var1)) {
            this.bedrockForm.openTopSelect(var1, var2, 0);
        } else {
            this.openTopSelectJava(var1, var2);
        }
    }

    public void openWarpMenuJava(Player var1, int var2) {
        new WarpMenu(this, var1, var2).open(var1);
    }

    public void openMeMenuJava(Player var1, int var2) {
        new MeMenu(this, var1, var2).open(var1);
    }

    public void openTopSelectJava(Player var1, int var2) {
        this.pendingTopPosition.put(var1, var2);
        new TopSelectMenu(this, var1, 0).open(var1);
    }

    public Map<Player, Integer> getPendingTopPosition() {
        return this.pendingTopPosition;
    }

    public void openWarpMenu(Player var1) {
        this.openWarpMenu(var1, 0);
    }

    public void openWarpMenu(Player var1, int var2) {
        if (this.useBedrockForm(var1)) {
            this.bedrockForm.openMainMenu(var1, var2);
        } else {
            new WarpMenu(this, var1, var2).open(var1);
        }
    }

    public void openMeMenu(Player var1) {
        this.openMeMenu(var1, 0);
    }

    public void openMeMenu(Player var1, int var2) {
        if (this.useBedrockForm(var1)) {
            this.bedrockForm.openMeMenu(var1, var2);
        } else {
            new MeMenu(this, var1, var2).open(var1);
        }
    }

    public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
        ArrayList var5 = new ArrayList();
        if (var4.length == 1) {
            if (var1.hasPermission("pinwarp.admin")) {
                var5.add("admin");
            }

            var5.add("create");
            var5.add("tp");
            var5.add("list");
            var5.add("setprice");
            var5.add("me");
            var5.add("top");
            return var5;
        } else if ("admin".equalsIgnoreCase(var4[0])) {
            return (List<String>)(!var1.hasPermission("pinwarp.admin") ? var5 : this.filter(AdminCommand.tabComplete(this, var4), var4[var4.length - 1]));
        } else if (var4.length == 2 && var4[0].equalsIgnoreCase("tp")) {
            return this.filter(new ArrayList<>(this.getWarpManager().getWarps().keySet()), var4[1]);
        } else {
            return (List<String>)(var4.length == 2 && var4[0].equalsIgnoreCase("setprice")
                ? this.filter(new ArrayList<>(this.getWarpManager().getWarps().keySet()), var4[1])
                : var5);
        }
    }

    private List<String> filter(List<String> var1, String var2) {
        ArrayList var3 = new ArrayList();
        if (var2 != null && !var2.isEmpty()) {
            String var4 = var2.toLowerCase();

            for (String var6 : var1) {
                if (var6.toLowerCase().startsWith(var4)) {
                    var3.add(var6);
                }
            }

            return var3;
        } else {
            return var1;
        }
    }

    public static class TopRequest {
        private final Warp warp;
        private final int position;

        public TopRequest(Warp var1, int var2) {
            this.warp = var1;
            this.position = var2;
        }

        public Warp getWarp() {
            return this.warp;
        }

        public int getPosition() {
            return this.position;
        }
    }
}
