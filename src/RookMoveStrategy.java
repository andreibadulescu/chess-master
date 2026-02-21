import java.util.ArrayList;
import java.util.List;

public class RookMoveStrategy implements MoveStrategy {
    @Override
    public List<Position> getPossibleMoves(Board board, Position from) {
        List<Position> moves = new ArrayList<>();

        int[] dX = new int[4];
        dX[0] = 1; dX[1] = -1; dX[2] = 0; dX[3] = 0;
        int[] dY = new int[4];
        dY[0] = 0; dY[1] = 0; dY[2] = 1; dY[3] = -1;

        int row = from.getRow();
        int column = from.getColumn();

        for (int index = 0; index < 4; index ++) {
            for (int dist = 1; dist < 8; dist++) {
                Position newPosition = new Position(row + dX[index] * dist, column + dY[index] * dist);
                if (!newPosition.checkIfInBounds()) {
                    break;
                }

                Piece struckPiece = board.getPieceAt(newPosition);
                if (struckPiece == null) {
                    moves.add(newPosition);
                } else {
                    Colors movingPieceColor = board.getPieceAt(from).getColor();

                    if (struckPiece.getColor() != movingPieceColor) {
                        moves.add(newPosition);
                    }

                    break;
                }
            }
        }

        return moves;
    }
}
