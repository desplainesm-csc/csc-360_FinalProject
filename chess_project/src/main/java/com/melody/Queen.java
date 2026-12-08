package com.melody;

public class Queen extends Piece {
    public Queen(String color, Square position) {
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
        boolean diagonal = rowDistance == columnDistance;
        return (straight || diagonal)
                && isStraightClear(board, target.getRow(), target.getColumn());
    }
}
