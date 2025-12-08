package com.golubtsov.olx.view;

import com.golubtsov.olx.model.Ad;
import com.golubtsov.olx.model.Category;
import com.golubtsov.olx.model.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

/**
 * Simple console-based view used by MainController.
 * Responsible only for input/output, without any business logic.
 */
public class ConsoleView {

    private final Scanner scanner = new Scanner(System.in);

    /**
     * Prints a single line to the console.
     */
    public void printLine(String message) {
        System.out.println(message);
    }

    /**
     * Shows main menu for guest (not logged-in) users.
     */
    public void showGuestMenu() {
        System.out.println();
        System.out.println("=== Main menu (guest) ===");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("3. View all ads");
        System.out.println("4. Search ads");
        System.out.println("0. Exit");
    }

    /**
     * Shows main menu for logged-in users.
     */
    public void showUserMenu(User currentUser) {
        System.out.println();
        System.out.println("=== Main menu (user: " + currentUser.email() + ") ===");
        System.out.println("1. Create ad");
        System.out.println("2. My ads");
        System.out.println("3. View all ads");
        System.out.println("4. Search ads");
        System.out.println("5. Edit my ad");
        System.out.println("6. Delete my ad");
        System.out.println("7. Edit my profile");
        System.out.println("8. Logout");
        System.out.println("0. Exit application");
    }

    /**
     * Reads a trimmed line from stdin after printing the given prompt.
     */
    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Reads an integer from stdin with basic validation loop.
     */
    public int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    /**
     * Reads a BigDecimal from stdin with validation.
     */
    public BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                // Allow both "." and "," as decimal separators
                String normalized = line.trim().replace(',', '.');
                return new BigDecimal(normalized);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number (e.g. 100 or 99.99).");
            }
        }
    }

    /**
     * Lets the user choose a category from the Category enum.
     */
    public Category chooseCategory() {
        System.out.println("Choose a category:");

        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + ". " + categories[i]);
        }

        while (true) {
            int choice = readInt("Category number: ");
            if (choice >= 1 && choice <= categories.length) {
                return categories[choice - 1];
            } else {
                System.out.println("Invalid category number, please try again.");
            }
        }
    }

    /**
     * Pretty-prints a list of ads to the console.
     */
    public void printAds(List<Ad> ads) {
        System.out.println();
        System.out.println("=== Ads ===");

        if (ads == null || ads.isEmpty()) {
            System.out.println("No ads to display.");
            return;
        }

        for (Ad ad : ads) {
            System.out.println("ID: " + ad.id());
            System.out.println("Title: " + ad.title());
            System.out.println("Description: " + ad.description());
            System.out.println("Price: " + ad.price());
            System.out.println("Category: " + ad.category());
            System.out.println("Status: " + ad.status());
            System.out.println("Owner: " +
                    (ad.owner() != null ? ad.owner().email() : "unknown"));
            System.out.println("Created at: " + ad.createdAt());
            System.out.println("------------------------------");
        }
    }
}
