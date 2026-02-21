public class QueenFactory extends PieceFactory {
    @Override
    public Piece createPiece(int row, char column, Colors color) {
        Position piecePos = new Position(row, column);
        return new Queen(color, piecePos);
    }
}