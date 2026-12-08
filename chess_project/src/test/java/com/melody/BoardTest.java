package com.melody;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BoardTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void initializesStandardPosition() {
        board.initialize();
        int pieces = 0;
        for (Piece[] row : board.getGrid()) {
            for (Piece piece : row) {
                if (piece != null) {
                    pieces++;
                }
            }
        }

        assertEquals(32, pieces);
        assertInstanceOf(Rook.class, board.getSquare(0, 0).getPiece());
        assertInstanceOf(King.class, board.getSquare(0, 4).getPiece());
        assertInstanceOf(Queen.class, board.getSquare(7, 3).getPiece());
        assertInstanceOf(Pawn.class, board.getSquare(6, 4).getPiece());
        assertNull(board.getSquare(4, 4).getPiece());
        assertFalse(board.isFull());
    }

    @Test
    void getsSquaresAndParsesAlgebraicCoordinates() {
        assertSame(board.getSquare(0, 0), board.parseSquare("a8"));
        assertSame(board.getSquare(4, 4), board.parseSquare("E4"));
        assertEquals("e4", board.getSquare(4, 4).toString());
        assertNull(board.getSquare(-1, 0));
        assertNull(board.getSquare(8, 0));
        assertNull(board.getSquare(0, 8));
        assertNull(board.parseSquare(null));
        assertNull(board.parseSquare(""));
        assertNull(board.parseSquare("i4"));
        assertNull(board.parseSquare("a9"));
    }

    @Test
    void appliesLegalMovesCapturesAndRejectsIllegalMoves() {
        board.initialize();
        Square e2 = board.parseSquare("e2");
        Square e4 = board.parseSquare("e4");
        assertTrue(board.isValidMove(e2, e4));
        assertTrue(board.movePiece(e2, e4));
        assertNull(e2.getPiece());
        assertInstanceOf(Pawn.class, e4.getPiece());
        assertEquals(e4, e4.getPiece().getPosition());
        assertFalse(board.movePiece(e4, board.parseSquare("e6")));
        assertFalse(board.movePiece(null, e4));
        assertFalse(board.movePiece(board.parseSquare("d2"), board.parseSquare("d1")));
    }

    @Test
    void undoesTheLastMoveAndAllowsTheMoveToBeReplayedOrChanged() {
        board.initialize();
        Square e2 = board.parseSquare("e2");
        Square e4 = board.parseSquare("e4");
        Piece pawn = e2.getPiece();

        assertTrue(board.movePiece(e2, e4));
        assertTrue(board.undoMove());
        assertSame(pawn, e2.getPiece());
        assertNull(e4.getPiece());
        assertSame(e2, pawn.getPosition());

        assertTrue(board.movePiece(e2, e4));
        assertTrue(board.undoMove());
        assertTrue(board.movePiece(e2, board.parseSquare("e3")));
        assertNull(e2.getPiece());
        assertSame(pawn, board.parseSquare("e3").getPiece());
    }

    @Test
    void undoRestoresACapturedPieceAndAnUnpromotedPawn() {
        board.initialize();
        board.movePiece(board.parseSquare("e2"), board.parseSquare("e4"));
        board.movePiece(board.parseSquare("d7"), board.parseSquare("d5"));
        Piece capturingPawn = board.parseSquare("e4").getPiece();
        Piece capturedPawn = board.parseSquare("d5").getPiece();

        assertTrue(board.movePiece(board.parseSquare("e4"), board.parseSquare("d5")));
        assertTrue(board.undoMove());
        assertSame(capturingPawn, board.parseSquare("e4").getPiece());
        assertSame(capturedPawn, board.parseSquare("d5").getPiece());
        assertSame(board.parseSquare("e4"), capturingPawn.getPosition());

        board = new Board();
        put(7, 4, new King("white", square(7, 4)));
        put(0, 4, new King("black", square(0, 4)));
        Pawn pawn = put(1, 0, new Pawn("white", square(1, 0)));
        assertTrue(board.movePiece(square(1, 0), square(0, 0), PieceType.QUEEN));
        assertInstanceOf(Queen.class, square(0, 0).getPiece());
        assertTrue(board.undoMove());
        assertSame(pawn, square(1, 0).getPiece());
        assertNull(square(0, 0).getPiece());
        assertSame(square(1, 0), pawn.getPosition());
    }

    @Test
    void undoReturnsFalseWhenThereIsNoMoveToRevert() {
        board.initialize();

        assertFalse(board.undoMove());
        assertInstanceOf(Pawn.class, board.parseSquare("e2").getPiece());
        assertNull(board.parseSquare("e4").getPiece());
    }

    @Test
    void capturesAnOpponentPieceAndUpdatesTheDestinationSquare() {
        board.initialize();
        assertTrue(board.movePiece(board.parseSquare("e2"), board.parseSquare("e4")));
        assertTrue(board.movePiece(board.parseSquare("d7"), board.parseSquare("d5")));

        Piece captured = board.parseSquare("d5").getPiece();
        assertTrue(board.movePiece(board.parseSquare("e4"), board.parseSquare("d5")));

        assertNull(board.parseSquare("e4").getPiece());
        assertInstanceOf(Pawn.class, board.parseSquare("d5").getPiece());
        assertNotSame(captured, board.parseSquare("d5").getPiece());
        assertFalse(board.isCheckmate("white"));
    }

    @Test
    void rejectsMovesThatLeaveTheMovingKingInCheckAndRestoresBoard() {
        put(7, 4, new King("white", square(7, 4)));
        Rook blockingRook = put(6, 4, new Rook("white", square(6, 4)));
        put(0, 4, new Rook("black", square(0, 4)));
        put(0, 0, new King("black", square(0, 0)));

        assertFalse(board.isValidMove(square(6, 4), square(6, 5)));
        assertSame(blockingRook, square(6, 4).getPiece());
        assertNull(square(6, 5).getPiece());
        assertFalse(board.movePiece(square(6, 4), square(6, 5)));
    }

    @Test
    void promotesPawnsWhenTheyReachLastRank() {
        put(7, 4, new King("white", square(7, 4)));
        put(0, 4, new King("black", square(0, 4)));
        put(1, 0, new Pawn("white", square(1, 0)));

        assertTrue(board.movePiece(square(1, 0), square(0, 0), PieceType.QUEEN));
        assertInstanceOf(Queen.class, square(0, 0).getPiece());
        assertEquals("white", square(0, 0).getPiece().getColor());
    }

    @Test
    void detectsCheckFromSlidingAndPawnAttacks() {
        put(7, 4, new King("white", square(7, 4)));
        put(0, 4, new Rook("black", square(0, 4)));
        put(0, 0, new King("black", square(0, 0)));
        assertTrue(board.isCheck("white"));
        assertFalse(board.isCheck("black"));

        board = new Board();
        put(0, 4, new King("black", square(0, 4)));
        put(7, 4, new Rook("white", square(7, 4)));
        put(7, 0, new King("white", square(7, 0)));
        assertTrue(board.isCheck("black"));

        board = new Board();
        put(4, 4, new King("white", square(4, 4)));
        put(3, 3, new Pawn("black", square(3, 3)));
        put(0, 0, new King("black", square(0, 0)));
        assertTrue(board.isCheck("white"));
        assertTrue(board.isCheck("missing king"));
    }

    @Test
    void distinguishesCheckmateAndStalemate() {
        put(0, 0, new King("black", square(0, 0)));
        put(1, 1, new Queen("white", square(1, 1)));
        put(2, 2, new King("white", square(2, 2)));
        assertTrue(board.isCheck("black"));
        assertTrue(board.isCheckmate("black"));
        assertFalse(board.isStalemate("black"));

        board = new Board();
        put(0, 0, new King("black", square(0, 0)));
        put(2, 1, new Queen("white", square(2, 1)));
        put(2, 2, new King("white", square(2, 2)));
        assertFalse(board.isCheck("black"));
        assertFalse(board.isCheckmate("black"));
        assertTrue(board.isStalemate("black"));
    }

    @Test
    void isFullOnlyWhenEverySquareContainsAPiece() {
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                put(row, column, new Pawn("white", square(row, column)));
            }
        }
        assertTrue(board.isFull());
        board.setPiece(4, 4, null);
        assertFalse(board.isFull());
    }

    private Square square(int row, int column) {
        return board.getSquare(row, column);
    }

    private <T extends Piece> T put(int row, int column, T piece) {
        board.setPiece(row, column, piece);
        return piece;
    }
}
