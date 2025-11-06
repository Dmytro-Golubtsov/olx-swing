package com.golubtsov.olx.view;

import com.golubtsov.olx.model.Ad;
import com.golubtsov.olx.model.Category;
import com.golubtsov.olx.model.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class ConsoleView {

    private final Scanner scanner = new Scanner(System.in);

    public void printLine(String message) {
        System.out.println(message);
    }

    // Меню для гостя (не залогинен)
    public void showGuestMenu() {
        System.out.println();
        System.out.println("=== Главное меню (гость) ===");
        System.out.println("1. Регистрация");
        System.out.println("2. Вход");
        System.out.println("3. Просмотр всех объявлений");
        System.out.println("4. Поиск объявлений");
        System.out.println("0. Выход");
    }

    // Меню для залогиненного пользователя
    public void showUserMenu(User currentUser) {
        System.out.println();
        System.out.println("=== Главное меню (пользователь: " + currentUser.getEmail() + ") ===");
        System.out.println("1. Создать объявление");
        System.out.println("2. Мои объявления");
        System.out.println("3. Просмотр всех объявлений");
        System.out.println("4. Поиск объявлений");
        System.out.println("5. Выйти из аккаунта");
        System.out.println("0. Выход из приложения");
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Введите, пожалуйста, число.");
            }
        }
    }

    public BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return new BigDecimal(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Введите корректное число (например, 100 или 99.99).");
            }
        }
    }

    public Category chooseCategory() {
        System.out.println("Выберите категорию:");

        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + ". " + categories[i]);
        }

        while (true) {
            int choice = readInt("Номер категории: ");
            if (choice >= 1 && choice <= categories.length) {
                return categories[choice - 1];
            } else {
                System.out.println("Неверный номер категории, попробуйте ещё раз.");
            }
        }
    }

    public void printAds(List<Ad> ads) {
        System.out.println();
        System.out.println("=== Объявления ===");

        if (ads == null || ads.isEmpty()) {
            System.out.println("Нет объявлений для отображения.");
            return;
        }

        for (Ad ad : ads) {
            System.out.println("ID: " + ad.getId());
            System.out.println("Заголовок: " + ad.getTitle());
            System.out.println("Описание: " + ad.getDescription());
            System.out.println("Цена: " + ad.getPrice());
            System.out.println("Категория: " + ad.getCategory());
            System.out.println("Статус: " + ad.getStatus());
            System.out.println("Владелец: " +
                    (ad.getOwner() != null ? ad.getOwner().getEmail() : "неизвестно"));
            System.out.println("Создано: " + ad.getCreatedAt());
            System.out.println("------------------------------");
        }
    }
}
