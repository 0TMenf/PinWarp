package top.pinkoc.pinwarp;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.geysermc.cumulus.form.CustomForm;
import org.geysermc.cumulus.form.Form;
import org.geysermc.cumulus.form.ModalForm;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.cumulus.form.SimpleForm.Builder;
import org.geysermc.cumulus.response.CustomFormResponse;
import org.geysermc.cumulus.response.ModalFormResponse;
import org.geysermc.cumulus.response.SimpleFormResponse;
import org.geysermc.floodgate.api.FloodgateApi;

public final class BedrockForm {
    private static final int PAGE_SIZE = MenuUtil.WARP_SLOTS.length;
    private final PinWarp plugin;

    public BedrockForm(PinWarp var1) {
        this.plugin = var1;
    }

    public boolean isBedrock(Player var1) {
        if (var1 == null) {
            return false;
        } else if (!this.plugin.getSettings().bedrockEnabled()) {
            return false;
        } else if (!this.plugin.getHookManager().isFloodgateAvailable()) {
            return false;
        } else {
            try {
                return FloodgateApi.getInstance().isFloodgatePlayer(var1.getUniqueId());
            } catch (Throwable var3) {
                return false;
            }
        }
    }

    private void send(Player var1, Form var2) {
        try {
            FloodgateApi.getInstance().sendForm(var1.getUniqueId(), var2);
        } catch (Throwable var4) {
            this.plugin.getLogger().warning("[PinWarp] 发送基岩版表单失败：" + var4.getMessage());
        }
    }

    private void run(Runnable var1) {
        Bukkit.getScheduler().runTask(this.plugin, var1);
    }

    private String plain(String var1) {
        return ChatColor.stripColor(ChatColor.translateAlternateColorCodes('&', var1));
    }

    private void sendSimple(Player var1, String var2, String var3, List<String> var4, final List<Runnable> var5) {
        Builder var6 = ((Builder)SimpleForm.builder().title(this.plain(var2))).content(this.plain(var3));

        for (String var8 : var4) {
            var6 = var6.button(var8);
        }

        var6.validResultHandler(new Consumer<SimpleFormResponse>() {
            public void accept(SimpleFormResponse var1) {
                int var2 = var1.clickedButtonId();
                if (var2 >= 0 && var2 < var5.size()) {
                    Runnable var3 = (Runnable)var5.get(var2);
                    if (var3 != null) {
                        BedrockForm.this.run(var3);
                    }
                }
            }
        });
        this.send(var1, var6.build());
    }

    public void openMainMenu(Player var1, int var2) {
        try {
            this.openMainMenu0(var1, var2);
        } catch (Throwable var4) {
            this.plugin.getLogger().warning("[PinWarp] 基岩版表单异常，已回退到 Java 菜单：" + var4.getMessage());
            this.fallbackOpenMainMenu(var1, var2);
        }
    }

    private void openMainMenu0(final Player var1, int var2) {
        List var3 = this.plugin.getWarpManager().getListWarps();
        int var4 = Math.max(1, (int)Math.ceil((double)var3.size() / (double)PAGE_SIZE));
        if (var2 < 0) {
            var2 = 0;
        }

        if (var2 >= var4) {
            var2 = var4 - 1;
        }

        final int var5 = var2;
        ArrayList var6 = new ArrayList();
        ArrayList var7 = new ArrayList();
        if (this.plugin.getSettings().topEnabled()) {
            int[] var8 = this.plugin.getSettings().topSlots();

            for (int var9 = 0; var9 < var8.length; var9++) {
                final int var10 = var9 + 1;
                final Warp var11 = this.plugin.getWarpManager().getToppedAt(var10);
                if (var11 != null) {
                    var6.add("§a" + var11.getName() + " §6[置顶] §7流量 " + var11.getVisits());
                    var7.add(new Runnable() {
                        @Override
                        public void run() {
                            BedrockForm.this.openTeleportConfirm(var1, var11, var5);
                        }
                    });
                } else {
                    var6.add("§c[空置顶位 " + var10 + "] §7点击租用（" + this.plugin.getSettings().topDays() + "天）");
                    var7.add(new Runnable() {
                        @Override
                        public void run() {
                            BedrockForm.this.openTopSelect(var1, var10, 0);
                        }
                    });
                }
            }
        }

        int var13 = var5 * PAGE_SIZE;
        int var14 = Math.min(var13 + PAGE_SIZE, var3.size());

        for (int var15 = var13; var15 < var14; var15++) {
            final Warp var19 = (Warp)var3.get(var15);
            var6.add("§a" + var19.getName() + " §7流量 " + var19.getVisits() + " §7价格 " + (long)var19.getPrice());
            var7.add(new Runnable() {
                @Override
                public void run() {
                    BedrockForm.this.openTeleportConfirm(var1, var19, var5);
                }
            });
        }

        if (var5 > 0) {
            final int var16 = var5 - 1;
            var6.add("§e« 上一页");
            var7.add(new Runnable() {
                @Override
                public void run() {
                    BedrockForm.this.openMainMenu(var1, var16);
                }
            });
        }

        if (var14 < var3.size()) {
            final int var17 = var5 + 1;
            var6.add("§e下一页 »");
            var7.add(new Runnable() {
                @Override
                public void run() {
                    BedrockForm.this.openMainMenu(var1, var17);
                }
            });
        }

        var6.add("§b" + this.plain(this.plugin.getLang().get("menu.main.create")));
        var7.add(new Runnable() {
            @Override
            public void run() {
                BedrockForm.this.openCreateInput(var1);
            }
        });
        var6.add("§d" + this.plain(this.plugin.getLang().get("menu.main.me")));
        var7.add(new Runnable() {
            @Override
            public void run() {
                BedrockForm.this.openMeMenu(var1, 0);
            }
        });
        String var18 = this.plugin.getLang().get("menu.main.title") + " " + (var5 + 1) + "/" + var4;
        String var20 = this.plugin
            .getLang()
            .get("bedrock.main.content")
            .replace("%count%", String.valueOf(var3.size()))
            .replace("%page%", String.valueOf(var5 + 1))
            .replace("%total%", String.valueOf(var4));
        this.sendSimple(var1, var18, var20, var6, var7);
    }

    public void openMeMenu(Player var1, int var2) {
        try {
            this.openMeMenu0(var1, var2);
        } catch (Throwable var4) {
            this.plugin.getLogger().warning("[PinWarp] 基岩版表单异常，已回退到 Java 菜单：" + var4.getMessage());
            this.fallbackOpenMeMenu(var1, var2);
        }
    }

    private void openMeMenu0(final Player var1, int var2) {
        List var3 = this.plugin.getWarpManager().getMyWarps(var1);
        int var4 = Math.max(1, (int)Math.ceil((double)var3.size() / (double)PAGE_SIZE));
        if (var2 < 0) {
            var2 = 0;
        }

        if (var2 >= var4) {
            var2 = var4 - 1;
        }

        ArrayList var5 = new ArrayList();
        ArrayList var6 = new ArrayList();
        int var7 = var2 * PAGE_SIZE;
        int var8 = Math.min(var7 + PAGE_SIZE, var3.size());

        for (int var9 = var7; var9 < var8; var9++) {
            final Warp var10 = (Warp)var3.get(var9);
            var5.add("§a" + var10.getName() + (var10.isTopped() ? " §6[置顶]" : "") + " §7流量 " + var10.getVisits() + " §7价格 " + (long)var10.getPrice());
            var6.add(new Runnable() {
                @Override
                public void run() {
                    BedrockForm.this.openTeleportConfirm(var1, var10, 0);
                }
            });
        }

        if (var2 > 0) {
            final int var11 = var2 - 1;
            var5.add("§e« 上一页");
            var6.add(new Runnable() {
                @Override
                public void run() {
                    BedrockForm.this.openMeMenu(var1, var11);
                }
            });
        }

        if (var8 < var3.size()) {
            final int var12 = var2 + 1;
            var5.add("§e下一页 »");
            var6.add(new Runnable() {
                @Override
                public void run() {
                    BedrockForm.this.openMeMenu(var1, var12);
                }
            });
        }

        var5.add("§a" + this.plain(this.plugin.getLang().get("menu.me.back")));
        var6.add(new Runnable() {
            @Override
            public void run() {
                BedrockForm.this.openMainMenu(var1, 0);
            }
        });
        String var13 = this.plugin.getLang().get("menu.me.title") + " " + (var2 + 1) + "/" + var4;
        String var14 = this.plugin.getLang().get("bedrock.me.content").replace("%count%", String.valueOf(var3.size()));
        this.sendSimple(var1, var13, var14, var5, var6);
    }

    public void openTeleportConfirm(Player var1, Warp var2, int var3) {
        try {
            this.openTeleportConfirm0(var1, var2, var3);
        } catch (Throwable var5) {
            this.plugin.getLogger().warning("[PinWarp] 基岩版表单异常，已回退到 Java 菜单：" + var5.getMessage());
            this.fallbackOpenTeleportConfirm(var1, var2, var3);
        }
    }

    private void openTeleportConfirm0(final Player var1, final Warp var2, final int var3) {
        String var4 = this.plugin.getLang().get("bedrock.tp.title").replace("%warp%", var2.getName());
        String var5 = this.plugin
            .getLang()
            .get("bedrock.tp.content")
            .replace("%warp%", var2.getName())
            .replace("%owner%", this.plugin.getWarpManager().getOwnerName(var2))
            .replace("%visits%", String.valueOf(var2.getVisits()))
            .replace("%price%", String.valueOf((long)var2.getPrice()));
        ModalForm var6 = (ModalForm)((org.geysermc.cumulus.form.ModalForm.Builder)((org.geysermc.cumulus.form.ModalForm.Builder)ModalForm.builder()
                    .title(this.plain(var4)))
                .content(this.plain(var5))
                .button1(this.plain(this.plugin.getLang().get("bedrock.tp.yes")))
                .button2(this.plain(this.plugin.getLang().get("bedrock.tp.no")))
                .validResultHandler(new Consumer<ModalFormResponse>() {
                    public void accept(ModalFormResponse var1x) {
                        final boolean var2x = var1x.clickedButtonId() == 0;
                        BedrockForm.this.run(new Runnable() {
                            @Override
                            public void run() {
                                if (var2x) {
                                    BedrockForm.this.plugin.getWarpManager().teleportToWarp(var1, var2.getName());
                                } else {
                                    BedrockForm.this.openMainMenu(var1, var3);
                                }
                            }
                        });
                    }
                }))
            .build();
        this.send(var1, var6);
    }

    public void openCreateInput(Player var1) {
        try {
            this.openCreateInput0(var1);
        } catch (Throwable var3) {
            this.plugin.getLogger().warning("[PinWarp] 基岩版表单异常，已回退到 Java 菜单：" + var3.getMessage());
            this.fallbackOpenCreateInput(var1);
        }
    }

    private void openCreateInput0(final Player var1) {
        CustomForm var2 = (CustomForm)((org.geysermc.cumulus.form.CustomForm.Builder)((org.geysermc.cumulus.form.CustomForm.Builder)CustomForm.builder()
                    .title(this.plain(this.plugin.getLang().get("menu.pay.create.title"))))
                .input(this.plain(this.plugin.getLang().get("bedrock.create.input")))
                .validResultHandler(new Consumer<CustomFormResponse>() {
                    public void accept(CustomFormResponse var1x) {
                        String var2;
                        try {
                            var2 = var1x.asInput(0);
                        } catch (Throwable var4) {
                            var2 = "";
                        }

                        final String var3 = var2 == null ? "" : var2.trim();
                        BedrockForm.this.run(new Runnable() {
                            @Override
                            public void run() {
                                BedrockForm.this.plugin.startCreateFlow(var1, var3);
                            }
                        });
                    }
                }))
            .build();
        this.send(var1, var2);
    }

    public void openPay(Player var1, String var2, Runnable var3) {
        try {
            this.openPay0(var1, var2, var3);
        } catch (Throwable var5) {
            this.plugin.getLogger().warning("[PinWarp] 基岩版支付表单异常：" + var5.getMessage());
            var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("pay.notenough"));
        }
    }

    private void openPay0(final Player var1, String var2, final Runnable var3) {
        ArrayList var4 = new ArrayList();
        ArrayList var5 = new ArrayList();
        ArrayList var6 = new ArrayList();
        if (this.plugin.getSettings().payEnabled(var2, PayType.VAULT)) {
            var4.add(PayType.VAULT);
            var5.add(
                "§6"
                    + this.plain(this.plugin.getLang().get("menu.pay.vault"))
                    + "（"
                    + trim(this.plugin.getSettings().price(var2, PayType.VAULT))
                    + " "
                    + this.plugin.getLang().get("menu.pay.unit.vault")
                    + "）"
            );
            var6.add(this.plugin.getSettings().price(var2, PayType.VAULT));
        }

        if (this.plugin.getSettings().payEnabled(var2, PayType.POINT)) {
            var4.add(PayType.POINT);
            var5.add(
                "§b"
                    + this.plain(this.plugin.getLang().get("menu.pay.point"))
                    + "（"
                    + trim(this.plugin.getSettings().price(var2, PayType.POINT))
                    + " "
                    + this.plugin.getLang().get("menu.pay.unit.point")
                    + "）"
            );
            var6.add(this.plugin.getSettings().price(var2, PayType.POINT));
        }

        if (var4.isEmpty()) {
            var3.run();
        } else {
            ArrayList var7 = var4;
            String var8 = "create-cost".equals(var2) ? this.plugin.getLang().get("menu.pay.create.title") : this.plugin.getLang().get("menu.pay.top.title");
            ArrayList var9 = new ArrayList();

            for (int var10 = 0; var10 < var7.size(); var10++) {
                final PayType var11 = (PayType)var7.get(var10);
                final double var12 = (Double)var6.get(var10);
                var9.add(new Runnable() {
                    @Override
                    public void run() {
                        if (!BedrockForm.this.plugin.getHookManager().take(var1, var11, var12)) {
                            var1.sendMessage(ChatColor.RED + BedrockForm.this.plugin.getLang().get("pay.notenough"));
                        } else {
                            var3.run();
                        }
                    }
                });
            }

            var5.add("§7" + this.plain(this.plugin.getLang().get("menu.pay.back")));
            var9.add(null);
            this.sendSimple(var1, var8, this.plugin.getLang().get("bedrock.pay.content"), var5, var9);
        }
    }

    public void openTopSelect(Player var1, int var2, int var3) {
        try {
            this.openTopSelect0(var1, var2, var3);
        } catch (Throwable var5) {
            this.plugin.getLogger().warning("[PinWarp] 基岩版表单异常，已回退到 Java 菜单：" + var5.getMessage());
            this.fallbackOpenTopSelect(var1, var2, var3);
        }
    }

    private void openTopSelect0(final Player var1, final int var2, int var3) {
        List var4 = this.plugin.getWarpManager().getMyWarps(var1);
        if (var4.isEmpty()) {
            var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("top.nowarp"));
        } else {
            int var5 = Math.max(1, (int)Math.ceil((double)var4.size() / (double)PAGE_SIZE));
            if (var3 < 0) {
                var3 = 0;
            }

            if (var3 >= var5) {
                var3 = var5 - 1;
            }

            ArrayList var6 = new ArrayList();
            ArrayList var7 = new ArrayList();
            int var8 = var3 * PAGE_SIZE;
            int var9 = Math.min(var8 + PAGE_SIZE, var4.size());

            for (int var10 = var8; var10 < var9; var10++) {
                final Warp var11 = (Warp)var4.get(var10);
                var6.add("§a" + var11.getName() + (var11.isTopped() ? " §6[已置顶]" : "") + " §7流量 " + var11.getVisits());
                var7.add(new Runnable() {
                    @Override
                    public void run() {
                        if (var11.isTopped()) {
                            var1.sendMessage(ChatColor.RED + BedrockForm.this.plugin.getLang().get("top.already"));
                        } else {
                            BedrockForm.this.openTopPay(var1, var11, var2);
                        }
                    }
                });
            }

            if (var3 > 0) {
                final int var12 = var3 - 1;
                var6.add("§e« 上一页");
                var7.add(new Runnable() {
                    @Override
                    public void run() {
                        BedrockForm.this.openTopSelect(var1, var2, var12);
                    }
                });
            }

            if (var9 < var4.size()) {
                final int var13 = var3 + 1;
                var6.add("§e下一页 »");
                var7.add(new Runnable() {
                    @Override
                    public void run() {
                        BedrockForm.this.openTopSelect(var1, var2, var13);
                    }
                });
            }

            String var14 = this.plugin.getLang().get("menu.top.select.title") + " " + (var3 + 1) + "/" + var5;
            String var15 = this.plugin
                .getLang()
                .get("bedrock.top.select.content")
                .replace("%day%", String.valueOf(this.plugin.getSettings().topDays()))
                .replace("%position%", String.valueOf(var2));
            this.sendSimple(var1, var14, var15, var6, var7);
        }
    }

    public void openTopPay(Player var1, Warp var2, int var3) {
        try {
            this.openTopPay0(var1, var2, var3);
        } catch (Throwable var5) {
            this.plugin.getLogger().warning("[PinWarp] 基岩版表单异常，已回退到 Java 菜单：" + var5.getMessage());
            this.fallbackOpenTopPay(var1, var2, var3);
        }
    }

    private void openTopPay0(final Player var1, final Warp var2, final int var3) {
        Runnable var4 = new Runnable() {
            @Override
            public void run() {
                BedrockForm.this.plugin.getWarpManager().pinWarp(var2, var3, BedrockForm.this.plugin.getSettings().topDays());
                var1.sendMessage(
                    ChatColor.GREEN
                        + BedrockForm.this.plugin
                            .getLang()
                            .get("top.success")
                            .replace("%warp%", var2.getName())
                            .replace("%day%", String.valueOf(BedrockForm.this.plugin.getSettings().topDays()))
                            .replace("%position%", String.valueOf(var3))
                );
                BedrockForm.this.openMainMenu(var1, 0);
            }
        };
        this.openPay(var1, "top", var4);
    }

    private void fallbackOpenMainMenu(Player var1, int var2) {
        this.plugin.openWarpMenuJava(var1, var2);
    }

    private void fallbackOpenMeMenu(Player var1, int var2) {
        this.plugin.openMeMenuJava(var1, var2);
    }

    private void fallbackOpenTeleportConfirm(Player var1, Warp var2, int var3) {
        this.plugin.openWarpMenuJava(var1, var3);
    }

    private void fallbackOpenCreateInput(Player var1) {
        var1.sendMessage(this.plugin.getLang().get("pinwarp.createwarps"));
    }

    private void fallbackOpenTopSelect(Player var1, int var2, int var3) {
        this.plugin.openTopSelectJava(var1, var2);
    }

    private void fallbackOpenTopPay(Player var1, Warp var2, int var3) {
        var1.sendMessage(ChatColor.RED + this.plugin.getLang().get("top.disabled"));
    }

    private static String trim(double var0) {
        return Math.abs(var0 - (double)Math.round(var0)) < 1.0E-6 ? String.valueOf(Math.round(var0)) : String.valueOf(var0);
    }
}
