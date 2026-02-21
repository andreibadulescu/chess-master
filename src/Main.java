import org.json.simple.parser.ParseException;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.event.*;

import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

public class Main extends JFrame implements ActionListener, ListSelectionListener {
    private static Main instance;

    List<User> users;
    Map<Integer, Game> games;
    User currentUser = null;

    JTextField emailField;
    JPasswordField passwordField;
    JButton loginButton;
    JButton registerButton;
    JPanel currentShownPanel;

    JList existingGamesList;
    JButton cancelExistingGamesButton;
    JButton confirmExistingGamesButton;
    Game selectedGame;

    JFrame matchResume = null;
    JButton closeMatchResumeButton;

    public static Main getInstance() {
        if (instance == null) {
            instance = new Main("ChessMaster");
        }

        return instance;
    }

    private Main(String appName) {
        super(appName);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1280, 720));
        getContentPane().setBackground(Color.white);
        currentShownPanel = null;
        selectedGame = null;
    }

    private void setLoginScreen() {
        JPanel loginPanel = new JPanel();
        loginPanel.setLayout(new GridBagLayout());

        GridBagConstraints constraints = new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.gridwidth = 2;
        constraints.insets = new Insets(0, 0, 250, 0);
        JLabel title = new JLabel("Welcome to ChessMaster!");
        title.setFont(new Font("New Helvetica", Font.BOLD, 30));
        loginPanel.add(title, constraints);

        JLabel emailLabel = new JLabel("E-mail");
        emailLabel.setFont(new Font("New Helvetica", Font.BOLD, 14));
        constraints.gridx = 0;
        constraints.gridy = 1;
        constraints.gridwidth = 1;
        constraints.insets = new Insets(0, 0, 10, 5);
        loginPanel.add(emailLabel, constraints);

        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.gridx = 1;
        constraints.gridy = 1;
        emailField = new JTextField();
        loginPanel.add(emailField, constraints);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("New Helvetica", Font.BOLD, 14));
        constraints.gridx = 0;
        constraints.gridy = 2;
        constraints.gridwidth = 1;
        constraints.insets = new Insets(0, 0, 5, 5);
        loginPanel.add(passwordLabel, constraints);

        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.gridx = 1;
        constraints.gridy = 2;
        passwordField = new JPasswordField();
        loginPanel.add(passwordField, constraints);

        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.gridx = 0;
        constraints.gridy = 3;
        constraints.gridwidth = 2;
        constraints.insets = new Insets(0, 0, 25, 0);
        JLabel passwordRulesNotice = new JLabel("Password must contain both lowercase and uppercase letters. Minimum length is 8 characters.");
        passwordRulesNotice.setFont(new Font("New Helvetica", Font.ITALIC, 12));
        passwordRulesNotice.setForeground(Color.gray);
        loginPanel.add(passwordRulesNotice, constraints);

        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.ipady = 10;
        constraints.gridwidth = 2;
        constraints.gridx = 0;
        constraints.gridy = 4;
        constraints.insets = new Insets(0, 0, 0, 0);
        loginButton = new JButton("Login");
        getRootPane().setDefaultButton(loginButton);
        loginPanel.add(loginButton, constraints);

        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.ipady = 10;
        constraints.gridwidth = 2;
        constraints.gridx = 0;
        constraints.gridy = 5;
        registerButton = new JButton("Register");
        loginPanel.add(registerButton, constraints);

        loginPanel.setVisible(true);

        loginButton.addActionListener(this);
        registerButton.addActionListener(this);

        if (currentShownPanel != null) {
            remove(currentShownPanel);
        }

        add(loginPanel);
        setVisible(true);
        currentShownPanel = loginPanel;
    }

    private void setMainScreen() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.NONE;

        JLabel welcomeMesg = new JLabel("Welcome, " + currentUser.getEmail() + "!");
        welcomeMesg.setFont(new Font("New Helvetica", Font.BOLD, 32));
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.insets = new Insets(0, 0, 100, 0);
        mainPanel.add(welcomeMesg, c);

        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 1;
        c.insets = new Insets(0, 0, 10, 10);
        mainPanel.add(getInfoPanel("Your score", "userScore.png", currentUser.getPoints()), c);

        c.gridx = 1;
        c.gridy = 1;
        c.gridwidth = 1;
        c.insets = new Insets(0, 0, 10, 0);
        mainPanel.add(getInfoPanel("Active games", "remainingGames.png", currentUser.getActiveGames().size()), c);

        c.fill = GridBagConstraints.NONE;
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 1;
        c.insets = new Insets(0, 0, 10, 10);
        JPanel newGameButton = getGameButtonPanel("New Game", "newGame.png");
        newGameButton.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e) {
                handleNewGame();
            }
        });
        mainPanel.add(newGameButton, c);

        c.gridx = 1;
        c.gridy = 2;
        c.gridwidth = 1;
        c.insets = new Insets(0, 0, 10, 0);
        JPanel resumeGameButton = getGameButtonPanel("Resume game", "existingGame.png");
        resumeGameButton.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e) {
                if (currentUser.getActiveGames().isEmpty()) {
                    JOptionPane.showMessageDialog(mainPanel, "There are no suspended games saved on this profile.", "No Existing Games", JOptionPane.ERROR_MESSAGE);
                }
                setExistingGamesScreen();
            }
        });
        mainPanel.add(resumeGameButton, c);

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        c.insets = new Insets(0, 0, 50, 0);
        JPanel logOutButton = getGameButtonPanel("Log out", "logOut.png");
        logOutButton.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e) {
                currentUser = null;
                write();
                setLoginScreen();
            }
        });
        mainPanel.add(logOutButton, c);

        mainPanel.setVisible(true);

        if (currentShownPanel != null) {
            remove(currentShownPanel);
        }

        add(mainPanel);
        setVisible(true);
        currentShownPanel = mainPanel;
    }

    private void setExistingGamesScreen() {
        JPanel gamesPanel = new JPanel();
        gamesPanel.setLayout(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.NONE;

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 3;
        c.insets = new Insets(0, 0, 30, 0);
        JLabel title = new JLabel("Choose one of the suspended games below");
        title.setFont(new Font("New Helvetica", Font.BOLD, 32));
        gamesPanel.add(title, c);

        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 3;
        c.insets = new Insets(0, 0, 20, 0);
        Game[] gamesList = currentUser.getActiveGames().toArray(new Game[0]);
        existingGamesList = new JList(gamesList);
        existingGamesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        existingGamesList.setLayoutOrientation(JList.VERTICAL);
        existingGamesList.setVisibleRowCount(-1);
        existingGamesList.addListSelectionListener(this);

        JScrollPane listScroller = new JScrollPane(existingGamesList);
        listScroller.setPreferredSize(new Dimension(720, 480));
        listScroller.setMaximumSize(new Dimension(720, 480));
        gamesPanel.add(listScroller, c);

        c.gridx = 1;
        c.gridy = 2;
        c.gridwidth = 1;
        c.anchor = GridBagConstraints.BASELINE_LEADING;
        c.insets = new Insets(0, 0, 0, 10);
        cancelExistingGamesButton = new JButton("Cancel");
        cancelExistingGamesButton.setEnabled(true);
        cancelExistingGamesButton.addActionListener(this);
        gamesPanel.add(cancelExistingGamesButton, c);

        c.gridx = 2;
        c.gridy = 2;
        c.gridwidth = 1;
        c.anchor = GridBagConstraints.BASELINE_TRAILING;
        c.insets = new Insets(0, 0, 0, 0);
        confirmExistingGamesButton = new JButton("Confirm");
        confirmExistingGamesButton.setEnabled(false);
        confirmExistingGamesButton.addActionListener(this);
        gamesPanel.add(confirmExistingGamesButton, c);

        gamesPanel.setVisible(true);

        if (currentShownPanel != null) {
            remove(currentShownPanel);
        }

        add(gamesPanel);
        setVisible(true);
        currentShownPanel = gamesPanel;
    }

    private JPanel getInfoPanel(String title, String iconName, int value) {
        JPanel result = new JPanel();
        result.setPreferredSize(new Dimension(420, 125));
        result.setLayout(new BoxLayout(result, BoxLayout.LINE_AXIS));
        result.setBorder(new RoundedBorder(17));
        result.setBackground(Color.lightGray);

        JPanel info = new JPanel();
        info.setBackground(Color.lightGray);
        info.setLayout(new BoxLayout(info, BoxLayout.PAGE_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("New Helvetica", Font.PLAIN, 24));
        info.add(titleLabel);

        info.add(Box.createRigidArea(new Dimension(0, 5)));

        JLabel valueLabel = new JLabel(Integer.toString(value));
        valueLabel.setFont(new Font("New Helvetica", Font.BOLD, 38));
        info.add(valueLabel);

        JLabel imageLabel = new JLabel();
        imageLabel.setSize(new Dimension(70, 70));
        imageLabel.setIcon(createImageIcon(iconName, imageLabel));

        result.add(imageLabel);
        result.add(Box.createRigidArea(new Dimension(30, 0)));

        info.setVisible(true);
        result.add(info);

        result.setVisible(true);
        return result;
    }

    private JPanel getGameButtonPanel(String title, String iconName) {
        JPanel result = new JPanel();
        result.setPreferredSize(new Dimension(420, 120));
        result.setLayout(new BoxLayout(result, BoxLayout.LINE_AXIS));
        result.setBorder(new RoundedBorder(17));
        result.setBackground(Color.lightGray);

        JLabel imageLabel = new JLabel();
        imageLabel.setSize(new Dimension(70, 70));
        imageLabel.setIcon(createImageIcon(iconName, imageLabel));

        result.add(imageLabel);
        result.add(Box.createRigidArea(new Dimension(30, 0)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("New Helvetica", Font.BOLD, 36));
        result.add(titleLabel);

        result.setVisible(true);
        return result;
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource().equals(loginButton)) {
            try {
                currentUser = login(emailField.getText(), new String(passwordField.getPassword()));

                if (currentUser != null) {
                    setMainScreen();
                }
            } catch (InvalidCommandException err) {
                JOptionPane.showMessageDialog(this, err.getMessage(), "Login Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource().equals(registerButton)) {
            try {
                currentUser = newAccount(emailField.getText(), new String(passwordField.getPassword()));

                if (currentUser != null) {
                    setMainScreen();
                }
            } catch (InvalidCommandException err) {
                JOptionPane.showMessageDialog(this, err.getMessage(), "Authentication Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource().equals(cancelExistingGamesButton)) {
            setMainScreen();
        } else if (e.getSource().equals(closeMatchResumeButton)) {
            matchResume.dispose();
        } else {
            selectedGame = (Game) existingGamesList.getSelectedValue();
            handleExistingGame();
        }
    }

    public void valueChanged(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            if (existingGamesList.getSelectedIndex() != -1) {
                confirmExistingGamesButton.setEnabled(true);
                return;
            }
        }

        confirmExistingGamesButton.setEnabled(false);
    }

    public void read() {
        try {
            users = JsonReaderUtil.readAccounts(Paths.get("./input/accounts.json"));
            games = JsonReaderUtil.readGamesAsMap(Paths.get("input/games.json"));
        } catch (IOException e) {
            System.err.println("IOException at reading save files: " + e.getMessage());
        } catch (ParseException e) {
            System.err.println("Parsing error at reading save files: " + e.getMessage());
        }

        if (users == null) {
            users = new ArrayList<>();
        }

        if (games == null) {
            games = new HashMap<>();
        }
    }

    public void write() {
        JsonReaderUtil.saveUsersToJSON(users);
        JsonReaderUtil.saveGamesToJSON(games);
    }

    public void handleNewGame() {
        int id = games.size() + 1;
        Game newGame = new Game(id, currentUser.getEmail(), Colors.WHITE, true);
        games.put(id, newGame);
        currentUser.addGame(newGame);
        selectedGame = newGame;
        handleExistingGame();
    }

    public void handleExistingGame() {
        JPanel boardView = new BoardView(selectedGame, new Consumer<Integer>() {
            @Override
            public void accept(Integer gameStatus) {
                JFrame gameResult;

                if (gameStatus != 0) {
                    currentUser.addPoints(selectedGame.getPointsResult());
                    getMatchResults(gameStatus, selectedGame);
                    currentUser.removeGame(selectedGame);
                }

                selectedGame = null;
                write();
                setMainScreen();
            }
        });

        if (currentShownPanel != null) {
            remove(currentShownPanel);
        }

        add(boardView);
        setVisible(true);
        currentShownPanel = boardView;
    }

    protected JFrame getMatchResults(int gameStatus, Game endedGame) {
        int playerScore = 0;
        Player player = null;
        int botScore = 0;
        Player bot = null;

        for (Player p : endedGame.getPlayerList()) {
            if (p.getName().equals("computer")) {
                bot = p;
                botScore = p.getPoints();
            } else {
                player = p;
                playerScore = p.getPoints();
            }
        }

        String title;

        switch (gameStatus) {
            case 1:
                title = "You won!";
                break;
            case 2:
                title = "You lost!";
                break;
            case 3:
                title = "Forfeited Match";
                break;
            case 4:
                title = "Draw";
                break;
            default:
                title = null;
        }

        JFrame result = new JFrame("Match results");
        result.setLayout(new GridBagLayout());
        result.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        result.setMinimumSize(new Dimension(720, 480));
        getContentPane().setBackground(Color.white);
        GridBagConstraints c = new GridBagConstraints();

        c.fill = GridBagConstraints.NONE;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.insets = new Insets(0, 0, 30, 0);
        JLabel titlu = new JLabel(title);
        titlu.setFont(new Font("Helvetica New", Font.BOLD, 36));
        result.add(titlu, c);

        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 1;
        c.insets = new Insets(0, 0, 10, 5);
        JLabel p0 = new JLabel(player.getName() + ": ");
        p0.setFont(new Font("Helvetica New", Font.PLAIN, 20));
        result.add(p0, c);

        c.gridx = 1;
        c.gridy = 1;
        c.gridwidth = 1;
        c.insets = new Insets(0, 0, 10, 0);
        JLabel p1 = new JLabel(Integer.toString(playerScore));
        p1.setFont(new Font("Helvetica New", Font.PLAIN, 20));
        p1.setForeground(playerScore > 0 ? Color.green : Color.red);
        result.add(p1, c);

        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 1;
        c.insets = new Insets(0, 0, 20, 5);
        JLabel b0 = new JLabel(bot.getName() + ": ");
        b0.setFont(new Font("Helvetica New", Font.PLAIN, 20));
        result.add(b0, c);

        c.gridx = 1;
        c.gridy = 2;
        c.gridwidth = 1;
        c.insets = new Insets(0, 0, 20, 0);
        JLabel b1 = new JLabel(Integer.toString(botScore));
        b1.setFont(new Font("Helvetica New", Font.PLAIN, 20));
        b1.setForeground(botScore > 0 ? Color.green : Color.red);
        result.add(b1, c);

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        c.insets = new Insets(0, 0, 20, 0);
        JLabel newScore = new JLabel("Your new score is " + currentUser.getPoints());
        newScore.setFont(new Font("Helvetica New", Font.PLAIN, 20));
        result.add(newScore, c);

        c.gridx = 0;
        c.gridy = 4;
        c.gridwidth = 2;
        c.insets = new Insets(0, 0, 0, 0);
        closeMatchResumeButton = new JButton("Close Summary");
        closeMatchResumeButton.setEnabled(true);
        closeMatchResumeButton.addActionListener(this);
        result.getRootPane().setDefaultButton(closeMatchResumeButton);
        result.add(closeMatchResumeButton, c);

        result.setVisible(true);
        matchResume = result;
        return result;
    }

    protected User login(String email, String password) throws InvalidCommandException {
        if (email.isEmpty()) { throw new InvalidCommandException("E-mail field is empty."); }
        if (password.isEmpty()) { throw new InvalidCommandException("Password field is empty."); }

        for (User account : users) {
            if (account.getEmail().equals(email)) {
                if (account.verifyAuthentication(password.hashCode())) {
                    currentUser = account;
                    return account;
                } else {
                    throw new InvalidCommandException("Incorrect password. Try again.");
                }
            }
        }

        throw new InvalidCommandException("No account is registered under this e-mail address. Try again.");
    }

    protected User newAccount(String email, String password) throws InvalidCommandException {
        if (email.isEmpty()) { throw new InvalidCommandException("E-mail field is empty."); }
        if (password.isEmpty()) { throw new InvalidCommandException("Password field is empty."); }
        if (!isValidEmail(email)) { throw new InvalidCommandException("Please insert a valid e-mail address. Try again."); }
        if (!isValidPassword(password)) { throw new InvalidCommandException("Please insert a valid passwod. Try again."); }

        for (User account : users) {
            if (account.getEmail().equals(email)) {
                throw new InvalidCommandException("There is already an user with this e-mail.");
            }
        }

        currentUser = new User(email, password);
        users.add(currentUser);
        return currentUser;
    }

    protected boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }

        boolean atSymPresent = false;

        for (int i = 0; i < email.length(); i++) {
            char c = email.charAt(i);

            if (c == '@') {
                if (atSymPresent) {
                    return false;
                }

                if (i == 0 || i == email.length() - 1) {
                    return false;
                }

                atSymPresent = true;
            }
        }

        return atSymPresent;
    }

    protected boolean isValidPassword(String password) {
        if (password == null) {
            return false;
        }

        if (password.length() < 7) {
            return false;
        }

        boolean lowercase = false;
        boolean uppercase = false;

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);

            if (c >= 'A' && c <= 'Z') {
                uppercase = true;
            }

            if (c >= 'a' && c <= 'z') {
                lowercase = true;
            }
        }

        return lowercase && uppercase;
    }

    protected ImageIcon createImageIcon(String path, JLabel mainLabel) {
        Path iconPath = FileSystems.getDefault().getPath("assets", path);
        ImageIcon img = new ImageIcon(iconPath.toString());
        img = new ImageIcon(img.getImage().getScaledInstance(mainLabel.getWidth(), mainLabel.getHeight(), Image.SCALE_SMOOTH));
        return img;
    }

    static void main(String[] args) {
        Main application = Main.getInstance();
        application.read();
        application.setLoginScreen();
        //while (true) {
        //    application.run();
        //}
    }
}

/*
    public void run() {
        System.out.println();
        System.out.println("-------------------------");
        System.out.println(" Welcome to ChessMaster!");
        System.out.println("-------------------------");
        System.out.println();

        byte[] stdinBuffer = new byte[512];
        int option;

        // Authentication option
        while (true) {
            System.out.println("Please choose an authentication option.");
            System.out.println("Create a new account (1) | Login (2)");
            System.out.print("Option: ");

            try {
                if (System.in.read(stdinBuffer, 0, 512) == 2) {
                    option = stdinBuffer[0] - '0';
                    if (option == 1 || option == 2) {
                        break;
                    } else {
                        throw new InvalidCommandException("Option code is invalid.");
                    }
                }
            } catch (IOException e) {
                System.err.print("ERROR: Cannot read from standard input. Error description: " + e.getMessage() + " If the error persists, restart the application.");
            } catch (InvalidCommandException e) {
                System.err.print("ERROR: Invalid command. Error description: " + e.getMessage());
            } finally {
                System.out.println();
            }
        }

        BufferedReader stdinReader = new BufferedReader(new InputStreamReader(System.in));
        User user;

        // Ask for credentials
        while (true) {
            String email;
            String password;
            System.out.println("Please insert your " + (option == 1 ? "new" : "user") + " credentials.");

            if (option == 1) {
                System.out.println("Password must contain both lowercase and uppercase letters.");
                System.out.println("Minimum length is 8 characters.");
            }

            try {
                System.out.print("E-mail: ");
                email = stdinReader.readLine();
                if (!isValidEmail(email)) {
                    System.out.println("\033[31mPlease insert a valid e-mail address. Try again.\033[0m");
                    System.out.println();
                    continue;
                }

                System.out.print("Password: ");
                password = stdinReader.readLine();
                if (!isValidPassword(password)) {
                    System.out.println("\033[31mPlease insert a valid password. Try again.\033[0m");
                    System.out.println();
                    continue;
                }

                if (option == 1) {
                    user = newAccount(email, password);
                } else {
                    user = login(email, password);
                }

                if (user != null) {
                    break;
                }
            } catch (IOException e) {
                System.err.print("ERROR: Cannot read from standard input. Error description: " + e.getMessage() + "If the error persists, restart the application.");
            } catch (InvalidCommandException e) {
                System.err.print("ERROR: Invalid command. Error description: " + e.getMessage());
            } finally {
                System.out.println();
            }
        }

        // Main Menu
        while (true) {
            System.out.println("\n\n\n\n\n\n\n\n\n-------------------------");
            System.out.println("        Main Menu");
            System.out.println("-------------------------\n");
            System.out.println("Welcome, " + user.getEmail() + "!");
            System.out.println("Your score: " + user.getPoints());
            System.out.println("\nStart a new game (1), load an existing game (2) or log out (3).");
            System.out.print("Option: ");

            try {
                String operation = stdinReader.readLine();
                if (operation.length() == 1) {
                    int opCode = operation.charAt(0) - '0';
                    if (opCode < 1 || opCode > 3) {
                        throw new InvalidCommandException("Option code is invalid.");
                    }

                    if (opCode == 1) {
                        handleNewGame();
                        write();
                    }

                    if (opCode == 2) {
                        List<Game> activeGames = currentUser.getActiveGames();
                        if (activeGames.isEmpty()) {
                            System.out.println("\nNo games pending.");
                            continue;
                        }

                        System.out.print("Choose one of the following game IDs: ");
                        for (Game game : activeGames) {
                            System.out.print(game.getId() + " ");
                        }
                        System.out.print("\nChosen ID: ");
                        int id = Integer.parseInt(stdinReader.readLine());
                        Game selectedGame = null;
                        for (Game game : activeGames) {
                            if (game.getId() == id) {
                                selectedGame = game;
                            }
                        }

                        if (selectedGame == null) {
                            throw new InvalidCommandException("Invalid Game ID. Try again.");
                        }

                        selectedGame.resume();

                        if (selectedGame.hasEnded()) {
                            currentUser.addPoints(selectedGame.getPointsResult());
                        }

                        write();
                    }

                    if (opCode == 3) {
                        currentUser = null;
                        write();
                        return;
                    }
                }
            } catch (IOException e) {
                System.err.println("ERROR: Cannot read from standard input. Error description: " + e.getMessage() + " If the error persists, restart the application.");
            } catch (InvalidCommandException e) {
                System.err.print("ERROR: Invalid command. Error description: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.err.println("The ID you have provided is not a number. Try again. (Error Message: " + e.getMessage() + ")");
            } finally {
                System.out.println();
                }
            }
    }
*/

/*

public void handleNewGame() {
        System.out.println("\n\n\n\n\n\n\n\n\n");
        System.out.print("Enter your alias: ");
        BufferedReader stdinReader = new BufferedReader(new InputStreamReader(System.in));
        String alias;
        Colors chosenColor;
        boolean autoplay = true;

        try {
            alias = stdinReader.readLine();
            while (true) {
                System.out.print("Choose your color (WHITE / BLACK): ");
                String color = stdinReader.readLine();

                if (!(color.equalsIgnoreCase("WHITE") || color.equalsIgnoreCase("BLACK"))) {
                    System.out.println("\033[31mInvalid entry. Try again.\033[0m");
                } else {
                    if (color.equalsIgnoreCase("WHITE")) {
                        chosenColor = Colors.WHITE;
                    } else {
                        chosenColor = Colors.BLACK;
                    }
                    break;
                }
            }

            System.out.println("\nWould you like to disable automatic play for the Computer? (YES / other input)");
            String autoplayAnswer = stdinReader.readLine();

            if (autoplayAnswer.equalsIgnoreCase("yes")) {
                autoplay = false;
                System.out.println("\nAutomatic play has been disabled.");
            } else {
                System.out.println("\nAutomatic play is enabled.");
            }

            System.out.print("Press enter to start...");
            stdinReader.read();
        } catch (IOException e) {
            System.err.println("ERROR: Cannot read from standard input. Error description: " + e.getMessage() + " If the error persists, restart the application.");
            return;
        }

        int id = games.size() + 1;
        Game newGame = new Game(id, alias, chosenColor, autoplay);
        games.put(id, newGame);
        newGame.start();

        // Game exited

        if (newGame.hasEnded()) {
            currentUser.addPoints(newGame.getPointsResult());
        } else {
            currentUser.addGame(newGame);
        }

        write();
    }

*/