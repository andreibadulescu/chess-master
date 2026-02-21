import java.util.ArrayList;
import java.util.List;

public class QueenMoveStrategy implements MoveStrategy {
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
        Colors movingPieceColor = board.getPieceAt(from).getColor();

        for (int index = 0; index < 8; index ++) {
            for (int dist = 1; dist < 8; dist++) {
                Position newPosition = new Position(row + dX[index] * dist, column + dY[index] * dist);
                if (!newPosition.checkIfInBounds()) {
                    break;
                }

                Piece struckPiece = board.getPieceAt(newPosition);
                if (struckPiece == null) {
                    result.add(newPosition);
                } else {
                    if (struckPiece.getColor() != movingPieceColor) {
                        result.add(newPosition);
                    }
                    break;
                }
            }
        }

        return result;
    }
}
