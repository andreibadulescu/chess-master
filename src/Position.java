public class Position implements Comparable<Position> {
    private final int row;
    private final char column;

    public Position(String pos) {
        column = pos.charAt(0);
        row = pos.charAt(1) - '0';
    }

    public Position(int row, int column) {
        this(row, (char)(column + 'A' - 1));
    }

    public Position(int row, char column) {
        this.row = row;
        this.column = column;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column - 'A' + 1;
    }

    public char getColumnChar() {
        return column;
    }

    public boolean checkIfInBounds() {
        return row > 0 && row < 9 && column >= 'A' && column <= 'H';
    }

    @Override
    public int compareTo(Position p) {
        if (p == null) {
            throw new NullPointerException();
        }

        if (row != p.row) {
            return row - p.row;
        }

        return column - p.column;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            throw new NullPointerException();
        }

        if (!(obj instanceof Position p)) {
            return false;
        }

        return p.row == row && p.column == column;
    }

    @Override
    public String toString() {
        return column + "" + row;
    }
}
