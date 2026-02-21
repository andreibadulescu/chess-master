import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece {
    public Pawn(Colors color, Position position) {
        super(color, position, new PawnMoveStrategy());
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        return getStrategy().getPossibleMoves(board, getPosition());
    }

    @Override
    public boolean checkForCheck(Board board, Position kingPosition) {
        return getPossibleMoves(board).contains(kingPosition);
    }

    @Override
    public char type() {
        return 'P';
    }

    @Override
    public String symbol() { return "pawn"; }

    @Override
    public char colorChar() {
        if (getColor() == Colors.WHITE) {
            return 'W';
        } else {
            return 'B';
        }
    }

    @Override
    public int valueInPoints() {
        return 10;
    }
}
