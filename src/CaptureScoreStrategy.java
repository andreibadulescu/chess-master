public class CaptureScoreStrategy implements ScoreStrategy {
    @Override
    public int getPoints(Piece capturedPiece) {
        return capturedPiece.valueInPoints();
    }
}
