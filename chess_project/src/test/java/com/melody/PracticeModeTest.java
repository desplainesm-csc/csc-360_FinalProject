package com.melody;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;

class PracticeModeTest {
    @Test
    void practiceModeKeepsTheCustomPositionWhenTheMatchStarts() {
        Piece whiteKing = new King("white", new Square(7, 7));
        Piece blackKing = new King("black", new Square(0, 7));
        Piece whiteRook = new Rook("white", new Square(4, 4));
        Player white = new Player("white") {
            @Override
            public void makeMove(Board board) {
                assertSame(whiteKing, board.parseSquare("h1").getPiece());
                assertSame(blackKing, board.parseSquare("h8").getPiece());
                assertSame(whiteRook, board.parseSquare("e4").getPiece());
                setBlackCheckmate(board);
            }
        };
        Player black = new Player("black") {
            @Override
            public void makeMove(Board board) {
                fail("The checkmated player should not be asked to move.");
            }
        };
        ChessGame game = new ChessGame(white, black);
        Board board = game.getBoard();
        board.setPiece(7, 7, whiteKing);
        board.setPiece(0, 7, blackKing);
        board.setPiece(4, 4, whiteRook);

        setPracticeMode(game, true);
        game.startGame();
    }

    @Test
    void disablingPracticeModeRestoresTheStandardStartingPosition() {
        Player white = new Player("white") {
            @Override
            public void makeMove(Board board) {
                assertInstanceOf(Pawn.class, board.parseSquare("e2").getPiece());
                assertNull(board.parseSquare("e4").getPiece());
                setBlackCheckmate(board);
            }
        };
        Player black = new Player("black") {
            @Override
            public void makeMove(Board board) {
                fail("The checkmated player should not be asked to move.");
            }
        };
        ChessGame game = new ChessGame(white, black);
        game.getBoard().setPiece(7, 7, new King("white", game.getBoard().getSquare(7, 7)));
        game.getBoard().setPiece(0, 7, new King("black", game.getBoard().getSquare(0, 7)));
        game.getBoard().setPiece(4, 4, new Rook("white", game.getBoard().getSquare(4, 4)));

        setPracticeMode(game, true);
        setPracticeMode(game, false);
        game.startGame();
    }

    private void setPracticeMode(ChessGame game, boolean enabled) {
        Method setter;
        try {
            setter = ChessGame.class.getMethod("setPracticeMode", boolean.class);
        } catch (NoSuchMethodException exception) {
            throw new AssertionError(
                    "ChessGame.setPracticeMode(boolean) must be implemented", exception);
        }

        try {
            setter.invoke(game, enabled);
        } catch (IllegalAccessException | InvocationTargetException exception) {
            throw new AssertionError("Could not change practice mode", exception);
        }
    }

    private void setBlackCheckmate(Board board) {
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                board.setPiece(row, column, null);
            }
        }
        board.setPiece(0, 0, new King("black", board.getSquare(0, 0)));
        board.setPiece(1, 1, new Queen("white", board.getSquare(1, 1)));
        board.setPiece(2, 2, new King("white", board.getSquare(2, 2)));
    }
}
