package com.melody;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tooltip;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.TitledPane;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * JavaFX application for playing chess, editing practice positions, and reviewing
 * the move history.
 */
public class App extends Application {
    private final ChessGame game = new ChessGame();
    private final Button[][] squareButtons = new Button[8][8];
    private final Tooltip[][] squareTooltips = new Tooltip[8][8];
    private final Set<Square> highlightedSquares = new HashSet<>();
    private final Set<Square> opponentHighlightedSquares = new HashSet<>();
    private final ObservableList<String> moveHistory = FXCollections.observableArrayList();

    private GridPane boardGrid;
    private VBox practiceEditor;
    private TitledPane moveHistoryPane;
    private ListView<String> moveHistoryList;
    private ToggleButton practiceToggle;
    private Button startButton;
    private Button undoButton;
    private Label statusLabel;
    private Label hintLabel;
    private ComboBox<PracticePiece> pieceSelector;
    private ComboBox<String> colorSelector;
    private boolean practiceMode;
    private boolean matchStarted;
    private int committedMoves;
    private EditorAction editorAction = EditorAction.NONE;

    /** Creates the JavaFX chess application and its game state. */
    public App() {
    }

    /**
     * Initializes the chessboard and constructs the main application window,
     * including the board, toolbar, practice editor, and move-history sidebar.
     *
     * @param stage primary application window
     */
    @Override
    public void start(Stage stage) {
        game.getBoard().initialize();

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #202a35;");
        root.setTop(createToolbar());
        root.setCenter(createBoard());
        root.setRight(createSidebar());
        root.setBottom(createFooter());

        Scene scene = new Scene(root, 1050, 800);
        stage.setTitle("Chess");
        stage.setMinWidth(900);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.show();
        refreshBoard();
        updateStatus();
    }

    private HBox createToolbar() {
        Label title = new Label("CHESS");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #f2f2f2;");

        practiceToggle = new ToggleButton("Practice Mode: Off");
        practiceToggle.setOnAction(event -> {
            practiceMode = practiceToggle.isSelected();
            game.setPracticeMode(practiceMode);
            editorAction = EditorAction.NONE;
            practiceToggle.setText(practiceMode ? "Practice Mode: On" : "Practice Mode: Off");
            setPracticeEditorVisible(practiceMode);
            updateStatus();
            refreshBoard();
        });

        startButton = new Button("Start Match");
        startButton.setOnAction(event -> startMatch());

        undoButton = new Button("Undo");
        undoButton.setTooltip(new Tooltip("Undo the last turn"));
        undoButton.setDisable(true);
        undoButton.setOnAction(event -> undoTurn());

        HBox toolbar = new HBox(14, title, practiceToggle, startButton, undoButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(16, 24, 16, 24));
        toolbar.setStyle("-fx-background-color: #17212b;");
        return toolbar;
    }

    private StackPane createBoard() {
        boardGrid = new GridPane();
        boardGrid.setAlignment(Pos.CENTER);
        boardGrid.setHgap(0);
        boardGrid.setVgap(0);
        boardGrid.setStyle("-fx-border-color: #d7c6a5; -fx-border-width: 3px;");

        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Square square = game.getBoard().getSquare(row, column);
                Button cell = new Button();
                cell.setFocusTraversable(false);
                cell.setPrefSize(76, 76);
                cell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                cell.setOnMouseEntered(event -> showMovesFor(square));
                cell.setOnAction(event -> applyEditorAction(square));
                cell.setOnDragDetected(event -> beginDrag(cell, square));
                cell.setOnDragOver(event -> acceptDrop(event.getDragboard(), event));
                cell.setOnDragDropped(event -> completeDrop(square, event.getDragboard(), event));
                squareButtons[row][column] = cell;
                squareTooltips[row][column] = new Tooltip();
                cell.setTooltip(squareTooltips[row][column]);
                boardGrid.add(cell, column, row);
            }
        }

        boardGrid.setOnMouseExited(event -> {
            clearHighlights();
            hintLabel.setText("");
        });
        StackPane boardContainer = new StackPane(boardGrid);
        boardContainer.setPadding(new Insets(24));
        return boardContainer;
    }

    private VBox createPracticeEditor() {
        Label heading = new Label("Practice setup");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        colorSelector = new ComboBox<>();
        colorSelector.getItems().addAll("White", "Black");
        colorSelector.setValue("White");
        colorSelector.setMaxWidth(Double.MAX_VALUE);

        pieceSelector = new ComboBox<>();
        pieceSelector.getItems().addAll(PracticePiece.values());
        pieceSelector.setValue(PracticePiece.PAWN);
        pieceSelector.setMaxWidth(Double.MAX_VALUE);

        Button placeButton = new Button("Place selected piece");
        placeButton.setMaxWidth(Double.MAX_VALUE);
        placeButton.setOnAction(event -> {
            editorAction = EditorAction.PLACE;
            statusLabel.setText("Click a board square to place the selected piece.");
        });

        Button eraseButton = new Button("Erase piece");
        eraseButton.setMaxWidth(Double.MAX_VALUE);
        eraseButton.setOnAction(event -> {
            editorAction = EditorAction.ERASE;
            statusLabel.setText("Click a board square to remove its piece.");
        });

        Button clearButton = new Button("Clear board");
        clearButton.setMaxWidth(Double.MAX_VALUE);
        clearButton.setOnAction(event -> clearBoard());

        practiceEditor = new VBox(10,
                heading,
                new Label("Piece color"),
                colorSelector,
                new Label("Piece type"),
                pieceSelector,
                placeButton,
                eraseButton,
                clearButton);
        practiceEditor.setPadding(new Insets(24, 22, 24, 0));
        practiceEditor.setPrefWidth(200);
        setPracticeEditorVisible(false);
        return practiceEditor;
    }

    private VBox createSidebar() {
        createPracticeEditor();
        moveHistoryList = new ListView<>(moveHistory);
        moveHistoryList.setPlaceholder(new Label("Moves will appear here."));
        moveHistoryList.setPrefHeight(300);
        moveHistoryPane = new TitledPane("Move History", moveHistoryList);
        moveHistoryPane.setExpanded(false);
        moveHistoryPane.setAnimated(true);

        VBox sidebar = new VBox(12, practiceEditor, moveHistoryPane);
        sidebar.setPadding(new Insets(12, 22, 12, 0));
        sidebar.setPrefWidth(230);
        return sidebar;
    }

    private VBox createFooter() {
        statusLabel = new Label();
        statusLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #f2f2f2;");
        hintLabel = new Label();
        hintLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #c7d3dd;");

        VBox footer = new VBox(5, statusLabel, hintLabel);
        footer.setPadding(new Insets(12, 24, 16, 24));
        footer.setStyle("-fx-background-color: #17212b;");
        return footer;
    }

    private void startMatch() {
        if (matchStarted) {
            return;
        }
        moveHistory.clear();
        moveHistoryPane.setText("Move History");
        committedMoves = 0;
        matchStarted = true;
        practiceMode = false;
        game.setPracticeMode(false);
        practiceToggle.setSelected(false);
        practiceToggle.setText("Practice Mode: Off");
        practiceToggle.setDisable(true);
        startButton.setDisable(true);
        editorAction = EditorAction.NONE;
        setPracticeEditorVisible(false);
        updateStatus();
        refreshBoard();
    }

    private void applyEditorAction(Square square) {
        if (!practiceMode || matchStarted || editorAction == EditorAction.NONE) {
            return;
        }

        if (editorAction == EditorAction.ERASE) {
            game.getBoard().setPiece(square.getRow(), square.getColumn(), null);
            editorAction = EditorAction.NONE;
        } else {
            String color = colorSelector.getValue().toLowerCase(Locale.ROOT);
            Piece piece = createPiece(pieceSelector.getValue(), color, square);
            game.getBoard().setPiece(square.getRow(), square.getColumn(), piece);
            editorAction = EditorAction.NONE;
        }
        refreshBoard();
        updateStatus();
    }

    private void clearBoard() {
        if (!practiceMode || matchStarted) {
            return;
        }
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                game.getBoard().setPiece(row, column, null);
            }
        }
        editorAction = EditorAction.NONE;
        refreshBoard();
        updateStatus();
    }

    private void beginDrag(Button cell, Square square) {
        if (!canDrag(square)) {
            return;
        }
        Dragboard dragboard = cell.startDragAndDrop(TransferMode.MOVE);
        ClipboardContent content = new ClipboardContent();
        content.putString(square.toString());
        dragboard.setContent(content);
    }

    private void acceptDrop(Dragboard dragboard, javafx.scene.input.DragEvent event) {
        if (dragboard.hasString()) {
            event.acceptTransferModes(TransferMode.MOVE);
        }
        event.consume();
    }

    private void completeDrop(Square target, Dragboard dragboard,
                              javafx.scene.input.DragEvent event) {
        boolean moved = false;
        if (dragboard.hasString()) {
            Square from = game.getBoard().parseSquare(dragboard.getString());
            moved = dropPiece(from, target);
        }
        event.setDropCompleted(moved);
        event.consume();
    }

    private boolean canDrag(Square square) {
        Piece piece = square.getPiece();
        if (piece == null || editorAction != EditorAction.NONE) {
            return false;
        }
        if (practiceMode && !matchStarted) {
            return true;
        }
        return matchStarted
                && game.getCurrentPlayer() instanceof HumanPlayer
                && piece.getColor().equalsIgnoreCase(game.getCurrentPlayer().getColor());
    }

    private boolean dropPiece(Square from, Square to) {
        if (from == null || to == null || from.getPiece() == null) {
            return false;
        }
        if (from == to) {
            return true;
        }

        if (practiceMode && !matchStarted) {
            Piece piece = from.getPiece();
            game.getBoard().setPiece(from.getRow(), from.getColumn(), null);
            game.getBoard().setPiece(to.getRow(), to.getColumn(), piece);
            refreshBoard();
            updateStatus();
            return true;
        }

        if (!matchStarted || !canDrag(from)) {
            return false;
        }

        Piece movingPiece = from.getPiece();
        boolean capture = to.isOccupied();
        boolean moved;
        PieceType promotionChoice = null;
        if (game.getBoard().isPromotionMove(from, to)) {
            ChoiceDialog<PieceType> dialog = new ChoiceDialog<>(
                    PieceType.QUEEN, PieceType.values());
            dialog.setTitle("Pawn promotion");
            dialog.setHeaderText("Choose a piece for the promoted pawn");
            dialog.setContentText("Promote to:");
            Optional<PieceType> choice = dialog.showAndWait();
            if (!choice.isPresent()) {
                return false;
            }
            promotionChoice = choice.get();
            moved = game.handleMove(from, to, promotionChoice);
        } else {
            moved = game.handleMove(from, to);
        }

        if (!moved) {
            statusLabel.setText("That is not a legal move.");
            return false;
        }

        recordMove(game.getCurrentPlayer().getColor(), movingPiece, from, to,
                capture, promotionChoice);
        committedMoves++;
        game.switchTurn();
        refreshBoard();
        if (!updateStatus()) {
            makeComputerMove();
        }
        return true;
    }

    private void makeComputerMove() {
        if (!(game.getCurrentPlayer() instanceof CpuPlayer)
                || updateStatus()) {
            return;
        }

        boardGrid.setDisable(true);
        undoButton.setDisable(true);
        statusLabel.setText("Black is thinking...");
        Task<MoveRecord> computerTurn = new Task<MoveRecord>() {
            @Override
            protected MoveRecord call() {
                Piece[][] before = snapshotBoard();
                String color = game.getCurrentPlayer().getColor();
                game.getCurrentPlayer().makeMove(game.getBoard());
                return findMove(before, color);
            }
        };
        computerTurn.setOnSucceeded(event -> {
            boardGrid.setDisable(false);
            MoveRecord move = computerTurn.getValue();
            if (move != null) {
                recordMove(move.color, move.piece, move.from, move.to,
                        move.capture, move.promotion);
                committedMoves++;
                game.switchTurn();
            }
            refreshBoard();
            updateStatus();
        });
        computerTurn.setOnFailed(event -> {
            boardGrid.setDisable(false);
            statusLabel.setText("Computer move failed: "
                    + computerTurn.getException().getMessage());
            refreshBoard();
        });
        Thread thread = new Thread(computerTurn, "chess-computer-player");
        thread.setDaemon(true);
        thread.start();
    }

    private void undoTurn() {
        int moveCount = Math.min(2, committedMoves);
        for (int i = 0; i < moveCount; i++) {
            if (game.undoMove()) {
                committedMoves--;
                game.switchTurn();
                if (!moveHistory.isEmpty()) {
                    moveHistory.remove(moveHistory.size() - 1);
                }
                moveHistoryPane.setText("Move History (" + moveHistory.size() + ")");
            }
        }
        refreshBoard();
        updateStatus();
    }

    private void recordMove(String color, Piece piece, Square from, Square to,
                            boolean capture, PieceType promotion) {
        int moveNumber = (moveHistory.size() / 2) + 1;
        String turnPrefix = color.equalsIgnoreCase("white")
                ? moveNumber + ". "
                : moveNumber + "... ";
        String notation = turnPrefix
                + capitalize(color) + ": "
                + pieceName(piece) + " "
                + from + (capture ? "x" : "-") + to;
        if (promotion != null) {
            notation += "=" + capitalize(promotion.name());
        }
        moveHistory.add(notation);
        moveHistoryPane.setText("Move History (" + moveHistory.size() + ")");
        moveHistoryList.scrollTo(moveHistory.size() - 1);
    }

    private Piece[][] snapshotBoard() {
        Piece[][] snapshot = new Piece[8][8];
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                snapshot[row][column] = game.getBoard().getSquare(row, column).getPiece();
            }
        }
        return snapshot;
    }

    private MoveRecord findMove(Piece[][] before, String color) {
        Board board = game.getBoard();
        Square from = null;
        for (int row = 0; row < 8 && from == null; row++) {
            for (int column = 0; column < 8; column++) {
                if (before[row][column] != null
                        && board.getSquare(row, column).getPiece() == null) {
                    from = board.getSquare(row, column);
                    break;
                }
            }
        }
        if (from == null) {
            return null;
        }

        Piece movedPiece = before[from.getRow()][from.getColumn()];
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Piece afterPiece = board.getSquare(row, column).getPiece();
                if (afterPiece != null
                        && !afterPiece.equals(before[row][column])
                        && afterPiece.getColor().equalsIgnoreCase(color)) {
                    Square to = board.getSquare(row, column);
                    PieceType promotion = movedPiece instanceof Pawn
                            && !(afterPiece instanceof Pawn)
                            ? PieceType.valueOf(afterPiece.getClass().getSimpleName().toUpperCase())
                            : null;
                    return new MoveRecord(
                            color,
                            movedPiece,
                            from,
                            to,
                            before[row][column] != null,
                            promotion);
                }
            }
        }
        return null;
    }

    private String pieceName(Piece piece) {
        return piece.getClass().getSimpleName();
    }

    private String capitalize(String value) {
        String lower = value.toLowerCase(Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private void showMovesFor(Square square) {
        if (practiceMode && !matchStarted) {
            return;
        }
        if (!square.isOccupied()
                && (highlightedSquares.contains(square)
                || opponentHighlightedSquares.contains(square))) {
            return;
        }
        clearHighlights();
        Piece piece = square.getPiece();
        if (piece == null) {
            hintLabel.setText("");
            return;
        }

        boolean opponentPiece = !piece.getColor()
                .equalsIgnoreCase(game.getCurrentPlayer().getColor());
        List<Square> moves = game.getBoard().getPossibleMoves(square);
        if (opponentPiece) {
            opponentHighlightedSquares.addAll(moves);
        } else {
            highlightedSquares.addAll(moves);
        }
        refreshBoard();

        List<String> destinations = new ArrayList<>();
        for (Square move : moves) {
            destinations.add(move.toString());
        }
        String moveText = destinations.isEmpty()
                ? "No legal moves"
                : (opponentPiece ? "Opponent's possible moves: " : "Possible moves: ")
                + String.join(", ", destinations);
        squareTooltips[square.getRow()][square.getColumn()].setText(moveText);
        hintLabel.setText(moveText);
    }

    private void clearHighlights() {
        highlightedSquares.clear();
        opponentHighlightedSquares.clear();
        if (squareButtons[0][0] != null) {
            refreshBoard();
        }
    }

    private void refreshBoard() {
        if (squareButtons[0][0] == null) {
            return;
        }
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Square square = game.getBoard().getSquare(row, column);
                Button cell = squareButtons[row][column];
                Piece piece = square.getPiece();
                cell.setText(piece == null ? "" : pieceSymbol(piece));
                cell.setStyle(squareStyle(
                        row,
                        column,
                        highlightedSquares.contains(square),
                        opponentHighlightedSquares.contains(square)));
                squareTooltips[row][column].setText(
                        piece == null ? "" : "Hover to view legal moves");
            }
        }
        undoButton.setDisable(!matchStarted || committedMoves == 0 || boardGrid.isDisabled());
    }

    private String squareStyle(
            int row, int column, boolean possibleMove, boolean opponentPossibleMove) {
        String color = opponentPossibleMove
                ? "#d96b6b"
                : possibleMove
                ? "#9bbc72"
                : ((row + column) % 2 == 0 ? "#f0d9b5" : "#b58863");
        return "-fx-background-color: " + color + ";"
                + "-fx-font-family: 'Serif';"
                + "-fx-font-size: 42px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: "
                + (color.equals("#b58863") || opponentPossibleMove ? "#fffaf0" : "#202a35")
                + ";"
                + "-fx-background-radius: 0;"
                + "-fx-border-radius: 0;"
                + "-fx-border-color: rgba(32,42,53,0.12);"
                + "-fx-border-width: 0.5px;"
                + "-fx-cursor: hand;";
    }

    private String pieceSymbol(Piece piece) {
        boolean white = piece.getColor().equalsIgnoreCase("white");
        if (piece instanceof King) {
            return white ? "\u2654" : "\u265A";
        }
        if (piece instanceof Queen) {
            return white ? "\u2655" : "\u265B";
        }
        if (piece instanceof Rook) {
            return white ? "\u2656" : "\u265C";
        }
        if (piece instanceof Bishop) {
            return white ? "\u2657" : "\u265D";
        }
        if (piece instanceof Knight) {
            return white ? "\u2658" : "\u265E";
        }
        return white ? "\u2659" : "\u265F";
    }

    private boolean updateStatus() {
        if (practiceMode && !matchStarted) {
            statusLabel.setText("Practice mode: arrange the position, then start the match.");
            undoButton.setDisable(true);
            return false;
        }
        if (!matchStarted) {
            statusLabel.setText("Ready. Enable practice mode to edit the board before playing.");
            undoButton.setDisable(true);
            return false;
        }

        String color = game.getCurrentPlayer().getColor();
        Board board = game.getBoard();
        if (board.isCheckmate(color)) {
            String winner = color.equalsIgnoreCase("white") ? "Black" : "White";
            statusLabel.setText("Checkmate. " + winner + " wins.");
            undoButton.setDisable(committedMoves == 0);
            return true;
        }
        if (board.isStalemate(color)) {
            statusLabel.setText("Stalemate. The match is a draw.");
            undoButton.setDisable(committedMoves == 0);
            return true;
        }
        statusLabel.setText((color.equalsIgnoreCase("white") ? "White" : "Black")
                + (game.getCurrentPlayer() instanceof CpuPlayer
                ? " computer to move."
                : " to move.")
                + (board.isCheck(color) ? " Check." : ""));
        undoButton.setDisable(committedMoves == 0 || boardGrid.isDisabled());
        return false;
    }

    private void setPracticeEditorVisible(boolean visible) {
        practiceEditor.setVisible(visible);
        practiceEditor.setManaged(visible);
    }

    private Piece createPiece(PracticePiece type, String color, Square position) {
        switch (type) {
            case KING:
                return new King(color, position);
            case QUEEN:
                return new Queen(color, position);
            case ROOK:
                return new Rook(color, position);
            case BISHOP:
                return new Bishop(color, position);
            case KNIGHT:
                return new Knight(color, position);
            case PAWN:
                return new Pawn(color, position);
            default:
                throw new IllegalArgumentException("Unsupported practice piece: " + type);
        }
    }

    private enum EditorAction {
        NONE,
        PLACE,
        ERASE
    }

    private static final class MoveRecord {
        private final String color;
        private final Piece piece;
        private final Square from;
        private final Square to;
        private final boolean capture;
        private final PieceType promotion;

        private MoveRecord(String color, Piece piece, Square from, Square to,
                           boolean capture, PieceType promotion) {
            this.color = color;
            this.piece = piece;
            this.from = from;
            this.to = to;
            this.capture = capture;
            this.promotion = promotion;
        }
    }

    private enum PracticePiece {
        KING,
        QUEEN,
        ROOK,
        BISHOP,
        KNIGHT,
        PAWN;

        /** @return the piece type with its first letter capitalized */
        @Override
        public String toString() {
            String value = name().toLowerCase();
            return Character.toUpperCase(value.charAt(0)) + value.substring(1);
        }
    }

    /**
     * Starts the JavaFX runtime and launches the chess application.
     *
     * @param args command-line arguments passed to the JavaFX launcher
     */
    public static void main(String[] args) {
        launch(args);
    }
}
