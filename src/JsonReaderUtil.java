import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Utility class for reading JSON documents using JSON.simple ("simple-json").
 *
 * ###### IMPORTANT: This is just an example of how to read JSON documents using the library.
 * Your classes might differ slightly, so don’t hesitate to update this class as needed.
 *
 * Expected structures:
 * - accounts.json: an array of objects with fields: email (String), password (String), points (Number), games (array of numbers)
 * - games.json: an array of objects with fields matching the JSON provided:
 *   id (Number), players (array of {email, color}), currentPlayerColor (String),
 *   board (array of {type, color, position}), moves (array of {playerColor, from, to})
 */

public final class JsonReaderUtil {

    private JsonReaderUtil() {
    }
    /**
     * Reads the accounts from the given JSON file path.
     *
     * @param path path to accounts.json
     * @return list of Account objects (empty list if file not found or array empty)
     * @throws IOException    if I/O fails
     * @throws ParseException if JSON is invalid
     */
    public static List<User> readAccounts(Path path) throws IOException, ParseException {
        if (path == null || !Files.exists(path)) {
            return new ArrayList<>();
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JSONParser parser = new JSONParser();
            Object root = parser.parse(reader);
            JSONArray arr = asArray(root);
            List<User> result = new ArrayList<>();

            if (arr == null) {
                return result;
            }

            for (Object item : arr) {
                JSONObject obj = asObject(item);
                if (obj == null) {
                    continue;
                }

                User acc = new User(asString(obj.get("email")), asString(obj.get("password")));
                acc.addPoints(asInt(obj.get("points"), 0));
                List<Integer> gameIds = new ArrayList<>();
                JSONArray games = asArray(obj.get("games"));
                if (games != null) {
                    for (Object gid : games) {
                        gameIds.add(asInt(gid, 0));
                    }
                }
                Map<Integer, Game> gameMap = readGamesAsMap(Paths.get("input/games.json"));
                for (Integer id : gameIds) {
                    for (Game g : gameMap.values()) {
                        if (g.getId() == id) {
                            acc.addGame(g);
                        }
                    }
                }

                result.add(acc);
            }
            return result;
        }
    }

    /**
     * Reads the games from the given JSON file path and returns them as a map by id.
     * The structure strictly follows games.json as provided (no title/genre).
     *
     * @param path path to games.json
     * @return map id -> Game (empty if file missing or array empty)
     * @throws IOException    if I/O fails
     * @throws ParseException if JSON is invalid
     */
    public static Map<Integer, Game> readGamesAsMap(Path path) throws IOException, ParseException {
        Map<Integer, Game> map = new HashMap<>();
        if (path == null || !Files.exists(path)) {
            return map;
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JSONParser parser = new JSONParser();
            Object root = parser.parse(reader);
            JSONArray arr = asArray(root);
            if (arr == null) return map;
            for (Object item : arr) {
                JSONObject obj = asObject(item);
                if (obj == null) {
                    continue;
                }
                int id = asInt(obj.get("id"), -1);
                if (id < 0) {
                    continue;
                }

                // players array
                JSONArray playersArr = asArray(obj.get("players"));
                List<Player> players = null;
                if (playersArr != null) {
                    players = new ArrayList<>();
                    for (Object pItem : playersArr) {
                        JSONObject pObj = asObject(pItem);
                        if (pObj == null) {
                            continue;
                        }
                        String email = asString(pObj.get("email"));
                        String color = asString(pObj.get("color"));
                        players.add(new Player(email, color, null));
                    }
                }

                String alias = "human";
                Colors humanColor = Colors.WHITE;
                if (playersArr != null && playersArr.size() > 1) {
                    for (Player p : players) {
                        if (!p.getName().equals("computer")) {
                            alias = p.getName();
                            humanColor = p.getColor();
                        }
                    }
                }

                Player a = null, b = null;

                if (players != null) {
                    a = players.get(0);
                    b = players.get(1);
                }

                // board array
                TreeSet<ChessPair<Position, Piece>> board = null;
                JSONArray boardArr = asArray(obj.get("board"));
                if (boardArr != null) {
                    board = new TreeSet<>();
                    for (Object bItem : boardArr) {
                        JSONObject bObj = asObject(bItem);
                        if (bObj == null) {
                            continue;
                        }

                        String type = asString(bObj.get("type"));
                        String colorStr = asString(bObj.get("color"));
                        String positionStr = asString(bObj.get("position"));

                        Colors color = colorStr.equals("WHITE") ? Colors.WHITE : Colors.BLACK;
                        Position position = new Position(positionStr);

                        Piece piece = null;
                        if (type != null && !type.isEmpty()) {
                            char pieceType = type.charAt(0);

                            PieceFactory factory = switch (pieceType) {
                                case 'K' -> new KingFactory();
                                case 'Q' -> new QueenFactory();
                                case 'R' -> new RookFactory();
                                case 'B' -> new BishopFactory();
                                case 'N' -> new KnightFactory();
                                case 'P' -> new PawnFactory();
                                default -> null;
                            };

                            if (factory != null) {
                                piece = factory.createPiece(position.getRow(), position.getColumnChar(), color);
                            }
                        }
                        if (piece != null) {
                            board.add(new ChessPair<>(position, piece));
                        }
                    }
                }

                // Parse optional moves array
                JSONArray movesArr = asArray(obj.get("moves"));
                ArrayList<Move> moves = null;
                if (movesArr != null) {
                    moves = new ArrayList<>();
                    for (Object mItem : movesArr) {
                        JSONObject mObj = asObject(mItem);
                        if (mObj == null) {
                            continue;
                        }

                        String playerColor = asString(mObj.get("playerColor"));
                        String from = asString(mObj.get("from"));
                        String to = asString(mObj.get("to"));
                        JSONObject cObj = asObject(mObj.get("captured"));
                        Piece piece = null;
                        Colors pColor = playerColor.equalsIgnoreCase("WHITE") ? Colors.WHITE : Colors.BLACK;
                        Position fromPos = new Position(from);
                        Position toPos = new Position(to);

                        if (cObj != null) {
                            String pieceType = asString(cObj.get("type"));
                            String color = asString(cObj.get("color"));
                            Colors pieceColor = color.equalsIgnoreCase("WHITE") ? Colors.WHITE : Colors.BLACK;

                            if (pieceType != null && !pieceType.isEmpty()) {
                                char typ = pieceType.charAt(0);
                                switch (typ) {
                                    case 'K':
                                        piece = new King(pieceColor, toPos);
                                        break;
                                    case 'Q':
                                        piece = new Queen(pieceColor, toPos);
                                        break;
                                    case 'R':
                                        piece = new Rook(pieceColor, toPos);
                                        break;
                                    case 'B':
                                        piece = new Bishop(pieceColor, toPos);
                                        break;
                                    case 'N':
                                        piece = new Knight(pieceColor, toPos);
                                        break;
                                    case 'P':
                                        piece = new Pawn(pieceColor, toPos);
                                        break;
                                }
                            }
                        }

                        moves.add(new Move(pColor, fromPos, toPos, piece));
                    }
                }
                Game g = new Game(id, alias, asString(obj.get("currentPlayerColor")), humanColor, a, b, board, moves);
                map.put(id, g);
            }
        }
        return map;
    }

    public static void saveUsersToJSON(List<User> users) {
        JSONArray usersList = new JSONArray();

        for (User u : users) {
            JSONObject userObj = new JSONObject();
            userObj.put("email", u.getEmail());
            userObj.put("password", u.getPassword());
            userObj.put("points", u.getPoints());

            JSONArray gamesIds = new JSONArray();
            for (Game g : u.getActiveGames()) {
                gamesIds.add(g.getId());
            }
            userObj.put("games", gamesIds);
            usersList.add(userObj);
        }

        try (FileWriter file = new FileWriter("input/accounts.json")) {
            file.write(usersList.toJSONString());
        } catch (IOException e) {
            System.out.println("ERROR: Accounts could not be saved. Error message: " + e.getMessage());
        }
    }

    public static void saveGamesToJSON(Map<Integer, Game> games) {
        JSONArray gamesList = new JSONArray();

        for (Game game : games.values()) {
            JSONObject gameObj = new JSONObject();
            gameObj.put("id", game.getId());

            JSONArray playersArr = new JSONArray();
            for (Player p : game.getPlayerList()) {
                JSONObject playerObj = new JSONObject();
                playerObj.put("email", p.getName());
                playerObj.put("color", p.getColor().toString());
                playersArr.add(playerObj);
            }

            gameObj.put("players", playersArr);
            gameObj.put("currentPlayerColor", game.getCurrentPlayerColor().toString());

            JSONArray boardArr = new JSONArray();
            if (game.getBoard() != null) {
                for (ChessPair<Position, Piece> pair : game.getBoard().getChessPieces()) {
                    JSONObject pieceObj = new JSONObject();
                    pieceObj.put("type", String.valueOf(pair.getValue().type()));
                    pieceObj.put("color", pair.getValue().getColor().toString());
                    pieceObj.put("position", pair.getKey().toString());
                    boardArr.add(pieceObj);
                }
            }
            gameObj.put("board", boardArr);

            JSONArray movesArr = new JSONArray();
            if (game.getMoves() != null) {
                for (Move m : game.getMoves()) {
                    JSONObject moveObj = new JSONObject();
                    moveObj.put("playerColor", m.getPlayerColor().toString());
                    moveObj.put("from", m.getFrom().toString());
                    moveObj.put("to", m.getTo().toString());
                    if (m.getCapturedPiece() != null) {
                        JSONObject capturedPieceObj = new JSONObject();
                        capturedPieceObj.put("type", String.valueOf(m.getCapturedPiece().type()));
                        capturedPieceObj.put("color", m.getCapturedPiece().getColor().toString());
                        moveObj.put("captured", capturedPieceObj);
                    }
                    movesArr.add(moveObj);
                }
            }
            gameObj.put("moves", movesArr);

            gamesList.add(gameObj);
        }

        try (FileWriter file = new FileWriter("input/games.json")) {
            file.write(gamesList.toJSONString());
        } catch (IOException e) {
            System.out.println("ERROR: Games could not be saved. Error message: " + e.getMessage());
        }
    }

    // -------- helper converters --------

    private static JSONArray asArray(Object o) {
        return (o instanceof JSONArray) ? (JSONArray) o : null;
    }

    private static JSONObject asObject(Object o) {
        return (o instanceof JSONObject) ? (JSONObject) o : null;
    }

    private static String asString(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private static int asInt(Object o, int def) {
        if (o instanceof Number) return ((Number) o).intValue();
        try {
            return o != null ? Integer.parseInt(String.valueOf(o)) : def;
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static long asLong(Object o, long def) {
        if (o instanceof Number) return ((Number) o).longValue();
        try {
            return o != null ? Long.parseLong(String.valueOf(o)) : def;
        } catch (NumberFormatException e) {
            return def;
        }
    }
}