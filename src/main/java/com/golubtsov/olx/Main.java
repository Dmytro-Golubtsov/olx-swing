package com.golubtsov.olx;

import com.golubtsov.olx.controller.MainController;
import com.golubtsov.olx.repository.AdRepository;
import com.golubtsov.olx.repository.InMemoryAdRepository;
import com.golubtsov.olx.repository.InMemoryUserRepository;
import com.golubtsov.olx.repository.UserRepository;
import com.golubtsov.olx.service.AdService;
import com.golubtsov.olx.service.UserService;
import com.golubtsov.olx.ui.swing.MainWindow;
import com.golubtsov.olx.view.ConsoleView;

import javax.swing.*;

/**
 * Program arguments:
 *  - "console" – run in console mode
 *  - "gui" or "swing" – run Swing GUI
 *  - no args = gui mode
 */
public class Main {

    public static void main(String[] args) {

        // --- Choose mode based on program arguments ---
        String mode;
        if (args.length == 0) {
            mode = "gui"; // default
            System.out.println("No mode specified, starting in GUI mode. " +
                    "You can use 'console' or 'gui' as program arguments.");
        } else {
            mode = args[0].toLowerCase();
        }

        // --- Common wiring: repositories + services ---
        UserRepository userRepository = new InMemoryUserRepository();
        UserService userService = new UserService(userRepository);

        AdRepository adRepository = new InMemoryAdRepository();
        AdService adService = new AdService(adRepository);

        switch (mode) {
            case "console" -> startConsoleMode(userService, adService);
            case "gui", "swing" -> startGuiMode(userService, adService);
            default -> {
                System.out.println("Unknown mode: " + mode);
                System.out.println("Use one of: console | gui");
            }
        }
    }

    // ==================== Console mode ====================

    private static void startConsoleMode(UserService userService, AdService adService) {
        ConsoleView consoleView = new ConsoleView();
        MainController controller = new MainController(userService, adService, consoleView);
        controller.start();
    }

    // ==================== GUI mode ====================

    private static void startGuiMode(UserService userService, AdService adService) {
        SwingUtilities.invokeLater(() -> {
            MainWindow mainWindow = new MainWindow(userService, adService);

            JFrame frame = new JFrame("OLX - Swing GUI");
            frame.setContentPane(mainWindow.getRootPanel());
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
