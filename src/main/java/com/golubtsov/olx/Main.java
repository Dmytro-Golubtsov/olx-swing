package com.golubtsov.olx;

import com.golubtsov.olx.controller.MainController;
import com.golubtsov.olx.repository.AdRepository;
import com.golubtsov.olx.repository.InMemoryAdRepository;
import com.golubtsov.olx.repository.InMemoryUserRepository;
import com.golubtsov.olx.repository.UserRepository;
import com.golubtsov.olx.service.AdService;
import com.golubtsov.olx.service.UserService;
import com.golubtsov.olx.view.ConsoleView;

public class Main {

    public static void main(String[] args) {

        // Инициализация репозиториев
        UserRepository userRepository = new InMemoryUserRepository();
        AdRepository adRepository = new InMemoryAdRepository();

        // Инициализация сервисов
        UserService userService = new UserService(userRepository);
        AdService adService = new AdService(adRepository);

        // View
        ConsoleView view = new ConsoleView();

        // Контроллер
        MainController controller = new MainController(userService, adService, view);

        // Запуск приложения
        controller.start();
    }
}
