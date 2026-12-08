package com.melody;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PieceMovementTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void rookMovesAlongClearRanksAndFilesAndCanCapture() {
        Rook rook = put(4, 4, new Rook("white", board.getSquare(4, 4)));
        put(4, 6, new Pawn("black", board.getSquare(4, 6)));

        assertTrue(rook.isValidMove(board, square(4, 6)));
        assertTrue(rook.isValidMove(board, square(1, 4)));
        assertFalse(rook.isValidMove(board, square(2, 2)));
        assertFalse(rook.isValidMove(board, square(4, 4)));

        put(4, 5, new Pawn("white", board.getSquare(4, 5)));
        assertFalse(rook.isValidMove(board, square(4, 6)));
    }

    @Test
    void bishopMovesDiagonallyAndCannotJumpOverPieces() {
        Bishop bishop = put(4, 4, new Bishop("white", board.getSquare(4, 4)));
        put(2, 2, new Pawn("black", board.getSquare(2, 2)));

        assertTrue(bishop.isValidMove(board, square(2, 2)));
        assertFalse(bishop.isValidMove(board, square(4, 2)));
        put(3, 3, new Pawn("white", board.getSquare(3, 3)));
        assertFalse(bishop.isValidMove(board, square(2, 2)));
    }

    @Test
    void queenMovesStraightOrDiagonallyButCannotJump() {
        Queen queen = put(4, 4, new Queen("white", board.getSquare(4, 4)));

        assertTrue(queen.isValidMove(board, square(4, 1)));
        assertTrue(queen.isValidMove(board, square(1, 1)));
        assertFalse(queen.isValidMove(board, square(1, 3)));
        put(3, 4, new Pawn("black", board.getSquare(3, 4)));
        assertFalse(queen.isValidMove(board, square(1, 4)));
    }

    @Test
    void knightJumpsAndRejectsSameColorDestination() {
        Knight knight = put(4, 4, new Knight("white", board.getSquare(4, 4)));
        put(4, 5, new Pawn("white", board.getSquare(4, 5)));

        assertTrue(knight.isValidMove(board, square(2, 3)));
        assertFalse(knight.isValidMove(board, square(3, 3)));
        put(2, 3, new Pawn("white", board.getSquare(2, 3)));
        assertFalse(knight.isValidMove(board, square(2, 3)));
    }

    @Test
    void kingMovesOneSquareInAnyDirection() {
        King king = put(4, 4, new King("white", board.getSquare(4, 4)));
        put(3, 3, new Pawn("black", board.getSquare(3, 3)));

        assertTrue(king.isValidMove(board, square(3, 3)));
        assertTrue(king.isValidMove(board, square(4, 5)));
        assertFalse(king.isValidMove(board, square(2, 4)));
        assertFalse(king.isValidMove(board, square(4, 4)));
    }

    @Test
    void pawnMovesForwardInitiallyCapturesDiagonallyAndPromotesToQueen() {
        Pawn pawn = put(6, 4, new Pawn("white", board.getSquare(6, 4)));
        assertTrue(pawn.isValidMove(board, square(5, 4)));
        assertTrue(pawn.isValidMove(board, square(4, 4)));
        assertFalse(pawn.isValidMove(board, square(3, 4)));
        assertFalse(pawn.isValidMove(board, square(5, 5)));

        put(5, 5, new Pawn("black", board.getSquare(5, 5)));
        assertTrue(pawn.isValidMove(board, square(5, 5)));
        put(5, 4, new Pawn("black", board.getSquare(5, 4)));
        assertFalse(pawn.isValidMove(board, square(5, 4)));

        Pawn blackPawn = put(1, 0, new Pawn("black", board.getSquare(1, 0)));
        assertTrue(blackPawn.isValidMove(board, square(3, 0)));
        assertInstanceOf(Queen.class, pawn.promote());
        assertEquals("white", pawn.promote().getColor());

        Board blockedBoard = new Board();
        Pawn blockedPawn = new Pawn("white", blockedBoard.getSquare(6, 4));
        blockedBoard.setPiece(6, 4, blockedPawn);
        blockedBoard.setPiece(5, 4, new Pawn("black", blockedBoard.getSquare(5, 4)));
        assertFalse(blockedPawn.isValidMove(blockedBoard, blockedBoard.getSquare(5, 4)));
        assertFalse(blockedPawn.isValidMove(blockedBoard, blockedBoard.getSquare(4, 4)));
    }

    @Test
    void piecesRejectSquaresOutsideBoard() {
        Rook rook = put(0, 0, new Rook("white", board.getSquare(0, 0)));
        assertFalse(rook.isValidMove(board, new Square(-1, 0)));
        assertFalse(rook.isValidMove(board, null));
    }

    private Square square(int row, int column) {
        return board.getSquare(row, column);
    }

    private <T extends Piece> T put(int row, int column, T piece) {
        board.setPiece(row, column, piece);
        return piece;
    }
}
