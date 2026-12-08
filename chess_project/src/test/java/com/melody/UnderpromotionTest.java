package com.melody;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

class UnderpromotionTest {
    @Test
    void whitePawnCanPromoteToAnyChosenPiece() {
        assertPromotion("white", "QUEEN", Queen.class);
        assertPromotion("white", "ROOK", Rook.class);
        assertPromotion("white", "KNIGHT", Knight.class);
        assertPromotion("white", "BISHOP", Bishop.class);
    }

    @Test
    void blackPawnCanPromoteToAnyChosenPiece() {
        assertPromotion("black", "QUEEN", Queen.class);
        assertPromotion("black", "ROOK", Rook.class);
        assertPromotion("black", "KNIGHT", Knight.class);
        assertPromotion("black", "BISHOP", Bishop.class);
    }

    @Test
    void promotionRequiresAnExplicitChoice() {
        Board board = new Board();
        board.setPiece(7, 7, new King("white", board.getSquare(7, 7)));
        board.setPiece(0, 7, new King("black", board.getSquare(0, 7)));
        Pawn pawn = new Pawn("white", board.getSquare(1, 0));
        board.setPiece(1, 0, pawn);

        assertFalse(board.movePiece(board.parseSquare("a7"), board.parseSquare("a8")));
        assertSame(pawn, board.parseSquare("a7").getPiece());
        assertNull(board.parseSquare("a8").getPiece());
    }

    @Test
    void humanPlayerCanEnterTheChosenPromotionPiece() {
        Board board = new Board();
        board.setPiece(7, 7, new King("white", board.getSquare(7, 7)));
        board.setPiece(0, 7, new King("black", board.getSquare(0, 7)));
        board.setPiece(1, 0, new Pawn("white", board.getSquare(1, 0)));

        new HumanPlayer("white", new Scanner("a7 a8 knight\n")).makeMove(board);

        assertInstanceOf(Knight.class, board.parseSquare("a8").getPiece());
        assertEquals("white", board.parseSquare("a8").getPiece().getColor());
    }

    private void assertPromotion(String color, String choiceName,
                                 Class<? extends Piece> expectedPieceType) {
        Board board = new Board();
        board.setPiece(7, 7, new King("white", board.getSquare(7, 7)));
        board.setPiece(0, 7, new King("black", board.getSquare(0, 7)));

        int fromRow = color.equals("white") ? 1 : 6;
        int toRow = color.equals("white") ? 0 : 7;
        Square from = board.getSquare(fromRow, 0);
        Square to = board.getSquare(toRow, 0);
        Pawn pawn = new Pawn(color, from);
        board.setPiece(fromRow, 0, pawn);

        assertTrue(moveWithPromotionChoice(board, from, to, choiceName));

        Piece promotedPiece = to.getPiece();
        assertInstanceOf(expectedPieceType, promotedPiece);
        assertEquals(color, promotedPiece.getColor());
        assertSame(to, promotedPiece.getPosition());
        assertNull(from.getPiece());
    }

    private boolean moveWithPromotionChoice(
            Board board, Square from, Square to, String choiceName) {
        Class<?> choiceType;
        try {
            choiceType = Class.forName("com.melody.PieceType");
        } catch (ClassNotFoundException exception) {
            throw new AssertionError("The PieceType promotion enum must be implemented", exception);
        }
        if (!choiceType.isEnum()) {
            throw new AssertionError("PieceType must be an enum");
        }

        Object choice = null;
        for (Object constant : choiceType.getEnumConstants()) {
            if (((Enum<?>) constant).name().equals(choiceName)) {
                choice = constant;
                break;
            }
        }
        if (choice == null) {
            throw new AssertionError("PieceType must contain " + choiceName);
        }

        Method moveMethod;
        try {
            moveMethod = Board.class.getMethod(
                    "movePiece", Square.class, Square.class, choiceType);
        } catch (NoSuchMethodException exception) {
            throw new AssertionError(
                    "Board.movePiece(Square, Square, PieceType) must be implemented",
                    exception);
        }

        try {
            Object result = moveMethod.invoke(board, from, to, choice);
            return assertInstanceOf(Boolean.class, result);
        } catch (IllegalAccessException | InvocationTargetException exception) {
            throw new AssertionError("Could not apply the selected promotion", exception);
        }
    }
}
