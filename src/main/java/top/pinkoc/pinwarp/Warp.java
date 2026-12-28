package top.pinkoc.pinwarp;

import org.bukkit.Location;

public class Warp {
    private final String name;
    private final String owner;
    private String ownerName;
    private final Location location;
    private double price;
    private String icon;
    private int visits;
    private int topIndex;
    private long topTime;

    // 1.4.0 new fields
    private String server = "";          // 跨服：创建时所在服务器名（空 = 本地）
    private int upvotes;                 // 好评数
    private int downvotes;               // 差评数
    private int boostHeat;               // 付费顶/踩带来的热力值增量（可为负）
    private double offsetRadius;         // 偏移半径（0 = 精确传送）
    private java.util.List<String> preCommands = new java.util.ArrayList<>(); // 传送前执行的指令

    public Warp(String var1, String var2, Location var3, double var4) {
        this.name = var1;
        this.owner = var2;
        this.location = var3;
        this.price = var4;
        this.icon = "ENDER_PEARL";
        this.visits = 0;
        this.topIndex = 0;
        this.topTime = 0L;
    }

    public String getName() {
        return this.name;
    }

    public String getOwner() {
        return this.owner;
    }

    public String getOwnerName() {
        return this.ownerName;
    }

    public void setOwnerName(String var1) {
        this.ownerName = var1;
    }

    public Location getLocation() {
        return this.location;
    }

    public double getPrice() {
        return this.price;
    }

    public void setPrice(double var1) {
        this.price = var1;
    }

    public String getIcon() {
        return this.icon;
    }

    public void setIcon(String var1) {
        this.icon = var1;
    }

    public int getVisits() {
        return this.visits;
    }

    public void setVisits(int var1) {
        this.visits = var1;
    }

    public void incrementVisits() {
        this.visits++;
    }

    public int getTopIndex() {
        return this.topIndex;
    }

    public void setTopIndex(int var1) {
        this.topIndex = var1;
    }

    public long getTopTime() {
        return this.topTime;
    }

    public void setTopTime(long var1) {
        this.topTime = var1;
    }

    public boolean isTopped() {
        return this.topIndex > 0 && this.topTime > System.currentTimeMillis();
    }

    public long topRemainMillis() {
        return !this.isTopped() ? 0L : this.topTime - System.currentTimeMillis();
    }

    public void clearTop() {
        this.topIndex = 0;
        this.topTime = 0L;
    }

    // ---------------- 1.4.0 ----------------

    public String getServer() {
        return this.server == null ? "" : this.server;
    }

    public void setServer(String var1) {
        this.server = var1 == null ? "" : var1;
    }

    public int getUpvotes() {
        return this.upvotes;
    }

    public void setUpvotes(int var1) {
        this.upvotes = Math.max(0, var1);
    }

    public int getDownvotes() {
        return this.downvotes;
    }

    public void setDownvotes(int var1) {
        this.downvotes = Math.max(0, var1);
    }

    public int getBoostHeat() {
        return this.boostHeat;
    }

    public void setBoostHeat(int var1) {
        this.boostHeat = var1;
    }

    /** 付费顶地标：增加热力值 */
    public void addHeat(int var1) {
        this.boostHeat += var1;
    }

    public double getOffsetRadius() {
        return this.offsetRadius;
    }

    public void setOffsetRadius(double var1) {
        this.offsetRadius = Math.max(0.0D, var1);
    }

    public java.util.List<String> getPreCommands() {
        return this.preCommands;
    }

    public void setPreCommands(java.util.List<String> var1) {
        this.preCommands = var1 == null ? new java.util.ArrayList<>() : new java.util.ArrayList<>(var1);
    }

    /** 热力值 = 访问量 + 好评 - 差评 + 付费增量 */
    public int getHeat() {
        return this.visits + this.upvotes - this.downvotes + this.boostHeat;
    }
}
