package com.melody;

/**
 * Class for a King piece.
 */
public class King extends Piece {
    /**
     * Creates a king.
     *
     * @param color king color
     * @param position initial square
     */
    public King(String color, Square position) {
        super(color, position);
    }

    /**
     * Determines whether the king can move to the target square.
     *
     * @param board current board
     * @param target destination square
     * @return {@code true} for a valid king move
     */
    @Override
    public boolean isValidMove(Board board, Square target) {
        if (!isInside(board, target) || sameColor(target.getPiece())) {
            return false;
        }
        int rowDistance = Math.abs(target.getRow() - position.getRow());
        int columnDistance = Math.abs(target.getColumn() - position.getColumn());
        return rowDistance <= 1 && columnDistance <= 1
                && (rowDistance + columnDistance > 0);
    }
}
