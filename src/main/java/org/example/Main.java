package org.example;

import org.example.dao.JdbcServerDao;
import org.example.service.ServerService;
import org.example.ui.ServerController;
import org.example.ui.ServerView;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { /* стандартный Swing Look and Feel */ }
            new ServerController(new ServerService(new JdbcServerDao()), new ServerView()).start();
        });
    }
}
