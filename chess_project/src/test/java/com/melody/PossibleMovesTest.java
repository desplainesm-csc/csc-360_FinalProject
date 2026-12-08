package com.melody;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class PossibleMovesTest {
    @Test
    void listsLegalMovesForASelectedPieceWithoutChangingTheBoard() {
        Board board = new Board();
        board.setPiece(7, 0, new King("white", board.getSquare(7, 0)));
        board.setPiece(0, 7, new King("black", board.getSquare(0, 7)));
        Rook rook = new Rook("white", board.getSquare(4, 4));
        board.setPiece(4, 4, rook);
        Pawn opponentPawn = new Pawn("black", board.getSquare(2, 4));
        board.setPiece(2, 4, opponentPawn);
        Pawn ownPawn = new Pawn("white", board.getSquare(4, 2));
        board.setPiece(4, 2, ownPawn);

        List<Square> moves = getPossibleMoves(board, board.parseSquare("e4"));

        assertEquals(Set.of("e5", "e6", "e3", "e2", "e1", "d4", "f4", "g4", "h4"),
                squareNames(moves));
        assertEquals(9, moves.size());
        assertSame(rook, board.parseSquare("e4").getPiece());
        assertSame(board.parseSquare("e4"), rook.getPosition());
        assertSame(opponentPawn, board.parseSquare("e6").getPiece());
        assertSame(ownPawn, board.parseSquare("c4").getPiece());
    }

    @Test
    void listsMovesForAnOpposingPieceAsWell() {
        Board board = new Board();
        board.initialize();
        Piece selectedPiece = board.parseSquare("b8").getPiece();

        List<Square> moves = getPossibleMoves(board, board.parseSquare("b8"));

        assertEquals(Set.of("a6", "c6"), squareNames(moves));
        assertSame(selectedPiece, board.parseSquare("b8").getPiece());
        assertSame(board.parseSquare("b8"), selectedPiece.getPosition());
    }

    @Test
    void excludesMovesThatWouldLeaveTheSelectedPiecesKingInCheck() {
        Board board = new Board();
        board.setPiece(7, 4, new King("white", board.getSquare(7, 4)));
        board.setPiece(6, 4, new Rook("white", board.getSquare(6, 4)));
        board.setPiece(0, 4, new Rook("black", board.getSquare(0, 4)));
        board.setPiece(0, 0, new King("black", board.getSquare(0, 0)));

        List<Square> moves = getPossibleMoves(board, board.parseSquare("e2"));

        assertEquals(Set.of("e3", "e4", "e5", "e6", "e7", "e8"), squareNames(moves));
    }

    @Test
    void returnsNoMovesForAnEmptySelectedSquare() {
        Board board = new Board();
        board.initialize();

        assertTrue(getPossibleMoves(board, board.parseSquare("e4")).isEmpty());
    }

    private List<Square> getPossibleMoves(Board board, Square selectedSquare) {
        Method method;
        try {
            method = Board.class.getMethod("getPossibleMoves", Square.class);
        } catch (NoSuchMethodException exception) {
            throw new AssertionError(
                    "Board.getPossibleMoves(Square) must be implemented", exception);
        }

        Object result;
        try {
            result = method.invoke(board, selectedSquare);
        } catch (IllegalAccessException | InvocationTargetException exception) {
            throw new AssertionError("Could not retrieve possible moves", exception);
        }

        assertTrue(result instanceof List, "Possible moves must be returned as a List.");
        List<?> returnedMoves = (List<?>) result;
        List<Square> moves = new ArrayList<>(returnedMoves.size());
        for (Object move : returnedMoves) {
            moves.add(assertInstanceOf(Square.class, move));
        }
        return moves;
    }

    private Set<String> squareNames(List<Square> moves) {
        return moves.stream().map(Square::toString).collect(Collectors.toSet());
    }
}
