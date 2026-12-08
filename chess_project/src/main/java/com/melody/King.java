package com.melody;

public class King extends Piece {
    public King(String color, Square position) {
        super(color, position);
    }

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
