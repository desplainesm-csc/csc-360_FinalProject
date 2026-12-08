package com.melody;

import java.util.Scanner;

public class HumanPlayer extends Player {
    private final Scanner scanner;

    public HumanPlayer(String color) {
        this(color, new Scanner(System.in));
    }

    public HumanPlayer(String color, Scanner scanner) {
        super(color);
        this.scanner = scanner;
    }

    @Override
    public void makeMove(Board board) {
        System.out.print(color + " move (for example: e2 e4): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String line = scanner.nextLine().trim();
        String[] parts = line.split("\\s+");
        if (parts.length != 2) {
            System.out.println("Invalid move format.");
            return;
        }
        Square from = board.parseSquare(parts[0]);
        Square to = board.parseSquare(parts[1]);
        if (from == null || to == null) {
            System.out.println("Invalid square.");
            return;
        }
        if (!board.movePiece(from, to)) {
            System.out.println("Move is not allowed.");
        }
    }
}
