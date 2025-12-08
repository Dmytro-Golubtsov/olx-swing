package com.golubtsov.olx.controller;

import com.golubtsov.olx.model.Ad;
import com.golubtsov.olx.model.Category;
import com.golubtsov.olx.model.User;
import com.golubtsov.olx.service.AdService;
import com.golubtsov.olx.service.UserService;
import com.golubtsov.olx.view.ConsoleView;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Main controller for the console-based OLX application.
 * Coordinates interaction between console view, user service and ad service.
 */
@RequiredArgsConstructor
public class MainController {

    private final UserService userService;
    private final AdService adService;
    private final ConsoleView view;

    /**
     * Currently logged-in user (null when working as a guest).
     */
    private User currentUser;

    /**
     * Entry point for the console mode.
     * Shows menus and dispatches user actions until the user exits.
     */
    public void start() {
        boolean running = true;

        view.printLine("Welcome to console OLX!");

        while (running) {
            if (currentUser == null) {
                view.showGuestMenu();
                int choice = view.readInt("Choose menu item: ");
                running = handleGuestChoice(choice);
            } else {
                view.showUserMenu(currentUser);
                int choice = view.readInt("Choose menu item: ");
                running = handleUserChoice(choice);
            }
        }

        view.printLine("See you next time!");
    }

    /**
     * Handles menu choices for guest (not logged-in) users.
     *
     * @return true to keep the application running, false to exit.
     */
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
                return false; // exit application
            default:
                view.printLine("Unknown menu item. Please try again.");
                return true;
        }
    }

    /**
     * Handles menu choices for logged-in users.
     *
     * @return true to keep the application running, false to exit.
     */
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
                handleEditAd();
                return true;
            case 6:
                handleDeleteAd();
                return true;
            case 7:
                handleUpdateUserData();
                return true;
            case 8:
                handleLogout();
                return true;
            case 0:
                return false; // exit application
            default:
                view.printLine("Unknown menu item. Please try again.");
                return true;
        }
    }

    // ---------- Action handlers: user management ----------

    /**
     * Handles user registration flow.
     */
    private void handleRegister() {
        view.printLine("=== Registration ===");
        String name = view.readLine("Name: ");
        String email = view.readLine("Email: ");
        String phone = view.readLine("Phone: ");
        String password = view.readLine("Password: ");
        String confirmPassword = view.readLine("Confirm password: ");

        if (!password.equals(confirmPassword)) {
            view.printLine("Passwords do not match. Please try again.");
            return;
        }

        try {
            User user = userService.register(name, email, phone, password);
            view.printLine("User registered successfully. Your ID: " + user.id());
        } catch (IllegalArgumentException e) {
            view.printLine("Registration error: " + e.getMessage());
        }
    }

    /**
     * Handles login flow: asks for email and password and delegates to UserService.
     */
    private void handleLogin() {
        view.printLine("=== Login ===");
        String email = view.readLine("Email: ");
        String password = view.readLine("Password: ");

        Optional<User> userOpt = userService.login(email, password);
        if (userOpt.isPresent()) {
            currentUser = userOpt.get();
            view.printLine("Logged in as: " + currentUser.name() + " (" + currentUser.email() + ")");
        } else {
            view.printLine("Invalid email or password.");
        }
    }

    /**
     * Logs the current user out.
     */
    private void handleLogout() {
        currentUser = null;
        view.printLine("You have been logged out.");
    }

    /**
     * Handles updating current user's basic data (name, email, phone).
     */
    private void handleUpdateUserData() {
        if (currentUser == null) {
            view.printLine("Please log in first.");
            return;
        }

        view.printLine("=== Update user data ===");
        view.printLine("Leave field empty to keep current value.");

        String newName = view.readLine("Name (" + currentUser.name() + "): ").trim();
        String newEmail = view.readLine("Email (" + currentUser.email() + "): ").trim();
        String newPhone = view.readLine("Phone (" + safe(currentUser.phone()) + "): ").trim();

        // Empty string means "do not change"
        String nameParam = newName.isEmpty() ? null : newName;
        String emailParam = newEmail.isEmpty() ? null : newEmail;
        String phoneParam = newPhone.isEmpty() ? null : newPhone;

        try {
            User updated = userService.updateUserData(currentUser.id(), nameParam, emailParam, phoneParam);
            currentUser = updated; // keep session in sync
            view.printLine("User data updated.");
        } catch (IllegalArgumentException e) {
            view.printLine("Error while updating user data: " + e.getMessage());
        }
    }

    // ---------- Action handlers: ads ----------

    /**
     * Handles creation of a new ad owned by the current user.
     */
    private void handleCreateAd() {
        if (currentUser == null) {
            view.printLine("You must be logged in to create an ad.");
            return;
        }

        view.printLine("=== Create ad ===");
        String title = view.readLine("Title: ");
        String description = view.readLine("Description: ");
        java.math.BigDecimal price = view.readBigDecimal("Price: ");
        Category category = view.chooseCategory();

        try {
            Ad ad = adService.createAd(currentUser, title, description, price, category);
            view.printLine("Ad created. ID: " + ad.id());
        } catch (IllegalArgumentException e) {
            view.printLine("Error while creating ad: " + e.getMessage());
        }
    }

    /**
     * Shows all active ads in the system.
     */
    private void handleListAllAds() {
        view.printLine("=== All active ads ===");
        List<Ad> ads = adService.listActiveAds();
        if (ads.isEmpty()) {
            view.printLine("There are no active ads yet.");
        } else {
            view.printAds(ads);
        }
    }

    /**
     * Shows all ads created by the current user.
     */
    private void handleListMyAds() {
        if (currentUser == null) {
            view.printLine("Please log in first.");
            return;
        }
        view.printLine("=== My ads ===");
        List<Ad> ads = adService.listAdsByOwner(currentUser);
        if (ads.isEmpty()) {
            view.printLine("You don't have any ads yet.");
        } else {
            view.printAds(ads);
        }
    }

    /**
     * Handles search flow: asks for a query and shows matching active ads.
     */
    private void handleSearchAds() {
        view.printLine("=== Search ads ===");
        String query = view.readLine("Enter search text: ");
        List<Ad> ads = adService.searchActiveAds(query);
        if (ads.isEmpty()) {
            view.printLine("No ads found for this query.");
        } else {
            view.printAds(ads);
        }
    }

    /**
     * Handles editing an existing ad.
     */
    private void handleEditAd() {
        if (currentUser == null) {
            view.printLine("Please log in first.");
            return;
        }

        view.printLine("=== Edit ad ===");
        int idInput = view.readInt("Enter ad ID to edit: ");
        long adId = idInput;

        Optional<Ad> adOpt = adService.findById(adId);
        if (adOpt.isEmpty()) {
            view.printLine("Ad not found.");
            return;
        }

        Ad currentAd = adOpt.get();
        if (currentAd.owner() == null || currentAd.owner().id() == null
                || !currentAd.owner().id().equals(currentUser.id())) {
            view.printLine("You can edit only your own ads.");
            return;
        }

        view.printLine("Leave field empty to keep current value.");

        String newTitleInput = view.readLine("Title (" + safe(currentAd.title()) + "): ").trim();
        String newDescInput = view.readLine("Description (" + safe(currentAd.description()) + "): ").trim();
        String newPriceInput = view.readLine("Price (" + safe(currentAd.price()) + "): ").trim();
        String newCategoryInput = view.readLine(
                "Category (" + currentAd.category() + "), type name or press Enter to keep: "
        ).trim();

        String newTitle = newTitleInput.isEmpty() ? null : newTitleInput;
        String newDescription = newDescInput.isEmpty() ? null : newDescInput;

        BigDecimal newPrice = null;
        if (!newPriceInput.isEmpty()) {
            try {
                newPrice = new BigDecimal(newPriceInput.replace(',', '.'));
            } catch (NumberFormatException e) {
                view.printLine("Invalid price, edit cancelled.");
                return;
            }
        }

        Category newCategory = null;
        if (!newCategoryInput.isEmpty()) {
            try {
                newCategory = Category.valueOf(newCategoryInput.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                view.printLine("Unknown category, edit cancelled.");
                return;
            }
        }

        try {
            Ad updated = adService.updateAd(adId, currentUser, newTitle, newDescription, newPrice, newCategory);
            view.printLine("Ad updated. ID: " + updated.id());
        } catch (IllegalArgumentException e) {
            view.printLine("Error while updating ad: " + e.getMessage());
        }
    }

    /**
     * Handles deleting (soft-deleting) an ad.
     */
    private void handleDeleteAd() {
        if (currentUser == null) {
            view.printLine("Please log in first.");
            return;
        }

        view.printLine("=== Delete ad ===");
        int idInput = view.readInt("Enter ad ID to delete: ");
        long adId = idInput;

        Optional<Ad> adOpt = adService.findById(adId);
        if (adOpt.isEmpty()) {
            view.printLine("Ad not found.");
            return;
        }

        Ad currentAd = adOpt.get();
        if (currentAd.owner() == null || currentAd.owner().id() == null
                || !currentAd.owner().id().equals(currentUser.id())) {
            view.printLine("You can delete only your own ads.");
            return;
        }

        String confirm = view.readLine("Are you sure? Type 'YES' to confirm: ");
        if (!"YES".equalsIgnoreCase(confirm.trim())) {
            view.printLine("Deletion cancelled.");
            return;
        }

        try {
            Ad deleted = adService.deleteAd(adId, currentUser);
            view.printLine("Ad deleted (status set to " + deleted.status() + ").");
        } catch (IllegalArgumentException e) {
            view.printLine("Error while deleting ad: " + e.getMessage());
        }
    }

    // ---------- helpers ----------

    private String safe(Object value) {
        return value == null ? "" : value.toString();
    }
}
