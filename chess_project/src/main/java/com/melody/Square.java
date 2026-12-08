package com.melody;

public class Square {
    private final int row;
    private final int column;
    private Piece piece;

    public Square(int row, int column) {
        this(row, column, null);
    }

    public Square(int row, int column, Piece piece) {
        this.row = row;
        this.column = column;
        this.piece = piece;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public Piece getPiece() {
        return piece;
    }

    public void setPiece(Piece piece) {
        this.piece = piece;
    }

    public boolean isOccupied() {
        return piece != null;
    }

    @Override
    public String toString() {
        char file = (char) ('a' + column);
        int rank = 8 - row;
        return "" + file + rank;
    }
}
