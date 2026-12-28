package top.pinkoc.pinwarp;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.bukkit.Bukkit;

/** 全量数据备份到 backUp 文件夹（zip） */
public final class BackupUtil {
    private static final String BACKUP_DIR = "backUp";

    private BackupUtil() {
    }

    /** 立即备份，返回备份文件；失败返回 null */
    public static File backup(PinWarp plugin) {
        File var1 = new File(plugin.getDataFolder(), BACKUP_DIR);
        if (!var1.exists() && !var1.mkdirs()) {
            plugin.getLogger().severe("[PinWarp] 无法创建备份文件夹 backUp");
            return null;
        }

        String var2 = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
        File var3 = new File(var1, "backup-" + var2 + ".zip");

        try {
            FileOutputStream var4 = new FileOutputStream(var3);
            Throwable var5 = null;

            try {
                ZipOutputStream var6 = new ZipOutputStream(var4);
                Throwable var7 = null;

                try {
                    List<File> var8 = new ArrayList<>();
                    var8.add(new File(plugin.getDataFolder(), "config.yml"));
                    var8.add(new File(plugin.getDataFolder(), "warps.yml"));
                    var8.add(new File(plugin.getDataFolder(), "ratings.yml"));
                    var8.add(new File(plugin.getDataFolder(), "pinwarp.db"));
                    File var9 = new File(plugin.getDataFolder(), "lang");
                    File[] var10 = var9.listFiles();
                    if (var10 != null) {
                        var8.addAll(Arrays.asList(var10));
                    }

                    for (File var12 : var8) {
                        if (var12.exists() && var12.isFile()) {
                            zipFile(var12, "PinWarp/" + var12.getName(), var6);
                        }
                    }
                } catch (Throwable var22) {
                    var7 = var22;
                    throw var22;
                } finally {
                    if (var6 != null) {
                        if (var7 != null) {
                            try {
                                var6.close();
                            } catch (Throwable var20) {
                                var7.addSuppressed(var20);
                            }
                        } else {
                            var6.close();
                        }
                    }
                }
            } catch (Throwable var24) {
                var5 = var24;
                throw var24;
            } finally {
                if (var4 != null) {
                    if (var5 != null) {
                        try {
                            var4.close();
                        } catch (Throwable var21) {
                            var5.addSuppressed(var21);
                        }
                    } else {
                        var4.close();
                    }
                }
            }

            plugin.getLogger().info("[PinWarp] 已备份全量数据到 " + var3.getPath());
            cleanOld(plugin, var1);
            return var3;
        } catch (IOException var26) {
            plugin.getLogger().severe("[PinWarp] 备份失败：" + var26.getMessage());
            if (var3.exists()) {
                if (!var3.delete()) {
                    plugin.getLogger().warning("[PinWarp] 残留的失败备份文件无法删除: " + var3.getPath());
                }
            }
            return null;
        }
    }

    private static void zipFile(File var0, String var1, ZipOutputStream var2) throws IOException {
        FileInputStream var3 = new FileInputStream(var0);
        Throwable var4 = null;

        try {
            var2.putNextEntry(new ZipEntry(var1));
            byte[] var5 = new byte[8192];

            int var6;
            while ((var6 = var3.read(var5)) != -1) {
                var2.write(var5, 0, var6);
            }

            var2.closeEntry();
        } catch (Throwable var15) {
            var4 = var15;
            throw var15;
        } finally {
            if (var3 != null) {
                if (var4 != null) {
                    try {
                        var3.close();
                    } catch (Throwable var13) {
                        var4.addSuppressed(var13);
                    }
                } else {
                    var3.close();
                }
            }
        }
    }

    /** 保留最近 keep 个备份 */
    private static void cleanOld(PinWarp plugin, File dir) {
        File[] var1 = dir.listFiles((d, name) -> name.startsWith("backup-") && name.endsWith(".zip"));
        if (var1 != null && var1.length > plugin.getSettings().backupKeep()) {
            Arrays.sort(var1, Comparator.comparingLong(File::lastModified));
            int var2 = var1.length - plugin.getSettings().backupKeep();
            for (int var3 = 0; var3 < var2; var3++) {
                File var4 = var1[var3];
                if (!var4.delete()) {
                    plugin.getLogger().warning("[PinWarp] 旧备份删除失败: " + var4.getName());
                } else {
                    plugin.getLogger().info("[PinWarp] 已清理旧备份 " + var4.getName());
                }
            }
        }
    }

    /** 异步备份 */
    public static void backupAsync(PinWarp plugin) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> backup(plugin));
    }
}
