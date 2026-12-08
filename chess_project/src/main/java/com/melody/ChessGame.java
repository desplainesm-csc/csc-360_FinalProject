package com.melody;

public class ChessGame {
    private final Board board;
    private final Player player1;
    private final Player player2;
    private Player currentPlayer;

    public ChessGame() {
        this(new HumanPlayer("white"), new CpuPlayer("black"));
    }

    public ChessGame(Player player1, Player player2) {
        board = new Board();
        this.player1 = player1;
        this.player2 = player2;
        currentPlayer = player1;
    }

    public static void main(String[] args) {
        ChessGame game = new ChessGame();
        game.startGame();
    }

    public void startGame() {
        board.initialize();
        printBoard();
        while (!checkGameOver()) {
            System.out.println("\n" + currentPlayer.getColor() + "'s turn");
            currentPlayer.makeMove(board);
            printBoard();
            switchTurn();
        }
    }

    public void switchTurn() {
        currentPlayer = currentPlayer == player1 ? player2 : player1;
    }

    public boolean checkGameOver() {
        String color = currentPlayer.getColor();
        if (board.isCheckmate(color)) {
            System.out.println("Checkmate! " + (currentPlayer == player1 ? player2.getColor() : player1.getColor()) + " wins.");
            return true;
        }
        if (board.isStalemate(color)) {
            System.out.println("Stalemate! The game is a draw.");
            return true;
        }
        return false;
    }

    public boolean handleMove(Square from, Square to) {
        return board.movePiece(from, to);
    }

    public Board getBoard() {
        return board;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    private void printBoard() {
        System.out.println("  a b c d e f g h");
        for (int row = 0; row < 8; row++) {
            System.out.print((8 - row) + " ");
            for (int column = 0; column < 8; column++) {
                Piece piece = board.getSquare(row, column).getPiece();
                System.out.print((piece == null ? '.' : pieceSymbol(piece)) + " ");
            }
            System.out.println((8 - row));
        }
        System.out.println("  a b c d e f g h");
    }

    private char pieceSymbol(Piece piece) {
        char symbol;
        if (piece instanceof King) {
            symbol = 'k';
        } else if (piece instanceof Queen) {
            symbol = 'q';
        } else if (piece instanceof Bishop) {
            symbol = 'b';
        } else if (piece instanceof Knight) {
            symbol = 'n';
        } else if (piece instanceof Rook) {
            symbol = 'r';
        } else {
            symbol = 'p';
        }
        return piece.getColor().equalsIgnoreCase("white")
                ? Character.toUpperCase(symbol)
                : symbol;
    }
}
