package com.melody;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

class PlayerAndGameTest {
    @Test
    void humanPlayerAppliesValidMoveAndIgnoresInvalidInput() {
        Board board = new Board();
        board.initialize();
        new HumanPlayer("white", new Scanner("e2 e4\n")).makeMove(board);
        assertInstanceOf(Pawn.class, board.parseSquare("e4").getPiece());
        assertNull(board.parseSquare("e2").getPiece());

        board.initialize();
        new HumanPlayer("white", new Scanner("bad input extra\n")).makeMove(board);
        assertInstanceOf(Pawn.class, board.parseSquare("e2").getPiece());
        new HumanPlayer("white", new Scanner("z2 z4\n")).makeMove(board);
        assertInstanceOf(Pawn.class, board.parseSquare("e2").getPiece());
        new HumanPlayer("white", new Scanner("e2 e3\n")).makeMove(board);
        assertInstanceOf(Pawn.class, board.parseSquare("e3").getPiece());
        assertNull(board.parseSquare("e2").getPiece());
        new HumanPlayer("white", new Scanner("")).makeMove(board);
    }

    @Test
    void cpuMakesALegalMoveAndLeavesKingsSafe() {
        Board board = new Board();
        board.initialize();
        Piece[][] startingPosition = new Piece[8][8];
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                startingPosition[row][column] = board.getSquare(row, column).getPiece();
            }
        }
        CpuPlayer cpu = new CpuPlayer("white", new Random(7));
        cpu.makeMove(board);

        int whitePieces = 0;
        for (Piece[] row : board.getGrid()) {
            for (Piece piece : row) {
                if (piece != null && piece.getColor().equals("white")) {
                    whitePieces++;
                }
            }
        }
        assertEquals(16, whitePieces);
        assertFalse(board.isCheck("white"));
        assertFalse(board.isCheckmate("black"));
        assertTrue(board.undoMove());
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                assertSame(startingPosition[row][column], board.getSquare(row, column).getPiece());
            }
        }
    }

    @Test
    void blackCpuCanMakeALegalMoveFromTheStartingPosition() {
        Board board = new Board();
        board.initialize();

        new CpuPlayer("black", new Random(11)).makeMove(board);

        int blackPieces = 0;
        for (Piece[] row : board.getGrid()) {
            for (Piece piece : row) {
                if (piece != null && piece.getColor().equals("black")) {
                    blackPieces++;
                }
            }
        }
        assertEquals(16, blackPieces);
        assertFalse(board.isCheck("black"));
    }

    @Test
    void cpuPrioritizesAnAvailableCheckmate() {
        Board board = new Board();
        board.setPiece(0, 0, new King("black", board.getSquare(0, 0)));
        board.setPiece(2, 2, new King("white", board.getSquare(2, 2)));
        board.setPiece(2, 1, new Queen("white", board.getSquare(2, 1)));

        new CpuPlayer("white", new Random(1)).makeMove(board);

        assertTrue(board.isCheckmate("black"));
    }

    @Test
    void cpuValuesCapturesAndPawnPromotion() {
        Board captureBoard = new Board();
        captureBoard.setPiece(7, 7, new King("white", captureBoard.getSquare(7, 7)));
        captureBoard.setPiece(0, 0, new King("black", captureBoard.getSquare(0, 0)));
        captureBoard.setPiece(4, 3, new Rook("white", captureBoard.getSquare(4, 3)));
        captureBoard.setPiece(3, 3, new Queen("black", captureBoard.getSquare(3, 3)));

        new CpuPlayer("white", new Random(3)).makeMove(captureBoard);
        assertInstanceOf(Rook.class, captureBoard.getSquare(3, 3).getPiece());
        assertEquals("white", captureBoard.getSquare(3, 3).getPiece().getColor());

        Board promotionBoard = new Board();
        promotionBoard.setPiece(7, 6, new King("white", promotionBoard.getSquare(7, 6)));
        promotionBoard.setPiece(0, 7, new King("black", promotionBoard.getSquare(0, 7)));
        promotionBoard.setPiece(1, 0, new Pawn("white", promotionBoard.getSquare(1, 0)));

        new CpuPlayer("white", new Random(4)).makeMove(promotionBoard);
        assertInstanceOf(Queen.class, promotionBoard.getSquare(0, 0).getPiece());
    }

    @Test
    void cpuDoesNotChangeBoardWhenItHasNoLegalMove() {
        Board board = new Board();
        board.setPiece(0, 0, new King("black", board.getSquare(0, 0)));
        board.setPiece(1, 1, new Queen("white", board.getSquare(1, 1)));
        board.setPiece(2, 2, new King("white", board.getSquare(2, 2)));
        assertTrue(board.isCheckmate("black"));

        new CpuPlayer("black", new Random(2)).makeMove(board);

        assertTrue(board.isCheckmate("black"));
        assertInstanceOf(King.class, board.getSquare(0, 0).getPiece());
    }

    @Test
    void gameTracksTurnsHandlesMovesAndReportsTerminalPositions() {
        Player white = new Player("white") {
            @Override
            public void makeMove(Board board) {
            }
        };
        Player black = new Player("black") {
            @Override
            public void makeMove(Board board) {
            }
        };
        ChessGame game = new ChessGame(white, black);
        game.getBoard().initialize();

        assertSame(white, game.getCurrentPlayer());
        assertFalse(game.checkGameOver());
        assertTrue(game.handleMove(
                game.getBoard().parseSquare("e2"),
                game.getBoard().parseSquare("e4")));
        assertFalse(game.handleMove(
                game.getBoard().parseSquare("e4"),
                game.getBoard().parseSquare("e6")));
        game.switchTurn();
        assertSame(black, game.getCurrentPlayer());
        game.switchTurn();
        assertSame(white, game.getCurrentPlayer());

        clearBoard(game.getBoard());
        game.getBoard().setPiece(0, 0, new King("black", game.getBoard().getSquare(0, 0)));
        game.getBoard().setPiece(1, 1, new Queen("white", game.getBoard().getSquare(1, 1)));
        game.getBoard().setPiece(2, 2, new King("white", game.getBoard().getSquare(2, 2)));
        game.switchTurn();
        assertTrue(game.checkGameOver());
    }

    @Test
    void gameCanUndoAMoveAndPlayAnAlternative() {
        Player white = new Player("white") {
            @Override
            public void makeMove(Board board) {
            }
        };
        Player black = new Player("black") {
            @Override
            public void makeMove(Board board) {
            }
        };
        ChessGame game = new ChessGame(white, black);
        Board board = game.getBoard();
        board.initialize();

        assertTrue(game.handleMove(board.parseSquare("e2"), board.parseSquare("e4")));
        assertTrue(game.undoMove());
        assertInstanceOf(Pawn.class, board.parseSquare("e2").getPiece());
        assertNull(board.parseSquare("e4").getPiece());
        assertTrue(game.handleMove(board.parseSquare("e2"), board.parseSquare("e3")));
        assertInstanceOf(Pawn.class, board.parseSquare("e3").getPiece());
    }

    @Test
    void defaultGameCreatesWhiteHumanAndBlackCpuPlayers() {
        ChessGame game = new ChessGame();

        assertEquals("white", game.getCurrentPlayer().getColor());
        assertInstanceOf(HumanPlayer.class, game.getCurrentPlayer());
        assertNull(game.getBoard().getGrid()[1][0]);
    }

    @Test
    void startGameRunsUntilTheCurrentPlayerIsCheckmated() {
        Player white = new Player("white") {
            @Override
            public void makeMove(Board board) {
                clearBoard(board);
                board.setPiece(0, 0, new King("black", board.getSquare(0, 0)));
                board.setPiece(1, 1, new Queen("white", board.getSquare(1, 1)));
                board.setPiece(2, 2, new King("white", board.getSquare(2, 2)));
            }
        };
        Player black = new Player("black") {
            @Override
            public void makeMove(Board board) {
                fail("The checkmated player should not be asked to move.");
            }
        };
        ChessGame game = new ChessGame(white, black);
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            game.startGame();
        } finally {
            System.setOut(originalOut);
        }

        assertTrue(game.getBoard().isCheckmate("black"));
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Checkmate!"));
    }

    @Test
    void gameReportsStalemate() {
        Player white = new Player("white") {
            @Override
            public void makeMove(Board board) {
            }
        };
        Player black = new Player("black") {
            @Override
            public void makeMove(Board board) {
            }
        };
        ChessGame game = new ChessGame(white, black);
        Board board = game.getBoard();
        clearBoard(board);
        board.setPiece(0, 0, new King("black", board.getSquare(0, 0)));
        board.setPiece(2, 1, new Queen("white", board.getSquare(2, 1)));
        board.setPiece(2, 2, new King("white", board.getSquare(2, 2)));
        game.switchTurn();

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            assertTrue(game.checkGameOver());
        } finally {
            System.setOut(originalOut);
        }
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Stalemate!"));
    }

    private void clearBoard(Board board) {
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                board.setPiece(row, column, null);
            }
        }
    }
}
