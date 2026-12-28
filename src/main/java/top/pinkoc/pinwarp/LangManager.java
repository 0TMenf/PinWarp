package top.pinkoc.pinwarp;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class LangManager {
    private final PinWarp plugin;
    private FileConfiguration lang;
    private FileConfiguration fallback;

    public LangManager(PinWarp var1) {
        this.plugin = var1;
    }

    public void load() {
        String var1 = this.plugin.getConfig().getString("language", "zh_CN");
        File var2 = new File(this.plugin.getDataFolder(), "lang" + File.separator + var1 + ".yml");
        if (!var2.exists()) {
            this.plugin.saveResource("lang/" + var1 + ".yml", false);
        }

        if (!var2.exists()) {
            var2 = new File(this.plugin.getDataFolder(), "lang" + File.separator + "zh_CN.yml");
            this.plugin.saveResource("lang/zh_CN.yml", false);
        }

        this.lang = YamlConfiguration.loadConfiguration(var2);
        this.fallback = this.loadInternal(var1.startsWith("zh") ? "zh_CN" : "en_US");
    }

    private FileConfiguration loadInternal(String var1) {
        try {
            InputStream var2 = this.plugin.getResource("lang/" + var1 + ".yml");
            if (var2 == null) {
                return null;
            } else {
                YamlConfiguration var3 = YamlConfiguration.loadConfiguration(new InputStreamReader(var2, "UTF-8"));
                var2.close();
                return var3;
            }
        } catch (Exception var4) {
            return null;
        }
    }

    public String get(String var1) {
        String var2 = this.lang.getString(var1);
        if (var2 == null && this.fallback != null) {
            var2 = this.fallback.getString(var1);
        }

        return var2 != null ? var2 : var1;
    }

    public String color(String var1) {
        return Msg.render(this.plugin, this.get(var1));
    }

    public List<String> getList(String var1) {
        if (this.lang.contains(var1)) {
            return this.lang.getStringList(var1);
        } else {
            return (List<String>)(this.fallback != null && this.fallback.contains(var1) ? this.fallback.getStringList(var1) : new ArrayList<>());
        }
    }

    public List<String> colorList(String var1) {
        ArrayList<String> var2 = new ArrayList<>();

        for (String var4 : this.getList(var1)) {
            var2.add(Msg.render(this.plugin, var4));
        }

        return var2;
    }
}
