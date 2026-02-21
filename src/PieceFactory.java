abstract class PieceFactory {
    public ChessPair<Position, Piece> createPair(int row, char column, Colors color) {
        Piece newPiece = createPiece(row, column, color);
        return new ChessPair<>(newPiece.getPosition(), newPiece);
    }

    abstract Piece createPiece(int row, char column, Colors color);
}
