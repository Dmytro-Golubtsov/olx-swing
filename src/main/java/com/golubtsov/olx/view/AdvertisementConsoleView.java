package com.golubtsov.olx.view;

import com.golubtsov.olx.model.Advertisement;
import com.golubtsov.olx.model.Category;
import com.golubtsov.olx.model.Condition;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Scanner;

public class AdvertisementConsoleView {
    private final Scanner in;

    public AdvertisementConsoleView(Scanner in) {
        this.in = in;
    }

    public void showMenu() {
        System.out.println("\n=== OLX (console) ===");
        System.out.println("1) Create new advertisement");
        System.out.println("2) Show all advertisements");
        System.out.println("0) Exit");
        System.out.print("Choise: ");
    }

    public Advertisement readAdvertisement() {
        System.out.println("\n— New Advertisement —");

        System.out.print("Title: ");
        String title = readNonEmpty();

        System.out.print("Description: ");
        String description = readNonEmpty();

        System.out.println("Category (enter number):");
        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            System.out.printf("%d) %s%n", i + 1, cats[i].name());
        }
        int cIdx = readIndex(1, cats.length) - 1;
        Category category = cats[cIdx];

        System.out.print("Price (number): ");
        BigDecimal price = readPrice();

        System.out.println("Condition: 1) NEW  2) USED");
        int s = readIndex(1, 2);
        Condition condition = (s == 1) ? Condition.NEW : Condition.USED;

        return new Advertisement(title, description, category, price, condition);
    }

    public void showValidationErrors(Map<String, String> errs) {
        System.out.println("\nErrors:");
        errs.forEach((k, v) -> System.out.printf("- %s: %s%n", k, v));
    }

    public void showCreated() {
        System.out.println("AD saved.\n");
    }

    public void listAll(Iterable<Advertisement> ads) {
        System.out.println("\n— List of Advertisements —");
        int i = 1;
        for (Advertisement ad : ads) {
            System.out.printf("%d) %s | %s | %s | %s%n",
                    i++,
                    ad.getTitle(),
                    ad.getCategory(),
                    ad.getCondition(),
                    ad.getPrice().toPlainString());
            System.out.println("   " + ad.getDescription());
        }
        if (i == 1) System.out.println("(empty)");
    }

    // --- helpers ---

    private String readNonEmpty() {
        String s;
        do { s = in.nextLine().trim(); } while (s.isEmpty());
        return s;
    }

    private int readIndex(int min, int max) {
        while (true) {
            String s = in.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) { }
            System.out.print("Enter number " + min + "–" + max + ": ");
        }
    }

    private BigDecimal readPrice() {
        while (true) {
            String s = in.nextLine().trim().replace(',', '.');
            try {
                BigDecimal v = new BigDecimal(s);
                if (v.signum() >= 0) return v;
            } catch (NumberFormatException ignored) { }
            System.out.print("Incorrect price (try again): ");
        }
    }
}
