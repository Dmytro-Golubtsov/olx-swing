package com.golubtsov.olx.controller;

import com.golubtsov.olx.model.Ad;
import com.golubtsov.olx.model.Category;
import com.golubtsov.olx.model.User;
import com.golubtsov.olx.service.AdService;
import com.golubtsov.olx.service.UserService;
import com.golubtsov.olx.view.ConsoleView;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class MainController {

    private final UserService userService;
    private final AdService adService;
    private final ConsoleView view;

    private User currentUser;

    public MainController(UserService userService,
                          AdService adService,
                          ConsoleView view) {
        this.userService = userService;
        this.adService = adService;
        this.view = view;
    }

    public void start() {
        boolean running = true;

        view.printLine("Добро пожаловать в консольный OLX!");

        while (running) {
            if (currentUser == null) {
                view.showGuestMenu();
                int choice = view.readInt("Выберите пункт меню: ");
                running = handleGuestChoice(choice);
            } else {
                view.showUserMenu(currentUser);
                int choice = view.readInt("Выберите пункт меню: ");
                running = handleUserChoice(choice);
            }
        }

        view.printLine("До встречи!");
    }

    private boolean handleGuestChoice(int choice) {
        switch (choice) {
            case 1:
                handleRegister();
                return true;
            case 2:
                handleLogin();
                return true;
            case 3:
                handleListAllAds();
                return true;
            case 4:
                handleSearchAds();
                return true;
            case 0:
                // выход из приложения
                return false;
            default:
                view.printLine("Неизвестный пункт меню. Попробуйте ещё раз.");
                return true;
        }
    }

    private boolean handleUserChoice(int choice) {
        switch (choice) {
            case 1:
                handleCreateAd();
                return true;
            case 2:
                handleListMyAds();
                return true;
            case 3:
                handleListAllAds();
                return true;
            case 4:
                handleSearchAds();
                return true;
            case 5:
                handleLogout();
                return true;
            case 0:
                // выход из приложения
                return false;
            default:
                view.printLine("Неизвестный пункт меню. Попробуйте ещё раз.");
                return true;
        }
    }

    // ---------- Обработчики действий ----------

    private void handleRegister() {
        view.printLine("=== Регистрация ===");
        String name = view.readLine("Имя: ");
        String email = view.readLine("Email: ");
        String phone = view.readLine("Телефон: ");

        try {
            User user = userService.register(name, email, phone);
            view.printLine("Пользователь успешно зарегистрирован. Ваш ID: " + user.getId());
        } catch (IllegalArgumentException e) {
            view.printLine("Ошибка регистрации: " + e.getMessage());
        }
    }

    private void handleLogin() {
        view.printLine("=== Вход ===");
        String email = view.readLine("Email: ");

        Optional<User> userOpt = userService.login(email);
        if (userOpt.isPresent()) {
            currentUser = userOpt.get();
            view.printLine("Вы вошли как: " + currentUser.getName() + " (" + currentUser.getEmail() + ")");
        } else {
            view.printLine("Пользователь с таким email не найден.");
        }
    }

    private void handleLogout() {
        currentUser = null;
        view.printLine("Вы вышли из аккаунта.");
    }

    private void handleCreateAd() {
        if (currentUser == null) {
            view.printLine("Для создания объявления нужно войти в систему.");
            return;
        }

        view.printLine("=== Создание объявления ===");
        String title = view.readLine("Заголовок: ");
        String description = view.readLine("Описание: ");
        BigDecimal price = view.readBigDecimal("Цена: ");
        Category category = view.chooseCategory();

        try {
            Ad ad = adService.createAd(currentUser, title, description, price, category);
            view.printLine("Объявление создано. ID: " + ad.getId());
        } catch (IllegalArgumentException e) {
            view.printLine("Ошибка при создании объявления: " + e.getMessage());
        }
    }

    private void handleListAllAds() {
        view.printLine("=== Все активные объявления ===");
        List<Ad> ads = adService.listActiveAds();
        if (ads.isEmpty()) {
            view.printLine("Пока нет активных объявлений.");
        } else {
            view.printAds(ads);
        }
    }

    private void handleListMyAds() {
        if (currentUser == null) {
            view.printLine("Сначала войдите в систему.");
            return;
        }
        view.printLine("=== Мои объявления ===");
        List<Ad> ads = adService.listAdsByOwner(currentUser);
        if (ads.isEmpty()) {
            view.printLine("У вас пока нет объявлений.");
        } else {
            view.printAds(ads);
        }
    }

    private void handleSearchAds() {
        view.printLine("=== Поиск объявлений ===");
        String query = view.readLine("Введите текст для поиска: ");
        List<Ad> ads = adService.searchActiveAds(query);
        if (ads.isEmpty()) {
            view.printLine("Объявлений по запросу не найдено.");
        } else {
            view.printAds(ads);
        }
    }
}
