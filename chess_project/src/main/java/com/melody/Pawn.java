package com.melody;

/**
 * Class for a Pawn piece.
 */
public class Pawn extends Piece {
    /**
     * Creates a pawn.
     *
     * @param color pawn color
     * @param position initial square
     */
    public Pawn(String color, Square position) {
        super(color, position);
    }

    /**
     * Determines whether a pawn can move to the target square.
     *
     * @param board current board
     * @param target destination square
     * @return {@code true} for a valid pawn move
     */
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

    /**
     * Promotes this pawn to a queen by default.
     *
     * @return the promoted queen
     */
    public Piece promote() {
        return promote(PieceType.QUEEN);
    }

    /**
     * Promotes this pawn to the selected piece type.
     *
     * @param pieceType type of piece to create
     * @return the promoted piece
     */
    public Piece promote(PieceType pieceType) {
        if (pieceType == null) {
            throw new IllegalArgumentException("Promotion piece type cannot be null.");
        }

        switch (pieceType) {
            case QUEEN:
                return new Queen(color, position);
            case ROOK:
                return new Rook(color, position);
            case KNIGHT:
                return new Knight(color, position);
            case BISHOP:
                return new Bishop(color, position);
            default:
                throw new IllegalArgumentException("Unsupported promotion piece type.");
        }
    }
}
