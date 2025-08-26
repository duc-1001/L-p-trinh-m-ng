package model;

public class Player {
    int id;
    String username;
    float points;
    String status; // free hoặc busy

    public Player() {
    }

    public Player(int id, String username, Float points, String status) {
        this.id = id;
        this.username = username;
        this.points = points;
        this.status = status;
    }

    public float getPoints() {
        return points;
    }

    public String getStatus() {
        return status;
    }

    public String getUsername() {
        return username;
    }

    public void setPoints(float points) {
        this.points = points;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return id + "," + username + "," + points + "," + status;
    }
}
