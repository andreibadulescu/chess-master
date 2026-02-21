import java.util.ArrayList;
import java.util.List;

public class User {
    private String email;
    private String password;
    final private List<Game> games;
    private int pointsTotal;

    public User(String email, String password) {
        this.email = email;
        this.password = password;
        games = new ArrayList<>();
        pointsTotal = 0;
    }

    public void addGame(Game game) {
        games.add(game);
    }

    public void removeGame(Game game) {
        games.remove(game);
    }

    public List<Game> getActiveGames() {
        return games;
    }

    public void addPoints(int points) {
        pointsTotal += points;
    }

    public int getPoints() {
        return pointsTotal;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public boolean verifyAuthentication(int passwordHashCode) {
        return password.hashCode() == passwordHashCode;
    }
}
