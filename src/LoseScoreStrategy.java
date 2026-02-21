public class LoseScoreStrategy implements ScoreStrategy {
    @Override
    public int getPoints(Piece capturedPiece) {
        return -300;
    }
}
