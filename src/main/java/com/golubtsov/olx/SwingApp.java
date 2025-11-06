package com.golubtsov.olx;

import com.golubtsov.olx.repository.AdRepository;
import com.golubtsov.olx.repository.InMemoryAdRepository;
import com.golubtsov.olx.repository.InMemoryUserRepository;
import com.golubtsov.olx.repository.UserRepository;
import com.golubtsov.olx.service.AdService;
import com.golubtsov.olx.service.UserService;
import com.golubtsov.olx.ui.swing.SwingMainFrame;

import javax.swing.SwingUtilities;

public class SwingApp {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            // Инициализация репозиториев
            UserRepository userRepository = new InMemoryUserRepository();
            AdRepository adRepository = new InMemoryAdRepository();

            // Инициализация сервисов
            UserService userService = new UserService(userRepository);
            AdService adService = new AdService(adRepository);

            // Создаём и показываем главное окно
            SwingMainFrame frame = new SwingMainFrame(userService, adService);
            frame.setVisible(true);
        });
    }
}
