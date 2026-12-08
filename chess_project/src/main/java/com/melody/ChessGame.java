package com.melody;

/**
 * Controls the game, including determining players, calling turns, parsing the board state, and game conditions/completion.
 */
public class ChessGame {
    private final Board board;
    private final Player player1;
    private final Player player2;
    private Player currentPlayer;
    private boolean practiceMode;

    /** Creates a human player (playing white pieces) and CPU player (playing black pieces). */
    public ChessGame() {
        this(new HumanPlayer("white"), new CpuPlayer("black"));
    }

    /**
     * Creates a game with the specified players.
     *
     * @param player1 first player
     * @param player2 second player
     */
    public ChessGame(Player player1, Player player2) {
        board = new Board();
        this.player1 = player1;
        this.player2 = player2;
        currentPlayer = player1;
    }

    /**
     * Starts a chess game.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        ChessGame game = new ChessGame();
        game.startGame();
    }

    /** Initializes and runs the game loop until it ends. */
    public void startGame() {
        if (!practiceMode) {
            board.initialize();
        }
        printBoard();
        while (!checkGameOver()) {
            System.out.println("\n" + currentPlayer.getColor() + "'s turn");
            currentPlayer.makeMove(board);
            printBoard();
            switchTurn();
        }
    }

    /**
     * Enables or disables practice mode.
     *
     * @param enabled {@code true} to preserve a custom board position when the game starts
     */
    public void setPracticeMode(boolean enabled) {
        practiceMode = enabled;
    }

    /** Passes the turn to the other player. */
    public void switchTurn() {
        currentPlayer = currentPlayer == player1 ? player2 : player1;
    }

    /**
     * Checks for checkmate or stalemate and reports the result.
     *
     * @return {@code true} when the game is over
     */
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

    /**
     * Attempts to move a piece between squares.
     *
     * @param from origin square
     * @param to destination square
     * @return {@code true} when the move succeeds
     */
    public boolean handleMove(Square from, Square to) {
        return board.movePiece(from, to);
    }

    /**
     * Attempts to move a piece and use the selected promotion type if needed.
     *
     * @param from origin square
     * @param to destination square
     * @param promotionChoice selected promotion type
     * @return {@code true} when the move succeeds
     */
    public boolean handleMove(Square from, Square to, PieceType promotionChoice) {
        return board.movePiece(from, to, promotionChoice);
    }

    /**
     * Reverts the most recent move.
     *
     * @return {@code true} when a move was reverted
     */
    public boolean undoMove() {
        return board.undoMove();
    }

    /**
     * Gets the game's board.
     *
     * @return the game's board
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Gets the player whose turn is active.
     *
     * @return the current player
     */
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
