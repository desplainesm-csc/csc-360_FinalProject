package com.melody;

/**
 * Class for a Rook piece.
 */
public class Rook extends Piece {
    /**
     * Creates a rook.
     *
     * @param color rook color
     * @param position initial square
     */
    public Rook(String color, Square position) {
        super(color, position);
    }

    /**
     * Determines whether the rook can move to the target square.
     *
     * @param board current board
     * @param target destination square
     * @return {@code true} for a valid rook move
     */
    @Override
    public boolean isValidMove(Board board, Square target) {
        if (!isInside(board, target) || sameColor(target.getPiece())) {
            return false;
        }
        int rowDistance = Math.abs(target.getRow() - position.getRow());
        int columnDistance = Math.abs(target.getColumn() - position.getColumn());
        boolean straight = rowDistance == 0 || columnDistance == 0;
        return straight && (rowDistance + columnDistance > 0)
                && isStraightClear(board, target.getRow(), target.getColumn());
    }
}
