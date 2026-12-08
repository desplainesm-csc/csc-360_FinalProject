package com.melody;

public abstract class Piece {
    protected String color;
    protected Square position;

    public Piece(String color, Square position) {
        this.color = color;
        this.position = position;
    }

    public String getColor() {
        return color;
    }

    public Square getPosition() {
        return position;
    }

    public void setPosition(Square position) {
        this.position = position;
    }

    public abstract boolean isValidMove(Board board, Square target);

    protected boolean sameColor(Piece other) {
        return other != null && color.equalsIgnoreCase(other.getColor());
    }

    protected boolean isInside(Board board, Square target) {
        return target != null
                && target.getRow() >= 0
                && target.getRow() < 8
                && target.getColumn() >= 0
                && target.getColumn() < 8;
    }

    protected boolean isStraightClear(Board board, int targetRow, int targetColumn) {
        int rowStep = Integer.compare(targetRow, position.getRow());
        int columnStep = Integer.compare(targetColumn, position.getColumn());
        int row = position.getRow() + rowStep;
        int column = position.getColumn() + columnStep;
        while (row != targetRow || column != targetColumn) {
            if (board.getSquare(row, column).isOccupied()) {
                return false;
            }
            row += rowStep;
            column += columnStep;
        }
        return true;
    }
}
