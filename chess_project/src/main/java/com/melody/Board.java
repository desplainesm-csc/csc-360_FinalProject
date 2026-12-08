package com.melody;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Represents the 8x8 or 64 tiled chess board and game/state rules.
 */
public class Board {
    private final Piece[][] grid;
    private final Square[][] squares;
    private final Deque<Move> moveHistory;

    /** Creates an empty board. */
    public Board() {
        grid = new Piece[8][8];
        squares = new Square[8][8];
        moveHistory = new ArrayDeque<>();
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                squares[row][column] = new Square(row, column);
            }
        }
    }

    /** Places all pieces in their standard starting positions. */
    public void initialize() {
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                grid[row][column] = null;
                squares[row][column].setPiece(null);
            }
        }
        moveHistory.clear();

        placeBackRank(0, "black");
        for (int column = 0; column < 8; column++) {
            setPiece(1, column, new Pawn("black", squares[1][column]));
            setPiece(6, column, new Pawn("white", squares[6][column]));
        }
        placeBackRank(7, "white");
    }

    private void placeBackRank(int row, String color) {
        setPiece(row, 0, new Rook(color, squares[row][0]));
        setPiece(row, 1, new Knight(color, squares[row][1]));
        setPiece(row, 2, new Bishop(color, squares[row][2]));
        setPiece(row, 3, new Queen(color, squares[row][3]));
        setPiece(row, 4, new King(color, squares[row][4]));
        setPiece(row, 5, new Bishop(color, squares[row][5]));
        setPiece(row, 6, new Knight(color, squares[row][6]));
        setPiece(row, 7, new Rook(color, squares[row][7]));
    }

    /**
     * Gets the underlying piece array.
     *
     * @return the piece grid
     */
    public Piece[][] getGrid() {
        return grid;
    }

    /**
     * Gets a square by board coordinates.
     *
     * @param row zero-based row
     * @param column zero-based column
     * @return the square, or {@code null} outside the board
     */
    public Square getSquare(int row, int column) {
        if (row < 0 || row >= 8 || column < 0 || column >= 8) {
            return null;
        }
        return squares[row][column];
    }

    /**
     * Converts algebraic notation to a square.
     *
     * @param notation square name such as {@code "e4"}
     * @return matching square, or {@code null} for invalid notation
     */
    public Square parseSquare(String notation) {
        if (notation == null || notation.length() != 2) {
            return null;
        }
        char file = Character.toLowerCase(notation.charAt(0));
        char rank = notation.charAt(1);
        if (file < 'a' || file > 'h' || rank < '1' || rank > '8') {
            return null;
        }
        int column = file - 'a';
        int row = 8 - (rank - '0');
        return getSquare(row, column);
    }

    /**
     * Places a piece at a board coordinate.
     *
     * @param row zero-based row
     * @param column zero-based column
     * @param piece piece to place
     */
    public void setPiece(int row, int column, Piece piece) {
        grid[row][column] = piece;
        squares[row][column].setPiece(piece);
        if (piece != null) {
            piece.setPosition(squares[row][column]);
        }
    }

    /**
     * Checks whether a move is legal and does not leave the mover in check.
     *
     * @param from origin square
     * @param to destination square
     * @return {@code true} when the move is legal
     */
    public boolean isValidMove(Square from, Square to) {
        if (from == null || to == null || !from.isOccupied()) {
            return false;
        }
        Piece piece = from.getPiece();
        if (!piece.isValidMove(this, to)) {
            return false;
        }

        Piece captured = to.getPiece();
        int fromRow = from.getRow();
        int fromColumn = from.getColumn();
        int toRow = to.getRow();
        int toColumn = to.getColumn();
        setPiece(toRow, toColumn, piece);
        setPiece(fromRow, fromColumn, null);

        boolean valid = !isCheck(piece.getColor());

        setPiece(fromRow, fromColumn, piece);
        setPiece(toRow, toColumn, captured);
        return valid;
    }

    /**
     * Gets the legal destinations for the piece on the selected square.
     *
     * @param from square containing the selected piece
     * @return legal destination squares, or an empty list when no piece is selected
     */
    public List<Square> getPossibleMoves(Square from) {
        List<Square> possibleMoves = new ArrayList<>();
        if (from == null || !from.isOccupied()) {
            return possibleMoves;
        }

        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Square target = squares[row][column];
                if (isValidMove(from, target)) {
                    possibleMoves.add(target);
                }
            }
        }
        return possibleMoves;
    }

    /**
     * Applies a legal move and handles pawn promotion.
     *
     * @param from origin square
     * @param to destination square
     * @return {@code true} when the move was applied
     */
    public boolean movePiece(Square from, Square to) {
        return movePiece(from, to, null, true);
    }

    /**
     * Applies a legal move, requiring a choice when a pawn reaches its promotion rank.
     *
     * @param from origin square
     * @param to destination square
     * @param promotionChoice piece type to create if the move promotes a pawn
     * @return {@code true} when the move was applied
     */
    public boolean movePiece(Square from, Square to, PieceType promotionChoice) {
        return movePiece(from, to, promotionChoice, true);
    }

    boolean movePieceForAnalysis(Square from, Square to) {
        PieceType promotionChoice = isPromotionMove(from, to) ? PieceType.QUEEN : null;
        return movePiece(from, to, promotionChoice, false);
    }

    boolean isPromotionMove(Square from, Square to) {
        if (from == null || to == null || !(from.getPiece() instanceof Pawn)) {
            return false;
        }
        String color = from.getPiece().getColor();
        return (color.equalsIgnoreCase("white") && to.getRow() == 0)
                || (color.equalsIgnoreCase("black") && to.getRow() == 7);
    }

    private boolean movePiece(
            Square from, Square to, PieceType promotionChoice, boolean recordMove) {
        if (!isValidMove(from, to)) {
            return false;
        }
        Piece piece = from.getPiece();
        boolean promoting = isPromotionMove(from, to);
        if ((promoting && promotionChoice == null)
                || (!promoting && promotionChoice != null)) {
            return false;
        }

        Piece captured = to.getPiece();
        setPiece(to.getRow(), to.getColumn(), piece);
        setPiece(from.getRow(), from.getColumn(), null);
        if (promoting) {
            setPiece(to.getRow(), to.getColumn(), ((Pawn) piece).promote(promotionChoice));
        }
        if (recordMove) {
            moveHistory.push(new Move(from, to, piece, captured));
        }
        return true;
    }

    /**
     * Reverts the most recent move.
     *
     * @return {@code true} when a move was reverted
     */
    public boolean undoMove() {
        if (moveHistory.isEmpty()) {
            return false;
        }

        Move move = moveHistory.pop();
        setPiece(move.from.getRow(), move.from.getColumn(), move.piece);
        setPiece(move.to.getRow(), move.to.getColumn(), move.capturedPiece);
        return true;
    }

    /**
     * Determines whether the specified color is in check.
     *
     * @param color color to evaluate
     * @return {@code true} when that color's king is attacked
     */
    public boolean isCheck(String color) {
        Square kingSquare = null;
        for (int row = 0; row < 8 && kingSquare == null; row++) {
            for (int column = 0; column < 8; column++) {
                Piece piece = grid[row][column];
                if (piece instanceof King
                        && piece.getColor().equalsIgnoreCase(color)) {
                    kingSquare = squares[row][column];
                    break;
                }
            }
        }
        if (kingSquare == null) {
            return true;
        }

        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Piece piece = grid[row][column];
                if (piece != null && !piece.getColor().equalsIgnoreCase(color)
                        && isAttacking(piece, kingSquare)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isAttacking(Piece piece, Square target) {
        if (piece instanceof Pawn) {
            int direction = piece.getColor().equalsIgnoreCase("white") ? -1 : 1;
            return Math.abs(target.getColumn() - piece.getPosition().getColumn()) == 1
                    && target.getRow() - piece.getPosition().getRow() == direction;
        }
        if (piece instanceof King) {
            int rowDistance = Math.abs(target.getRow() - piece.getPosition().getRow());
            int columnDistance = Math.abs(target.getColumn() - piece.getPosition().getColumn());
            return rowDistance <= 1 && columnDistance <= 1
                    && rowDistance + columnDistance > 0;
        }
        return piece.isValidMove(this, target);
    }

    /**
     * Determines whether the specified color is checkmated.
     *
     * @param color color to evaluate
     * @return {@code true} when the color is in check without a legal move
     */
    public boolean isCheckmate(String color) {
        if (!isCheck(color)) {
            return false;
        }
        return !hasAnyLegalMove(color);
    }

    /**
     * Determines whether the specified color is stalemated.
     *
     * @param color color to evaluate
     * @return {@code true} when the color has no move but is not in check
     */
    public boolean isStalemate(String color) {
        return !isCheck(color) && !hasAnyLegalMove(color);
    }

    private boolean hasAnyLegalMove(String color) {
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Piece piece = grid[row][column];
                if (piece != null && piece.getColor().equalsIgnoreCase(color)) {
                    Square from = squares[row][column];
                    for (int targetRow = 0; targetRow < 8; targetRow++) {
                        for (int targetColumn = 0; targetColumn < 8; targetColumn++) {
                            if (isValidMove(from, squares[targetRow][targetColumn])) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Checks whether every square is occupied.
     *
     * @return {@code true} when every board square is occupied
     */
    public boolean isFull() {
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                if (!squares[row][column].isOccupied()) {
                    return false;
                }
            }
        }
        return true;
    }

    private static final class Move {
        private final Square from;
        private final Square to;
        private final Piece piece;
        private final Piece capturedPiece;

        private Move(Square from, Square to, Piece piece, Piece capturedPiece) {
            this.from = from;
            this.to = to;
            this.piece = piece;
            this.capturedPiece = capturedPiece;
        }
    }
}
