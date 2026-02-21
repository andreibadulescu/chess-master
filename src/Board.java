import java.util.TreeSet;

public class Board {
    private TreeSet<ChessPair<Position, Piece>> chessPieces;

    public Board() {
        chessPieces = new TreeSet<>();
    }

    public void initialize() {
        chessPieces = new TreeSet<>();

        // Adding Kings
        PieceFactory factory = new KingFactory();
        chessPieces.add(factory.createPair(1, 'D', Colors.WHITE));
        chessPieces.add(factory.createPair(8, 'D', Colors.BLACK));

        // Adding Queens
        factory = new QueenFactory();
        chessPieces.add(factory.createPair(1, 'E', Colors.WHITE));
        chessPieces.add(factory.createPair(8, 'E', Colors.BLACK));

        // Adding Bishops
        factory = new BishopFactory();
        chessPieces.add(factory.createPair(1, 'C', Colors.WHITE));
        chessPieces.add(factory.createPair(1, 'F', Colors.WHITE));
        chessPieces.add(factory.createPair(8, 'C', Colors.BLACK));
        chessPieces.add(factory.createPair(8, 'F', Colors.BLACK));

        // Adding Knights
        factory = new KnightFactory();
        chessPieces.add(factory.createPair(1, 'B', Colors.WHITE));
        chessPieces.add(factory.createPair(1, 'G', Colors.WHITE));
        chessPieces.add(factory.createPair(8, 'B', Colors.BLACK));
        chessPieces.add(factory.createPair(8, 'G', Colors.BLACK));

        // Adding Rooks
        factory = new RookFactory();
        chessPieces.add(factory.createPair(1, 'A', Colors.WHITE));
        chessPieces.add(factory.createPair(1, 'H', Colors.WHITE));
        chessPieces.add(factory.createPair(8, 'A', Colors.BLACK));
        chessPieces.add(factory.createPair(8, 'H', Colors.BLACK));

        // Adding Pawns
        factory = new PawnFactory();
        for (char col = 'A'; col <= 'H'; col++) {
            chessPieces.add(factory.createPair(2, col, Colors.WHITE));
            chessPieces.add(factory.createPair(7, col, Colors.BLACK));
        }
    }

    public Piece movePiece(Position from, Position to) throws InvalidMoveException {
        if (!isValidMove(from, to)) {
            throw new InvalidMoveException("\033[31mMove is not permitted. Try again.\033[0m");
        }

        Piece eliminatedPiece = removePieceAt(to);
        Piece movedPiece = getPieceAt(from);
        movedPiece.setPosition(to);
        removePieceAt(from);
        chessPieces.add(new ChessPair<>(to, movedPiece));

        return eliminatedPiece;
    }

    public Piece getPieceAt(Position position) {
        for (ChessPair<Position, Piece> pair : chessPieces) {
            if (pair.getKey().equals(position)) {
                return pair.getValue();
            }
        }

        return null;
    }

    public boolean replacePieceAt(Position position, Piece newPiece) {
        for (ChessPair<Position, Piece> pair : chessPieces) {
            if (pair.getKey().equals(position)) {
                pair.setValue(newPiece);
                return true;
            }
        }

        return false;
    }

    public Piece removePieceAt(Position position) {
        for (ChessPair<Position, Piece> pair : chessPieces) {
            if (pair.getKey().equals(position)) {
                Piece result = pair.getValue();
                chessPieces.remove(pair);
                return result;
            }
        }

        return null;
    }

    public boolean isValidMove(Position from, Position to) throws InvalidMoveException {
        Piece movedPiece = getPieceAt(from);
        Piece adversaryPiece = getPieceAt(to);

        // No Chess piece in that position
        if (movedPiece == null) {
            throw new InvalidMoveException("\033[31mThe source position does not contain a piece! Try again.\033[0m");
        }

        // Assures that the adversary is struck
        if (adversaryPiece != null) {
            if (adversaryPiece.getColor() == movedPiece.getColor()) {
                throw new InvalidMoveException("\033[31mYou struck a friendly piece! Try again.\033[0m");
            }
        }

        if (movedPiece.type() == 'K') {
            if (!movedPiece.checkForCheck(this, to)) {
                throw new InvalidMoveException("\033[31mPosition will place king in check! Try again.\033[0m");
            }
        }

        return movedPiece.getPossibleMoves(this).contains(to);
    }

    public TreeSet<ChessPair<Position, Piece>> getChessPieces() {
        return chessPieces;
    }

    public void setChessPieces(TreeSet<ChessPair<Position, Piece>> chessPieces) {
        this.chessPieces = chessPieces;
    }

    public TreeSet<ChessPair<Position, Piece>> filterChessPiecesByColor(Colors color) {
        TreeSet<ChessPair<Position, Piece>> result = new TreeSet<>();

        for (ChessPair<Position, Piece> pair : chessPieces) {
            if (pair.getValue().getColor() == color) {
                result.add(pair);
            }
        }

        return result;
    }
}
