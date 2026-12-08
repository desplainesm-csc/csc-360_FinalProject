package com.melody;

public class Rook extends Piece {
    public Rook(String color, Square position) {
        super(color, position);
    }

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
