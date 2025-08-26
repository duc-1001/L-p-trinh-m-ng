package model;

public class GameUser {
    private Player player;
    private float points;
    private String status;
    private String choice;

    public GameUser() {
    }

    public GameUser(Player player) {
        this.player = player;
        this.points = 0;
        this.status = "choosing";
        this.choice = "";
    }

    public String getChoice() {
        return choice;
    }

    public Player getPlayer() {
        return player;
    }

    public float getPoints() {
        return points;
    }

    public String getStatus() {
        return status;
    }

    public void setChoice(String choice) {
        this.choice = choice;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public void setPoints(float points) {
        this.points = points;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
