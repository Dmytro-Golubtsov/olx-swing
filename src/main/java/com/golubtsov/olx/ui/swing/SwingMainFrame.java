package com.golubtsov.olx.ui.swing;

import com.golubtsov.olx.model.Ad;
import com.golubtsov.olx.model.Category;
import com.golubtsov.olx.model.User;
import com.golubtsov.olx.service.AdService;
import com.golubtsov.olx.service.UserService;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class SwingMainFrame extends JFrame {

    private final UserService userService;
    private final AdService adService;

    private User currentUser;

    private final JLabel statusLabel = new JLabel("Текущий пользователь: гость");
    private final JTextArea adsTextArea = new JTextArea();

    public SwingMainFrame(UserService userService, AdService adService) {
        this.userService = userService;
        this.adService = adService;

        initUi();
    }

    private void initUi() {
        setTitle("OLX - Swing GUI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // Верхняя панель (статус)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(statusLabel, BorderLayout.WEST);

        // Центральная часть — список объявлений
        adsTextArea.setEditable(false);
        adsTextArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(adsTextArea);

        // Нижняя панель — кнопки
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton registerButton = new JButton("Регистрация");
        JButton loginButton = new JButton("Вход");
        JButton logoutButton = new JButton("Выход из аккаунта");
        JButton allAdsButton = new JButton("Все объявления");
        JButton myAdsButton = new JButton("Мои объявления");
        JButton newAdButton = new JButton("Новое объявление");
        JButton searchButton = new JButton("Поиск объявлений");

        bottomPanel.add(registerButton);
        bottomPanel.add(loginButton);
        bottomPanel.add(logoutButton);
        bottomPanel.add(allAdsButton);
        bottomPanel.add(myAdsButton);
        bottomPanel.add(newAdButton);
        bottomPanel.add(searchButton);

        // Обработчики кнопок
        registerButton.addActionListener(e -> handleRegister());
        loginButton.addActionListener(e -> handleLogin());
        logoutButton.addActionListener(e -> handleLogout());
        allAdsButton.addActionListener(e -> handleListAllAds());
        myAdsButton.addActionListener(e -> handleListMyAds());
        newAdButton.addActionListener(e -> handleCreateAd());
        searchButton.addActionListener(e -> handleSearchAds());

        // Layout окна
        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // При старте
        handleListAllAds();
    }

    // ==================== Обработчики действий ====================

    private void handleRegister() {
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();

        Object[] message = {
                "Имя:", nameField,
                "Email:", emailField,
                "Телефон:", phoneField
        };

        int option = JOptionPane.showConfirmDialog(
                this,
                message,
                "Регистрация",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        try {
            User user = userService.register(name, email, phone);
            JOptionPane.showMessageDialog(this,
                    "Пользователь зарегистрирован. ID: " + user.getId(),
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка регистрации: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLogin() {
        String email = JOptionPane.showInputDialog(this, "Введите email для входа:");

        if (email == null || email.isBlank()) {
            return;
        }

        Optional<User> userOpt = userService.login(email.trim());
        if (userOpt.isPresent()) {
            currentUser = userOpt.get();
            updateStatusLabel();
            JOptionPane.showMessageDialog(this,
                    "Вход выполнен: " + currentUser.getName(),
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Пользователь с таким email не найден.",
                    "Ошибка входа",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLogout() {
        currentUser = null;
        updateStatusLabel();
        JOptionPane.showMessageDialog(this,
                "Вы вышли из аккаунта.",
                "Информация",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleListAllAds() {
        List<Ad> ads = adService.listActiveAds();
        adsTextArea.setText(formatAds(ads, "Все активные объявления"));
    }

    private void handleListMyAds() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала войдите в систему.",
                    "Требуется вход",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Ad> ads = adService.listAdsByOwner(currentUser);
        adsTextArea.setText(formatAds(ads, "Мои объявления"));
    }

    private void handleCreateAd() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this,
                    "Для создания объявления нужно войти в систему.",
                    "Требуется вход",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField titleField = new JTextField();
        JTextArea descArea = new JTextArea(5, 20);
        JScrollPane descScroll = new JScrollPane(descArea);
        JTextField priceField = new JTextField();
        JComboBox<Category> categoryComboBox = new JComboBox<>(Category.values());

        Object[] message = {
                "Заголовок:", titleField,
                "Описание:", descScroll,
                "Цена:", priceField,
                "Категория:", categoryComboBox
        };

        int option = JOptionPane.showConfirmDialog(
                this,
                message,
                "Новое объявление",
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
            JOptionPane.showMessageDialog(this,
                    "Некорректная цена.",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Category category = (Category) categoryComboBox.getSelectedItem();

        try {
            Ad ad = adService.createAd(currentUser, title, description, price, category);
            JOptionPane.showMessageDialog(this,
                    "Объявление создано. ID: " + ad.getId(),
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
            handleListAllAds();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при создании объявления: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSearchAds() {
        String query = JOptionPane.showInputDialog(this, "Введите текст для поиска:");

        if (query == null) {
            return;
        }

        List<Ad> ads = adService.searchActiveAds(query.trim());
        adsTextArea.setText(formatAds(ads, "Результаты поиска: \"" + query + "\""));
    }

    // ==================== Вспомогательные методы ====================

    private void updateStatusLabel() {
        if (currentUser == null) {
            statusLabel.setText("Текущий пользователь: гость");
        } else {
            statusLabel.setText("Текущий пользователь: " + currentUser.getEmail());
        }
    }

    private String formatAds(List<Ad> ads, String header) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(header).append(" ===\n\n");

        if (ads == null || ads.isEmpty()) {
            sb.append("Нет объявлений.\n");
            return sb.toString();
        }

        for (Ad ad : ads) {
            sb.append("ID: ").append(ad.getId()).append("\n");
            sb.append("Заголовок: ").append(ad.getTitle()).append("\n");
            sb.append("Описание: ").append(ad.getDescription()).append("\n");
            sb.append("Цена: ").append(ad.getPrice()).append("\n");
            sb.append("Категория: ").append(ad.getCategory()).append("\n");
            sb.append("Статус: ").append(ad.getStatus()).append("\n");
            sb.append("Владелец: ");
            if (ad.getOwner() != null) {
                sb.append(ad.getOwner().getEmail());
            } else {
                sb.append("неизвестно");
            }
            sb.append("\n");
            sb.append("Создано: ").append(ad.getCreatedAt()).append("\n");
            sb.append("----------------------------------------\n");
        }

        return sb.toString();
    }
}
