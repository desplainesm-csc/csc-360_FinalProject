package com.melody;

/**
 * Class for a bishop piece.
 */
public class Bishop extends Piece {
    /**
     * Creates a bishop.
     *
     * @param color bishop color
     * @param position initial square
     */
    public Bishop(String color, Square position) {
        super(color, position);
    }

    /**
     * Determines whether the bishop can move to the target square.
     *
     * @param board current board
     * @param target destination square
     * @return {@code true} for a valid bishop move
     */
    @Override
    public boolean isValidMove(Board board, Square target) {
        if (!isInside(board, target) || sameColor(target.getPiece())) {
            return false;
        }
        int rowDistance = Math.abs(target.getRow() - position.getRow());
        int columnDistance = Math.abs(target.getColumn() - position.getColumn());
        return rowDistance == columnDistance && rowDistance > 0
                && isStraightClear(board, target.getRow(), target.getColumn());
    }
}
