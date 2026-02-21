import java.util.ArrayList;
import java.util.List;

public class King extends Piece {
    public King(Colors color, Position position) {
        super(color, position, new KingMoveStrategy());
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        return getStrategy().getPossibleMoves(board, getPosition());
    }

    ///  Function returns true when a position is not dangerous.
    ///  False means that the king in that position is in danger
    @Override
    public boolean checkForCheck(Board board, Position kingPosition) {
        int[] dX = new int[16];
        int[] dY = new int[16];
        // Straight lines and diagonals
        dX[0] = 1; dX[1] = -1; dX[2] = 0; dX[3] = 0;
        dX[4] = 1; dX[5] = -1; dX[6] = 1; dX[7] = -1;
        dY[0] = 0; dY[1] = 0; dY[2] = 1; dY[3] = -1;
        dY[4] = 1; dY[5] = -1; dY[6] = -1; dY[7] = 1;

        // Knight coordinates
        dX[8] = 2; dX[9] = 2; dX[10] = -2; dX[11] = -2;
        dX[12] = 1; dX[13] = 1; dX[14] = -1; dX[15] = -1;
        dY[8] = 1; dY[9] = -1; dY[10] = 1; dY[11] = -1;
        dY[12] = 2; dY[13] = -2; dY[14] = 2; dY[15] = -2;

        int row = kingPosition.getRow();
        int column = kingPosition.getColumn();

        // Checking for Rooks and Queens (straight lines)
        for (int index = 0; index < 4; index++) {
            for (int dist = 1; dist < 8; dist++) {
                Position newPosition = new Position(row + dX[index] * dist, column + dY[index] * dist);

                if (!newPosition.checkIfInBounds()) {
                    break;
                }

                Piece adversaryPiece = board.getPieceAt(newPosition);

                if (adversaryPiece == null) {
                    continue;
                }

                if (adversaryPiece.getColor() == getColor() || (adversaryPiece.type() != 'R' && adversaryPiece.type() != 'Q')) {
                    break;
                }

                return false;
            }
        }

        // Checking for Bishops and Queens (diagonals)
        for (int index = 4; index < 8; index++) {
            for (int dist = 1; dist < 8; dist++) {
                Position newPosition = new Position(row + dX[index] * dist, column + dY[index] * dist);

                if (!newPosition.checkIfInBounds()) {
                    break;
                }

                Piece adversaryPiece = board.getPieceAt(newPosition);

                if (adversaryPiece == null) {
                    continue;
                }

                if (adversaryPiece.getColor() == getColor() || (adversaryPiece.type() != 'B' && adversaryPiece.type() != 'Q')) {
                    break;
                }

                return false;
            }
        }

        // Checking for Knights
        for (int index = 8; index < 16; index++) {
            Position newPosition = new Position(row + dX[index], column + dY[index]);

            if (!newPosition.checkIfInBounds()) {
                continue;
            }

            Piece adversaryPiece = board.getPieceAt(newPosition);

            if (adversaryPiece == null) {
                continue;
            }

            if (adversaryPiece.getColor() == getColor() || adversaryPiece.type() != 'N') {
                continue;
            }

            return false;
        }

        // Checking for Pawns
        for (int index = 4; index < 8; index++) {
            Position newPosition = new Position(row + dX[index], column + dY[index]);

            if (!newPosition.checkIfInBounds()) {
                continue;
            }

            Piece adversaryPiece = board.getPieceAt(newPosition);

            if (adversaryPiece == null) {
                continue;
            }

            if (adversaryPiece.type() != 'P') {
                continue;
            }

            if (adversaryPiece.checkForCheck(board, kingPosition)) {
                return false;
            }
        }

        // Checking for other King
        for (int index = 0; index < 8; index++) {
            Position newPosition = new Position(row + dX[index], column + dY[index]);

            if (!newPosition.checkIfInBounds()) {
                continue;
            }

            Piece adversaryPiece = board.getPieceAt(newPosition);

            if (adversaryPiece == null) {
                continue;
            }

            if (adversaryPiece.getColor() != getColor() && adversaryPiece.type() == 'K') {
                return false;
            }
        }

        return true;
    }

    @Override
    public char type() {
        return 'K';
    }

    @Override
    public String symbol() { return "king"; }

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
        return 0;
    }
}
