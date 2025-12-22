package com.golubtsov.olx.ui.swing;

import com.golubtsov.olx.model.Ad;
import com.golubtsov.olx.model.AdStatus;
import com.golubtsov.olx.model.Category;
import com.golubtsov.olx.model.User;
import com.golubtsov.olx.service.AdService;
import com.golubtsov.olx.service.UserService;
import lombok.Getter;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.Component;
import java.awt.Container;
import java.awt.FocusTraversalPolicy;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Main Swing UI window for the OLX-like application.
 *
 * UI structure:
 *  - JTable tblAds                 : shows ID, title, price, category
 *  - JTextArea taAds               : shows details of selected ad
 *  - Buttons                       : register/login/logout, list/search ads, edit/delete/profile
 */
public class MainWindow {

    @Getter
    private JPanel rootPanel;
    private JLabel lblStatus;

    /**
     * Text area used as "details view" for the currently selected ad.
     */
    private JTextArea taAds;

    // top / side buttons
    private JButton btnRegister;
    private JButton btnLogin;
    private JButton btnLogout;
    private JButton btnAllAds;
    private JButton btnMyAds;
    private JButton btnNewAd;
    private JButton btnSearch;

    // buttons for editing user/ad
    private JButton btnEditProfile;
    private JButton btnEditAd;
    private JButton btnDeleteAd;

    /**
     * Table with advertisements (complex control: table + scroll).
     */
    private JTable tblAds;

    // Application services and state
    private final UserService userService;
    private final AdService adService;
    private User currentUser;

    // Model for JTable
    private final AdTableModel adsTableModel = new AdTableModel();

    // ==================== constructor ====================

    public MainWindow(UserService userService, AdService adService) {
        this.userService = Objects.requireNonNull(userService);
        this.adService = Objects.requireNonNull(adService);

        initBusinessLogic();
    }

    // ==================== init ====================

    /**
     * Performs additional initialization after UI is created:
     * - configures table and details area
     * - sets up accessibility and focus traversal
     * - registers button listeners
     * - loads initial list of ads
     */
    private void initBusinessLogic() {
        updateStatusLabel();

        // details text area is read-only
        taAds.setEditable(false);

        // configure JTable with ads
        tblAds.setModel(adsTableModel);
        tblAds.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblAds.setAutoCreateRowSorter(true); // enable sorting by column

        // when selection changes in table, show details of selected ad
        tblAds.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Ad selected = getSelectedAd();
                showAdDetails(selected);
            }
        });

        configureAccessibility();
        configureFocusTraversal();

        // register button listeners
        btnRegister.addActionListener(e -> handleRegister());
        btnLogin.addActionListener(e -> handleLogin());
        btnLogout.addActionListener(e -> handleLogout());
        btnAllAds.addActionListener(e -> handleListAllAds());
        btnMyAds.addActionListener(e -> handleListMyAds());
        btnNewAd.addActionListener(e -> handleCreateAd());
        btnSearch.addActionListener(e -> handleSearchAds());

        btnEditProfile.addActionListener(e -> handleEditProfile());
        btnEditAd.addActionListener(e -> handleEditAd());
        btnDeleteAd.addActionListener(e -> handleDeleteAd());

        // initial load
        handleListAllAds();
    }

    // ==================== accessibility / focus ====================

    /**
     * Configures tooltips, accessible names/descriptions and mnemonics
     * for all interactive components.
     */
    private void configureAccessibility() {
        // table with ads
        tblAds.setToolTipText("Table of advertisements (ID, title, price, category)");
        tblAds.getAccessibleContext().setAccessibleName("Advertisements table");
        tblAds.getAccessibleContext().setAccessibleDescription(
                "Table of advertisements showing ID, title, price and category. Select a row to see details."
        );

        // details area
        taAds.setToolTipText("Details of selected advertisement");
        taAds.getAccessibleContext().setAccessibleName("Advertisement details");
        taAds.getAccessibleContext().setAccessibleDescription(
                "Read-only details of the currently selected advertisement."
        );

        // register
        btnRegister.setToolTipText("Register a new user");
        btnRegister.getAccessibleContext().setAccessibleName("Register");
        btnRegister.getAccessibleContext().setAccessibleDescription(
                "Opens a dialog to register a new user."
        );
        btnRegister.setMnemonic(KeyEvent.VK_R); // Alt+R

        // login
        btnLogin.setToolTipText("Log in with an existing account");
        btnLogin.getAccessibleContext().setAccessibleName("Login");
        btnLogin.getAccessibleContext().setAccessibleDescription(
                "Opens a dialog to log in with email and password."
        );
        btnLogin.setMnemonic(KeyEvent.VK_L); // Alt+L

        // logout
        btnLogout.setToolTipText("Log out current user");
        btnLogout.getAccessibleContext().setAccessibleName("Logout");
        btnLogout.getAccessibleContext().setAccessibleDescription(
                "Logs out the currently logged-in user."
        );
        btnLogout.setMnemonic(KeyEvent.VK_O); // Alt+O

        // all ads
        btnAllAds.setToolTipText("Show all active ads");
        btnAllAds.getAccessibleContext().setAccessibleName("All ads");
        btnAllAds.getAccessibleContext().setAccessibleDescription(
                "Loads and displays all active advertisements in the table."
        );
        btnAllAds.setMnemonic(KeyEvent.VK_A); // Alt+A

        // my ads
        btnMyAds.setToolTipText("Show ads created by current user");
        btnMyAds.getAccessibleContext().setAccessibleName("My ads");
        btnMyAds.getAccessibleContext().setAccessibleDescription(
                "Loads and displays advertisements created by the currently logged-in user."
        );
        btnMyAds.setMnemonic(KeyEvent.VK_M); // Alt+M

        // new ad
        btnNewAd.setToolTipText("Create a new advertisement");
        btnNewAd.getAccessibleContext().setAccessibleName("New ad");
        btnNewAd.getAccessibleContext().setAccessibleDescription(
                "Opens a dialog to create a new advertisement."
        );
        btnNewAd.setMnemonic(KeyEvent.VK_N); // Alt+N

        // search
        btnSearch.setToolTipText("Search advertisements");
        btnSearch.getAccessibleContext().setAccessibleName("Search");
        btnSearch.getAccessibleContext().setAccessibleDescription(
                "Opens a dialog to search advertisements by text query."
        );
        btnSearch.setMnemonic(KeyEvent.VK_S); // Alt+S

        // edit profile
        btnEditProfile.setToolTipText("Edit profile data of current user");
        btnEditProfile.getAccessibleContext().setAccessibleName("Edit profile");
        btnEditProfile.getAccessibleContext().setAccessibleDescription(
                "Opens a dialog to edit name, email and phone of the current user."
        );
        btnEditProfile.setMnemonic(KeyEvent.VK_P); // Alt+P

        // edit ad
        btnEditAd.setToolTipText("Edit selected advertisement");
        btnEditAd.getAccessibleContext().setAccessibleName("Edit ad");
        btnEditAd.getAccessibleContext().setAccessibleDescription(
                "Opens a dialog to edit the selected advertisement."
        );
        btnEditAd.setMnemonic(KeyEvent.VK_E); // Alt+E

        // delete ad
        btnDeleteAd.setToolTipText("Delete selected advertisement");
        btnDeleteAd.getAccessibleContext().setAccessibleName("Delete ad");
        btnDeleteAd.getAccessibleContext().setAccessibleDescription(
                "Deletes the selected advertisement after confirmation."
        );
        btnDeleteAd.setMnemonic(KeyEvent.VK_D); // Alt+D
    }

    /**
     * Sets logical Tab order across interactive controls.
     */
    private void configureFocusTraversal() {
        List<Component> order = List.of(
                btnRegister,
                btnLogin,
                btnLogout,
                btnAllAds,
                btnMyAds,
                btnNewAd,
                btnSearch,
                btnEditProfile,
                btnEditAd,
                btnDeleteAd,
                tblAds,
                taAds
        );

        rootPanel.setFocusCycleRoot(true);
        rootPanel.setFocusTraversalPolicyProvider(true);
        rootPanel.setFocusTraversalPolicy(new MainWindowFocusTraversalPolicy(order));
    }

    /**
     * Custom focus traversal policy for Tab / Shift+Tab order.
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
            idx--;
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

    // ==================== auth handlers ====================

    /**
     * Handles user registration dialog.
     */
    private void handleRegister() {
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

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
            JOptionPane.showMessageDialog(rootPanel, "Password cannot be empty.",
                    "Registration error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(rootPanel, "Passwords do not match.",
                    "Registration error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User user = userService.register(name, email, phone, password);
            JOptionPane.showMessageDialog(rootPanel,
                    "User registered. ID: " + user.id(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(rootPanel,
                    "Registration error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Handles login dialog and user authentication.
     */
    private void handleLogin() {
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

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
            JOptionPane.showMessageDialog(rootPanel,
                    "Email and password cannot be empty.",
                    "Login error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Optional<User> userOpt = userService.login(email, password);
        if (userOpt.isPresent()) {
            currentUser = userOpt.get();
            updateStatusLabel();
            JOptionPane.showMessageDialog(rootPanel,
                    "Logged in as: " + currentUser.name(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(rootPanel,
                    "Invalid email or password.",
                    "Login error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Logs the current user out.
     */
    private void handleLogout() {
        currentUser = null;
        updateStatusLabel();
        JOptionPane.showMessageDialog(rootPanel,
                "You have been logged out.",
                "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Handles editing of current user's profile data.
     */
    private void handleEditProfile() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(rootPanel,
                    "Please log in first.",
                    "Edit profile", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField nameField = new JTextField(currentUser.name());
        JTextField emailField = new JTextField(currentUser.email());
        JTextField phoneField = new JTextField(currentUser.phone());

        Object[] message = {
                "Name:", nameField,
                "Email:", emailField,
                "Phone:", phoneField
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

        try {
            // adjust to your actual UserService API if needed
            User updated = userService.updateUserData(currentUser.id(), newName, newEmail, newPhone);
            currentUser = updated;
            updateStatusLabel();
            JOptionPane.showMessageDialog(rootPanel,
                    "Profile updated.",
                    "Edit profile", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(rootPanel,
                    "Profile update error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== ads handlers ====================

    /**
     * Loads and displays all active ads in the table.
     */
    private void handleListAllAds() {
        List<Ad> ads = adService.listActiveAds();
        loadAdsIntoTable(ads, "All active ads");
    }

    /**
     * Loads and displays ads created by the current user.
     */
    private void handleListMyAds() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(rootPanel,
                    "Please log in first.",
                    "My ads", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<Ad> ads = adService.listAdsByOwner(currentUser);
        loadAdsIntoTable(ads, "My ads");
    }

    /**
     * Handles creation of a new advertisement.
     */
    private void handleCreateAd() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(rootPanel,
                    "You must be logged in to create an ad.",
                    "New ad", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField titleField = new JTextField();
        JTextArea descArea = new JTextArea(5, 20);
        JScrollPane descScroll = new JScrollPane(descArea);
        JTextField priceField = new JTextField();
        JComboBox<Category> categoryComboBox = new JComboBox<>(Category.values());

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
            JOptionPane.showMessageDialog(rootPanel,
                    "Invalid price.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Category category = (Category) categoryComboBox.getSelectedItem();

        try {
            adService.createAd(currentUser, title, description, price, category);
            JOptionPane.showMessageDialog(rootPanel,
                    "Ad created.",
                    "New ad", JOptionPane.INFORMATION_MESSAGE);
            handleListAllAds();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(rootPanel,
                    "Error while creating ad: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Handles search of ads by text query.
     */
    private void handleSearchAds() {
        String query = JOptionPane.showInputDialog(rootPanel, "Enter search text:");
        if (query == null) {
            return;
        }
        List<Ad> ads = adService.searchActiveAds(query.trim());
        loadAdsIntoTable(ads, "Search results for: \"" + query + "\"");
    }

    /**
     * Handles editing of selected advertisement.
     */
    private void handleEditAd() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(rootPanel,
                    "Please log in first.",
                    "Edit ad", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Ad selected = getSelectedAd();
        if (selected == null) {
            JOptionPane.showMessageDialog(rootPanel,
                    "Select an ad first.",
                    "Edit ad", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selected.owner() == null || !Objects.equals(selected.owner().id(), currentUser.id())) {
            JOptionPane.showMessageDialog(rootPanel,
                    "You can edit only your own ads.",
                    "Edit ad", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField titleField = new JTextField(selected.title());
        JTextArea descArea = new JTextArea(selected.description(), 5, 20);
        JScrollPane descScroll = new JScrollPane(descArea);
        JTextField priceField = new JTextField(selected.price().toString());
        JComboBox<Category> categoryComboBox = new JComboBox<>(Category.values());
        categoryComboBox.setSelectedItem(selected.category());

        Object[] message = {
                "Title:", titleField,
                "Description:", descScroll,
                "Price:", priceField,
                "Category:", categoryComboBox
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

        String newTitle = titleField.getText().trim();
        String newDescription = descArea.getText().trim();
        String priceStr = priceField.getText().trim();

        BigDecimal newPrice;
        try {
            newPrice = new BigDecimal(priceStr.replace(',', '.'));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(rootPanel,
                    "Invalid price.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Category newCategory = (Category) categoryComboBox.getSelectedItem();

        try {
            // adjust AdService API if needed
            Ad updated = adService.updateAd(
                    selected.id(),
                    currentUser,
                    newTitle,
                    newDescription,
                    newPrice,
                    newCategory
                    //AdStatus.ACTIVE
            );
            JOptionPane.showMessageDialog(rootPanel,
                    "Ad updated.",
                    "Edit ad", JOptionPane.INFORMATION_MESSAGE);

            handleListAllAds();
            showAdDetails(updated);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(rootPanel,
                    "Edit ad error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Handles deletion of selected advertisement.
     */
    private void handleDeleteAd() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(rootPanel,
                    "Please log in first.",
                    "Delete ad", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Ad selected = getSelectedAd();
        if (selected == null) {
            JOptionPane.showMessageDialog(rootPanel,
                    "Select an ad first.",
                    "Delete ad", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selected.owner() == null || !Objects.equals(selected.owner().id(), currentUser.id())) {
            JOptionPane.showMessageDialog(rootPanel,
                    "You can delete only your own ads.",
                    "Delete ad", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                rootPanel,
                "Delete selected ad?",
                "Delete ad",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            adService.deleteAd(selected.id(), currentUser);
            JOptionPane.showMessageDialog(rootPanel,
                    "Ad deleted.",
                    "Delete ad", JOptionPane.INFORMATION_MESSAGE);
            handleListAllAds();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(rootPanel,
                    "Delete ad error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== helpers ====================

    /**
     * Updates status label based on current user.
     */
    private void updateStatusLabel() {
        if (currentUser == null) {
            lblStatus.setText("Current user: guest");
        } else {
            lblStatus.setText("Current user: " + currentUser.email());
        }
    }

    /**
     * Loads ads into JTable and updates details header text.
     */
    private void loadAdsIntoTable(List<Ad> ads, String header) {
        adsTableModel.setAds(ads);

        if (ads == null || ads.isEmpty()) {
            taAds.setText("=== " + header + " ===\n\nNo ads.");
            return;
        }

        tblAds.clearSelection();
        taAds.setText("=== " + header + " ===\n\nSelect an ad from the table to see details.");
    }

    /**
     * Returns currently selected Ad from the table, or null if nothing is selected.
     */
    private Ad getSelectedAd() {
        int viewRow = tblAds.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = tblAds.convertRowIndexToModel(viewRow);
        return adsTableModel.getAdAt(modelRow);
    }

    /**
     * Shows detailed information about a single ad in the details text area.
     */
    private void showAdDetails(Ad ad) {
        if (ad == null) {
            taAds.setText("No ad selected.");
            return;
        }

        StringBuilder sb = new StringBuilder();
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

        taAds.setText(sb.toString());
        taAds.setCaretPosition(0);
    }

    // ==================== table model ====================

    /**
     * Table model for displaying Ad objects in JTable.
     */
    private static class AdTableModel extends AbstractTableModel {

        private final String[] columnNames = {"ID", "Title", "Price", "Category"};
        private final Class<?>[] columnTypes = {Long.class, String.class, BigDecimal.class, Category.class};

        private List<Ad> ads = new ArrayList<>();

        @Override
        public int getRowCount() {
            return ads.size();
        }

        @Override
        public int getColumnCount() {
            return columnNames.length;
        }

        @Override
        public String getColumnName(int column) {
            return columnNames[column];
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return columnTypes[columnIndex];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Ad ad = ads.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> ad.id();
                case 1 -> ad.title();
                case 2 -> ad.price();
                case 3 -> ad.category();
                default -> null;
            };
        }

        /**
         * Replaces current list of ads with the given list.
         */
        public void setAds(List<Ad> newAds) {
            if (newAds == null) {
                this.ads = new ArrayList<>();
            } else {
                this.ads = new ArrayList<>(newAds);
            }
            fireTableDataChanged();
        }

        /**
         * Returns Ad at the given row index, or null if index is out of range.
         */
        public Ad getAdAt(int rowIndex) {
            if (rowIndex < 0 || rowIndex >= ads.size()) {
                return null;
            }
            return ads.get(rowIndex);
        }
    }
}
