package menu1.view;

import javax.swing.*;
import java.awt.*;
import menu1.controller.MenuFacade;

public class Menu extends JFrame {

    private final MenuFacade facade;

    public Menu(MenuFacade facade) {
        super("Red Echoes - Main Menu");

        this.facade = facade;

        setSize(460, 480);
        setLocationRelativeTo(null);
        setResizable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel container = new JPanel(new BorderLayout());
        setContentPane(container);

        JLabel title = new JLabel("RED ECHOES", SwingConstants.CENTER);
        container.add(title, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(5, 1, 0, 10));
        buttons.setPreferredSize(new Dimension(180, 180));

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.add(buttons);

        container.add(centerPanel, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new GridLayout(5, 1, 0, 10));
        buttons.setPreferredSize(new Dimension(180, 180));

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.add(buttons);

        container.add(centerPanel, BorderLayout.CENTER);

        JButton newGame = new JButton("New Game");
        JButton continueGame = new JButton("Continue Game");
        JButton loadGame = new JButton("Load Game");
        JButton options = new JButton("Options");
        JButton exit = new JButton("Exit Game");

        buttons.add(newGame);
        buttons.add(continueGame);
        buttons.add(loadGame);
        buttons.add(options);
        buttons.add(exit);

        newGame.addActionListener(e -> facade.NewGameButton());
        continueGame.addActionListener(e -> facade.ContinueGameButton());
        loadGame.addActionListener(e -> facade.LoadGameButton());
        options.addActionListener(e -> facade.OptionButton());
        exit.addActionListener(e -> facade.ExitButton());
    }

    public void showMenu() {
        setVisible(true);
    }
}