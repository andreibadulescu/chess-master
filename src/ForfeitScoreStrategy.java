public class ForfeitScoreStrategy implements ScoreStrategy {
    @Override
    public int getPoints(Piece capturedPiece) {
        return -150;
    }
}
