package com.redechoes.menu.function.continuegame1;

import java.util.List;

public class SaveData {
    public long timestamp;
    public int health;
    public List<String> inventory;
    public Position position;
    public String stage;
    public long playTimeSeconds;

    public SaveData() {}

    public SaveData(long timestamp, int health, List<String> inventory, Position position, String stage, long playTimeSeconds) {
        this.timestamp = timestamp;
        this.health = health;
        this.inventory = inventory;
        this.position = position;
        this.stage = stage;
        this.playTimeSeconds = playTimeSeconds;
    }

    public static class Position {
        public double x;
        public double y;

        public Position() {}

        public Position(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }
}
