package com.melody;

/**
 * The base interface implemented by all the other chess pieces.
 */
public abstract class Piece {
    /** The piece's chess color. */
    protected String color;
    /** The square currently occupied by the piece. */
    protected Square position;

    /**
     * Creates a piece.
     *
     * @param color piece color
     * @param position initial square
     */
    public Piece(String color, Square position) {
        this.color = color;
        this.position = position;
    }

    /**
     * Gets the piece's chess color.
     *
     * @return piece color
     */
    public String getColor() {
        return color;
    }

    /**
     * Gets the piece's current square.
     *
     * @return the piece's current square
     */
    public Square getPosition() {
        return position;
    }

    /**
     * Updates the square containing this piece.
     *
     * @param position new square
     */
    public void setPosition(Square position) {
        this.position = position;
    }

    /**
     * Determines whether this piece can legally move to a target square.
     *
     * @param board current board state
     * @param target destination square
     * @return {@code true} when the target follows this piece's movement rules
     */
    public abstract boolean isValidMove(Board board, Square target);

    /**
     * Checks whether another piece has the same color.
     *
     * @param other piece to compare
     * @return {@code true} when both pieces have the same color
     */
    protected boolean sameColor(Piece other) {
        return other != null && color.equalsIgnoreCase(other.getColor());
    }

    /**
     * Checks whether a target square is within board coordinates.
     *
     * @param board board containing the target
     * @param target square to inspect
     * @return {@code true} when the target is on the board
     */
    protected boolean isInside(Board board, Square target) {
        return target != null
                && target.getRow() >= 0
                && target.getRow() < 8
                && target.getColumn() >= 0
                && target.getColumn() < 8;
    }

    /**
     * Checks whether every square between this piece and a target is empty.
     *
     * @param board board containing the path
     * @param targetRow destination row
     * @param targetColumn destination column
     * @return {@code true} when the straight path is unobstructed
     */
    protected boolean isStraightClear(Board board, int targetRow, int targetColumn) {
        int rowStep = Integer.compare(targetRow, position.getRow());
        int columnStep = Integer.compare(targetColumn, position.getColumn());
        int row = position.getRow() + rowStep;
        int column = position.getColumn() + columnStep;
        while (row != targetRow || column != targetColumn) {
            if (board.getSquare(row, column).isOccupied()) {
                return false;
            }
            row += rowStep;
            column += columnStep;
        }
        return true;
    }
}
