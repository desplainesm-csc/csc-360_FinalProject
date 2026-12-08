package com.melody;

public class Bishop extends Piece {
    public Bishop(String color, Square position) {
        super(color, position);
    }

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
