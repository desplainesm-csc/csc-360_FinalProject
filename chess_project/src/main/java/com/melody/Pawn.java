package com.melody;

public class Pawn extends Piece {
    public Pawn(String color, Square position) {
        super(color, position);
    }

    @Override
    public boolean isValidMove(Board board, Square target) {
        if (!isInside(board, target) || sameColor(target.getPiece())) {
            return false;
        }

        int direction = color.equalsIgnoreCase("white") ? -1 : 1;
        int startRow = color.equalsIgnoreCase("white") ? 6 : 1;
        int rowDifference = target.getRow() - position.getRow();
        int columnDifference = target.getColumn() - position.getColumn();

        if (columnDifference == 0) {
            if (rowDifference == direction && !target.isOccupied()) {
                return true;
            }
            if (position.getRow() == startRow
                    && rowDifference == 2 * direction
                    && !target.isOccupied()
                    && !board.getSquare(position.getRow() + direction,
                            position.getColumn()).isOccupied()) {
                return true;
            }
        }
        return Math.abs(columnDifference) == 1
                && rowDifference == direction
                && target.isOccupied();
    }

    public Piece promote() {
        return new Queen(color, position);
    }
}
