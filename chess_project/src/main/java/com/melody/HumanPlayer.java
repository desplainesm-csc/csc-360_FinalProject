package com.melody;

import java.util.Locale;
import java.util.Scanner;

/**
 * A player whose moves are read from console input.
 */
public class HumanPlayer extends Player {
    private final Scanner scanner;

    /**
     * Creates a human player using standard input.
     *
     * @param color player color
     */
    public HumanPlayer(String color) {
        this(color, new Scanner(System.in));
    }

    /**
     * Creates a human player using the supplied input scanner.
     *
     * @param color player color
     * @param scanner source for algebraic move commands
     */
    public HumanPlayer(String color, Scanner scanner) {
        super(color);
        this.scanner = scanner;
    }

    /**
     * Reads and applies one move from standard input.
     *
     * @param board board on which to move
     */
    @Override
    public void makeMove(Board board) {
        System.out.print(color + " move (for example: e2 e4 or a7 a8 knight; "
                + "promotion choices: queen, rook, bishop, knight): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String line = scanner.nextLine().trim();
        String[] parts = line.split("\\s+");
        if (parts.length != 2 && parts.length != 3) {
            System.out.println("Invalid move format.");
            return;
        }
        Square from = board.parseSquare(parts[0]);
        Square to = board.parseSquare(parts[1]);
        if (from == null || to == null) {
            System.out.println("Invalid square.");
            return;
        }
        PieceType promotionChoice = null;
        if (parts.length == 3) {
            try {
                promotionChoice = PieceType.valueOf(parts[2].toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException exception) {
                System.out.println("Invalid promotion piece.");
                return;
            }
        }

        boolean moved = parts.length == 3
                ? board.movePiece(from, to, promotionChoice)
                : board.movePiece(from, to);
        if (!moved) {
            if (parts.length == 2 && board.isPromotionMove(from, to)) {
                System.out.println("Choose queen, rook, bishop, or knight to promote.");
            } else {
                System.out.println("Move is not allowed.");
            }
        }
    }
}
