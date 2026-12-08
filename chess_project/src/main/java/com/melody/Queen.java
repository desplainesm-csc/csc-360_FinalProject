package com.melody;

/**
 * Class for a Queen piece.
 */
public class Queen extends Piece {
    /**
     * Creates a queen.
     *
     * @param color queen color
     * @param position initial square
     */
    public Queen(String color, Square position) {
        super(color, position);
    }

    /**
     * Determines whether the queen can move to the target square.
     *
     * @param board current board
     * @param target destination square
     * @return {@code true} for a valid queen move
     */
    @Override
    public boolean isValidMove(Board board, Square target) {
        if (!isInside(board, target) || sameColor(target.getPiece())) {
            return false;
        }
        int rowDistance = Math.abs(target.getRow() - position.getRow());
        int columnDistance = Math.abs(target.getColumn() - position.getColumn());
        boolean straight = rowDistance == 0 || columnDistance == 0;
        boolean diagonal = rowDistance == columnDistance;
        return (straight || diagonal)
                && isStraightClear(board, target.getRow(), target.getColumn());
    }
}
