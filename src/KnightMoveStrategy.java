import java.util.ArrayList;
import java.util.List;

public class KnightMoveStrategy implements MoveStrategy {
    @Override
    public List<Position> getPossibleMoves(Board board, Position from) {
        ArrayList<Position> result = new ArrayList<>();

        int[] dX = new int[8];
        dX[0] = 2; dX[1] = 2; dX[2] = -2; dX[3] = -2;
        dX[4] = 1; dX[5] = 1; dX[6] = -1; dX[7] = -1;
        int[] dY = new int[8];
        dY[0] = 1; dY[1] = -1; dY[2] = 1; dY[3] = -1;
        dY[4] = 2; dY[5] = -2; dY[6] = 2; dY[7] = -2;

        int row = from.getRow();
        int column = from.getColumn();
        Colors movingPieceColor = board.getPieceAt(from).getColor();

        for (int index = 0; index < 8; index ++) {
            Position newPosition = new Position(row + dX[index], column + dY[index]);
            if (!newPosition.checkIfInBounds()) {
                continue;
            }

            Piece struckPiece = board.getPieceAt(newPosition);
            if (struckPiece != null && struckPiece.getColor() == movingPieceColor) {
                continue;
            }

            result.add(newPosition);
        }

        return result;
    }
}
