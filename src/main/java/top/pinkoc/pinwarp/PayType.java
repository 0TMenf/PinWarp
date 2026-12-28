package top.pinkoc.pinwarp;

public enum PayType {
    VAULT("vault"),
    POINT("point");

    private final String node;

    private PayType(String var3) {
        this.node = var3;
    }

    public String getNode() {
        return this.node;
    }
}
