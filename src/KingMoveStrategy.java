import java.util.ArrayList;
import java.util.List;

public class KingMoveStrategy implements MoveStrategy {
    @Override
    public List<Position> getPossibleMoves(Board board, Position from) {
        ArrayList<Position> result = new ArrayList<>();

        int[] dX = new int[8];
        dX[0] = 1; dX[1] = -1; dX[2] = 0; dX[3] = 0;
        dX[4] = 1; dX[5] = -1; dX[6] = 1; dX[7] = -1;
        int[] dY = new int[8];
        dY[0] = 0; dY[1] = 0; dY[2] = 1; dY[3] = -1;
        dY[4] = 1; dY[5] = -1; dY[6] = -1; dY[7] = 1;

        int row = from.getRow();
        int column = from.getColumn();
        Piece movingKing = board.getPieceAt(from);
        Colors movingPieceColor = movingKing.getColor();

        for (int index = 0; index < 8; index ++) {
            Position newPosition = new Position(row + dX[index], column + dY[index]);
            if (!newPosition.checkIfInBounds()) {
                continue;
            }

            Piece struckPiece = board.getPieceAt(newPosition);
            if (struckPiece != null && struckPiece.getColor() == movingPieceColor) {
                continue;
            }

            if (!movingKing.checkForCheck(board, newPosition)) {
                continue;
            }

            result.add(newPosition);
        }

        return result;
    }
}
