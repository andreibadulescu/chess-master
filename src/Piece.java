public abstract class Piece implements ChessPiece {
    private Colors color;
    private Position position;
    private MoveStrategy strategy;

    public Piece(Colors color, Position position, MoveStrategy strategy) {
        this.color = color;
        this.position = position;
        this.strategy = strategy;
    }

    //abstract Piece createPiece(Colors color, Position position);

    public Colors getColor() {
        return color;
    }

    public void setColor(Colors color) {
        this.color = color;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public MoveStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(MoveStrategy strategy) {
        this.strategy = strategy;
    }
}
