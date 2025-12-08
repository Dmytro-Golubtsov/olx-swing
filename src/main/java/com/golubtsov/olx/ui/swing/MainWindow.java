package com.golubtsov.olx.ui.swing;

import com.golubtsov.olx.model.Ad;
import com.golubtsov.olx.model.Category;
import com.golubtsov.olx.model.User;
import com.golubtsov.olx.service.AdService;
import com.golubtsov.olx.service.UserService;
import lombok.Getter;

import javax.swing.*;
import java.awt.Component;
import java.awt.Container;
import java.awt.FocusTraversalPolicy;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Main Swing UI window for the OLX-like application.
 * <p>
 * The UI layout is defined in MainWindow.form (IntelliJ GUI Designer).
 * This class wires the generated components to the application services
 * and implements all event handlers.
 */
public class MainWindow {

    // These fields are generated and wired by IntelliJ GUI Designer from MainWindow.form
    @Getter
    private JPanel rootPanel;
    private JLabel lblStatus;
    private JTextArea taAds;
    private JButton btnRegister;
    private JButton btnLogin;
    private JButton btnLogout;
    private JButton btnAllAds;
    private JButton btnMyAds;
    private JButton btnNewAd;
    private JButton btnSearch;

    // Newly added buttons for extended functionality
    private JButton btnEditProfile;
    private JButton btnEditAd;
    private JButton btnDeleteAd;

    // Application services and state
    private final UserService userService;
    private final AdService adService;
    private User currentUser;

    /**
     * Creates a new MainWindow and attaches it to the provided services.
     * <p>
     * The UI components are created automatically by IntelliJ
     * (via $$$setupUI$$$), then {@link #initBusinessLogic()} configures
     * event handlers and initial state.
     */
    public MainWindow(UserService userService, AdService adService) {
        this.userService = userService;
        this.adService = adService;

        // IntelliJ already calls $$$setupUI$$$ behind the scenes,
        // so we only need to add our listeners and initial behaviour here.
        initBusinessLogic();
    }

    /**
     * Additional initialization executed after the UI has been created:
     * - sets up status text
     * - configures text area behaviour
     * - registers button listeners
     * - loads ads on startup
     */
    private void initBusinessLogic() {
        // Initial status text
        updateStatusLabel();

        // The ads text area is read-only
        taAds.setEditable(false);

        // Accessibility: tooltips, accessible descriptions, mnemonics, Tab order
        configureAccessibility();
        configureFocusTraversal();

        // Register button listeners
        btnRegister.addActionListener(e -> handleRegister());
        btnLogin.addActionListener(e -> handleLogin());
        btnLogout.addActionListener(e -> handleLogout());
        btnAllAds.addActionListener(e -> handleListAllAds());
        btnMyAds.addActionListener(e -> handleListMyAds());
        btnNewAd.addActionListener(e -> handleCreateAd());
        btnSearch.addActionListener(e -> handleSearchAds());

        // New buttons handlers
        btnEditProfile.addActionListener(e -> handleEditProfile());
        btnEditAd.addActionListener(e -> handleEditAd());
        btnDeleteAd.addActionListener(e -> handleDeleteAd());

        // Show all ads when the window is first opened
        handleListAllAds();
    }

    // ==================== Accessibility helpers ====================

    /**
     * Configures tooltips, accessible names/descriptions and keyboard mnemonics
     * for all interactive components in the main window.
     */
    private void configureAccessibility() {
        // Text area with ads
        taAds.setToolTipText("List of advertisements");
        taAds.getAccessibleContext().setAccessibleName("Advertisements list");
        taAds.getAccessibleContext().setAccessibleDescription(
                "Read-only list of advertisements displayed in the application"
        );

        // Register button
        btnRegister.setToolTipText("Register a new user");
        btnRegister.getAccessibleContext().setAccessibleName("Register");
        btnRegister.getAccessibleContext().setAccessibleDescription(
                "Opens a dialog to register a new user"
        );
        btnRegister.setMnemonic(KeyEvent.VK_R); // Alt+R

        // Login button
        btnLogin.setToolTipText("Log in with an existing account");
        btnLogin.getAccessibleContext().setAccessibleName("Login");
        btnLogin.getAccessibleContext().setAccessibleDescription(
                "Opens a dialog to log in with email and password"
        );
        btnLogin.setMnemonic(KeyEvent.VK_L); // Alt+L

        // Logout button
        btnLogout.setToolTipText("Log out current user");
        btnLogout.getAccessibleContext().setAccessibleName("Logout");
        btnLogout.getAccessibleContext().setAccessibleDescription(
                "Logs out the currently logged-in user"
        );
        btnLogout.setMnemonic(KeyEvent.VK_O); // Alt+O

        // Edit profile button
        btnEditProfile.setToolTipText("Edit current user profile data");
        btnEditProfile.getAccessibleContext().setAccessibleName("Edit profile");
        btnEditProfile.getAccessibleContext().setAccessibleDescription(
                "Opens a dialog to edit current user's name, email and phone"
        );
        btnEditProfile.setMnemonic(KeyEvent.VK_P); // Alt+P

        // All ads button
        btnAllAds.setToolTipText("Show all active ads");
        btnAllAds.getAccessibleContext().setAccessibleName("All ads");
        btnAllAds.getAccessibleContext().setAccessibleDescription(
                "Loads and displays all active advertisements"
        );
        btnAllAds.setMnemonic(KeyEvent.VK_A); // Alt+A

        // My ads button
        btnMyAds.setToolTipText("Show ads created by the current user");
        btnMyAds.getAccessibleContext().setAccessibleName("My ads");
        btnMyAds.getAccessibleContext().setAccessibleDescription(
                "Loads and displays advertisements created by the currently logged-in user"
        );
        btnMyAds.setMnemonic(KeyEvent.VK_M); // Alt+M

        // New ad button
        btnNewAd.setToolTipText("Create a new advertisement");
        btnNewAd.getAccessibleContext().setAccessibleName("New ad");
        btnNewAd.getAccessibleContext().setAccessibleDescription(
                "Opens a dialog to create a new advertisement"
        );
        btnNewAd.setMnemonic(KeyEvent.VK_N); // Alt+N

        // Edit ad button
        btnEditAd.setToolTipText("Edit an existing advertisement");
        btnEditAd.getAccessibleContext().setAccessibleName("Edit ad");
        btnEditAd.getAccessibleContext().setAccessibleDescription(
                "Opens a dialog to edit an existing advertisement owned by the current user"
        );
        btnEditAd.setMnemonic(KeyEvent.VK_E); // Alt+E

        // Delete ad button
        btnDeleteAd.setToolTipText("Delete an advertisement");
        btnDeleteAd.getAccessibleContext().setAccessibleName("Delete ad");
        btnDeleteAd.getAccessibleContext().setAccessibleDescription(
                "Deletes an existing advertisement owned by the current user"
        );
        btnDeleteAd.setMnemonic(KeyEvent.VK_D); // Alt+D

        // Search button
        btnSearch.setToolTipText("Search ads by text");
        btnSearch.getAccessibleContext().setAccessibleName("Search");
        btnSearch.getAccessibleContext().setAccessibleDescription(
                "Opens a dialog to search advertisements by text query"
        );
        btnSearch.setMnemonic(KeyEvent.VK_S); // Alt+S
    }

    /**
     * Configures logical Tab order between interactive controls.
     * The order here defines how focus moves with Tab and Shift+Tab.
     */
    private void configureFocusTraversal() {
        List<Component> order = List.of(
                btnRegister,
                btnLogin,
                btnLogout,
                btnEditProfile,
                btnAllAds,
                btnMyAds,
                btnNewAd,
                btnEditAd,
                btnDeleteAd,
                btnSearch,
                taAds
        );

        rootPanel.setFocusCycleRoot(true);
        rootPanel.setFocusTraversalPolicyProvider(true);
        rootPanel.setFocusTraversalPolicy(new MainWindowFocusTraversalPolicy(order));
    }

    /**
     * Custom FocusTraversalPolicy to enforce logical Tab order.
     */
    private static class MainWindowFocusTraversalPolicy extends FocusTraversalPolicy {
        private final List<Component> order;

        MainWindowFocusTraversalPolicy(List<Component> order) {
            this.order = List.copyOf(order);
        }

        @Override
        public Component getComponentAfter(Container aContainer, Component aComponent) {
            int idx = order.indexOf(aComponent);
            if (idx == -1) {
                return getFirstComponent(aContainer);
            }
            idx = (idx + 1) % order.size();
            return order.get(idx);
        }

        @Override
        public Component getComponentBefore(Container aContainer, Component aComponent) {
            int idx = order.indexOf(aComponent);
            if (idx == -1) {
                return getFirstComponent(aContainer);
            }
            idx = idx - 1;
            if (idx < 0) {
                idx = order.size() - 1;
            }
            return order.get(idx);
        }

        @Override
        public Component getFirstComponent(Container aContainer) {
            return order.get(0);
        }

        @Override
        public Component getLastComponent(Container aContainer) {
            return order.get(order.size() - 1);
        }

        @Override
        public Component getDefaultComponent(Container aContainer) {
            return order.get(0);
        }
    }

    // ==================== Action handlers: user ====================

    /**
     * Handles user registration flow in a dialog:
     * collects basic data and password, validates, and calls UserService.
     */
    private void handleRegister() {
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        // Accessibility for registration dialog
        nameField.setToolTipText("Enter your full name");
        nameField.getAccessibleContext().setAccessibleName("Name field");
        nameField.getAccessibleContext().setAccessibleDescription("Field for entering user name");

        emailField.setToolTipText("Enter your email address");
        emailField.getAccessibleContext().setAccessibleName("Email field");
        emailField.getAccessibleContext().setAccessibleDescription("Field for entering user email");

        phoneField.setToolTipText("Enter your phone number");
        phoneField.getAccessibleContext().setAccessibleName("Phone field");
        phoneField.getAccessibleContext().setAccessibleDescription("Field for entering user phone");

        passwordField.setToolTipText("Enter your password");
        passwordField.getAccessibleContext().setAccessibleName("Password field");
        passwordField.getAccessibleContext().setAccessibleDescription("Field for entering password");

        confirmPasswordField.setToolTipText("Repeat your password");
        confirmPasswordField.getAccessibleContext().setAccessibleName("Confirm password field");
        confirmPasswordField.getAccessibleContext().setAccessibleDescription(
                "Field for confirming password"
        );

        Object[] message = {
                "Name:", nameField,
                "Email:", emailField,
                "Phone:", phoneField,
                "Password:", passwordField,
                "Confirm password:", confirmPasswordField
        };

        int option = JOptionPane.showConfirmDialog(
                rootPanel,
                message,
                "Register",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (password.isBlank()) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Password cannot be empty.",
                    "Registration error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Passwords do not match.",
                    "Registration error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            User user = userService.register(name, email, phone, password);
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "User registered. ID: " + user.id(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Registration error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Handles login: shows a dialog to collect email and password
     * and delegates authentication to UserService.
     */
    private void handleLogin() {
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        // Accessibility for login dialog
        emailField.setToolTipText("Enter your email address");
        emailField.getAccessibleContext().setAccessibleName("Email field");
        emailField.getAccessibleContext().setAccessibleDescription("Field for entering user email");

        passwordField.setToolTipText("Enter your password");
        passwordField.getAccessibleContext().setAccessibleName("Password field");
        passwordField.getAccessibleContext().setAccessibleDescription("Field for entering password");

        Object[] message = {
                "Email:", emailField,
                "Password:", passwordField
        };

        int option = JOptionPane.showConfirmDialog(
                rootPanel,
                message,
                "Login",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isBlank() || password.isBlank()) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Email and password cannot be empty.",
                    "Login error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        Optional<User> userOpt = userService.login(email, password);
        if (userOpt.isPresent()) {
            currentUser = userOpt.get();
            updateStatusLabel();
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Logged in as: " + currentUser.name(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Invalid email or password.",
                    "Login error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Logs the current user out and updates the status label.
     */
    private void handleLogout() {
        currentUser = null;
        updateStatusLabel();
        JOptionPane.showMessageDialog(
                rootPanel,
                "You have been logged out.",
                "Information",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Handles editing current user's profile data (name, email, phone).
     */
    private void handleEditProfile() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Please log in first.",
                    "Login required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JTextField nameField = new JTextField(currentUser.name() != null ? currentUser.name() : "");
        JTextField emailField = new JTextField(currentUser.email() != null ? currentUser.email() : "");
        JTextField phoneField = new JTextField(currentUser.phone() != null ? currentUser.phone() : "");

        nameField.setToolTipText("Enter your full name");
        emailField.setToolTipText("Enter your email address");
        phoneField.setToolTipText("Enter your phone number");

        Object[] message = {
                "Name (leave empty to keep current):", nameField,
                "Email (leave empty to keep current):", emailField,
                "Phone (leave empty to keep current):", phoneField
        };

        int option = JOptionPane.showConfirmDialog(
                rootPanel,
                message,
                "Edit profile",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String newName = nameField.getText().trim();
        String newEmail = emailField.getText().trim();
        String newPhone = phoneField.getText().trim();

        String nameParam = newName.isEmpty() ? null : newName;
        String emailParam = newEmail.isEmpty() ? null : newEmail;
        String phoneParam = newPhone.isEmpty() ? null : newPhone;

        try {
            User updated = userService.updateUserData(currentUser.id(), nameParam, emailParam, phoneParam);
            currentUser = updated;
            updateStatusLabel();
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Profile updated.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Error while updating profile: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ==================== Action handlers: ads ====================

    /**
     * Loads and displays all active ads in the text area.
     */
    private void handleListAllAds() {
        List<Ad> ads = adService.listActiveAds();
        taAds.setText(formatAds(ads, "All active ads"));
    }

    /**
     * Loads and displays ads created by the currently logged-in user.
     */
    private void handleListMyAds() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Please log in first.",
                    "Login required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        List<Ad> ads = adService.listAdsByOwner(currentUser);
        taAds.setText(formatAds(ads, "My ads"));
    }

    /**
     * Handles creation of a new ad: shows a dialog, validates input,
     * and delegates to AdService.
     */
    private void handleCreateAd() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "You must be logged in to create an ad.",
                    "Login required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JTextField titleField = new JTextField();
        JTextArea descArea = new JTextArea(5, 20);
        JScrollPane descScroll = new JScrollPane(descArea);
        JTextField priceField = new JTextField();
        JComboBox<Category> categoryComboBox = new JComboBox<>(Category.values());

        // Accessibility for "new ad" dialog
        titleField.setToolTipText("Enter ad title");
        titleField.getAccessibleContext().setAccessibleName("Title field");
        titleField.getAccessibleContext().setAccessibleDescription("Field for entering advertisement title");

        descArea.setToolTipText("Enter ad description");
        descArea.getAccessibleContext().setAccessibleName("Description field");
        descArea.getAccessibleContext().setAccessibleDescription("Text area for entering advertisement description");

        priceField.setToolTipText("Enter price of the item");
        priceField.getAccessibleContext().setAccessibleName("Price field");
        priceField.getAccessibleContext().setAccessibleDescription("Field for entering advertisement price");

        categoryComboBox.setToolTipText("Select category");
        categoryComboBox.getAccessibleContext().setAccessibleName("Category selection");
        categoryComboBox.getAccessibleContext().setAccessibleDescription(
                "Combo box for selecting advertisement category"
        );

        Object[] message = {
                "Title:", titleField,
                "Description:", descScroll,
                "Price:", priceField,
                "Category:", categoryComboBox
        };

        int option = JOptionPane.showConfirmDialog(
                rootPanel,
                message,
                "New ad",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String title = titleField.getText().trim();
        String description = descArea.getText().trim();
        String priceStr = priceField.getText().trim();

        BigDecimal price;
        try {
            price = new BigDecimal(priceStr.replace(',', '.'));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Invalid price.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        Category category = (Category) categoryComboBox.getSelectedItem();

        try {
            Ad ad = adService.createAd(currentUser, title, description, price, category);
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Ad created. ID: " + ad.id(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
            handleListAllAds();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Error while creating ad: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Handles editing an existing ad.
     */
    private void handleEditAd() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Please log in first.",
                    "Login required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String idStr = JOptionPane.showInputDialog(rootPanel, "Enter ad ID to edit:");
        if (idStr == null) {
            return;
        }

        long adId;
        try {
            adId = Long.parseLong(idStr.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Invalid ad ID.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        Optional<Ad> adOpt = adService.findById(adId);
        if (adOpt.isEmpty()) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Ad not found.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        Ad currentAd = adOpt.get();
        if (currentAd.owner() == null || currentAd.owner().id() == null
                || currentUser.id() == null
                || !currentAd.owner().id().equals(currentUser.id())) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "You can edit only your own ads.",
                    "Permission denied",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        JTextField titleField = new JTextField(currentAd.title() != null ? currentAd.title() : "");
        JTextArea descArea = new JTextArea(currentAd.description() != null ? currentAd.description() : "", 5, 20);
        JScrollPane descScroll = new JScrollPane(descArea);
        JTextField priceField = new JTextField(currentAd.price() != null ? currentAd.price().toString() : "");
        JComboBox<Category> categoryComboBox = new JComboBox<>(Category.values());
        if (currentAd.category() != null) {
            categoryComboBox.setSelectedItem(currentAd.category());
        }

        Object[] message = {
                "Title (leave empty to keep current):", titleField,
                "Description (leave empty to keep current):", descScroll,
                "Price (leave empty to keep current):", priceField,
                "Category (leave empty to keep current):", categoryComboBox
        };

        int option = JOptionPane.showConfirmDialog(
                rootPanel,
                message,
                "Edit ad",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String newTitleText = titleField.getText().trim();
        String newDescText = descArea.getText().trim();
        String newPriceText = priceField.getText().trim();

        String titleParam = newTitleText.isEmpty() ? null : newTitleText;
        String descParam = newDescText.isEmpty() ? null : newDescText;

        BigDecimal priceParam = null;
        if (!newPriceText.isEmpty()) {
            try {
                priceParam = new BigDecimal(newPriceText.replace(',', '.'));
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(
                        rootPanel,
                        "Invalid price.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }
        }

        Category categoryParam = (Category) categoryComboBox.getSelectedItem();
        // If user leaves it as default selected value and wants no change,
        // they can simply ignore it; service will treat non-null categoryParam as new value.
        // If you strictly want "leave empty to keep", you can add a special "NO_CHANGE" choice.

        try {
            Ad updated = adService.updateAd(adId, currentUser, titleParam, descParam, priceParam, categoryParam);
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Ad updated. ID: " + updated.id(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
            handleListMyAds();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Error while updating ad: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Handles deleting (soft-deleting) an ad.
     */
    private void handleDeleteAd() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Please log in first.",
                    "Login required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String idStr = JOptionPane.showInputDialog(rootPanel, "Enter ad ID to delete:");
        if (idStr == null) {
            return;
        }

        long adId;
        try {
            adId = Long.parseLong(idStr.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Invalid ad ID.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        Optional<Ad> adOpt = adService.findById(adId);
        if (adOpt.isEmpty()) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Ad not found.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        Ad currentAd = adOpt.get();
        if (currentAd.owner() == null || currentAd.owner().id() == null
                || currentUser.id() == null
                || !currentAd.owner().id().equals(currentUser.id())) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "You can delete only your own ads.",
                    "Permission denied",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                rootPanel,
                "Are you sure you want to delete ad ID " + adId + "?",
                "Confirm deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Ad deleted = adService.deleteAd(adId, currentUser);
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Ad deleted (status: " + deleted.status() + ").",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
            handleListMyAds();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Error while deleting ad: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Handles searching for ads by text query.
     */
    private void handleSearchAds() {
        String query = JOptionPane.showInputDialog(rootPanel, "Enter search text:");

        if (query == null) {
            return;
        }

        List<Ad> ads = adService.searchActiveAds(query.trim());
        taAds.setText(formatAds(ads, "Search results for: \"" + query + "\""));
    }

    // ==================== Helper methods ====================

    /**
     * Updates the status label based on whether a user is logged in.
     */
    private void updateStatusLabel() {
        if (currentUser == null) {
            lblStatus.setText("Current user: guest");
        } else {
            lblStatus.setText("Current user: " + currentUser.email());
        }
    }

    /**
     * Formats a list of ads into a human-readable text representation
     * that is shown inside the JTextArea.
     */
    private String formatAds(List<Ad> ads, String header) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(header).append(" ===\n\n");

        if (ads == null || ads.isEmpty()) {
            sb.append("No ads.\n");
            return sb.toString();
        }

        for (Ad ad : ads) {
            sb.append("ID: ").append(ad.id()).append("\n");
            sb.append("Title: ").append(ad.title()).append("\n");
            sb.append("Description: ").append(ad.description()).append("\n");
            sb.append("Price: ").append(ad.price()).append("\n");
            sb.append("Category: ").append(ad.category()).append("\n");
            sb.append("Status: ").append(ad.status()).append("\n");
            sb.append("Owner: ");
            if (ad.owner() != null) {
                sb.append(ad.owner().email());
            } else {
                sb.append("unknown");
            }
            sb.append("\n");
            sb.append("Created at: ").append(ad.createdAt()).append("\n");
            sb.append("----------------------------------------\n");
        }

        return sb.toString();
    }
}
