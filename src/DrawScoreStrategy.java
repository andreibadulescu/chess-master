public class DrawScoreStrategy implements ScoreStrategy {
    @Override
    public int getPoints(Piece capturedPiece) {
        return 150;
    }
}
