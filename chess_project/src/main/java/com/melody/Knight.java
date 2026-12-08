package com.melody;

/**
 * Class for a Knight piece.
 */
public class Knight extends Piece {
    /**
     * Creates a knight.
     *
     * @param color knight color
     * @param position initial square
     */
    public Knight(String color, Square position) {
        super(color, position);
    }

    /**
     * Determines whether the knight can move to the target square.
     *
     * @param board current board
     * @param target destination square
     * @return {@code true} for a valid knight move
     */
    @Override
    public boolean isValidMove(Board board, Square target) {
        if (!isInside(board, target) || sameColor(target.getPiece())) {
            return false;
        }
        int rowDistance = Math.abs(target.getRow() - position.getRow());
        int columnDistance = Math.abs(target.getColumn() - position.getColumn());
        return (rowDistance == 2 && columnDistance == 1)
                || (rowDistance == 1 && columnDistance == 2);
    }
}
