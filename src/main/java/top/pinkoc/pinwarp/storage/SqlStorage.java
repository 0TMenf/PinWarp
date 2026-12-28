package top.pinkoc.pinwarp.storage;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.Bukkit;
import top.pinkoc.pinwarp.PinWarp;
import top.pinkoc.pinwarp.Warp;

/** SQL 存储：SQLite（本地文件）与 MySQL（可跨服共享） */
public class SqlStorage implements Storage {
    private final PinWarp plugin;
    private final String url;
    private final Properties props;
    private final String prefix;
    private Connection conn;

    public SqlStorage(PinWarp plugin, String type) {
        this.plugin = plugin;
        this.prefix = plugin.getConfig().getString("storage.table-prefix", "pinwarp_");
        if ("mysql".equalsIgnoreCase(type)) {
            String host = plugin.getConfig().getString("storage.mysql.host", "127.0.0.1");
            int port = plugin.getConfig().getInt("storage.mysql.port", 3306);
            String db = plugin.getConfig().getString("storage.mysql.database", "pinwarp");
            String user = plugin.getConfig().getString("storage.mysql.username", "root");
            String pass = plugin.getConfig().getString("storage.mysql.password", "");
            boolean ssl = plugin.getConfig().getBoolean("storage.mysql.use-ssl", false);
            this.url = "jdbc:mysql://" + host + ":" + port + "/" + db
                + "?useUnicode=true&characterEncoding=utf8&useSSL=" + ssl
                + "&autoReconnect=true&rewriteBatchedStatements=true";
            this.props = new Properties();
            this.props.setProperty("user", user);
            this.props.setProperty("password", pass);
            if (!ssl) {
                this.props.setProperty("allowPublicKeyRetrieval", "true");
            }
        } else {
            File dbFile = new File(plugin.getDataFolder(), plugin.getConfig().getString("storage.sqlite.file", "pinwarp.db"));
            this.url = "jdbc:sqlite:" + dbFile.getAbsolutePath();
            this.props = null;
        }
    }

    @Override
    public String type() {
        return this.props != null ? "mysql" : "sqlite";
    }

    private synchronized Connection connection() throws SQLException {
        if (this.conn == null || this.conn.isClosed()) {
            this.conn = this.props != null ? DriverManager.getConnection(this.url, this.props) : DriverManager.getConnection(this.url);
            this.initTables();
        }
        return this.conn;
    }

    private void initTables() throws SQLException {
        try (Statement st = this.conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS " + this.prefix + "warps ("
                + "name VARCHAR(64) NOT NULL PRIMARY KEY,"
                + "owner VARCHAR(36) NOT NULL,"
                + "owner_name VARCHAR(32),"
                + "world VARCHAR(64),"
                + "x DOUBLE, y DOUBLE, z DOUBLE,"
                + "yaw FLOAT, pitch FLOAT,"
                + "price DOUBLE,"
                + "icon VARCHAR(64),"
                + "visits INT,"
                + "top_index INT,"
                + "top_time BIGINT,"
                + "server VARCHAR(64),"
                + "upvotes INT,"
                + "downvotes INT,"
                + "boost_heat INT,"
                + "offset_radius DOUBLE,"
                + "pre_commands TEXT"
                + ")");
            st.execute("CREATE TABLE IF NOT EXISTS " + this.prefix + "ratings ("
                + "warp_name VARCHAR(64) NOT NULL,"
                + "player VARCHAR(36) NOT NULL,"
                + "stars INT NOT NULL,"
                + "updated_at BIGINT,"
                + "PRIMARY KEY (warp_name, player)"
                + ")");
        }
    }

    @Override
    public void loadAll(Map<String, Warp> warps, Map<String, Map<UUID, Integer>> ratings) throws Exception {
        Connection var1 = this.connection();
        try (Statement st = var1.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM " + this.prefix + "warps")) {
            while (rs.next()) {
                String var3 = rs.getString("name");
                String var4 = rs.getString("owner");
                double var6 = rs.getDouble("x");
                double var8 = rs.getDouble("y");
                double var10 = rs.getDouble("z");
                float var13 = rs.getFloat("yaw");
                float var14 = rs.getFloat("pitch");
                double var15 = rs.getDouble("price");
                Warp var19 = new Warp(var3, var4, new Location(Bukkit.getWorld(rs.getString("world")), var6, var8, var10, var13, var14), var15);
                var19.setIcon(rs.getString("icon"));
                var19.setVisits(rs.getInt("visits"));
                var19.setOwnerName(rs.getString("owner_name"));
                var19.setTopIndex(rs.getInt("top_index"));
                var19.setTopTime(rs.getLong("top_time"));
                var19.setServer(rs.getString("server"));
                var19.setUpvotes(rs.getInt("upvotes"));
                var19.setDownvotes(rs.getInt("downvotes"));
                var19.setBoostHeat(rs.getInt("boost_heat"));
                var19.setOffsetRadius(rs.getDouble("offset_radius"));
                String cmds = rs.getString("pre_commands");
                List<String> list = new ArrayList<>();
                if (cmds != null && !cmds.isEmpty()) {
                    for (String s : cmds.split("\n")) {
                        if (!s.isEmpty()) {
                            list.add(s);
                        }
                    }
                }
                var19.setPreCommands(list);
                warps.put(var3, var19);
            }
        }

        try (Statement st2 = var1.createStatement(); ResultSet rs2 = st2.executeQuery("SELECT * FROM " + this.prefix + "ratings")) {
            while (rs2.next()) {
                String var26 = rs2.getString("warp_name");
                try {
                    UUID var27 = UUID.fromString(rs2.getString("player"));
                    ratings.computeIfAbsent(var26, k -> new LinkedHashMap<>()).put(var27, rs2.getInt("stars"));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    @Override
    public void save(Warp warp) {
        this.upsert(this.connectionQuiet(), warp);
    }

    private Connection connectionQuiet() {
        try {
            return this.connection();
        } catch (SQLException var2) {
            throw new IllegalStateException("数据库连接失败: " + var2.getMessage(), var2);
        }
    }

    private void upsert(Connection var1, Warp var2) {
        StringBuilder cmds = new StringBuilder();
        for (String s : var2.getPreCommands()) {
            if (cmds.length() > 0) {
                cmds.append('\n');
            }
            cmds.append(s);
        }
        String sql;
        if (this.props != null) {
            sql = "INSERT INTO " + this.prefix + "warps (name,owner,owner_name,world,x,y,z,yaw,pitch,price,icon,visits,top_index,top_time,server,upvotes,downvotes,boost_heat,offset_radius,pre_commands)"
                + " VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"
                + " ON DUPLICATE KEY UPDATE owner=VALUES(owner),owner_name=VALUES(owner_name),world=VALUES(world),x=VALUES(x),y=VALUES(y),z=VALUES(z),"
                + "yaw=VALUES(yaw),pitch=VALUES(pitch),price=VALUES(price),icon=VALUES(icon),visits=VALUES(visits),top_index=VALUES(top_index),top_time=VALUES(top_time),"
                + "server=VALUES(server),upvotes=VALUES(upvotes),downvotes=VALUES(downvotes),boost_heat=VALUES(boost_heat),offset_radius=VALUES(offset_radius),pre_commands=VALUES(pre_commands)";
        } else {
            sql = "INSERT INTO " + this.prefix + "warps (name,owner,owner_name,world,x,y,z,yaw,pitch,price,icon,visits,top_index,top_time,server,upvotes,downvotes,boost_heat,offset_radius,pre_commands)"
                + " VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"
                + " ON CONFLICT(name) DO UPDATE SET owner=excluded.owner,owner_name=excluded.owner_name,world=excluded.world,x=excluded.x,y=excluded.y,z=excluded.z,"
                + "yaw=excluded.yaw,pitch=excluded.pitch,price=excluded.price,icon=excluded.icon,visits=excluded.visits,top_index=excluded.top_index,top_time=excluded.top_time,"
                + "server=excluded.server,upvotes=excluded.upvotes,downvotes=excluded.downvotes,boost_heat=excluded.boost_heat,offset_radius=excluded.offset_radius,pre_commands=excluded.pre_commands";
        }

        try (PreparedStatement ps = var1.prepareStatement(sql)) {
            Location var4 = var2.getLocation();
            ps.setString(1, var2.getName());
            ps.setString(2, var2.getOwner());
            ps.setString(3, var2.getOwnerName());
            ps.setString(4, var4.getWorld() == null ? "" : var4.getWorld().getName());
            ps.setDouble(5, var4.getX());
            ps.setDouble(6, var4.getY());
            ps.setDouble(7, var4.getZ());
            ps.setFloat(8, var4.getYaw());
            ps.setFloat(9, var4.getPitch());
            ps.setDouble(10, var2.getPrice());
            ps.setString(11, var2.getIcon());
            ps.setInt(12, var2.getVisits());
            ps.setInt(13, var2.getTopIndex());
            ps.setLong(14, var2.getTopTime());
            ps.setString(15, var2.getServer());
            ps.setInt(16, var2.getUpvotes());
            ps.setInt(17, var2.getDownvotes());
            ps.setInt(18, var2.getBoostHeat());
            ps.setDouble(19, var2.getOffsetRadius());
            ps.setString(20, cmds.toString());
            ps.executeUpdate();
        } catch (SQLException var6) {
            this.plugin.getLogger().severe("保存地标 " + var2.getName() + " 失败: " + var6.getMessage());
        }
    }

    @Override
    public void delete(String name) {
        try (PreparedStatement ps = this.connectionQuiet().prepareStatement("DELETE FROM " + this.prefix + "warps WHERE name=?")) {
            ps.setString(1, name);
            ps.executeUpdate();
        } catch (SQLException var4) {
            this.plugin.getLogger().severe("删除地标 " + name + " 失败: " + var4.getMessage());
        }
        try (PreparedStatement ps2 = this.connectionQuiet().prepareStatement("DELETE FROM " + this.prefix + "ratings WHERE warp_name=?")) {
            ps2.setString(1, name);
            ps2.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    @Override
    public void rename(String oldName, String newName) {
        try (PreparedStatement ps = this.connectionQuiet().prepareStatement("UPDATE " + this.prefix + "warps SET name=? WHERE name=?")) {
            ps.setString(1, newName);
            ps.setString(2, oldName);
            ps.executeUpdate();
        } catch (SQLException var4) {
            this.plugin.getLogger().severe("重命名地标 " + oldName + " 失败: " + var4.getMessage());
        }
        try (PreparedStatement ps2 = this.connectionQuiet().prepareStatement("UPDATE " + this.prefix + "ratings SET warp_name=? WHERE warp_name=?")) {
            ps2.setString(1, newName);
            ps2.setString(2, oldName);
            ps2.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    @Override
    public void saveAll(Collection<Warp> warps) {
        for (Warp var3 : warps) {
            this.save(var3);
        }
    }

    @Override
    public void saveRating(String warpName, UUID player, int stars) {
        try {
            if (stars <= 0) {
                try (PreparedStatement ps = this.connectionQuiet().prepareStatement("DELETE FROM " + this.prefix + "ratings WHERE warp_name=? AND player=?")) {
                    ps.setString(1, warpName);
                    ps.setString(2, player.toString());
                    ps.executeUpdate();
                }
            } else {
                String sql;
                if (this.props != null) {
                    sql = "INSERT INTO " + this.prefix + "ratings (warp_name,player,stars,updated_at) VALUES (?,?,?,?)"
                        + " ON DUPLICATE KEY UPDATE stars=VALUES(stars),updated_at=VALUES(updated_at)";
                } else {
                    sql = "INSERT INTO " + this.prefix + "ratings (warp_name,player,stars,updated_at) VALUES (?,?,?,?)"
                        + " ON CONFLICT(warp_name,player) DO UPDATE SET stars=excluded.stars,updated_at=excluded.updated_at";
                }
                try (PreparedStatement ps2 = this.connectionQuiet().prepareStatement(sql)) {
                    ps2.setString(1, warpName);
                    ps2.setString(2, player.toString());
                    ps2.setInt(3, stars);
                    ps2.setLong(4, System.currentTimeMillis());
                    ps2.executeUpdate();
                }
            }
        } catch (SQLException var6) {
            this.plugin.getLogger().severe("保存评分失败: " + var6.getMessage());
        }
    }

    @Override
    public void markMigrated() {
        String var1 = new java.text.SimpleDateFormat("yyyyMMdd-HHmmss").format(new java.util.Date());
        // 先断开连接（SQLite 重命名文件前必须关闭）
        this.close();
        if (this.props == null) {
            // SQLite：直接重命名数据库文件
            java.io.File db = new java.io.File(this.plugin.getDataFolder(),
                this.plugin.getConfig().getString("storage.sqlite.file", "pinwarp.db"));
            if (db.exists()) {
                if (!db.renameTo(new java.io.File(this.plugin.getDataFolder(), db.getName() + ".migrated-" + var1))) {
                    this.plugin.getLogger().warning("[PinWarp] SQLite 数据库文件重命名失败，可能触发重复迁移。");
                }
            }
        } else {
            // MySQL：重命名表
            renameTable(this.prefix + "warps", this.prefix + "warps_migrated");
            renameTable(this.prefix + "ratings", this.prefix + "ratings_migrated");
        }
    }

    private void renameTable(String var1, String var2) {
        try (Statement var3 = this.connection().createStatement()) {
            var3.execute("ALTER TABLE " + var1 + " RENAME TO " + var2);
        } catch (SQLException ignored) {
        }
    }

    @Override
    public void close() {
        try {
            if (this.conn != null && !this.conn.isClosed()) {
                this.conn.close();
            }
        } catch (SQLException ignored) {
        }
        this.conn = null;
    }
}
