package com.melody;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A computer player that evaluates and selects a move using board state.
 */
public class CpuPlayer extends Player {
    private final Random random;
    private static final int CHECKMATE_SCORE = 100000;
    private static final int CHECK_SCORE = 500;
    private static final int PROMOTION_SCORE = 800;

    /**
     * Creates a CPU player with a random tie-breaker.
     *
     * @param color player color
     */
    public CpuPlayer(String color) {
        this(color, new Random());
    }

    /**
     * Creates a CPU player with an injected random number generator.
     *
     * @param color player color
     * @param random random number generator used to break ties
     */
    public CpuPlayer(String color, Random random) {
        super(color);
        this.random = random;
    }

    /**
     * Evaluates legal moves and applies the highest-scoring move.
     *
     * @param board board on which to move
     */
    @Override
    public void makeMove(Board board) {
        List<int[]> legalMoves = findLegalMoves(board, color);
        if (legalMoves.isEmpty()) {
            return;
        }

        int bestScore = Integer.MIN_VALUE;
        List<int[]> bestMoves = new ArrayList<>();

        for (int[] move : legalMoves) {
            Square from = board.getSquare(move[0], move[1]);
            Square to = board.getSquare(move[2], move[3]);
            Piece movingPiece = from.getPiece();
            Piece capturedPiece = to.getPiece();

            board.movePieceForAnalysis(from, to);
            String opponent = oppositeColor(color);
            int score = evaluateBoard(board, color);

            if (board.isCheckmate(opponent)) {
                score += CHECKMATE_SCORE;
            } else if (board.isStalemate(opponent)) {
                score += 250;
            } else if (board.isCheck(opponent)) {
                score += CHECK_SCORE;
            }

            if (capturedPiece != null) {
                score += pieceValue(capturedPiece) * 10;
            }
            if (movingPiece instanceof Pawn
                    && (to.getRow() == 0 || to.getRow() == 7)) {
                score += PROMOTION_SCORE;
            }

            int worstReplyScore = Integer.MAX_VALUE;
            List<int[]> opponentMoves = findLegalMoves(board, opponent);
            if (opponentMoves.isEmpty()) {
                if (board.isCheckmate(opponent)) {
                    score += CHECKMATE_SCORE;
                }
            } else {
                for (int[] reply : opponentMoves) {
                    Square replyFrom = board.getSquare(reply[0], reply[1]);
                    Square replyTo = board.getSquare(reply[2], reply[3]);
                    Piece replyMovingPiece = replyFrom.getPiece();
                    Piece replyCapturedPiece = replyTo.getPiece();

                    board.movePieceForAnalysis(replyFrom, replyTo);
                    int replyScore = evaluateBoard(board, color);
                    if (board.isCheckmate(color)) {
                        replyScore -= CHECKMATE_SCORE;
                    } else if (board.isCheck(color)) {
                        replyScore -= CHECK_SCORE;
                    }

                    restoreMove(board, replyFrom, replyTo,
                            replyMovingPiece, replyCapturedPiece);
                    if (replyScore < worstReplyScore) {
                        worstReplyScore = replyScore;
                    }
                }
                score = score / 2 + worstReplyScore / 2;
            }

            restoreMove(board, from, to, movingPiece, capturedPiece);

            if (score > bestScore) {
                bestScore = score;
                bestMoves.clear();
                bestMoves.add(move);
            } else if (score == bestScore) {
                bestMoves.add(move);
            }
        }

        if (!bestMoves.isEmpty()) {
            int[] move = bestMoves.get(random.nextInt(bestMoves.size()));
            Square from = board.getSquare(move[0], move[1]);
            Square to = board.getSquare(move[2], move[3]);
            if (board.isPromotionMove(from, to)) {
                board.movePiece(from, to, PieceType.QUEEN);
            } else {
                board.movePiece(from, to);
            }
        }
    }

    private List<int[]> findLegalMoves(Board board, String moveColor) {
        List<int[]> moves = new ArrayList<>();
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Piece piece = board.getSquare(row, column).getPiece();
                if (piece != null && piece.getColor().equalsIgnoreCase(moveColor)) {
                    for (int targetRow = 0; targetRow < 8; targetRow++) {
                        for (int targetColumn = 0; targetColumn < 8; targetColumn++) {
                            Square target = board.getSquare(targetRow, targetColumn);
                            if (board.isValidMove(
                                    board.getSquare(row, column), target)) {
                                moves.add(new int[] {row, column, targetRow, targetColumn});
                            }
                        }
                    }
                }
            }
        }
        return moves;
    }

    private void restoreMove(Board board, Square from, Square to,
                             Piece movingPiece, Piece capturedPiece) {
        board.setPiece(from.getRow(), from.getColumn(), movingPiece);
        board.setPiece(to.getRow(), to.getColumn(), capturedPiece);
    }

    private int evaluateBoard(Board board, String moveColor) {
        int score = 0;
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Piece piece = board.getSquare(row, column).getPiece();
                if (piece == null) {
                    continue;
                }

                int pieceScore = pieceValue(piece);
                pieceScore += positionValue(piece, row, column);
                pieceScore += centerValue(row, column);
                if (piece.getColor().equalsIgnoreCase(moveColor)) {
                    score += pieceScore;
                } else {
                    score -= pieceScore;
                }

                if (piece.getColor().equalsIgnoreCase(moveColor)
                        && isAttacked(board, piece)) {
                    score -= pieceValue(piece) / 5;
                }
            }
        }
        return score;
    }

    private boolean isAttacked(Board board, Piece targetPiece) {
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Piece attacker = board.getSquare(row, column).getPiece();
                if (attacker != null
                        && !attacker.getColor().equalsIgnoreCase(targetPiece.getColor())
                        && attacker.isValidMove(board, targetPiece.getPosition())) {
                    return true;
                }
            }
        }
        return false;
    }

    private int pieceValue(Piece piece) {
        if (piece instanceof Queen) {
            return 900;
        }
        if (piece instanceof Rook) {
            return 500;
        }
        if (piece instanceof Bishop) {
            return 330;
        }
        if (piece instanceof Knight) {
            return 320;
        }
        if (piece instanceof Pawn) {
            return 100;
        }
        if (piece instanceof King) {
            return 20000;
        }
        return 0;
    }

    private int positionValue(Piece piece, int row, int column) {
        if (piece instanceof Pawn) {
            int advancement = piece.getColor().equalsIgnoreCase("white")
                    ? 6 - row
                    : row - 1;
            return promotionDistanceValue(piece, row)
                    + Math.max(0, advancement) * 8;
        }
        if (piece instanceof Knight || piece instanceof Bishop) {
            return centerValue(row, column) * 2;
        }
        if (piece instanceof King) {
            int edgeDistance = Math.abs(3 - row) + Math.abs(3 - column);
            return -edgeDistance * 4;
        }
        return 0;
    }

    private int promotionDistanceValue(Piece piece, int row) {
        if (!(piece instanceof Pawn)) {
            return 0;
        }
        int distance = piece.getColor().equalsIgnoreCase("white") ? row : 7 - row;
        return (7 - distance) * 20;
    }

    private int centerValue(int row, int column) {
        int distance = Math.abs(3 - row) + Math.abs(3 - column);
        return Math.max(0, 8 - distance * 2);
    }

    private String oppositeColor(String moveColor) {
        return moveColor.equalsIgnoreCase("white") ? "black" : "white";
    }
}
