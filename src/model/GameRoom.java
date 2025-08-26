package model;

public class GameRoom {
    private int id;
    private GameUser user1;
    private GameUser user2;

    public GameRoom() {

    }

    public GameUser getUser1() {
        return user1;
    }

    public GameUser getUser2() {
        return user2;
    }

    public void setUser1(GameUser user1) {
        this.user1 = user1;
    }

    public void setUser2(GameUser user2) {
        this.user2 = user2;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
