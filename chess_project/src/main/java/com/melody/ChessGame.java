package com.melody;

/**
 * Coordinates a chess game by managing its board, players, turns, and game-ending conditions.
 */
public class ChessGame {
    private final Board board;
    private final Player player1;
    private final Player player2;
    private Player currentPlayer;
    private boolean practiceMode;

    /**
     * Creates a game with a human player as white and a CPU player as black.
     * The human player takes the first turn.
     */
    public ChessGame() {
        this(new HumanPlayer("white"), new CpuPlayer("black"));
    }

    /**
     * Creates a game with the specified players and an empty board.
     * The first player takes the first turn.
     *
     * @param player1 first player, who moves first
     * @param player2 second player
     */
    public ChessGame(Player player1, Player player2) {
        board = new Board();
        this.player1 = player1;
        this.player2 = player2;
        currentPlayer = player1;
    }

    /**
     * Creates a default game and runs it until checkmate or stalemate.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        ChessGame game = new ChessGame();
        game.startGame();
    }

    /**
     * Runs the game loop until the current player is checkmated or stalemated.
     * Initializes the board first unless practice mode is enabled, and delegates
     * each turn to the current player.
     */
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
     * Enables or disables practice mode. When enabled, {@link #startGame()}
     * preserves the current board position instead of resetting it.
     *
     * @param enabled {@code true} to preserve a custom board position when the game starts
     */
    public void setPracticeMode(boolean enabled) {
        practiceMode = enabled;
    }

    /** Changes the current player to the other configured player. */
    public void switchTurn() {
        currentPlayer = currentPlayer == player1 ? player2 : player1;
    }

    /**
     * Checks whether the current player is checkmated or stalemated and prints
     * the corresponding result when the game has ended.
     *
     * @return {@code true} if the current position is checkmate or stalemate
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
     * Attempts to move a piece on the board without changing the current player.
     * A pawn promotion must be submitted with an explicit promotion choice using
     * {@link #handleMove(Square, Square, PieceType)}.
     *
     * @param from square containing the piece to move
     * @param to destination square
     * @return {@code true} if the move is legal and was applied
     */
    public boolean handleMove(Square from, Square to) {
        return board.movePiece(from, to);
    }

    /**
     * Attempts to move a piece without changing the current player. The promotion
     * choice must be supplied exactly when the move promotes a pawn.
     *
     * @param from square containing the piece to move
     * @param to destination square
     * @param promotionChoice piece type to use for a promoting pawn move, or
     *                        {@code null} when the move is not a promotion
     * @return {@code true} if the move is legal and was applied
     */
    public boolean handleMove(Square from, Square to, PieceType promotionChoice) {
        return board.movePiece(from, to, promotionChoice);
    }

    /**
     * Reverts the most recent board move without changing the current player.
     *
     * @return {@code true} if a move was available to undo
     */
    public boolean undoMove() {
        return board.undoMove();
    }

    /**
     * Returns the game's board, which callers may inspect or modify.
     *
     * @return the board associated with this game
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Returns the player whose turn is currently active.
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
