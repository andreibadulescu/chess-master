import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;

import java.util.function.Consumer;

public class BoardView extends JPanel implements ActionListener {
    Game game;
    Position selectedPosition = null;
    JPanel currentPanel = null;
    Consumer<Integer> callback;
    JButton forfeitButton;
    JButton exitButton;

    public BoardView(Game game, Consumer<Integer> callback) {
        super();
        this.game = game;
        this.callback = callback;
        triggerDraw();
    }

    public void triggerDraw() {
        if (currentPanel != null) {
            remove(currentPanel);
        }

        currentPanel = new JPanel();
        int gameStatus = game.checkGameStatus();

        if (gameStatus == 2) {
            JOptionPane.showMessageDialog(getRootPane(), "You lost, the computer took your King!", "Game Lost", JOptionPane.ERROR_MESSAGE);
            callback.accept(2);
        }

        if (gameStatus == 1) {
            JOptionPane.showMessageDialog(getRootPane(), "You are in check! Proceed with care.", "Player in check", JOptionPane.WARNING_MESSAGE);
        }

        Consumer<Position> callback = null;
        if (selectedPosition == null) {
            callback = new Consumer<Position>() {
                @Override
                public void accept(Position position) {
                    setSelectedPosition(position);
                    triggerDraw();
                }
            };
        } else {
            callback = new Consumer<Position>() {
                @Override
                public void accept(Position position) {
                    try {
                        if (position.equals(selectedPosition)) {
                            selectedPosition = null;
                            triggerDraw();
                        } else {
                            if (game.getBoard().getPieceAt(selectedPosition).getPossibleMoves(game.getBoard()).contains(position)) {
                                game.addMove(selectedPosition, position);
                                selectedPosition = null;
                                game.switchPlayer();

                                if (!game.checkForCheckMate()) {
                                    game.gameHasEnded = true;
                                    game.getPlayerList().get(game.playerId).modifyPoints(new ForfeitScoreStrategy().getPoints(null));
                                    game.getPlayerList().get(1 - game.playerId).modifyPoints(new WinScoreStrategy().getPoints(null));
                                    JOptionPane.showMessageDialog(getRootPane(), "You won by capturing the Computer's King! Congratulations!");
                                    getCallback().accept(1);
                                    return;
                                }

                                game.makeAutomaticMove();
                                if (game.hasEnded()) {
                                    JOptionPane.showMessageDialog(getRootPane(), "The match ended with a draw. You won 150 points.");
                                    getCallback().accept(3);
                                    return;
                                }
                                triggerDraw();
                            }
                        }
                    } catch (InvalidMoveException e) {
                        JOptionPane.showMessageDialog(getRootPane(), "Selected move is invalid.", "Invalid Move Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
        }

        currentPanel.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.NONE;

        c.gridwidth = 3;
        c.gridx = 0;
        c.gridy = 0;
        c.insets = new Insets(0, 0, 20, 0);
        currentPanel.add(new TableView(game, selectedPosition, callback), c);

        c.gridwidth = 1;
        c.gridx = 1;
        c.gridy = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 80, 0, 60);
        JLabel yourTurnLabel = new JLabel("Your turn, " + game.getPlayerList().get(game.playerId).getName());
        currentPanel.add(yourTurnLabel, c);

        c.gridwidth = 1;
        c.gridx = 0;
        c.gridy = 1;
        c.fill = GridBagConstraints.NONE;
        c.insets = new Insets(0, 0, 0, 0);
        forfeitButton = new JButton("Forfeit");
        forfeitButton.addActionListener(this);
        currentPanel.add(forfeitButton, c);

        c.gridwidth = 1;
        c.gridx = 2;
        c.gridy = 1;
        exitButton = new JButton("Exit");
        exitButton.addActionListener(this);
        currentPanel.add(exitButton, c);

        currentPanel.setVisible(true);
        add(currentPanel);
        setVisible(true);
        revalidate();
        repaint();
    }

    private Consumer<Integer> getCallback() {
        return callback;
    }

    private void setSelectedPosition(Position position) {
        selectedPosition = position;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource().equals(forfeitButton)) {
            game.gameHasEnded = true;
            game.getPlayerList().get(game.playerId).modifyPoints(new ForfeitScoreStrategy().getPoints(null));
            game.getPlayerList().get(1 - game.playerId).modifyPoints(new WinScoreStrategy().getPoints(null));
            JOptionPane.showMessageDialog(getRootPane(), "You lost by forfeiting the match!");
            getCallback().accept(1);
            return;
        }

        if (e.getSource().equals(exitButton)) {
            getCallback().accept(0);
            return;
        }
    }
}

class TableView extends JPanel {
    Game game;
    Dimension boxSize = new Dimension(60, 60);

    public TableView(Game game, Position selectedPosition, Consumer<Position> callback) {
        super();
        this.game = game;

        setLayout(new GridLayout(9, 9));

        for (int row = 8; row >= 1; row--) {
            JLabel rowAnnot = new JLabel("   " + row);
            rowAnnot.setForeground(new Color(65, 131, 74));
            rowAnnot.setFont(new Font("Helvetica New", Font.PLAIN, 24));
            add(rowAnnot);

            for (char column = 'A'; column <= 'H'; column++) {
                JPanel squareView = new JPanel();
                squareView.setBackground(determineSquareColor(row, column, selectedPosition));
                squareView.setPreferredSize(boxSize);
                squareView.setVisible(true);

                Position boxPos = new Position(row, column);

                Piece currentPiece = game.getBoard().getPieceAt(boxPos);
                if (currentPiece != null) {
                    Path iconPath = FileSystems.getDefault().getPath("assets", currentPiece.symbol() + currentPiece.getColor().name() + ".png");
                    ImageIcon img = new ImageIcon(iconPath.toString());
                    img = new ImageIcon(img.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH));
                    JLabel imageLabel = new JLabel(img);
                    squareView.add(imageLabel);
                }

                squareView.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (selectedPosition == null) {
                            if (game.getBoard().getPieceAt(boxPos) == null) {
                                return;
                            }
                        }
                        callback.accept(boxPos);
                    }
                });

                add(squareView);
                setVisible(true);
            }
        }

        JLabel colAnnot = new JLabel("");
        colAnnot.setPreferredSize(boxSize);
        add(colAnnot);
        for (char i = 'A'; i <= 'H'; i++) {
            colAnnot = new JLabel("   " + i);
            colAnnot.setPreferredSize(boxSize);
            colAnnot.setForeground(new Color(65, 131, 74));
            colAnnot.setFont(new Font("Helvetica New", Font.PLAIN, 24));
            add(colAnnot);
        }
    }

    private Color determineSquareColor(int row, char column, Position selectedPosition) {
        if (selectedPosition != null && new Position(row, column).equals(selectedPosition)) {
            return new Color(69, 111, 218);
        }

        int rowRemainder = row % 2;
        int colRemainder = (column - 'A' + 1) % 2;
        if (rowRemainder % 2 == 1) {
            if (colRemainder % 2 == 1) {
                return new Color(65, 131, 74);
            } else {
                return new Color(209, 200, 165);
            }
        } else {
            if (colRemainder % 2 == 1) {
                return new Color(209, 200, 165);
            } else {
                return new Color(65, 131, 74);
            }
        }
    }
}
