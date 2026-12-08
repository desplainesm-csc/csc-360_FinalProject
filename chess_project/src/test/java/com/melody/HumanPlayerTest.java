package com.melody;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Scanner;
import org.junit.jupiter.api.Test;

class HumanPlayerTest {
    @Test
    void promotionWithoutAChoiceLeavesThePawnUnmoved() {
        Board board = promotionBoard();
        Piece pawn = board.parseSquare("a7").getPiece();

        new HumanPlayer("white", new Scanner("a7 a8\n")).makeMove(board);

        assertSame(pawn, board.parseSquare("a7").getPiece());
        assertNull(board.parseSquare("a8").getPiece());
    }

    @Test
    void invalidPromotionChoiceLeavesThePawnUnmoved() {
        Board board = promotionBoard();
        Piece pawn = board.parseSquare("a7").getPiece();

        new HumanPlayer("white", new Scanner("a7 a8 dragon\n")).makeMove(board);

        assertSame(pawn, board.parseSquare("a7").getPiece());
        assertNull(board.parseSquare("a8").getPiece());
    }

    @Test
    void promotionChoiceOnANonPromotionMoveIsRejected() {
        Board board = new Board();
        board.initialize();
        Piece pawn = board.parseSquare("e2").getPiece();

        new HumanPlayer("white", new Scanner("e2 e4 queen\n")).makeMove(board);

        assertSame(pawn, board.parseSquare("e2").getPiece());
        assertNull(board.parseSquare("e4").getPiece());
    }

    @Test
    void validPromotionChoiceMovesThePawnToItsLastRank() {
        Board board = promotionBoard();

        new HumanPlayer("white", new Scanner("a7 a8 bishop\n")).makeMove(board);

        assertInstanceOf(Bishop.class, board.parseSquare("a8").getPiece());
        assertNull(board.parseSquare("a7").getPiece());
    }

    private Board promotionBoard() {
        Board board = new Board();
        board.setPiece(7, 7, new King("white", board.getSquare(7, 7)));
        board.setPiece(0, 7, new King("black", board.getSquare(0, 7)));
        board.setPiece(1, 0, new Pawn("white", board.getSquare(1, 0)));
        return board;
    }
}
