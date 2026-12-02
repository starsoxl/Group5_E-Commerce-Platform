package model;
public class Buyer {
    private String userId;
    private String name;
    public Buyer(String userId, String name) {
        this.userId = userId;
        this.name = name;
    }
    public String getUserId() { return userId; }
    public String getName() { return name; }
}