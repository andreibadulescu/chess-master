import java.util.ArrayList;
import java.util.List;

public class Queen extends Piece {
    public Queen(Colors color, Position position) {
        super(color, position, new QueenMoveStrategy());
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
        return 'Q';
    }

    @Override
    public String symbol() { return "queen"; }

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
        return 90;
    }
}
