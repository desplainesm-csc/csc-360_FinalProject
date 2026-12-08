package com.melody;

/**
 * Represents a participant in a chess game.
 */
public abstract class Player {
    /** The player's chess color. */
    protected String color;

    /**
     * Creates a player for the specified color.
     *
     * @param color player color, normally {@code "white"} or {@code "black"}
     */
    public Player(String color) {
        this.color = color;
    }

    /**
     * Gets this player's chess color.
     *
     * @return this player's color
     */
    public String getColor() {
        return color;
    }

    /**
     * Attempts to make one move for this player.
     *
     * @param board board on which to make the move
     */
    public abstract void makeMove(Board board);
}
