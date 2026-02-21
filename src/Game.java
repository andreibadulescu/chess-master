import javax.swing.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

public class Game {
    private int id;
    boolean gameHasEnded = false;
    final private boolean computerPlaysAutomatically;
    final private Random automaticPlayRandomiser;
    final private Board board;
    final private ArrayList<Player> playerList;
    final private ArrayList<Move> moveHistory;
    int playerId;

    public Game(int id, String alias, Colors chosenColor, boolean computerPlaysAutomatically) {
        this(id, alias, chosenColor, Colors.WHITE, computerPlaysAutomatically, null, null, null, null);
    }

    public Game(int id, String alias, String chosenColor, Colors currentColor, Player a, Player b, TreeSet<ChessPair<Position, Piece>> treeSet, ArrayList<Move> moveList) {
        Colors humanColor;

        if (chosenColor.equalsIgnoreCase("WHITE")) {
            humanColor = Colors.WHITE;
        } else {
            humanColor = Colors.BLACK;
        }

        this(id, alias, humanColor, currentColor, true, a, b, treeSet, moveList);
    }

    public Game(int id, String alias, Colors chosenColor, Colors currentColor, boolean computerPlaysAutomatically, Player a, Player b, TreeSet<ChessPair<Position, Piece>> treeSet, ArrayList<Move> moveList) {
        this.id = id;
        this.computerPlaysAutomatically = computerPlaysAutomatically;

        if (computerPlaysAutomatically) {
            automaticPlayRandomiser = new Random();
        } else {
            automaticPlayRandomiser = null;
        }

        playerList = new ArrayList<>();
        board = new Board();

        if (a == null && b == null) {
            board.initialize();

            Colors botColor = (chosenColor == Colors.WHITE ? Colors.BLACK : Colors.WHITE);
            moveHistory = new ArrayList<>();
            playerList.add(new Player(alias, chosenColor, board.filterChessPiecesByColor(chosenColor)));
            playerList.add(new Player("computer", botColor, board.filterChessPiecesByColor(botColor)));
            playerId = 0;
        } else {
            playerList.add(a);
            playerList.add(b);

            if (a.getColor() == currentColor) {
                playerId = 0;
            } else {
                playerId = 1;
            }

            board.setChessPieces(treeSet);
            a.setOwnedPieces(board.filterChessPiecesByColor(a.getColor()));
            b.setOwnedPieces(board.filterChessPiecesByColor(b.getColor()));

            ArrayList<Piece> whiteCapturedPieces = new ArrayList<>();
            ArrayList<Piece> blackCapturedPieces = new ArrayList<>();

            for (Move m : moveList) {
                if (m.getCapturedPiece() != null) {
                    Piece capturedPiece = m.getCapturedPiece();
                    if (capturedPiece.getColor() == Colors.WHITE) {
                        whiteCapturedPieces.add(capturedPiece);
                    } else {
                        blackCapturedPieces.add(capturedPiece);
                    }
                }
            }

            if (a.getColor() == Colors.WHITE) {
                b.setCapturedPieces(whiteCapturedPieces);
                a.setCapturedPieces(blackCapturedPieces);
            } else {
                b.setCapturedPieces(blackCapturedPieces);
                a.setCapturedPieces(whiteCapturedPieces);
            }

            moveHistory = moveList;
        }
    }

    public Piece positionInputCheck(String positionCode) throws InvalidMoveException {
        Position newPosition = new Position(positionCode);
        if (!newPosition.checkIfInBounds()) {
            throw new InvalidMoveException("\n\033[31mPosition out of bounds. Try again.\033[0m");
        }

        Piece chosenPiece = board.getPieceAt(newPosition);
        if (chosenPiece == null) {
            throw new InvalidMoveException("\n\033[31mPosition with no piece chosen. Try again.\033[0m");
        }

        if (chosenPiece.getColor() != playerList.get(playerId).getColor()) {
            throw new InvalidMoveException("\n\033[31mAdversary piece chosen. Try again.\033[0m");
        }

        return chosenPiece;
    }

    public Position positionDestinationCheck(String positionCode, Piece chosenPiece) throws InvalidMoveException {
        Position newPosition = new Position(positionCode);
        if (!newPosition.checkIfInBounds()) {
            throw new InvalidMoveException("\n\033[31mPosition out of bounds. Try again.\033[0m");
        }

        Piece struckPiece = board.getPieceAt(newPosition);
        if (struckPiece != null && struckPiece.getColor() == chosenPiece.getColor()) {
            throw new InvalidMoveException("\n\033[31mFriendly piece is struck. Try again.\033[0m");
        }

        return newPosition;
    }

    public boolean checkForStalemate() {
        int moves = moveHistory.size();
        if (moves < 5) {
            return false;
        }

        Position pos1 = moveHistory.get(moves - 2).getFrom();
        Position pos2 = moveHistory.get(moves - 2).getTo();
        boolean check = true;

        for (int moveIndex = moves - 3; moveIndex >= moves - 5; moveIndex -= 2) {
            if (moveHistory.get(moveIndex).getFrom().equals(pos2) && moveHistory.get(moveIndex).getTo().equals(pos1)) {
                pos1 = moveHistory.get(moves - 2).getTo();
                pos2 = moveHistory.get(moves - 2).getFrom();
            } else {
                check = false;
            }
        }

        return check;
    }

    public void start() {
        // Handoff complete, run game

        while (true) {
            // Automatic play
            if (playerId == 1 && computerPlaysAutomatically) {
                if (checkForStalemate()) {
                    gameHasEnded = true;
                    playerList.get(playerId).modifyPoints(new ForfeitScoreStrategy().getPoints(null));
                    playerList.get(1 - playerId).modifyPoints(new DrawScoreStrategy().getPoints(null));
                    return;
                }

                List<ChessPair<Position, Piece>> list = playerList.get(playerId).getOwnedPieces();
                int listSize = list.size();
                ChessPair<Position, Piece> randomPair;
                Position randomPosition;

                while (true) {
                    try {
                        randomPair = list.get(automaticPlayRandomiser.nextInt(listSize));
                        List<Position> availablePositions = randomPair.getValue().getPossibleMoves(board);
                        int positionCount = availablePositions.size();

                        if (positionCount != 0) {
                            randomPosition = availablePositions.get(automaticPlayRandomiser.nextInt(positionCount));
                        } else {
                            continue;
                        }

                        addMove(randomPair.getValue().getPosition(), randomPosition);
                        break;
                    } catch (InvalidMoveException _) {

                    }
                }


                switchPlayer();
            }

            /* Manual play */
            // Printing board
            System.out.println("\n\n\n\n\n\n\n\n\n");
            System.out.println("  -----------------------------------");

            for (int row = 8; row > 0; row--) {
                System.out.print(row + " | ");

                for (int column = 1; column < 9; column++) {
                    Piece currentPiece = board.getPieceAt(new Position(row, column));
                    if (currentPiece == null) {
                        System.out.print("...");
                    } else {
                        System.out.print(currentPiece.type() + "-" + currentPiece.colorChar());
                    }
                    System.out.print(" ");
                }

                System.out.println("|");
            }

            System.out.println("  -----------------------------------\n   | A | B | C | D | E | F | G | H |\n");
            System.out.println("Current player: " + playerList.get(playerId).getName() + " (" + playerList.get(playerId).getColor().name() + ")");
            BufferedReader stdinReader = new BufferedReader(new InputStreamReader(System.in));

            if (!checkForCheckMate()) {
                if (!gameHasEnded) {
                    System.out.println("You are in check!");
                } else {
                    System.out.println("YOU LOST!");
                    playerList.get(playerId).modifyPoints(new LoseScoreStrategy().getPoints(null));
                    playerList.get(1 - playerId).modifyPoints(new WinScoreStrategy().getPoints(null));
                    System.out.println("Press enter to exit to main menu...");

                    try {
                        stdinReader.readLine();
                    } catch(IOException _) { }
                    return;
                }
            }

            // Listing options
            try {
                while (true) {
                    System.out.println("Enter the position code of a piece (i.e. \"A1\") to view available positions,");
                    System.out.println("source and destination codes to move a piece (i. e. \"A1-A2\"),");
                    System.out.println("\"SAVE\" to save and exit or \"FF\" to forfeit the match.");
                    System.out.print("Input: ");
                    String positionCode = stdinReader.readLine();

                    try {
                        // Exit to main menu
                        if (positionCode.equals("SAVE")) {
                            return;
                        }

                        // Forfeit
                        if (positionCode.equals("FF")) {
                            gameHasEnded = true;
                            playerList.get(playerId).modifyPoints(new ForfeitScoreStrategy().getPoints(null));
                            playerList.get(1 - playerId).modifyPoints(new DrawScoreStrategy().getPoints(null));
                            return;
                        }

                        // Input check
                        if (positionCode.length() == 2) {
                            Piece chosenPiece = positionInputCheck(positionCode);
                            List<Position> availablePositions = chosenPiece.getPossibleMoves(board);
                            for (Position pos : availablePositions) { System.out.print(pos.toString() + " "); }
                            System.out.println();
                        } else if (positionCode.length() == 5 && positionCode.charAt(2) == '-') {
                            Piece movedPiece = positionInputCheck(positionCode.substring(0,2));
                            Position destination = positionDestinationCheck(positionCode.substring(3, 5), movedPiece);
                            addMove(movedPiece.getPosition(), destination);
                            switchPlayer();
                            break;
                        } else {
                            throw new InvalidCommandException("\n\033[31mInvalid entry. Try again.\033[0m");
                        }
                    } catch (InvalidMoveException | InvalidCommandException e) {
                        System.out.println(e.getMessage());
                    }
                }
            } catch (IOException e) {
                System.err.println("ERROR: Cannot read from standard input. Error description: " + e.getMessage() + " If the error persists, restart the application.");
                System.err.println("Your game will be saved and the program will exit to the main menu.");
                return;
            }
        }
    }

    public void resume() {
        if (!gameHasEnded) {
            start();
        }
    }

    public void switchPlayer() {
        playerId = 1 - playerId;
    }

    public int checkGameStatus() {
        if (!checkForCheckMate()) {
            if (!gameHasEnded) {
                // in check
                return 1;
            } else {
                // lost game
                playerList.get(playerId).modifyPoints(new LoseScoreStrategy().getPoints(null));
                playerList.get(1 - playerId).modifyPoints(new WinScoreStrategy().getPoints(null));
                return 2;
            }
        } else {
            return 0;
        }
    }

    public boolean checkForCheckMate() {
        Player currentPlayer = playerList.get(playerId);
        for (ChessPair<Position, Piece> pair : board.getChessPieces()) {
            if (pair.getValue().type() == 'K' && pair.getValue().getColor() == currentPlayer.getColor()) {
                return pair.getValue().checkForCheck(board, pair.getKey());
            }
        }

        gameHasEnded = true;
        return false;
    }

    public void addMove(Position from, Position to) throws InvalidMoveException {
        Player currentPlayer = playerList.get(playerId);
        Piece capturedPiece = currentPlayer.makeMove(from, to, board);
        moveHistory.add(new Move(currentPlayer.getColor(), from, to, capturedPiece));

        if (capturedPiece != null) {
            playerList.get(1 - playerId).removeOwnedPiece(capturedPiece);
        }

        Piece movedPiece = board.getPieceAt(to);

        if (movedPiece.type() == 'P' && (to.getRow() == 1 || to.getRow() == 8)) {
            BufferedReader stdinReader = new BufferedReader(new InputStreamReader(System.in));

            try {
                while (true) {
                    System.out.print("Your pawn must be changed with another piece! The available options are");
                    System.out.print("a Queen (Q), a Bishop (B), a Rook (R) or a Knight (N).\nOption:");

                    try {
                        String option = stdinReader.readLine();

                        if (option.length() != 1) {
                            throw new InvalidCommandException("\033[31mInvalid input. Try again.\033[31m");
                        }

                        PieceFactory factory = switch(option) {
                            case "Q" -> new QueenFactory();
                            case "B" -> new BishopFactory();
                            case "R" -> new RookFactory();
                            case "N" -> new KnightFactory();
                            default -> null;
                        };

                        if (factory == null)
                            throw new InvalidCommandException("\033[31mInvalid input. Try again.\033[31m");

                        Piece newPiece = factory.createPiece(to.getRow(), to.getColumnChar(),movedPiece.getColor());
                        board.replacePieceAt(to, newPiece);
                        currentPlayer.changeOwnedPiece(newPiece);
                    } catch (InvalidCommandException e) {
                        System.out.println(e.getMessage());
                    }
                }

            } catch (IOException e) {
                System.err.println("ERROR: Cannot read from standard input. Error description: " + e.getMessage() + " If the error persists, restart the application.");
                System.err.println("Because your option cannot be read, the pawn will be for a Queen.");
                Queen newPiece = new Queen(movedPiece.getColor(), to);
                board.replacePieceAt(to, newPiece);
                currentPlayer.changeOwnedPiece(newPiece);
            }
        }
    }

    public int getPointsResult() {
        return playerList.getFirst().getPoints();
    }

    public ArrayList<Move> getMoves() {
        return moveHistory;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public boolean hasEnded() {
        return gameHasEnded;
    }

    public ArrayList<Player> getPlayerList() {
        return playerList;
    }

    public Board getBoard() {
        return board;
    }

    public Colors getCurrentPlayerColor() {
        return playerList.get(playerId).getColor();
    }

    public void makeAutomaticMove() {
        if (checkForStalemate()) {
            gameHasEnded = true;
            playerList.get(playerId).modifyPoints(new ForfeitScoreStrategy().getPoints(null));
            playerList.get(1 - playerId).modifyPoints(new DrawScoreStrategy().getPoints(null));
        }

        List<ChessPair<Position, Piece>> list = playerList.get(playerId).getOwnedPieces();
        int listSize = list.size();
        ChessPair<Position, Piece> randomPair;
        Position randomPosition;

        while (true) {
            try {
                randomPair = list.get(automaticPlayRandomiser.nextInt(listSize));
                List<Position> availablePositions = randomPair.getValue().getPossibleMoves(board);
                int positionCount = availablePositions.size();

                if (positionCount != 0) {
                    randomPosition = availablePositions.get(automaticPlayRandomiser.nextInt(positionCount));
                } else {
                    continue;
                }

                addMove(randomPair.getValue().getPosition(), randomPosition);
                break;
            } catch (InvalidMoveException _) {

            }
        }

        switchPlayer();
    }

    public String toString() {
        int playerPoints = 0;
        int conqueredPieces = 0;

        for (Player player : playerList) {
            if (player.getName() != "computer") {
                playerPoints = player.getPoints();
                conqueredPieces = player.getCapturedPieces().size();
            }
        }

        return "Game with " + playerPoints + " player points and " + conqueredPieces + " conquered pieces (ID: " + getId() + ")";
    }
}
