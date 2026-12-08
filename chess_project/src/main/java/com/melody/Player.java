package com.melody;

public abstract class Player {
    protected String color;

    public Player(String color) {
        this.color = color;
    }

    public String getColor() {
        return color;
    }

    public abstract void makeMove(Board board);
}
