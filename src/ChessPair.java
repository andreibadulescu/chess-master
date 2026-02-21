public class ChessPair<K, V> implements Comparable {
    private K key;
    private V value;

    public ChessPair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    @Override
    public int compareTo(Object obj) {
        if (obj == null) {
            throw new NullPointerException();
        }

        if (!(obj instanceof ChessPair)) {
            System.out.println("Warning: compared object is not a ChessPair!");
            return 0;
        }

        ChessPair<K, V> pair1 = (ChessPair<K, V>) obj;

        if (!((key instanceof Position) || (pair1.key instanceof Position))) {
            System.out.println("Warning: compared ChessPair object does not contain key of type Position!");
            return 0;
        }

        Position k1 = (Position) key;
        Position k2 = (Position) pair1.key;
        return k1.compareTo(k2);
    }

    public K getKey() {
        return key;
    }

    public void setKey(K key) {
        this.key = key;
    }

    public V getValue() {
        return value;
    }

    public void setValue(V value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return key.toString() + ": " + value.toString();
    }
}
