import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;

public class Player {
    private String name;
    final private Colors color;
    private List<Piece> capturedPieces;
    private TreeSet<ChessPair<Position, Piece>> availablePieces;
    private int points;

    public Player(String name, Colors color, TreeSet<ChessPair<Position, Piece>> availablePieces) {
        this.name = name;
        this.color = Objects.requireNonNullElse(color, Colors.BLACK);
        capturedPieces = new ArrayList<>();
        this.availablePieces = availablePieces;
        points = 0;
    }

    public Player(String name, String color, TreeSet<ChessPair<Position, Piece>> availablePieces) {
        Colors initColor;

        if (color.equalsIgnoreCase("WHITE")) {
            initColor = Colors.WHITE;
        } else {
            initColor = Colors.BLACK;
        }

        this(name, initColor, availablePieces);
    }

    public Piece makeMove(Position from, Position to, Board board) throws InvalidMoveException {
        Piece eliminatedPiece = board.movePiece(from, to);

        for (ChessPair <Position, Piece> pair : availablePieces) {
            if (pair.getKey().equals(from)) {
                pair.setKey(to);
            }
        }

        if (eliminatedPiece != null) {
            points += new CaptureScoreStrategy().getPoints(eliminatedPiece);
            capturedPieces.add(eliminatedPiece);
        }

        return eliminatedPiece;
    }

    public List<Piece> getCapturedPieces() {
        return capturedPieces;
    }

    public void setCapturedPieces(List<Piece> list) {
        capturedPieces = list;

        for (Piece p : list) {
            points += p.valueInPoints();
        }
    }

    public List<ChessPair<Position, Piece>> getOwnedPieces() {
        return new ArrayList<>(availablePieces);
    }

    public boolean changeOwnedPiece(Piece newPiece) {
        for (ChessPair<Position, Piece> pair : availablePieces) {
            if (pair.getKey().equals(newPiece.getPosition())) {
                pair.setValue(newPiece);
                System.out.println("DING DONG");
                return true;
            }
        }

        return false;
    }

    public void removeOwnedPiece(Piece lostPiece) {
        availablePieces.removeIf(pair -> pair.getKey().equals(lostPiece.getPosition()));
    }

    public void setOwnedPieces(TreeSet<ChessPair<Position, Piece>> list) {
        availablePieces = list;
    }

    public int getPoints() {
        return points;
    }

    public int modifyPoints(int modifier) {
        points += modifier;
        return points;
    }

    public Colors getColor() {
        return color;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
