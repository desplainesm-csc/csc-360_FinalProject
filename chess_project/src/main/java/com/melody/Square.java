package com.melody;

/**
 * Represents one square or tile on the chessboard.
 */
public class Square {
    private final int row;
    private final int column;
    private Piece piece;

    /**
     * Creates an empty square.
     *
     * @param row zero-based board row
     * @param column zero-based board column
     */
    public Square(int row, int column) {
        this(row, column, null);
    }

    /**
     * Creates a square containing an optional piece.
     *
     * @param row zero-based board row
     * @param column zero-based board column
     * @param piece piece initially occupying the square
     */
    public Square(int row, int column, Piece piece) {
        this.row = row;
        this.column = column;
        this.piece = piece;
    }

    /**
     * Gets the zero-based board row.
     *
     * @return zero-based board row
     */
    public int getRow() {
        return row;
    }

    /**
     * Gets the zero-based board column.
     *
     * @return zero-based board column
     */
    public int getColumn() {
        return column;
    }

    /**
     * Gets the piece currently occupying this square.
     *
     * @return the piece, or {@code null} when the square is empty
     */
    public Piece getPiece() {
        return piece;
    }

    /**
     * Sets or removes the piece on this square.
     *
     * @param piece piece to place, or {@code null} to empty the square
     */
    public void setPiece(Piece piece) {
        this.piece = piece;
    }

    /**
     * Checks whether this square contains a piece.
     *
     * @return {@code true} when this square is occupied
     */
    public boolean isOccupied() {
        return piece != null;
    }

    /** @return algebraic notation for this square */
    @Override
    public String toString() {
        char file = (char) ('a' + column);
        int rank = 8 - row;
        return "" + file + rank;
    }
}
