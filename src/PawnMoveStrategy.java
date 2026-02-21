import java.util.ArrayList;
import java.util.List;

public class PawnMoveStrategy implements MoveStrategy {
    @Override
    public List<Position> getPossibleMoves(Board board, Position from) {
        ArrayList<Position> result = new ArrayList<>();

        Colors movingPieceColor = board.getPieceAt(from).getColor();
        int row = from.getRow();
        int column = from.getColumn();
        int direction = movingPieceColor == Colors.WHITE ? 1 : -1;

        Position newPosition = new Position(row + direction, column);
        if (board.getPieceAt(newPosition) == null) {
            result.add(newPosition);
            if (row == 2 || row == 7) {
                newPosition = new Position(row + direction * 2, column);

                if (newPosition.checkIfInBounds() && board.getPieceAt(newPosition) == null) {
                    result.add(newPosition);
                }
            }
        }

        // Check for attack positions
        for (int dif = -1; dif <= 1; dif += 2) {
            newPosition = new Position(row + direction, column + dif);
            if (!newPosition.checkIfInBounds()) {
                continue;
            }

            Piece struckPiece = board.getPieceAt(newPosition);
            if (struckPiece == null) {
                continue;
            }

            if (struckPiece.getColor() == movingPieceColor) {
                continue;
            }

            result.add(newPosition);
        }

        return result;
    }
}
