
package tms;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.util.UUID;

import javafx.stage.FileChooser;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import java.awt.Desktop;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.GridPane;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import static tms.DBConnection.getConnection;
import javafx.stage.FileChooser;
import javafx.stage.DirectoryChooser;

public class tms extends Application {

private void createOwnerAccount() {

    Dialog<ButtonType> dialog = new Dialog<>();
    dialog.setTitle("Create System Admin");
    dialog.setHeaderText("Create the private administrator account");

    ButtonType createButton =
        new ButtonType("CREATE ADMIN", ButtonBar.ButtonData.OK_DONE);

    dialog.getDialogPane().getButtonTypes().addAll(
        createButton, ButtonType.CANCEL
    );

    TextField fullName = new TextField("System Admin");
    TextField email = new TextField();
    TextField username = new TextField("systemadmin");
    PasswordField password = new PasswordField();

    fullName.setPromptText("Admin full name");
    email.setPromptText("Admin email");
    username.setPromptText("Admin username");
    password.setPromptText("Create a strong password");

    GridPane grid = new GridPane();
    grid.setHgap(12);
    grid.setVgap(12);
    grid.setPadding(new Insets(20));

    grid.add(new Label("Full Name:"), 0, 0);
    grid.add(fullName, 1, 0);

    grid.add(new Label("Email:"), 0, 1);
    grid.add(email, 1, 1);

    grid.add(new Label("Username:"), 0, 2);
    grid.add(username, 1, 2);

    grid.add(new Label("Password:"), 0, 3);
    grid.add(password, 1, 3);

    dialog.getDialogPane().setContent(grid);

    dialog.showAndWait().ifPresent(result -> {

        if (result != createButton) {
            return;
        }

        String name = fullName.getText().trim();
        String adminEmail = email.getText().trim();
        String adminUsername = username.getText().trim();
        String adminPassword = password.getText();

        if (name.isEmpty() || adminEmail.isEmpty()
                || adminUsername.isEmpty()
                || adminPassword.isEmpty()) {

            showMessage("Missing Information",
                "Please complete all fields.");
            return;
        }

        if (adminPassword.length() < 12) {
            showMessage("Weak Password",
                "Use a password with at least 12 characters.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showMessage("Database Error",
                    "Could not connect to the database.");
                return;
            }

            String checkSQL =
                "SELECT COUNT(*) FROM users " +
                "WHERE username = ? OR email = ?";

            try (PreparedStatement check =
                con.prepareStatement(checkSQL)) {

                check.setString(1, adminUsername);
                check.setString(2, adminEmail);

                try (ResultSet rs = check.executeQuery()) {
                    rs.next();

                    if (rs.getInt(1) > 0) {
                        showMessage("Account Exists",
                            "This username or email is already registered.");
                        return;
                    }
                }
            }

            String hashedPassword = hashPassword(adminPassword);

            String insertSQL =
                "INSERT INTO users " +
                "(full_name, email, username, password_hash, " +
                "role, account_status) " +
                "VALUES (?, ?, ?, ?, 'ADMIN', 'ACTIVE')";

            try (PreparedStatement insert =
                con.prepareStatement(insertSQL)) {

                insert.setString(1, name);
                insert.setString(2, adminEmail);
                insert.setString(3, adminUsername);
                insert.setString(4, hashedPassword);

                insert.executeUpdate();
            }

            showMessage("Success",
                "System Admin account created successfully!");

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error",
                "Could not create the Admin account.");
        }
    });
}

    
private String safeText(TextField field) {
    if (field == null || field.getText() == null) {
        return "";
    }
    return field.getText().trim();
}

// Other methods above...

public static void main(String[] args) {
    launch(args);
    
}


private long currentUserId;



private void showClientDashboard() {

    VBox sidebar = new VBox(18);
    sidebar.setPadding(new Insets(25));
    sidebar.setPrefWidth(230);
    sidebar.setStyle("-fx-background-color: #101B2D;");

    Label menuTitle = new Label("CUSTOMER MENU");
    menuTitle.setStyle(
        "-fx-text-fill: #D4AF37;" +
        "-fx-font-size: 20px;" +
        "-fx-font-weight: bold;"
    );

    sidebar.getChildren().add(menuTitle);

    BorderPane root = new BorderPane();
    root.setLeft(sidebar);

    String[] menuItems = {
        "Dashboard",
        "My Profile",
        "Financial Information",
        "My Documents",
        "Tax Summary",
        "Interviews",
        "Payments",
        "Receipts"
    };

    String[] currentPage = {"Dashboard"};

    Runnable[] displayPage = new Runnable[1];

    displayPage[0] = () -> {

        String item = currentPage[0];

        if (item.equals("Dashboard")) {
            showClientOverview(root);
        }
        else if (item.equals("Tax Summary")) {
            showClientTaxSummary(root);
        }
        else if (item.equals("My Profile")) {
            showClientProfile(root);
        }
        else if (item.equals("Financial Information")) {
            showFinancialInformation(root);
        }
        else if (item.equals("My Documents")) {
            showMyDocuments(root);
        }
        else if (item.equals("Interviews")) {
            showClientInterviews(root);
        }
        else if (item.equals("Payments")) {
            showClientPayments(root);
        }
        else if (item.equals("Receipts")) {
            showClientReceipts(root);
        }
        else {

            Label pageTitle = new Label(item);

            pageTitle.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #101B2D;"
            );

            Label description = new Label(
                "Welcome to your " + item + " section."
            );

            description.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-text-fill: #64748B;"
            );

            VBox page = new VBox(
                20, pageTitle, description
            );

            page.setPadding(new Insets(35));
            page.setStyle(
                "-fx-background-color: #F1F5F9;"
            );

            root.setCenter(page);
        }
    };

    // SIDEBAR MENU BUTTONS
    for (String item : menuItems) {

        Button menuButton = new Button(item);
        menuButton.setMaxWidth(Double.MAX_VALUE);

        menuButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-alignment: CENTER_LEFT;" +
            "-fx-padding: 12;"
        );

        menuButton.setOnAction(event -> {

            currentPage[0] = item;

            displayPage[0].run();
        });

        sidebar.getChildren().add(menuButton);
    }

    // REFRESH BUTTON
    Button refreshDashboardButton =
        new Button("REFRESH DASHBOARD");

    refreshDashboardButton.setMaxWidth(
        Double.MAX_VALUE
    );

    refreshDashboardButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101B2D;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12;"
    );

    refreshDashboardButton.setOnAction(event -> {

        displayPage[0].run();

        showMessage(
            "Dashboard Refreshed",
            "Your page has been refreshed successfully."
        );
    });

    sidebar.getChildren().add(refreshDashboardButton);

    // LOGOUT BUTTON
    Button logoutButton = new Button("LOGOUT");

    logoutButton.setMaxWidth(Double.MAX_VALUE);

    logoutButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101B2D;" +
        "-fx-font-weight: bold;"
    );

    logoutButton.setOnAction(event -> {
        currentUserId = -1;
        showWelcomePage();
    });

    sidebar.getChildren().add(logoutButton);

    // INITIAL PAGE
    displayPage[0].run();

    Scene scene = new Scene(root, 1100, 700);

    primaryStage.setScene(scene);
    primaryStage.setTitle("Customer Dashboard");
    primaryStage.centerOnScreen();
}

// CLIENT DASHBOARD OVERVIEW

private void showClientOverview(BorderPane root) {

    Label heading = new Label("CUSTOMER DASHBOARD");

    heading.setStyle(
        "-fx-font-size: 30px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    Label welcome = new Label(
        "Welcome to Your Tax Management System"
    );

    welcome.setStyle(
        "-fx-font-size: 19px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #D4AF37;"
    );

    Label description = new Label(
        "Manage your personal tax information, documents, " +
        "payments and tax services from one place."
    );

    description.setWrapText(true);

    description.setStyle(
        "-fx-font-size: 14px;" +
        "-fx-text-fill: #64748B;"
    );

    VBox introduction = new VBox(
        12, heading, welcome, description
    );

    introduction.setPadding(new Insets(25));
    introduction.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 12;"
    );

    HBox firstRow = new HBox(18);

    firstRow.getChildren().addAll(
        createClientOverviewCard(
            "TAX SUMMARY",
            "View your tax information and tax status."
        ),
        createClientOverviewCard(
            "MY DOCUMENTS",
            "Manage your submitted tax documents."
        )
    );

    HBox secondRow = new HBox(18);

    secondRow.getChildren().addAll(
        createClientOverviewCard(
            "PAYMENTS",
            "View your payment information and records."
        ),
        createClientOverviewCard(
            "RECEIPTS",
            "Access your payment receipts."
        )
    );

    Label informationTitle = new Label(
        "IMPORTANT INFORMATION"
    );

    informationTitle.setStyle(
        "-fx-font-size: 18px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    Label information = new Label(
        "• Keep your personal information updated.\n" +
        "• Submit all required tax documents.\n" +
        "• Check your tax summary regularly.\n" +
        "• Review your payments and receipts."
    );

    information.setStyle(
        "-fx-font-size: 14px;" +
        "-fx-text-fill: #475569;" +
        "-fx-line-spacing: 8px;"
    );

    VBox informationBox = new VBox(
        15, informationTitle, information
    );

    informationBox.setPadding(new Insets(20));
    informationBox.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 12;"
    );

    VBox content = new VBox(
        20,
        introduction,
        firstRow,
        secondRow,
        informationBox
    );

    content.setPadding(new Insets(25));
    content.setStyle(
        "-fx-background-color: #F1F5F9;"
    );

    content.setFillWidth(true);

    ScrollPane scrollPane = new ScrollPane(content);
    scrollPane.setFitToWidth(true);
    scrollPane.setStyle(
        "-fx-background: #F1F5F9;" +
        "-fx-background-color: #F1F5F9;"
    );

    root.setCenter(scrollPane);
}



// CLIENT OVERVIEW CARD
private VBox createClientOverviewCard(
        String title, String description) {

    Label cardTitle = new Label(title);

    cardTitle.setStyle(
        "-fx-font-size: 17px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #D4AF37;"
    );

    Label cardDescription = new Label(description);

    cardDescription.setWrapText(true);

    cardDescription.setStyle(
        "-fx-font-size: 13px;" +
        "-fx-text-fill: #475569;"
    );

    VBox card = new VBox(
        15, cardTitle, cardDescription
    );

    card.setPadding(new Insets(22));
    card.setPrefWidth(350);
    card.setMinHeight(115);
    card.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 12;" +
        "-fx-border-color: #E2E8F0;" +
        "-fx-border-radius: 12;"
    );

    HBox.setHgrow(card, Priority.ALWAYS);

    return card;
}



private String hashPassword(String password) throws Exception {

    int iterations = 65536;

    byte[] salt = new byte[16];

    new java.security.SecureRandom().nextBytes(salt);

    javax.crypto.spec.PBEKeySpec spec =
            new javax.crypto.spec.PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    iterations,
                    256
            );

    javax.crypto.SecretKeyFactory factory =
            javax.crypto.SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
            );

    byte[] hash = factory.generateSecret(spec).getEncoded();

    spec.clearPassword();

    return iterations + ":" +
            java.util.Base64.getEncoder().encodeToString(salt) + ":" +
            java.util.Base64.getEncoder().encodeToString(hash);
}

private boolean verifyPassword(
        String password, String storedPassword) throws Exception {

    String[] parts = storedPassword.split(":");

    if (parts.length != 3) {
        return false;
    }

    int iterations = Integer.parseInt(parts[0]);

    byte[] salt = java.util.Base64.getDecoder()
            .decode(parts[1]);

    byte[] expectedHash = java.util.Base64.getDecoder()
            .decode(parts[2]);

    javax.crypto.spec.PBEKeySpec spec =
            new javax.crypto.spec.PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    iterations,
                    256
            );

    javax.crypto.SecretKeyFactory factory =
            javax.crypto.SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
            );

    byte[] actualHash = factory.generateSecret(spec).getEncoded();

    spec.clearPassword();

    return java.security.MessageDigest.isEqual(
            expectedHash, actualHash
    );
}


    private Stage primaryStage;
    private int titleClicks = 0;

   @Override
public void start(Stage stage) {

    primaryStage = stage;

    // TEMPORARY: Create the owner account once
    

    showWelcomePage();

    primaryStage.setTitle("Tax Management System");
    primaryStage.setMinWidth(900);
    primaryStage.setMinHeight(600);
    primaryStage.show();
}

    // MAIN WELCOME PAGE
   

private void showWelcomePage() {

    // SYSTEM TITLE
    Label title = new Label("TAX MANAGEMENT SYSTEM");
    title.setStyle(
        "-fx-font-size: 25px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #D4AF37;" +
        "-fx-letter-spacing: 1.5px;"
    );

    // SUBTITLE
    Label subtitle = new Label("SMART  •  SIMPLE  •  SECURE");
    subtitle.setStyle(
        "-fx-font-size: 13px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #D4AF37;"
    );

    // MAIN HEADING
    Label heading = new Label(
        "Take Control of\nYour Tax Management."
    );
    heading.setStyle(
        "-fx-font-size: 39px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: white;" +
        "-fx-line-spacing: 8px;"
    );

    // DESCRIPTION
    Label description = new Label(
        "A smarter and easier way to manage your tax information. " +
        "Submit documents, view tax summaries, track payments " +
        "and stay informed about your tax responsibilities."
    );

    description.setWrapText(true);
    description.setMaxWidth(490);
    description.setStyle(
        "-fx-font-size: 16px;" +
        "-fx-text-fill: #CBD5E1;" +
        "-fx-line-spacing: 7px;"
    );

    // LOGIN BUTTON
    Button loginButton = new Button("LOGIN  →");
    loginButton.setPrefSize(190, 52);
    loginButton.setCursor(javafx.scene.Cursor.HAND);
    loginButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101F3D;" +
        "-fx-font-size: 16px;" +
        "-fx-font-weight: bold;" +
        "-fx-background-radius: 10px;" +
        "-fx-cursor: hand;"
    );

    // REGISTER BUTTON
    Button registerButton = new Button("CREATE ACCOUNT");
    registerButton.setPrefSize(190, 52);
    registerButton.setCursor(javafx.scene.Cursor.HAND);
    registerButton.setStyle(
        "-fx-background-color: transparent;" +
        "-fx-border-color: #D4AF37;" +
        "-fx-border-width: 2px;" +
        "-fx-border-radius: 10px;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 14px;" +
        "-fx-font-weight: bold;" +
        "-fx-cursor: hand;"
    );

    // BUTTON ACTIONS
    loginButton.setOnAction(e -> showClientLogin());
    registerButton.setOnAction(e -> showClientRegistration());

    HBox buttons = new HBox(18, loginButton, registerButton);
    buttons.setAlignment(Pos.CENTER_LEFT);

    // LEFT CONTENT
    VBox leftContent = new VBox(
        25,
        title,
        subtitle,
        heading,
        description,
        buttons
    );

    leftContent.setAlignment(Pos.CENTER_LEFT);
    leftContent.setPadding(new Insets(50, 45, 50, 65));
    leftContent.setPrefWidth(620);
    leftContent.setMaxHeight(Double.MAX_VALUE);
    leftContent.setStyle(
        "-fx-background-color: linear-gradient(to bottom right, #101F3D, #172F55);"
    );

    // RIGHT PANEL ICON
    Label icon = new Label("TAX");
    icon.setStyle(
        "-fx-font-size: 48px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #D4AF37;" +
        "-fx-border-color: #D4AF37;" +
        "-fx-border-width: 2px;" +
        "-fx-border-radius: 18px;" +
        "-fx-padding: 15 25;"
    );

    // RIGHT PANEL TITLE
    Label panelTitle = new Label(
        "Everything You Need\nIn One Place."
    );
    panelTitle.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: white;"
    );

    Label panelDescription = new Label(
        "A complete platform designed to make " +
        "tax management organized, transparent and convenient."
    );

    panelDescription.setWrapText(true);
    panelDescription.setMaxWidth(330);
    panelDescription.setStyle(
        "-fx-font-size: 14px;" +
        "-fx-text-fill: #D1D9E6;" +
        "-fx-line-spacing: 5px;"
    );

    // FEATURES
    VBox feature1 = createFeature(
        "✓", "Secure customer information"
    );

    VBox feature2 = createFeature(
        "✓", "Easy document management"
    );

    VBox feature3 = createFeature(
        "✓", "Clear tax summaries"
    );

    VBox feature4 = createFeature(
        "✓", "Payment tracking and receipts"
    );

    VBox rightContent = new VBox(
        25,
        icon,
        panelTitle,
        panelDescription,
        feature1,
        feature2,
        feature3,
        feature4
    );

    rightContent.setAlignment(Pos.CENTER_LEFT);
    rightContent.setPadding(new Insets(45));
    rightContent.setPrefWidth(430);
    rightContent.setMaxHeight(Double.MAX_VALUE);
    rightContent.setStyle(
        "-fx-background-color: linear-gradient(to bottom, #1D3B65, #102541);"
    );

    // MAIN HORIZONTAL LAYOUT
    HBox mainLayout = new HBox(
        leftContent,
        rightContent
    );

    mainLayout.setMinHeight(0);
    mainLayout.setMaxHeight(Double.MAX_VALUE);

    HBox.setHgrow(leftContent, Priority.ALWAYS);
    HBox.setHgrow(rightContent, Priority.ALWAYS);

    VBox.setVgrow(mainLayout, Priority.ALWAYS);

    // FOOTER
    Label footer = new Label(
        "© 2026 TAX MANAGEMENT SYSTEM  |  YOUR TAX, YOUR CONTROL"
    );

    footer.setMaxWidth(Double.MAX_VALUE);
    footer.setAlignment(Pos.CENTER);
    footer.setPadding(new Insets(15));
    footer.setStyle(
        "-fx-background-color: #0B172B;" +
        "-fx-text-fill: #94A3B8;" +
        "-fx-font-size: 12px;"
    );

    // ROOT
    VBox root = new VBox(
        mainLayout,
        footer
    );

    root.setStyle("-fx-background-color: #101F3D;");
    root.setFillWidth(true);

    // SCENE
    Scene scene = new Scene(root, 1050, 650);

    // LOAD CSS FILE
    java.net.URL cssURL =
        getClass().getResource("style.css");

    if (cssURL != null) {
        scene.getStylesheets().add(cssURL.toExternalForm());
    }

    primaryStage.setTitle("Tax Management System");
    primaryStage.setScene(scene);
    primaryStage.setResizable(true);
    primaryStage.centerOnScreen();
    primaryStage.show();
}


// FEATURE ITEMS
private VBox createFeature(String symbol, String text) {

    Label check = new Label(symbol);

    check.setStyle(
        "-fx-font-size: 17px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #D4AF37;" +
        "-fx-background-color: #29476D;" +
        "-fx-background-radius: 50%;" +
        "-fx-padding: 5 9;"
    );

    Label featureText = new Label(text);

    featureText.setStyle(
        "-fx-font-size: 14px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: white;"
    );

    HBox row = new HBox(15, check, featureText);
    row.setAlignment(Pos.CENTER_LEFT);

    return new VBox(row);
}

    // CLIENT LOGIN PLACEHOLDER
    




private void showClientLogin() {

    Label heading = new Label("Welcome Back!");
    heading.setStyle(
        "-fx-font-size: 30px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    Label subtitle = new Label("Login to your tax account");
    subtitle.setStyle("-fx-text-fill: #64748B;");

    TextField usernameField = new TextField();
    usernameField.setPromptText("Enter your username");
    usernameField.setMaxWidth(300);

    PasswordField passwordField = new PasswordField();
    passwordField.setPromptText("Enter your password");
    passwordField.setMaxWidth(300);

    Button loginButton = new Button("LOGIN");
    loginButton.setMaxWidth(300);
    loginButton.getStyleClass().add("login-button");

    loginButton.setOnAction(event -> {

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showMessage(
                "Missing Information",
                "Please enter your username and password."
            );
            return;
        }

        String sql =
            "SELECT user_id, password_hash, role, account_status " +
            "FROM users WHERE username = ?";

        try (java.sql.Connection connection =
                 DBConnection.getConnection()) {

            if (connection == null) {
                showMessage(
                    "Database Error",
                    "Could not connect to the database."
                );
                return;
            }

            try (java.sql.PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                statement.setString(1, username);

                try (java.sql.ResultSet result =
                         statement.executeQuery()) {

                    if (result.next()) {

                        String storedPassword =
                            result.getString("password_hash");

                        String role =
                            result.getString("role");

                        String status =
                            result.getString("account_status");

                        if (!"ACTIVE".equalsIgnoreCase(status)) {

                            showMessage(
                                "Account Inactive",
                                "Your account is inactive. Please contact the system administrator."
                            );

                        } else if (verifyPassword(
                                password, storedPassword)) {

                            currentUserId =
                                result.getLong("user_id");

                            System.out.println(
                                "Logged-in User ID: " + currentUserId
                            );

                            if (role == null) {
                                showMessage(
                                    "Login Error",
                                    "Your account has no assigned role."
                                );
                                return;
                            }

                            switch (role.trim().toUpperCase()) {

                                case "ADMIN":
                                    showOwnerDashboard();
                                    break;

                                case "STAFF":
                                    showAdminDashboard();
                                    break;

                                case "CUSTOMER":
                                    showClientDashboard();
                                    break;

                                default:
                                    currentUserId = -1;

                                    showMessage(
                                        "Login Error",
                                        "Invalid account role: " + role
                                    );
                                    break;
                            }

                        } else {

                            showMessage(
                                "Login Failed",
                                "Incorrect username or password."
                            );
                        }

                    } else {

                        showMessage(
                            "Login Failed",
                            "Incorrect username or password."
                        );
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(
                "Database Error",
                "Login failed: " + e.getMessage()
            );
        }
    });

    Button backButton = new Button("BACK");
    backButton.setOnAction(event -> showWelcomePage());

    VBox layout = new VBox(
        18,
        heading,
        subtitle,
        usernameField,
        passwordField,
        loginButton,
        backButton
    );

    layout.setAlignment(Pos.CENTER);
    layout.setPadding(new Insets(40));
    layout.setStyle("-fx-background-color: white;");

    Scene scene = new Scene(layout, 500, 450);

    primaryStage.setScene(scene);
    primaryStage.setTitle("Tax Management System Login");
    primaryStage.centerOnScreen();
}

private void showClientRegistration() {

    Label heading = new Label("Create Your Account");
    heading.setStyle(
        "-fx-font-size: 28px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    Label subtitle = new Label(
        "Register to access your tax services"
    );

    TextField nameField = new TextField();
    nameField.setPromptText("Full Name");
    nameField.setMaxWidth(320);

    TextField emailField = new TextField();
    emailField.setPromptText("Email Address");
    emailField.setMaxWidth(320);

    TextField phoneField = new TextField();
    phoneField.setPromptText("Phone Number");
    phoneField.setMaxWidth(320);

    TextField tinField = new TextField();
    tinField.setPromptText("Ethiopian TIN Number");
    tinField.setMaxWidth(320);

    TextField usernameField = new TextField();
    usernameField.setPromptText("Create Username");
    usernameField.setMaxWidth(320);

    PasswordField passwordField = new PasswordField();
    passwordField.setPromptText("Create Password");
    passwordField.setMaxWidth(320);

    PasswordField confirmPasswordField = new PasswordField();
    confirmPasswordField.setPromptText("Confirm Password");
    confirmPasswordField.setMaxWidth(320);

    Button registerButton = new Button("CREATE ACCOUNT");
    registerButton.setMaxWidth(320);
    registerButton.getStyleClass().add("login-button");

    registerButton.setOnAction(event -> {
        

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String tin = tinField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // CHECK REQUIRED FIELDS
        if (name.isEmpty() || email.isEmpty()
                || phone.isEmpty() || tin.isEmpty()
                || username.isEmpty() || password.isEmpty()
                || confirmPassword.isEmpty()) {

            showMessage(
                "Registration Error",
                "Please complete all fields."
            );
            return;
        }

        // CHECK EMAIL
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            showMessage(
                "Invalid Email",
                "Please enter a valid email address."
            );
            return;
        }

        // CHECK PHONE
        if (!phone.matches("\\+?[0-9]{9,15}")) {

            showMessage(
                "Invalid Phone",
                "Enter a valid phone number."
            );
            return;
        }

        // CHECK TIN
        if (!tin.matches("[0-9]{10}")) {

            showMessage(
                "Invalid TIN",
                "TIN must contain exactly 10 digits."
            );
            return;
        }

        // CHECK PASSWORD LENGTH
        if (password.length() < 8) {

            showMessage(
                "Weak Password",
                "Password must contain at least 8 characters."
            );
            return;
        }

        // CHECK PASSWORD CONFIRMATION
        if (!password.equals(confirmPassword)) {

            showMessage(
                "Password Error",
                "Your passwords do not match."
            );
            return;
        }

        // INSERT CUSTOMER ACCOUNT
        String userSQL =
            "INSERT INTO users " +
            "(full_name, email, phone, username, password_hash, role) " +
            "VALUES (?, ?, ?, ?, ?, 'CUSTOMER')";

        // INSERT CUSTOMER PROFILE
        String clientSQL =
            "INSERT INTO clients (user_id, tin_number) VALUES (?, ?)";

        try (java.sql.Connection connection =
                 DBConnection.getConnection()) {

            if (connection == null) {

                showMessage(
                    "Database Error",
                    "Could not connect to PostgreSQL."
                );
                return;
            }

            connection.setAutoCommit(false);

            try {

                // CHECK DUPLICATE USERNAME OR EMAIL
                String checkSQL =
                    "SELECT user_id FROM users " +
                    "WHERE username = ? OR email = ?";

                try (java.sql.PreparedStatement checkStatement =
                         connection.prepareStatement(checkSQL)) {

                    checkStatement.setString(1, username);
                    checkStatement.setString(2, email);

                    try (java.sql.ResultSet rs =
                             checkStatement.executeQuery()) {

                        if (rs.next()) {

                            connection.rollback();

                            showMessage(
                                "Account Already Exists",
                                "This username or email is already registered."
                            );
                            return;
                        }
                    }
                }

                // CHECK DUPLICATE TIN
                String checkTinSQL =
                    "SELECT client_id FROM clients WHERE tin_number = ?";

                try (java.sql.PreparedStatement tinStatement =
                         connection.prepareStatement(checkTinSQL)) {

                    tinStatement.setString(1, tin);

                    try (java.sql.ResultSet rs =
                             tinStatement.executeQuery()) {

                        if (rs.next()) {

                            connection.rollback();

                            showMessage(
                                "TIN Already Registered",
                                "This TIN already belongs to another customer."
                            );
                            return;
                        }
                    }
                }

                long userId;

                // CREATE CUSTOMER USER ACCOUNT
                try (java.sql.PreparedStatement userStatement =
                         connection.prepareStatement(
                             userSQL,
                             java.sql.Statement.RETURN_GENERATED_KEYS
                         )) {

                    userStatement.setString(1, name);
                    userStatement.setString(2, email);
                    userStatement.setString(3, phone);
                    userStatement.setString(4, username);
                    userStatement.setString(5, hashPassword(password));

                    userStatement.executeUpdate();

                    try (java.sql.ResultSet keys =
                             userStatement.getGeneratedKeys()) {

                        if (!keys.next()) {

                            throw new java.sql.SQLException(
                                "User ID was not generated."
                            );
                        }

                        userId = keys.getLong(1);
                    }
                }

                // CREATE CUSTOMER PROFILE
                try (java.sql.PreparedStatement clientStatement =
                         connection.prepareStatement(clientSQL)) {

                    clientStatement.setLong(1, userId);
                    clientStatement.setString(2, tin);

                    clientStatement.executeUpdate();
                }

                // SAVE BOTH RECORDS
                connection.commit();

                showMessage(
                    "Registration Successful",
                    "Your customer account has been created successfully! You can now log in."
                );

                showClientLogin();

            } catch (Exception e) {

                connection.rollback();

                if (e instanceof java.sql.SQLException
                        && "23505".equals(
                            ((java.sql.SQLException) e).getSQLState()
                        )) {

                    showMessage(
                        "Registration Error",
                        "This username, email, or TIN is already registered."
                    );

                } else {

                    showMessage(
                        "Registration Error",
                        "Could not create account: " + e.getMessage()
                    );

                    e.printStackTrace();
                }

            } finally {

                connection.setAutoCommit(true);
            }

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(
                "Database Error",
                e.getMessage()
            );
        }
    });

    Button backButton = new Button("BACK TO HOME");
    backButton.setOnAction(event -> showWelcomePage());

    VBox layout = new VBox(
        12,
        heading,
        subtitle,
        nameField,
        emailField,
        phoneField,
        tinField,
        usernameField,
        passwordField,
        confirmPasswordField,
        registerButton,
        backButton
    );

    layout.setAlignment(Pos.CENTER);
    layout.setPadding(new Insets(25));
    layout.setStyle("-fx-background-color: white;");

    Scene scene = new Scene(layout, 500, 650);

    primaryStage.setScene(scene);
    primaryStage.setTitle("Customer Registration");
    primaryStage.centerOnScreen();
}

    



// MESSAGE BOX

    // MY PROFILE PAGE
   

private void showEditClientProfile(BorderPane root) {

    Label heading = new Label("EDIT MY PROFILE");
    heading.setStyle(
        "-fx-font-size: 26px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    Label subtitle = new Label(
        "Update your personal account information."
    );
    subtitle.setStyle(
        "-fx-font-size: 14px;" +
        "-fx-text-fill: #64748B;"
    );

    TextField fullNameField = new TextField();
    TextField emailField = new TextField();
    TextField phoneField = new TextField();
    TextField usernameField = new TextField();
    TextField dobField = new TextField();
    TextField genderField = new TextField();
    TextField addressField = new TextField();
    TextField cityField = new TextField();
    TextField regionField = new TextField();
    TextField tinField = new TextField();
    TextField occupationField = new TextField();

    TextField[] fields = {
        fullNameField, emailField, phoneField,
        usernameField, dobField, genderField,
        addressField, cityField, regionField,
        tinField, occupationField
    };

    String[] prompts = {
        "Enter full name", "Enter email address",
        "Enter phone number", "Enter username",
        "YYYY-MM-DD", "Enter gender",
        "Enter address", "Enter city",
        "Enter region", "Enter TIN number",
        "Enter occupation"
    };

    for (int i = 0; i < fields.length; i++) {
        fields[i].setPromptText(prompts[i]);
        fields[i].setMaxWidth(Double.MAX_VALUE);
        fields[i].setPrefHeight(38);
        fields[i].setStyle(
            "-fx-background-color: #F8FAFC;" +
            "-fx-border-color: #CBD5E1;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 9;"
        );
    }

    String selectSQL =
        "SELECT u.full_name, u.email, u.phone, u.username, " +
        "c.date_of_birth, c.gender, c.address, c.city, " +
        "c.region, c.tin_number, c.occupation " +
        "FROM users u " +
        "LEFT JOIN clients c ON u.user_id = c.user_id " +
        "WHERE u.user_id = ?";

    try (java.sql.Connection conn = DBConnection.getConnection()) {

        if (conn == null) {
            showMessage("Database Error",
                "Could not connect to PostgreSQL.");
            return;
        }

        try (java.sql.PreparedStatement pst =
                conn.prepareStatement(selectSQL)) {

            pst.setLong(1, currentUserId);

            try (java.sql.ResultSet rs = pst.executeQuery()) {

                if (!rs.next()) {
                    showMessage("Account Error",
                        "Your account was not found.");
                    return;
                }

                fullNameField.setText(rs.getString("full_name"));
                emailField.setText(rs.getString("email"));
                phoneField.setText(rs.getString("phone"));
                usernameField.setText(rs.getString("username"));

                java.sql.Date dateOfBirth =
                    rs.getDate("date_of_birth");

                dobField.setText(
                    dateOfBirth == null ? "" : dateOfBirth.toString()
                );

                genderField.setText(rs.getString("gender"));
                addressField.setText(rs.getString("address"));
                cityField.setText(rs.getString("city"));
                regionField.setText(rs.getString("region"));
                tinField.setText(rs.getString("tin_number"));
                occupationField.setText(rs.getString("occupation"));
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
        showMessage("Profile Error", e.getMessage());
        return;
    }

    Button saveButton = new Button("SAVE CHANGES");
    Button cancelButton = new Button("CANCEL");

    saveButton.setPrefHeight(42);
    saveButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101B2D;" +
        "-fx-font-weight: bold;" +
        "-fx-font-size: 14px;" +
        "-fx-padding: 12 20;" +
        "-fx-background-radius: 7;"
    );

    cancelButton.setPrefHeight(42);
    cancelButton.setStyle(
        "-fx-background-color: #64748B;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-font-size: 14px;" +
        "-fx-padding: 12 20;" +
        "-fx-background-radius: 7;"
    );

    saveButton.setOnAction(event -> {

        String fullName = safeText(fullNameField);
        String email = safeText(emailField);
        String phone = safeText(phoneField);
        String username = safeText(usernameField);
        String dob = safeText(dobField);

        String gender = safeText(genderField);
        String address = safeText(addressField);
        String city = safeText(cityField);
        String region = safeText(regionField);
        String tin = safeText(tinField);
        String occupation = safeText(occupationField);

        if (fullName.isEmpty() ||
            email.isEmpty() ||
            username.isEmpty()) {

            showMessage("Missing Information",
                "Full Name, Email and Username are required.");
            return;
        }

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            showMessage("Invalid Email",
                "Please enter a valid email address.");
            return;
        }

        java.sql.Date sqlDate = null;

        if (!dob.isEmpty()) {
            try {
                sqlDate = java.sql.Date.valueOf(
                    java.time.LocalDate.parse(dob)
                );
            } catch (Exception e) {
                showMessage("Invalid Date",
                    "Enter date in YYYY-MM-DD format.");
                return;
            }
        }

        String updateUsers =
            "UPDATE users SET full_name = ?, email = ?, " +
            "phone = ?, username = ? WHERE user_id = ?";

        String upsertClients =
            "INSERT INTO clients " +
            "(user_id, date_of_birth, gender, address, city, " +
            "region, tin_number, occupation) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
            "ON CONFLICT (user_id) DO UPDATE SET " +
            "date_of_birth = EXCLUDED.date_of_birth, " +
            "gender = EXCLUDED.gender, " +
            "address = EXCLUDED.address, " +
            "city = EXCLUDED.city, " +
            "region = EXCLUDED.region, " +
            "tin_number = EXCLUDED.tin_number, " +
            "occupation = EXCLUDED.occupation";

        try (java.sql.Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                showMessage("Database Error",
                    "Could not connect to PostgreSQL.");
                return;
            }

            conn.setAutoCommit(false);

            try {

                try (java.sql.PreparedStatement pst =
                        conn.prepareStatement(updateUsers)) {

                    pst.setString(1, fullName);
                    pst.setString(2, email);
                    pst.setString(3, phone);
                    pst.setString(4, username);
                    pst.setLong(5, currentUserId);

                    int userUpdated = pst.executeUpdate();

                    if (userUpdated != 1) {
                        throw new java.sql.SQLException(
                            "User account was not found."
                        );
                    }
                }

                try (java.sql.PreparedStatement pst =
                        conn.prepareStatement(upsertClients)) {

                    pst.setLong(1, currentUserId);

                    if (sqlDate == null) {
                        pst.setNull(2, java.sql.Types.DATE);
                    } else {
                        pst.setDate(2, sqlDate);
                    }

                    pst.setString(3, gender.isEmpty() ? null : gender);
                    pst.setString(4, address.isEmpty() ? null : address);
                    pst.setString(5, city.isEmpty() ? null : city);
                    pst.setString(6, region.isEmpty() ? null : region);
                    pst.setString(7, tin.isEmpty() ? null : tin);
                    pst.setString(8, occupation.isEmpty() ? null : occupation);

                    pst.executeUpdate();
                }

                conn.commit();

                showMessage("Success",
                    "Your profile has been updated successfully!");

                showClientProfile(root);

            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (Exception e) {

            e.printStackTrace();

            String error = e.getMessage();

            if (error != null &&
                (error.toLowerCase().contains("duplicate key") ||
                 error.toLowerCase().contains("unique constraint"))) {

                showMessage("Duplicate Information",
                    "Email, Username or TIN Number is already in use.");

            } else {
                showMessage("Update Error",
                    "Your profile could not be saved.\n" + error);
            }
        }
    });

    cancelButton.setOnAction(event -> showClientProfile(root));

    VBox form = new VBox(18);
    form.setAlignment(Pos.CENTER_LEFT);
    form.setPadding(new Insets(35));
    form.setMaxWidth(500);

    form.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 12;" +
        "-fx-border-color: #E2E8F0;" +
        "-fx-border-radius: 12;"
    );

    form.getChildren().addAll(
        heading, subtitle,
        new Label("Full Name"), fullNameField,
        new Label("Email Address"), emailField,
        new Label("Phone Number"), phoneField,
        new Label("Username"), usernameField,
        new Label("Date of Birth"), dobField,
        new Label("Gender"), genderField,
        new Label("Address"), addressField,
        new Label("City"), cityField,
        new Label("Region"), regionField,
        new Label("TIN Number"), tinField,
        new Label("Occupation"), occupationField,
        new HBox(15, saveButton, cancelButton)
    );

    VBox page = new VBox(form);
    page.setAlignment(Pos.TOP_CENTER);
    page.setPadding(new Insets(40));
    page.setStyle("-fx-background-color: #F1F5F9;");

    ScrollPane scrollPane = new ScrollPane(page);
    scrollPane.setFitToWidth(true);
    scrollPane.setStyle(
        "-fx-background: #F1F5F9;" +
        "-fx-background-color: #F1F5F9;"
    );

    root.setCenter(scrollPane);
}


private void showClientProfile(BorderPane root) {

    VBox profileContent = new VBox(20);
    profileContent.setPadding(new Insets(35));
    profileContent.setStyle("-fx-background-color: #F1F5F9;");

    Label heading = new Label("MY PROFILE");
    heading.setStyle(
        "-fx-font-size: 28px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    Label subtitle = new Label(
        "View and manage your personal account information."
    );
    subtitle.setStyle(
        "-fx-font-size: 14px;" +
        "-fx-text-fill: #64748B;"
    );

    VBox informationCard = new VBox(15);
    informationCard.setPadding(new Insets(25));
    informationCard.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 12;" +
        "-fx-border-color: #E2E8F0;" +
        "-fx-border-radius: 12;"
    );

    Label accountTitle = new Label("PERSONAL INFORMATION");
    accountTitle.setStyle(
        "-fx-font-size: 20px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    informationCard.getChildren().add(accountTitle);

    String sql =
        "SELECT u.full_name, u.email, u.phone, u.username, " +
        "c.date_of_birth, c.gender, c.address, c.city, " +
        "c.region, c.tin_number, c.occupation " +
        "FROM users u " +
        "LEFT JOIN clients c ON u.user_id = c.user_id " +
        "WHERE u.user_id = ?";

    try (java.sql.Connection conn = DBConnection.getConnection()) {

        if (conn == null) {
            showMessage("Database Error",
                "Could not connect to PostgreSQL.");
            return;
        }

        try (java.sql.PreparedStatement pst =
                conn.prepareStatement(sql)) {

            pst.setLong(1, currentUserId);

            try (java.sql.ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    String[][] fields = {
                        {"Full Name", "full_name"},
                        {"Email Address", "email"},
                        {"Phone Number", "phone"},
                        {"Username", "username"},
                        {"Date of Birth", "date_of_birth"},
                        {"Gender", "gender"},
                        {"Address", "address"},
                        {"City", "city"},
                        {"Region", "region"},
                        {"TIN Number", "tin_number"},
                        {"Occupation", "occupation"}
                    };

                    for (String[] field : fields) {

                        String value = rs.getString(field[1]);

                        if (value == null || value.trim().isEmpty()) {
                            value = "Not provided";
                        }

                        Label info = new Label(
                            field[0] + ":  " + value
                        );

                        info.setStyle(
                            "-fx-font-size: 15px;" +
                            "-fx-text-fill: #334155;"
                        );

                        informationCard.getChildren().add(info);
                    }

                } else {
                    showMessage("Profile Error",
                        "Your account was not found.");
                    return;
                }
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
        showMessage("Profile Error", e.getMessage());
        return;
    }

    Button editButton = new Button("EDIT MY PROFILE");
    Button changePasswordButton =
        new Button("CHANGE PASSWORD");

    editButton.setStyle(
        "-fx-background-color: #101F3D;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12 25;"
    );

    changePasswordButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101F3D;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12 25;"
    );

    editButton.setOnAction(event ->
        showEditClientProfile(root)
    );

    changePasswordButton.setOnAction(event ->
        showChangePassword(root)
    );

    HBox buttons = new HBox(15);
    buttons.setAlignment(Pos.CENTER_LEFT);
    buttons.getChildren().addAll(
        editButton, changePasswordButton
    );

    profileContent.getChildren().addAll(
        heading, subtitle, informationCard, buttons
    );

    ScrollPane scrollPane = new ScrollPane(profileContent);
    scrollPane.setFitToWidth(true);
    scrollPane.setStyle("-fx-background: #F1F5F9;");

    root.setCenter(scrollPane);
}


private void showChangePassword(BorderPane root) {

    VBox form = new VBox(18);
    form.setAlignment(Pos.CENTER);
    form.setPadding(new Insets(35));
    form.setMaxWidth(500);

    form.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 15;" +
        "-fx-border-color: #E2E8F0;" +
        "-fx-border-radius: 15;"
    );

    Label heading = new Label("CHANGE PASSWORD");
    heading.setStyle(
        "-fx-font-size: 26px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    Label subtitle = new Label(
        "Enter your current password and choose a new one."
    );

    PasswordField currentPassword = new PasswordField();
    currentPassword.setPromptText("Current Password");

    PasswordField newPassword = new PasswordField();
    newPassword.setPromptText("New Password");

    PasswordField confirmPassword = new PasswordField();
    confirmPassword.setPromptText("Confirm New Password");

    Button updateButton = new Button("UPDATE PASSWORD");
    Button cancelButton = new Button("CANCEL");

    updateButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101F3D;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12 25;"
    );

    cancelButton.setStyle(
        "-fx-background-color: #101F3D;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12 25;"
    );

    updateButton.setOnAction(event -> {

        String oldPass = currentPassword.getText();
        String newPass = newPassword.getText();
        String confirmPass = confirmPassword.getText();

        if (oldPass.isEmpty() || newPass.isEmpty()
                || confirmPass.isEmpty()) {
            showMessage("Missing Information",
                "Please fill in all password fields.");
            return;
        }

        if (newPass.length() < 8) {
            showMessage("Weak Password",
                "New password must contain at least 8 characters.");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            showMessage("Password Error",
                "New passwords do not match.");
            return;
        }

        if (oldPass.equals(newPass)) {
            showMessage("Password Error",
                "Your new password must be different.");
            return;
        }

        String sql =
            "SELECT password_hash FROM users WHERE user_id = ?";

        try (java.sql.Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                showMessage("Database Error",
                    "Could not connect to PostgreSQL.");
                return;
            }

            try (java.sql.PreparedStatement pst =
                    conn.prepareStatement(sql)) {

                pst.setLong(1, currentUserId);

                try (java.sql.ResultSet rs = pst.executeQuery()) {

                    if (!rs.next()) {
                        showMessage("Error",
                            "User account not found.");
                        return;
                    }

                    String storedPassword =
                        rs.getString("password_hash");

                    if (!verifyPassword(oldPass, storedPassword)) {
                        showMessage("Incorrect Password",
                            "Your current password is incorrect.");
                        return;
                    }
                }
            }

            String updateSQL =
                "UPDATE users SET password_hash = ? WHERE user_id = ?";

            try (java.sql.PreparedStatement updatePst =
                    conn.prepareStatement(updateSQL)) {

                updatePst.setString(1, hashPassword(newPass));
                updatePst.setLong(2, currentUserId);

                int updated = updatePst.executeUpdate();

                if (updated == 1) {
                    showMessage("Success",
                        "Your password has been updated successfully.");
                    showClientProfile(root);
                } else {
                    showMessage("Error",
                        "Password update failed.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Password Error", e.getMessage());
        }
    });

    cancelButton.setOnAction(event ->
        showClientProfile(root)
    );

    form.getChildren().addAll(
        heading,
        subtitle,
        currentPassword,
        newPassword,
        confirmPassword,
        updateButton,
        cancelButton
    );

    StackPane container = new StackPane(form);
    container.setPadding(new Insets(35));
    container.setStyle("-fx-background-color: #F1F5F9;");

    root.setCenter(container);
}


private void showMessage(String title, String message) {

    Alert alert = new Alert(Alert.AlertType.INFORMATION);

    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(
        message == null
            ? "An unexpected error occurred."
            : message
    );

    alert.showAndWait();
}


private void showFinancialInformation(BorderPane root) {

    VBox page = new VBox(20);
    page.setPadding(new Insets(30));
    page.setStyle("-fx-background-color: #F1F5F9;");

    Label title = new Label("FINANCIAL INFORMATION");
    title.setStyle(
        "-fx-font-size: 28px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    Label subtitle = new Label(
        "Provide your income, employment and expense details."
    );
    subtitle.setStyle("-fx-text-fill: #64748B;");

    VBox card = new VBox(15);
    card.setPadding(new Insets(25));
    card.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 12;" +
        "-fx-border-color: #E2E8F0;" +
        "-fx-border-radius: 12;"
    );

    Label incomeTitle = new Label("INCOME DETAILS");
    incomeTitle.setStyle(
        "-fx-font-size: 19px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    TextField monthlyIncome = new TextField();
    monthlyIncome.setPromptText("Monthly Income (ETB)");

    TextField annualIncome = new TextField();
    annualIncome.setPromptText("Annual Income (ETB)");

    TextField otherIncome = new TextField();
    otherIncome.setPromptText("Other Income (ETB)");

    Label employmentTitle = new Label("EMPLOYMENT DETAILS");
    employmentTitle.setStyle(
        "-fx-font-size: 19px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    ComboBox<String> employmentType = new ComboBox<>();
    employmentType.getItems().addAll(
        "Employed",
        "Self Employed",
        "Business Owner",
        "Unemployed"
    );
    employmentType.setPromptText("Select Employment Type");
    employmentType.setMaxWidth(Double.MAX_VALUE);

    TextField businessName = new TextField();
    businessName.setPromptText("Business / Employer Name");

    TextField taxYear = new TextField();
    taxYear.setPromptText("Tax Year (e.g. 2026)");

    ComboBox<String> taxCategory = new ComboBox<>();
    taxCategory.getItems().addAll(
        "Employment Income Tax",
        "Business Income Tax",
        "Rental Income Tax",
        "Other Income Tax",
        "Multiple Income Sources"
    );
    taxCategory.setPromptText("Select Tax Category");
    taxCategory.setMaxWidth(Double.MAX_VALUE);

    Label expenseTitle = new Label("EXPENSE DETAILS");
    expenseTitle.setStyle(
        "-fx-font-size: 19px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    TextField monthlyExpenses = new TextField();
    monthlyExpenses.setPromptText("Monthly Expenses (ETB)");

    TextField annualExpenses = new TextField();
    annualExpenses.setPromptText("Annual Expenses (ETB)");

    Button saveButton = new Button("SAVE INFORMATION");
    saveButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101B2D;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12 25;"
    );

    saveButton.setOnAction(event -> {

        if (currentUserId <= 0) {
            showMessage("Login Required",
                "Please log in again before saving.");
            return;
        }

        if (monthlyIncome.getText().trim().isEmpty()
                || annualIncome.getText().trim().isEmpty()
                || employmentType.getValue() == null
                || taxYear.getText().trim().isEmpty()
                || taxCategory.getValue() == null) {

            showMessage("Missing Information",
                "Complete all required fields.");
            return;
        }

        try {

            java.math.BigDecimal monthly =
                new java.math.BigDecimal(monthlyIncome.getText().trim());

            java.math.BigDecimal annual =
                new java.math.BigDecimal(annualIncome.getText().trim());

            java.math.BigDecimal other =
                otherIncome.getText().trim().isEmpty()
                ? java.math.BigDecimal.ZERO
                : new java.math.BigDecimal(otherIncome.getText().trim());

            java.math.BigDecimal monthlyExpense =
                monthlyExpenses.getText().trim().isEmpty()
                ? java.math.BigDecimal.ZERO
                : new java.math.BigDecimal(monthlyExpenses.getText().trim());

            java.math.BigDecimal annualExpense =
                annualExpenses.getText().trim().isEmpty()
                ? java.math.BigDecimal.ZERO
                : new java.math.BigDecimal(annualExpenses.getText().trim());

            int year = Integer.parseInt(taxYear.getText().trim());

            if (monthly.signum() < 0 || annual.signum() < 0
                    || other.signum() < 0
                    || monthlyExpense.signum() < 0
                    || annualExpense.signum() < 0) {

                showMessage("Invalid Amount",
                    "Financial amounts cannot be negative.");
                return;
            }

            if (year < 2000 || year > 2100) {
                showMessage("Invalid Tax Year",
                    "Enter a valid tax year.");
                return;
            }

            String type = employmentType.getValue();

            String clientSql =
                "SELECT client_id, tin_number " +
                "FROM clients WHERE user_id = ?";

            String insertSql =
                "INSERT INTO financial_information (" +
                "client_id, tin_number, tax_year, " +
                "employment_income, business_income, other_income, " +
                "total_expenses, notes, submitted_at, " +
                "monthly_income, annual_income, " +
                "monthly_expenses, annual_expenses, " +
                "employment_type, business_name, tax_category" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, " +
                "CURRENT_TIMESTAMP, ?, ?, ?, ?, ?, ?, ?)";

            try (java.sql.Connection conn =
                    DBConnection.getConnection()) {

                if (conn == null) {
                    showMessage("Database Error",
                        "Could not connect to PostgreSQL.");
                    return;
                }

                long clientId;
                String tinNumber;

                try (java.sql.PreparedStatement ps =
                        conn.prepareStatement(clientSql)) {

                    ps.setLong(1, currentUserId);

                    try (java.sql.ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            showMessage("Customer Not Found",
                                "Your customer profile was not found.");
                            return;
                        }

                        clientId = rs.getLong("client_id");
                        tinNumber = rs.getString("tin_number");
                    }
                }

                if (tinNumber == null || tinNumber.trim().isEmpty()) {
                    showMessage("Missing TIN",
                        "Your TIN number was not found.");
                    return;
                }

                java.math.BigDecimal employmentIncome =
                    type.equals("Employed")
                    ? annual
                    : java.math.BigDecimal.ZERO;

                java.math.BigDecimal businessIncome =
                    (type.equals("Self Employed")
                    || type.equals("Business Owner"))
                    ? annual
                    : java.math.BigDecimal.ZERO;

                try (java.sql.PreparedStatement ps =
                        conn.prepareStatement(insertSql)) {

                    ps.setLong(1, clientId);
                    ps.setString(2, tinNumber);
                    ps.setShort(3, (short) year);
                    ps.setBigDecimal(4, employmentIncome);
                    ps.setBigDecimal(5, businessIncome);
                    ps.setBigDecimal(6, other);
                    ps.setBigDecimal(7, annualExpense);
                    ps.setString(8, "");
                    ps.setBigDecimal(9, monthly);
                    ps.setBigDecimal(10, annual);
                    ps.setBigDecimal(11, monthlyExpense);
                    ps.setBigDecimal(12, annualExpense);
                    ps.setString(13, type);
                    ps.setString(14, businessName.getText().trim());
                    ps.setString(15, taxCategory.getValue());

                    int rows = ps.executeUpdate();

                    if (rows > 0) {

                        showMessage("Success",
                            "Financial information and TIN saved successfully!");

                        monthlyIncome.clear();
                        annualIncome.clear();
                        otherIncome.clear();
                        monthlyExpenses.clear();
                        annualExpenses.clear();
                        businessName.clear();
                        taxYear.clear();
                        employmentType.setValue(null);
                        taxCategory.setValue(null);

                    } else {
                        showMessage("Save Failed",
                            "Your information was not saved.");
                    }
                }
            }

        } catch (NumberFormatException e) {

            showMessage("Invalid Input",
                "Enter valid numbers for income, expenses and tax year.");

        } catch (java.sql.SQLException e) {

            e.printStackTrace();

            showMessage("Database Error",
                "Could not save financial information: "
                + e.getMessage());

        } catch (Exception e) {

            e.printStackTrace();

            showMessage("Error",
                e.getMessage());
        }
    });

    card.getChildren().addAll(
        incomeTitle,
        monthlyIncome,
        annualIncome,
        otherIncome,
        employmentTitle,
        employmentType,
        businessName,
        taxYear,
        taxCategory,
        expenseTitle,
        monthlyExpenses,
        annualExpenses,
        saveButton
    );

    ScrollPane scrollPane = new ScrollPane(card);
    scrollPane.setFitToWidth(true);
    scrollPane.setFitToHeight(true);
    scrollPane.setStyle("-fx-background: #F1F5F9;");

    page.getChildren().addAll(title, subtitle, scrollPane);
    VBox.setVgrow(scrollPane, Priority.ALWAYS);

    root.setCenter(page);
}

    

private void showMyDocuments(BorderPane root) {

    Label heading = new Label("MY DOCUMENTS");
    heading.setStyle(
        "-fx-font-size: 26px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    Label description = new Label(
        "Upload and manage your tax documents"
    );
    description.setStyle("-fx-font-size: 14px;");

    Button uploadButton = new Button("UPLOAD DOCUMENT");
    Button deleteButton = new Button("DELETE SELECTED DOCUMENT");

    deleteButton.setStyle(
        "-fx-background-color: #DC2626;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12 20 12 20;"
    );

    uploadButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101B2D;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12 20 12 20;"
    );

    TableView<String[]> table = new TableView<>();

    TableColumn<String[], String> nameColumn =
        new TableColumn<>("Document Name");
    nameColumn.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[0])
    );

    TableColumn<String[], String> typeColumn =
        new TableColumn<>("Type");
    typeColumn.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[1])
    );

    TableColumn<String[], String> statusColumn =
        new TableColumn<>("Status");
    statusColumn.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[2])
    );

    TableColumn<String[], String> dateColumn =
        new TableColumn<>("Uploaded At");
    dateColumn.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[3])
    );

    TableColumn<String[], String> commentColumn =
        new TableColumn<>("Admin Comment");
    commentColumn.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[4])
    );

    TableColumn<String[], String> reviewColumn =
        new TableColumn<>("Reviewed At");
    reviewColumn.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[5])
    );

    table.getColumns().addAll(
        nameColumn,
        typeColumn,
        statusColumn,
        dateColumn,
        commentColumn,
        reviewColumn
    );

    table.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    table.setRowFactory(tv -> {
        javafx.scene.control.TableRow<String[]> row =
            new javafx.scene.control.TableRow<>();

        row.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && !row.isEmpty()) {

                String documentName = row.getItem()[0];

                String sql =
                    "SELECT d.file_path FROM documents d " +
                    "JOIN clients c ON d.client_id = c.client_id " +
                    "WHERE c.user_id = ? AND d.document_name = ? " +
                    "ORDER BY d.uploaded_at DESC LIMIT 1";

                try (Connection con = DBConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setLong(1, currentUserId);
                    ps.setString(2, documentName);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {

                            File file = new File(
                                rs.getString("file_path")
                            );

                            if (file.exists()
                                    && Desktop.isDesktopSupported()) {
                                Desktop.getDesktop().open(file);
                            } else {
                                showMessage(
                                    "File Not Found",
                                    "The document could not be opened."
                                );
                            }
                        }
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    showMessage("Error", "Could not open the document.");
                }
            }
        });

        return row;
    });

    Runnable loadDocuments = () -> {

        table.getItems().clear();

        String sql =
            "SELECT d.document_name, d.document_type, " +
            "d.upload_status, d.uploaded_at, " +
            "d.owner_comment, d.reviewed_at " +
            "FROM documents d " +
            "JOIN clients c ON d.client_id = c.client_id " +
            "WHERE c.user_id = ? " +
            "ORDER BY d.uploaded_at DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showMessage(
                    "Database Error",
                    "Could not connect to the database."
                );
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setLong(1, currentUserId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        table.getItems().add(new String[]{
                            rs.getString("document_name"),
                            rs.getString("document_type"),
                            rs.getString("upload_status"),
                            rs.getString("uploaded_at"),
                            rs.getString("owner_comment") == null
                                ? "No comment"
                                : rs.getString("owner_comment"),
                            rs.getString("reviewed_at") == null
                                ? "Not reviewed"
                                : rs.getString("reviewed_at")
                        });
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Error", "Could not load documents.");
        }
    };

    deleteButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage(
                "No Selection",
                "Please select a document to delete."
            );
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Document");
        confirm.setHeaderText("Delete " + selected[0] + "?");
        confirm.setContentText(
            "This will permanently delete the selected document."
        );

        if (confirm.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        String findFile =
            "SELECT d.document_id, d.file_path " +
            "FROM documents d " +
            "JOIN clients c ON d.client_id = c.client_id " +
            "WHERE c.user_id = ? AND d.document_name = ? " +
            "ORDER BY d.uploaded_at DESC LIMIT 1";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showMessage(
                    "Database Error",
                    "Could not connect to the database."
                );
                return;
            }

            long documentId;
            String filePath;

            try (PreparedStatement ps = con.prepareStatement(findFile)) {

                ps.setLong(1, currentUserId);
                ps.setString(2, selected[0]);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        showMessage(
                            "Not Found",
                            "Document record was not found."
                        );
                        return;
                    }

                    documentId = rs.getLong("document_id");
                    filePath = rs.getString("file_path");
                }
            }

            String deleteSQL =
                "DELETE FROM documents WHERE document_id = ?";

            try (PreparedStatement ps =
                     con.prepareStatement(deleteSQL)) {

                ps.setLong(1, documentId);
                ps.executeUpdate();
            }

            try {
                Files.deleteIfExists(Paths.get(filePath));
            } catch (IOException fileError) {
                fileError.printStackTrace();
                showMessage(
                    "Partially Deleted",
                    "Database record deleted, but the file could not be removed."
                );
            }

            showMessage("Success", "Document deleted successfully.");
            loadDocuments.run();

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Delete Error", "Could not delete the document.");
        }
    });

    uploadButton.setOnAction(event -> {

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Tax Document");

        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "Documents (PDF, JPG, PNG)",
                "*.pdf", "*.jpg", "*.jpeg", "*.png"
            )
        );

        File selectedFile = chooser.showOpenDialog(
            root.getScene().getWindow()
        );

        if (selectedFile == null) {
            return;
        }

        String originalName = selectedFile.getName();
        String extension = "";

        int dot = originalName.lastIndexOf(".");
        if (dot >= 0) {
            extension = originalName.substring(dot).toLowerCase();
        }

        String documentType;

        if (extension.equals(".pdf")) {
            documentType = "PDF";
        } else if (extension.equals(".jpg")
                || extension.equals(".jpeg")) {
            documentType = "JPG";
        } else if (extension.equals(".png")) {
            documentType = "PNG";
        } else {
            showMessage("Invalid File", "Unsupported document format.");
            return;
        }

        Path folder = Paths.get(
            System.getProperty("user.home"),
            "TaxManagementDocuments"
        );

        String storedName =
            UUID.randomUUID().toString() + extension;

        Path destination = folder.resolve(storedName);

        try {

            Files.createDirectories(folder);

            Files.copy(
                selectedFile.toPath(),
                destination,
                StandardCopyOption.REPLACE_EXISTING
            );

            String findClient =
                "SELECT client_id FROM clients WHERE user_id = ?";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    Files.deleteIfExists(destination);
                    showMessage(
                        "Database Error",
                        "Could not connect to the database."
                    );
                    return;
                }

                long clientId;

                try (PreparedStatement ps =
                         con.prepareStatement(findClient)) {

                    ps.setLong(1, currentUserId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            Files.deleteIfExists(destination);
                            showMessage(
                                "Error",
                                "Your customer profile was not found."
                            );
                            return;
                        }

                        clientId = rs.getLong("client_id");
                    }
                }

                String insert =
                    "INSERT INTO documents " +
                    "(client_id, document_name, document_type, file_path) " +
                    "VALUES (?, ?, ?, ?)";

                try (PreparedStatement ps =
                         con.prepareStatement(insert)) {

                    ps.setLong(1, clientId);
                    ps.setString(2, originalName);
                    ps.setString(3, documentType);
                    ps.setString(4, destination.toString());

                    ps.executeUpdate();
                }
            }

            showMessage("Success", "Document uploaded successfully.");
            loadDocuments.run();

        } catch (IOException | SQLException e) {
            e.printStackTrace();
            showMessage("Upload Error", "Could not upload your document.");
        }
    });

    VBox page = new VBox(18);
    page.setPadding(new Insets(30));
    page.setStyle("-fx-background-color: #F1F5F9;");

    page.getChildren().addAll(
        heading,
        description,
        uploadButton,
        deleteButton,
        table
    );

    VBox.setVgrow(table, Priority.ALWAYS);

    root.setCenter(page);

    loadDocuments.run();
}


// ================= ADMIN LOGIN =================

private void showOwnerLogin() {

    Label heading = new Label("SYSTEM ADMIN LOGIN");
    heading.setStyle(
        "-fx-font-size: 26px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #D4AF37;"
    );

    TextField usernameField = new TextField();
    usernameField.setPromptText("Admin Username");

    PasswordField passwordField = new PasswordField();
    passwordField.setPromptText("Admin Password");

    Button loginButton = new Button("LOGIN");
    Button backButton = new Button("BACK");

    loginButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101F3D;" +
        "-fx-font-weight: bold;"
    );

    backButton.setStyle(
        "-fx-background-color: #34495E;" +
        "-fx-text-fill: white;"
    );

    Label message = new Label();
    message.setStyle("-fx-text-fill: red;");

    loginButton.setOnAction(e -> {

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            message.setText("Enter username and password.");
            return;
        }

        String sql =
            "SELECT user_id, password_hash FROM users " +
            "WHERE username = ? AND role = 'ADMIN' " +
            "AND account_status = 'ACTIVE'";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                message.setText("Database connection failed.");
                return;
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, username);

                try (ResultSet rs = pst.executeQuery()) {

                    if (rs.next()) {

                        String storedPassword =
                            rs.getString("password_hash");

                        if (verifyPassword(password, storedPassword)) {

                            currentUserId = rs.getLong("user_id");

                            System.out.println(
                                "CURRENT USER ID: " + currentUserId
                            );

                            showOwnerDashboard();

                        } else {
                            message.setText(
                                "Incorrect username or password."
                            );
                        }

                    } else {
                        message.setText(
                            "Incorrect username or password."
                        );
                    }
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Login error. Check database connection.");
        }
    });

    backButton.setOnAction(e -> showWelcomePage());

    VBox layout = new VBox(
        18,
        heading,
        usernameField,
        passwordField,
        loginButton,
        backButton,
        message
    );

    layout.setAlignment(Pos.CENTER);
    layout.setPadding(new Insets(40));
    layout.setStyle("-fx-background-color: #101F3D;");

    Scene scene = new Scene(layout, 900, 600);
    primaryStage.setScene(scene);
    primaryStage.setTitle("Admin Login");
}


// ================= ADMIN DASHBOARD =================



private void showOwnerDashboard() {

    BorderPane root = new BorderPane();

    root.setStyle("-fx-background-color: #F1F5F9;");

    // ================= HEADER =================

    Label heading = new Label("TAX MANAGEMENT SYSTEM");

    heading.setStyle(
        "-fx-font-size: 25px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #D4AF37;"
    );

    HBox header = new HBox(heading);
    header.setAlignment(Pos.CENTER_LEFT);
    header.setPadding(new Insets(22, 30, 22, 30));
    header.setStyle("-fx-background-color: #101F3D;");

    root.setTop(header);

    // ================= SIDEBAR =================

    VBox sidebar = new VBox(15);

    sidebar.setPadding(new Insets(25));
    sidebar.setPrefWidth(230);
    sidebar.setStyle("-fx-background-color: #101F3D;");

    Label menuTitle = new Label("ADMIN MENU");

    menuTitle.setStyle(
        "-fx-font-size: 20px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: white;"
    );

    sidebar.getChildren().add(menuTitle);

    // ================= MENU ITEMS =================

    String[] menuItems = {
        "Dashboard",
        "Manage Customers",
        "Manage Documents",
        "Financial Information",
        "Tax Summary",
        "Interviews",
        "Payments",
        "Receipts",
        "Backup Management",
        "Delete Management"
    };

    for (String item : menuItems) {

        Button button = new Button(item);

        button.setMaxWidth(Double.MAX_VALUE);

        if (item.equals("Delete Management")) {

            button.setStyle(
                "-fx-background-color: #A83232;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12px;"
            );

        } else if (item.equals("Backup Management")) {

            button.setStyle(
                "-fx-background-color: #D4AF37;" +
                "-fx-text-fill: #101F3D;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12px;"
            );

        } else {

            button.setStyle(
                "-fx-background-color: #23395D;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-padding: 12px;"
            );
        }

        button.setOnAction(event -> {

            if (item.equals("Dashboard")) {

                showOwnerOverview(root);

            } else if (item.equals("Manage Customers")) {

                showOwnerClients(root);

            } else if (item.equals("Manage Documents")) {

                showOwnerDocuments(root);

            } else if (item.equals("Financial Information")) {

                showOwnerFinancialInformation(root);

            } else if (item.equals("Tax Summary")) {

                showOwnerTaxSummary(root);

            } else if (item.equals("Interviews")) {

                showOwnerInterviews(root);

            } else if (item.equals("Payments")) {

                showOwnerPayments(root);

            } else if (item.equals("Receipts")) {

                showOwnerReceipts(root);

            } else if (item.equals("Backup Management")) {

                showBackupManagement(root);

            } else if (item.equals("Delete Management")) {

                showDeleteManagement(root);
            }
        });

        sidebar.getChildren().add(button);
    }

    // ================= REFRESH DASHBOARD =================

    Button refreshButton = new Button("REFRESH DASHBOARD");

    refreshButton.setMaxWidth(Double.MAX_VALUE);

    refreshButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101F3D;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12px;"
    );

    refreshButton.setOnAction(event -> {
        showOwnerOverview(root);
    });

    sidebar.getChildren().add(refreshButton);

    // ================= LOGOUT =================

    Button logout = new Button("LOGOUT");

    logout.setMaxWidth(Double.MAX_VALUE);

    logout.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101F3D;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12px;"
    );

    logout.setOnAction(event -> {

        currentUserId = -1;

        showWelcomePage();
    });

    sidebar.getChildren().add(logout);

    // ================= SET SIDEBAR =================

   ScrollPane sidebarScroll = new ScrollPane(sidebar);

sidebarScroll.setFitToWidth(true);
sidebarScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
sidebarScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

sidebarScroll.setPrefWidth(250);

sidebarScroll.setStyle(
    "-fx-background: #101F3D;" +
    "-fx-background-color: #101F3D;"
);

root.setLeft(sidebarScroll);

    // ================= DEFAULT PAGE =================

    showOwnerOverview(root);

    // ================= SCENE =================

    Scene scene = new Scene(root, 1150, 720);

    primaryStage.setScene(scene);
    primaryStage.setTitle("Admin Dashboard");
    primaryStage.centerOnScreen();
}


private void showOwnerOverview(BorderPane root) {

    Label title = new Label("ADMIN DASHBOARD");

    title.setStyle(
        "-fx-font-size: 30px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    Label welcome = new Label(
        "Welcome to Your Tax Management System"
    );

    welcome.setStyle(
        "-fx-font-size: 19px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #D4AF37;"
    );

    Label description = new Label(
        "Monitor your tax management operations, " +
        "manage customers and oversee system activities."
    );

    description.setWrapText(true);

    description.setStyle(
        "-fx-font-size: 14px;" +
        "-fx-text-fill: #64748B;"
    );

    VBox introduction = new VBox(
        12, title, welcome, description
    );

    introduction.setPadding(new Insets(25));

    introduction.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 12;"
    );

    Label customersValue = new Label("0");
    Label staffValue = new Label("0");
    Label activeValue = new Label("0");
    Label usersValue = new Label("0");

    String sql =
        "SELECT " +
        "COUNT(*) FILTER (WHERE role = 'CUSTOMER') AS total_customers, " +
        "COUNT(*) FILTER (WHERE role = 'STAFF') AS total_staff, " +
        "COUNT(*) FILTER (WHERE account_status = 'ACTIVE') AS active_users, " +
        "COUNT(*) AS total_users " +
        "FROM users";

    try (Connection con = DBConnection.getConnection()) {

        if (con == null) {
            throw new SQLException("Database connection failed.");
        }

        try (
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            if (rs.next()) {

                customersValue.setText(
                    String.valueOf(rs.getInt("total_customers"))
                );

                staffValue.setText(
                    String.valueOf(rs.getInt("total_staff"))
                );

                activeValue.setText(
                    String.valueOf(rs.getInt("active_users"))
                );

                usersValue.setText(
                    String.valueOf(rs.getInt("total_users"))
                );
            }
        }

    } catch (SQLException e) {

        e.printStackTrace();

        customersValue.setText("Error");
        staffValue.setText("Error");
        activeValue.setText("Error");
        usersValue.setText("Error");
    }

    HBox statistics = new HBox(18);

    statistics.getChildren().addAll(

        createOwnerStatCard(
            "TOTAL CUSTOMERS",
            customersValue,
            "Registered customer accounts"
        ),

        createOwnerStatCard(
            "STAFF MEMBERS",
            staffValue,
            "System staff accounts"
        ),

        createOwnerStatCard(
            "ACTIVE ACCOUNTS",
            activeValue,
            "Currently active users"
        ),

        createOwnerStatCard(
            "TOTAL USERS",
            usersValue,
            "All registered user accounts"
        )
    );

    Label managementTitle = new Label(
        "SYSTEM MANAGEMENT OVERVIEW"
    );

    managementTitle.setStyle(
        "-fx-font-size: 20px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    VBox management = new VBox(15);

    management.getChildren().addAll(

        createOwnerModuleCard(
            "CUSTOMER MANAGEMENT",
            "Register, view and manage customer accounts."
        ),

        createOwnerModuleCard(
            "DOCUMENT MANAGEMENT",
            "Review and manage customer tax documents."
        ),

        createOwnerModuleCard(
            "FINANCIAL INFORMATION",
            "Manage financial information and records."
        ),

        createOwnerModuleCard(
            "TAX SUMMARIES",
            "Monitor tax summaries and tax information."
        ),

        createOwnerModuleCard(
            "INTERVIEWS",
            "Manage customer interviews and appointments."
        ),

        createOwnerModuleCard(
            "PAYMENTS AND RECEIPTS",
            "Monitor payments and manage receipts."
        )
    );

    VBox content = new VBox(
        22,
        introduction,
        statistics,
        managementTitle,
        management
    );

    content.setPadding(new Insets(25));
    content.setStyle("-fx-background-color: #F1F5F9;");

    ScrollPane scrollPane = new ScrollPane(content);

    scrollPane.setFitToWidth(true);

    scrollPane.setStyle(
        "-fx-background: #F1F5F9;" +
        "-fx-background-color: #F1F5F9;"
    );

    root.setCenter(scrollPane);
}


// ================= ADMIN STATISTICS CARD =================

private VBox createOwnerStatCard(
        String title,
        Label value,
        String description) {

    Label cardTitle = new Label(title);

    cardTitle.setStyle(
        "-fx-font-size: 13px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #64748B;"
    );

    value.setStyle(
        "-fx-font-size: 30px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #D4AF37;"
    );

    Label cardDescription = new Label(description);

    cardDescription.setWrapText(true);

    cardDescription.setStyle(
        "-fx-font-size: 12px;" +
        "-fx-text-fill: #64748B;"
    );

    VBox card = new VBox(
        12, cardTitle, value, cardDescription
    );

    card.setPadding(new Insets(18));
    card.setPrefWidth(210);
    card.setMinHeight(145);

    card.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 12;" +
        "-fx-border-color: #E2E8F0;" +
        "-fx-border-radius: 12;"
    );

    HBox.setHgrow(card, Priority.ALWAYS);

    return card;
}


// ================= ADMIN MANAGEMENT MODULE CARD =================

private VBox createOwnerModuleCard(
        String title,
        String description) {

    Label heading = new Label(title);

    heading.setStyle(
        "-fx-font-size: 16px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #D4AF37;"
    );

    Label details = new Label(description);

    details.setWrapText(true);

    details.setStyle(
        "-fx-font-size: 13px;" +
        "-fx-text-fill: #475569;"
    );

    VBox card = new VBox(8, heading, details);

    card.setPadding(new Insets(18));

    card.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 10;" +
        "-fx-border-color: #E2E8F0;" +
        "-fx-border-radius: 10;"
    );

    return card;
}


// ================= ADMIN CUSTOMER AND STAFF MANAGEMENT =================


private void showOwnerClients(BorderPane root) {

    Label heading = new Label("CUSTOMER AND STAFF MANAGEMENT");

    heading.setStyle(
        "-fx-font-size: 25px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    // ================= CUSTOMER TABLE =================

    TableView<String[]> clientTable = new TableView<>();

    TableColumn<String[], String> clientIdCol =
        new TableColumn<>("Customer ID");
    clientIdCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[0])
    );

    TableColumn<String[], String> clientNameCol =
        new TableColumn<>("Full Name");
    clientNameCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[1])
    );

    TableColumn<String[], String> clientEmailCol =
        new TableColumn<>("Email");
    clientEmailCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[2])
    );

    TableColumn<String[], String> clientPhoneCol =
        new TableColumn<>("Phone");
    clientPhoneCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[3])
    );

    TableColumn<String[], String> clientStatusCol =
        new TableColumn<>("Status");
    clientStatusCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[4])
    );

    clientTable.getColumns().addAll(
        clientIdCol,
        clientNameCol,
        clientEmailCol,
        clientPhoneCol,
        clientStatusCol
    );

    clientTable.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    TextField clientSearch = new TextField();
    clientSearch.setPromptText("Search customer by name...");
    clientSearch.setPrefWidth(250);

    Runnable loadClients = () -> {

        clientTable.getItems().clear();

        String sql =
            "SELECT c.client_id, u.full_name, u.email, " +
            "u.phone, u.account_status " +
            "FROM clients c " +
            "JOIN users u ON c.user_id = u.user_id " +
            "WHERE u.role = 'CUSTOMER' " +
            "AND LOWER(u.full_name) LIKE LOWER(?) " +
            "ORDER BY c.client_id DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(
                    1,
                    "%" + clientSearch.getText().trim() + "%"
                );

                try (ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {

                        clientTable.getItems().add(new String[]{
                            String.valueOf(rs.getLong("client_id")),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("account_status")
                        });
                    }
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();

            new Alert(
                Alert.AlertType.ERROR,
                "Error loading customers: " + ex.getMessage()
            ).showAndWait();
        }
    };

    Button searchClientButton = new Button("SEARCH");
    searchClientButton.setOnAction(e -> loadClients.run());

    Button refreshClientsButton = new Button("REFRESH");

    refreshClientsButton.setOnAction(e -> {
        clientSearch.clear();
        loadClients.run();
    });

    Button viewProfileButton = new Button("VIEW FULL PROFILE");

    viewProfileButton.setOnAction(e -> {

        String[] selected =
            clientTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            new Alert(
                Alert.AlertType.WARNING,
                "Please select a customer first."
            ).showAndWait();
            return;
        }

        long clientId = Long.parseLong(selected[0]);

        showOwnerClientProfile(root, clientId);
    });

    // ================= ACTIVATE / DEACTIVATE CUSTOMER =================

    Button toggleStatusButton =
        new Button("ACTIVATE / DEACTIVATE");

    toggleStatusButton.setStyle(
        "-fx-background-color: #101F3D;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    toggleStatusButton.setOnAction(e -> {

        String[] selected =
            clientTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            new Alert(
                Alert.AlertType.WARNING,
                "Please select a customer first."
            ).showAndWait();
            return;
        }

        String currentStatus = selected[4];

        String newStatus =
            currentStatus.equalsIgnoreCase("ACTIVE")
                ? "INACTIVE"
                : "ACTIVE";

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);

        confirm.setTitle("Change Customer Status");
        confirm.setHeaderText("Change customer account status?");
        confirm.setContentText(
            selected[1] + " will become " + newStatus + "."
        );

        confirm.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                String sql =
                    "UPDATE users SET account_status = ? " +
                    "WHERE user_id = (" +
                    "SELECT user_id FROM clients WHERE client_id = ?) " +
                    "AND role = 'CUSTOMER' " +
                    "AND EXISTS (" +
                    "SELECT 1 FROM users WHERE user_id = ? " +
                    "AND role = 'ADMIN')";

                try (Connection con = DBConnection.getConnection()) {

                    if (con == null) {
                        throw new SQLException(
                            "Database connection failed."
                        );
                    }

                    try (PreparedStatement pst =
                             con.prepareStatement(sql)) {

                        pst.setString(1, newStatus);
                        pst.setLong(2, Long.parseLong(selected[0]));
                        pst.setLong(3, currentUserId);

                        int updated = pst.executeUpdate();

                        if (updated > 0) {

                            new Alert(
                                Alert.AlertType.INFORMATION,
                                selected[1] +
                                " account is now " + newStatus + "."
                            ).showAndWait();

                            loadClients.run();

                        } else {

                            new Alert(
                                Alert.AlertType.WARNING,
                                "Status update failed. Only ADMIN can do this."
                            ).showAndWait();
                        }
                    }

                } catch (SQLException ex) {
                    ex.printStackTrace();

                    new Alert(
                        Alert.AlertType.ERROR,
                        "Status update error: " + ex.getMessage()
                    ).showAndWait();
                }
            }
        });
    });

    // ================= PERMANENTLY DELETE CUSTOMER =================

    Button deleteCustomerButton =
        new Button("PERMANENTLY DELETE CUSTOMER");

    deleteCustomerButton.setStyle(
        "-fx-background-color: #DC2626;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    deleteCustomerButton.setOnAction(e -> {

        String[] selected =
            clientTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            new Alert(
                Alert.AlertType.WARNING,
                "Please select a customer first."
            ).showAndWait();
            return;
        }

        long clientId = Long.parseLong(selected[0]);
        String customerName = selected[1];

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);

        confirm.setTitle("PERMANENT CUSTOMER DELETION");
        confirm.setHeaderText("Are you absolutely sure?");
        confirm.setContentText(
            "Customer: " + customerName +
            "\n\nThis will permanently delete:" +
            "\n• Customer account" +
            "\n• Financial information" +
            "\n• Uploaded document records" +
            "\n• Tax summaries" +
            "\n• Interviews" +
            "\n• Payments" +
            "\n• Receipts" +
            "\n• Taxpayer classifications" +
            "\n\nThis action CANNOT be undone."
        );

        confirm.showAndWait().ifPresent(response -> {

            if (response != ButtonType.OK) {
                return;
            }

            java.util.List<String> documentPaths =
                new java.util.ArrayList<>();

            boolean deleted = false;

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    throw new SQLException(
                        "Database connection failed."
                    );
                }

                con.setAutoCommit(false);

                try {

                    // VERIFY ADMIN AND LOCK CUSTOMER

                    String verifySql =
                        "SELECT c.user_id " +
                        "FROM clients c " +
                        "JOIN users u ON c.user_id = u.user_id " +
                        "WHERE c.client_id = ? " +
                        "AND u.role = 'CUSTOMER' " +
                        "AND EXISTS (" +
                        "SELECT 1 FROM users " +
                        "WHERE user_id = ? AND role = 'ADMIN') " +
                        "FOR UPDATE OF c, u";

                    long customerUserId;

                    try (PreparedStatement pst =
                             con.prepareStatement(verifySql)) {

                        pst.setLong(1, clientId);
                        pst.setLong(2, currentUserId);

                        try (ResultSet rs = pst.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                    "Customer not found or ADMIN permission denied."
                                );
                            }

                            customerUserId = rs.getLong("user_id");
                        }
                    }

                    // SAVE DOCUMENT FILE PATHS BEFORE DELETION

                    String fileSql =
                        "SELECT file_path FROM documents " +
                        "WHERE client_id = ? AND file_path IS NOT NULL";

                    try (PreparedStatement pst =
                             con.prepareStatement(fileSql)) {

                        pst.setLong(1, clientId);

                        try (ResultSet rs = pst.executeQuery()) {

                            while (rs.next()) {

                                String path = rs.getString("file_path");

                                if (path != null && !path.trim().isEmpty()) {
                                    documentPaths.add(path);
                                }
                            }
                        }
                    }

                    // 1. DELETE RECEIPTS

                    String deleteReceipts =
                        "DELETE FROM receipts " +
                        "WHERE payment_id IN (" +
                        "SELECT payment_id FROM payments " +
                        "WHERE client_id = ?)";

                    try (PreparedStatement pst =
                             con.prepareStatement(deleteReceipts)) {

                        pst.setLong(1, clientId);
                        pst.executeUpdate();
                    }

                    // 2. DELETE PAYMENTS

                    String deletePayments =
                        "DELETE FROM payments WHERE client_id = ?";

                    try (PreparedStatement pst =
                             con.prepareStatement(deletePayments)) {

                        pst.setLong(1, clientId);
                        pst.executeUpdate();
                    }

                    // 3. DELETE DOCUMENT RECORDS

                    String deleteDocuments =
                        "DELETE FROM documents WHERE client_id = ?";

                    try (PreparedStatement pst =
                             con.prepareStatement(deleteDocuments)) {

                        pst.setLong(1, clientId);
                        pst.executeUpdate();
                    }

                    // 4. DELETE FINANCIAL INFORMATION

                    String deleteFinancial =
                        "DELETE FROM financial_information WHERE client_id = ?";

                    try (PreparedStatement pst =
                             con.prepareStatement(deleteFinancial)) {

                        pst.setLong(1, clientId);
                        pst.executeUpdate();
                    }

                    // 5. DELETE INTERVIEWS

                    String deleteInterviews =
                        "DELETE FROM interviews WHERE client_id = ?";

                    try (PreparedStatement pst =
                             con.prepareStatement(deleteInterviews)) {

                        pst.setLong(1, clientId);
                        pst.executeUpdate();
                    }

                    // 6. DELETE TAX SUMMARIES

                    String deleteSummaries =
                        "DELETE FROM tax_summaries WHERE client_id = ?";

                    try (PreparedStatement pst =
                             con.prepareStatement(deleteSummaries)) {

                        pst.setLong(1, clientId);
                        pst.executeUpdate();
                    }

                    // 7. DELETE TAXPAYER CLASSIFICATIONS

                    String deleteClassifications =
                        "DELETE FROM taxpayer_classifications " +
                        "WHERE client_id = ?";

                    try (PreparedStatement pst =
                             con.prepareStatement(deleteClassifications)) {

                        pst.setLong(1, clientId);
                        pst.executeUpdate();
                    }

                    // 8. DELETE CUSTOMER PROFILE

                    String deleteClient =
                        "DELETE FROM clients WHERE client_id = ?";

                    try (PreparedStatement pst =
                             con.prepareStatement(deleteClient)) {

                        pst.setLong(1, clientId);

                        if (pst.executeUpdate() != 1) {
                            throw new SQLException(
                                "Could not delete customer profile."
                            );
                        }
                    }

                    // 9. DELETE CUSTOMER USER ACCOUNT

                    String deleteUser =
                        "DELETE FROM users " +
                        "WHERE user_id = ? " +
                        "AND role = 'CUSTOMER' " +
                        "AND EXISTS (" +
                        "SELECT 1 FROM users " +
                        "WHERE user_id = ? AND role = 'ADMIN')";

                    try (PreparedStatement pst =
                             con.prepareStatement(deleteUser)) {

                        pst.setLong(1, customerUserId);
                        pst.setLong(2, currentUserId);

                        if (pst.executeUpdate() != 1) {
                            throw new SQLException(
                                "Could not delete customer account. ADMIN permission required."
                            );
                        }
                    }

                    // COMMIT ALL DATABASE DELETIONS

                    con.commit();
                    deleted = true;

                } catch (Exception ex) {

                    con.rollback();
                    throw ex;

                } finally {

                    con.setAutoCommit(true);
                }

            } catch (Exception ex) {

                ex.printStackTrace();

                new Alert(
                    Alert.AlertType.ERROR,
                    "Customer deletion failed:\n" + ex.getMessage() +
                    "\n\nNo partial database deletion was committed."
                ).showAndWait();

                return;
            }

            // DELETE PHYSICAL FILES ONLY IF NO OTHER RECORD USES THEM

            if (deleted) {

                int filesDeleted = 0;

                for (String path : documentPaths) {

                    try (Connection fileCon =
                             DBConnection.getConnection()) {

                        String checkSql =
                            "SELECT COUNT(*) FROM documents WHERE file_path = ?";

                        boolean fileStillUsed = false;

                        try (PreparedStatement pst =
                                 fileCon.prepareStatement(checkSql)) {

                            pst.setString(1, path);

                            try (ResultSet rs = pst.executeQuery()) {

                                if (rs.next()) {
                                    fileStillUsed = rs.getLong(1) > 0;
                                }
                            }
                        }

                        if (!fileStillUsed) {

                            java.nio.file.Path file =
                                java.nio.file.Paths.get(path);

                            if (java.nio.file.Files.deleteIfExists(file)) {
                                filesDeleted++;
                            }
                        }

                    } catch (Exception fileEx) {

                        System.err.println(
                            "Could not delete document file: " +
                            path + " - " + fileEx.getMessage()
                        );
                    }
                }

                loadClients.run();
              

                new Alert(
                    Alert.AlertType.INFORMATION,
                    "Customer permanently deleted successfully." +
                    "\n\nCustomer: " + customerName +
                    "\nDocument files deleted: " + filesDeleted +
                    "\n\nAll related database records were deleted."
                ).showAndWait();
            }
        });
    });

    HBox clientSearchBar = new HBox(
        10,
        clientSearch,
        searchClientButton,
        refreshClientsButton
    );

Button promoteButton = new Button("PROMOTE TO STAFF");

promoteButton.setStyle(
    "-fx-background-color: #D4AF37;" +
    "-fx-text-fill: #101F3D;" +
    "-fx-font-weight: bold;"
);

promoteButton.setOnAction(e -> {

    String[] selected =
        clientTable.getSelectionModel().getSelectedItem();

    if (selected == null) {
        new Alert(
            Alert.AlertType.WARNING,
            "Please select a customer first."
        ).showAndWait();
        return;
    }

    long clientId = Long.parseLong(selected[0]);

    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);

    confirm.setTitle("Promote Customer");
    confirm.setHeaderText("Promote this customer to STAFF?");
    confirm.setContentText(
        "Name: " + selected[1] +
        "\nThis user will become a staff member."
    );

    confirm.showAndWait().ifPresent(response -> {

        if (response == ButtonType.OK) {

            String sql =
                "UPDATE users SET role = 'STAFF' " +
                "WHERE user_id = (" +
                "SELECT user_id FROM clients WHERE client_id = ?) " +
                "AND role = 'CUSTOMER' " +
                "AND EXISTS (" +
                "SELECT 1 FROM users " +
                "WHERE user_id = ? AND role = 'ADMIN')";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    throw new SQLException("Database connection failed.");
                }

                try (PreparedStatement pst = con.prepareStatement(sql)) {

                    pst.setLong(1, clientId);
                    pst.setLong(2, currentUserId);

                    int updated = pst.executeUpdate();

                    if (updated > 0) {
                        new Alert(
                            Alert.AlertType.INFORMATION,
                            selected[1] + " is now a STAFF member."
                        ).showAndWait();

                        loadClients.run();

                    } else {
                        new Alert(
                            Alert.AlertType.WARNING,
                            "Promotion failed. Only ADMIN can promote customers."
                        ).showAndWait();
                    }
                }

            } catch (SQLException ex) {
                ex.printStackTrace();

                new Alert(
                    Alert.AlertType.ERROR,
                    "Promotion error: " + ex.getMessage()
                ).showAndWait();
            }
        }
    });
});

    HBox clientActionBar = new HBox(
        10,
        viewProfileButton,
        promoteButton,
        toggleStatusButton,
        deleteCustomerButton
    );

    VBox clientContent = new VBox(
        15,
        clientSearchBar,
        clientTable,
        clientActionBar
    );

    clientContent.setPadding(new Insets(20));

    // ================= STAFF TABLE =================

    TableView<String[]> staffTable = new TableView<>();

    TableColumn<String[], String> staffIdCol =
        new TableColumn<>("User ID");
    staffIdCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[0])
    );

    TableColumn<String[], String> staffNameCol =
        new TableColumn<>("Full Name");
    staffNameCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[1])
    );

    TableColumn<String[], String> staffEmailCol =
        new TableColumn<>("Email");
    staffEmailCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[2])
    );

    TableColumn<String[], String> staffPhoneCol =
        new TableColumn<>("Phone");
    staffPhoneCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[3])
    );

    TableColumn<String[], String> staffStatusCol =
        new TableColumn<>("Status");
    staffStatusCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[4])
    );

    staffTable.getColumns().addAll(
        staffIdCol,
        staffNameCol,
        staffEmailCol,
        staffPhoneCol,
        staffStatusCol
    );

    staffTable.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    TextField staffSearch = new TextField();
    staffSearch.setPromptText("Search staff by name...");
    staffSearch.setPrefWidth(250);

    Runnable loadStaff = () -> {

        staffTable.getItems().clear();

        String sql =
            "SELECT user_id, full_name, email, phone, account_status " +
            "FROM users " +
            "WHERE role = 'STAFF' " +
            "AND LOWER(full_name) LIKE LOWER(?) " +
            "ORDER BY user_id DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(
                    1,
                    "%" + staffSearch.getText().trim() + "%"
                );

                try (ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {

                        staffTable.getItems().add(new String[]{
                            String.valueOf(rs.getLong("user_id")),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("account_status")
                        });
                    }
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();

            new Alert(
                Alert.AlertType.ERROR,
                "Error loading staff: " + ex.getMessage()
            ).showAndWait();
        }
    };

    Button searchStaffButton = new Button("SEARCH");
    searchStaffButton.setOnAction(e -> loadStaff.run());

    Button refreshStaffButton = new Button("REFRESH");

    refreshStaffButton.setOnAction(e -> {
        staffSearch.clear();
        loadStaff.run();
    });

    // ================= REMOVE STAFF ROLE =================

    Button demoteButton = new Button("REMOVE STAFF ROLE");

    demoteButton.setStyle(
        "-fx-background-color: #DC2626;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    demoteButton.setOnAction(e -> {

        String[] selected =
            staffTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            new Alert(
                Alert.AlertType.WARNING,
                "Please select a staff member first."
            ).showAndWait();
            return;
        }

        long userId = Long.parseLong(selected[0]);

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);

        confirm.setTitle("Remove Staff Role");
        confirm.setHeaderText("Remove STAFF privileges?");
        confirm.setContentText(
            selected[1] + " will become a CUSTOMER again."
        );

        confirm.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                String sql =
                    "UPDATE users SET role = 'CUSTOMER' " +
                    "WHERE user_id = ? AND role = 'STAFF' " +
                    "AND EXISTS (" +
                    "SELECT 1 FROM users " +
                    "WHERE user_id = ? AND role = 'ADMIN')";

                try (Connection con = DBConnection.getConnection()) {

                    if (con == null) {
                        throw new SQLException(
                            "Database connection failed."
                        );
                    }

                    try (PreparedStatement pst =
                             con.prepareStatement(sql)) {

                        pst.setLong(1, userId);
                        pst.setLong(2, currentUserId);

                        int updated = pst.executeUpdate();

                        if (updated > 0) {

                            new Alert(
                                Alert.AlertType.INFORMATION,
                                selected[1] + " is now a CUSTOMER."
                            ).showAndWait();

                            loadStaff.run();
                            loadClients.run();

                        } else {

                            new Alert(
                                Alert.AlertType.WARNING,
                                "Action failed. Only ADMIN can remove staff privileges."
                            ).showAndWait();
                        }
                    }

                } catch (SQLException ex) {
                    ex.printStackTrace();

                    new Alert(
                        Alert.AlertType.ERROR,
                        "Staff role update error: " + ex.getMessage()
                    ).showAndWait();
                }
            }
        });
    });

    HBox staffSearchBar = new HBox(
        10,
        staffSearch,
        searchStaffButton,
        refreshStaffButton
    );

    HBox staffActionBar = new HBox(
        10,
        demoteButton
    );

    VBox staffContent = new VBox(
        15,
        staffSearchBar,
        staffTable,
        staffActionBar
    );

    staffContent.setPadding(new Insets(20));

    // ================= TABS =================

    Tab customersTab = new Tab("CUSTOMERS", clientContent);
    customersTab.setClosable(false);

    Tab staffTab = new Tab("STAFF MEMBERS", staffContent);
    staffTab.setClosable(false);

    TabPane tabPane = new TabPane(
        customersTab,
        staffTab
    );

    VBox mainContent = new VBox(
        15,
        heading,
        tabPane
    );

    mainContent.setPadding(new Insets(25));
    mainContent.setStyle("-fx-background-color: #F4F6F9;");

    root.setCenter(mainContent);

    loadClients.run();
    loadStaff.run();
}

// ================= STAFF CUSTOMER MANAGEMENT =================

private void showAdminClients(BorderPane root) {

    Label heading = new Label("CUSTOMER MANAGEMENT");

    heading.setStyle(
        "-fx-font-size: 25px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    TableView<String[]> clientTable = new TableView<>();

    TableColumn<String[], String> idCol =
        new TableColumn<>("Customer ID");
    idCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[0])
    );

    TableColumn<String[], String> nameCol =
        new TableColumn<>("Full Name");
    nameCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[1])
    );

    TableColumn<String[], String> emailCol =
        new TableColumn<>("Email");
    emailCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[2])
    );

    TableColumn<String[], String> phoneCol =
        new TableColumn<>("Phone");
    phoneCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[3])
    );

    TableColumn<String[], String> statusCol =
        new TableColumn<>("Status");
    statusCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[4])
    );

    clientTable.getColumns().addAll(
        idCol,
        nameCol,
        emailCol,
        phoneCol,
        statusCol
    );

    clientTable.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    TextField searchField = new TextField();
    searchField.setPromptText("Search customer by name...");
    searchField.setPrefWidth(250);

    Runnable loadClients = () -> {

        clientTable.getItems().clear();

        String sql =
            "SELECT c.client_id, u.full_name, u.email, " +
            "u.phone, u.account_status " +
            "FROM clients c " +
            "JOIN users u ON c.user_id = u.user_id " +
            "WHERE u.role = 'CUSTOMER' " +
            "AND LOWER(u.full_name) LIKE LOWER(?) " +
            "ORDER BY c.client_id DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(
                    1,
                    "%" + searchField.getText().trim() + "%"
                );

                try (ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {

                        clientTable.getItems().add(new String[]{
                            String.valueOf(rs.getLong("client_id")),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("account_status")
                        });
                    }
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();

            new Alert(
                Alert.AlertType.ERROR,
                "Error loading customers: " + ex.getMessage()
            ).showAndWait();
        }
    };

    Button searchButton = new Button("SEARCH");

    searchButton.setOnAction(e -> loadClients.run());

    Button refreshButton = new Button("REFRESH");

    refreshButton.setOnAction(e -> {
        searchField.clear();
        loadClients.run();
    });

    Button viewProfileButton = new Button("VIEW FULL PROFILE");

    viewProfileButton.setOnAction(e -> {

        String[] selected =
            clientTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            new Alert(
                Alert.AlertType.WARNING,
                "Please select a customer first."
            ).showAndWait();
            return;
        }

        long clientId = Long.parseLong(selected[0]);

        showOwnerClientProfile(root, clientId);
    });

    // ================= RESET CUSTOMER PASSWORD =================

    Button resetPasswordButton =
        new Button("RESET CUSTOMER PASSWORD");

    resetPasswordButton.setOnAction(e -> {

        String[] selected =
            clientTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            new Alert(
                Alert.AlertType.WARNING,
                "Please select a customer first."
            ).showAndWait();
            return;
        }

        Dialog<String[]> dialog = new Dialog<>();

        dialog.setTitle("Reset Customer Password");

        dialog.setHeaderText(
            "Reset password for " + selected[1]
        );

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Enter new password");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm new password");

        VBox dialogContent = new VBox(
            12,
            new Label("New Password:"),
            newPasswordField,
            new Label("Confirm Password:"),
            confirmPasswordField
        );

        dialogContent.setPadding(new Insets(15));

        dialog.getDialogPane().setContent(dialogContent);

        ButtonType resetButtonType = new ButtonType(
            "RESET PASSWORD",
            ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
            resetButtonType,
            ButtonType.CANCEL
        );

        dialog.setResultConverter(button -> {

            if (button == resetButtonType) {

                return new String[]{
                    newPasswordField.getText(),
                    confirmPasswordField.getText()
                };
            }

            return null;
        });

        java.util.Optional<String[]> result = dialog.showAndWait();

        if (!result.isPresent()) {
            return;
        }

        String newPassword = result.get()[0];
        String confirmPassword = result.get()[1];

        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            new Alert(
                Alert.AlertType.WARNING,
                "Please fill in both password fields."
            ).showAndWait();
            return;
        }

        if (newPassword.length() < 8) {
            new Alert(
                Alert.AlertType.WARNING,
                "Password must contain at least 8 characters."
            ).showAndWait();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            new Alert(
                Alert.AlertType.ERROR,
                "Passwords do not match."
            ).showAndWait();
            return;
        }

        String updateSQL =
            "UPDATE users SET password_hash = ? " +
            "WHERE user_id = (" +
            "SELECT user_id FROM clients WHERE client_id = ?" +
            ") AND role = 'CUSTOMER' " +
            "AND EXISTS (" +
            "SELECT 1 FROM users " +
            "WHERE user_id = ? AND role = 'STAFF')";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            String hashedPassword = hashPassword(newPassword);

            try (PreparedStatement pst =
                     con.prepareStatement(updateSQL)) {

                pst.setString(1, hashedPassword);
                pst.setLong(2, Long.parseLong(selected[0]));
                pst.setLong(3, currentUserId);

                int updated = pst.executeUpdate();

                if (updated > 0) {

                    new Alert(
                        Alert.AlertType.INFORMATION,
                        "Customer password reset successfully."
                    ).showAndWait();

                } else {

                    new Alert(
                        Alert.AlertType.ERROR,
                        "Password reset failed. Check your STAFF account."
                    ).showAndWait();
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();

            new Alert(
                Alert.AlertType.ERROR,
                "Password reset failed: " + ex.getMessage()
            ).showAndWait();
        }
    });

    HBox searchBar = new HBox(
        10,
        searchField,
        searchButton,
        refreshButton
    );

    HBox actionBar = new HBox(
        10,
        viewProfileButton,
        resetPasswordButton
    );

    VBox page = new VBox(
        15,
        heading,
        searchBar,
        clientTable,
        actionBar
    );

    page.setPadding(new Insets(25));
    page.setStyle("-fx-background-color: #F4F6F9;");

    root.setCenter(page);

    loadClients.run();
}


private void showOwnerClientProfile(BorderPane root, long clientId) {

    Label heading = new Label("FULL CUSTOMER PROFILE");
    heading.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    GridPane details = new GridPane();
    details.setHgap(25);
    details.setVgap(15);
    details.setPadding(new Insets(20));

    String sql =
        "SELECT c.client_id, u.user_id, " +
        "u.full_name, u.email, u.phone, u.username, " +
        "u.role, u.account_status, " +
        "c.date_of_birth, c.gender, c.address, " +
        "c.city, c.region, c.tin_number, c.occupation " +
        "FROM clients c " +
        "JOIN users u ON c.user_id = u.user_id " +
        "WHERE c.client_id = ? AND u.role = 'CUSTOMER'";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setLong(1, clientId);

        try (ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {

                String[][] information = {
                    {"Customer ID", rs.getString("client_id")},
                    {"User ID", rs.getString("user_id")},
                    {"Full Name", rs.getString("full_name")},
                    {"Email", rs.getString("email")},
                    {"Phone", rs.getString("phone")},
                    {"Username", rs.getString("username")},
                    {"Role", rs.getString("role")},
                    {"Account Status", rs.getString("account_status")},
                    {"Date of Birth", rs.getString("date_of_birth")},
                    {"Gender", rs.getString("gender")},
                    {"Address", rs.getString("address")},
                    {"City", rs.getString("city")},
                    {"Region", rs.getString("region")},
                    {"TIN Number", rs.getString("tin_number")},
                    {"Occupation", rs.getString("occupation")}
                };

                for (int i = 0; i < information.length; i++) {

                    Label name = new Label(information[i][0] + ":");

                    name.setStyle(
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;" +
                        "-fx-text-fill: #101F3D;"
                    );

                    String value = information[i][1];

                    if (value == null || value.trim().isEmpty()) {
                        value = "Not provided";
                    }

                    Label valueLabel = new Label(value);
                    valueLabel.setWrapText(true);
                    valueLabel.setStyle(
                        "-fx-font-size: 14px;" +
                        "-fx-text-fill: #334155;"
                    );

                    details.add(name, 0, i);
                    details.add(valueLabel, 1, i);
                }

            } else {
                showMessage(
                    "Not Found",
                    "Customer information was not found."
                );
                return;
            }
        }

    } catch (Exception ex) {

        ex.printStackTrace();

        showMessage(
            "Database Error",
            "Could not load customer profile: " + ex.getMessage()
        );
        return;
    }

    Button backButton = new Button("BACK TO CUSTOMERS");

    backButton.setOnAction(e -> showOwnerClients(root));

    Button resetPasswordButton =
        new Button("RESET CUSTOMER PASSWORD");

    resetPasswordButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101F3D;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12px;"
    );

    resetPasswordButton.setOnAction(e ->
        resetClientPassword(clientId)
    );

    HBox actionButtons = new HBox(
        15,
        backButton,
        resetPasswordButton
    );

    VBox content = new VBox(
        20,
        heading,
        details,
        actionButtons
    );

    content.setPadding(new Insets(30));
    content.setStyle("-fx-background-color: white;");

    ScrollPane scroll = new ScrollPane(content);
    scroll.setFitToWidth(true);

    root.setCenter(scroll);
}

private void resetClientPassword(long clientId) {

    PasswordField passwordField = new PasswordField();
    passwordField.setPromptText("New password");

    PasswordField confirmField = new PasswordField();
    confirmField.setPromptText("Confirm new password");

    VBox form = new VBox(
        12,
        new Label("Enter new customer password:"),
        passwordField,
        new Label("Confirm new password:"),
        confirmField
    );

    form.setPadding(new Insets(15));

    Dialog<ButtonType> dialog = new Dialog<>();
    dialog.setTitle("Reset Customer Password");
    dialog.setHeaderText("Create a new customer password");

    ButtonType resetButton = new ButtonType(
        "RESET PASSWORD",
        ButtonBar.ButtonData.OK_DONE
    );

    dialog.getDialogPane().getButtonTypes().addAll(
        resetButton, ButtonType.CANCEL
    );

    dialog.getDialogPane().setContent(form);

    java.util.Optional<ButtonType> result = dialog.showAndWait();

    if (!result.isPresent() || result.get() != resetButton) {
        return;
    }

    String password = passwordField.getText();
    String confirm = confirmField.getText();

    if (password.isEmpty() || confirm.isEmpty()) {
        showMessage(
            "Password Error",
            "Please fill in both password fields."
        );
        return;
    }

    if (password.length() < 8) {
        showMessage(
            "Password Error",
            "Password must contain at least 8 characters."
        );
        return;
    }

    if (!password.equals(confirm)) {
        showMessage(
            "Password Error",
            "Passwords do not match."
        );
        return;
    }

    // ADMIN AUTHENTICATION

    PasswordField adminPasswordField = new PasswordField();
    adminPasswordField.setPromptText("Admin password");

    Dialog<ButtonType> authDialog = new Dialog<>();
    authDialog.setTitle("Admin Authentication");
    authDialog.setHeaderText(
        "Confirm your administrator password"
    );

    authDialog.getDialogPane().getButtonTypes().addAll(
        ButtonType.OK,
        ButtonType.CANCEL
    );

    authDialog.getDialogPane().setContent(adminPasswordField);

    java.util.Optional<ButtonType> authResult =
        authDialog.showAndWait();

    if (!authResult.isPresent() ||
        authResult.get() != ButtonType.OK) {
        return;
    }

    String adminPassword = adminPasswordField.getText();

    String authSQL =
        "SELECT password_hash FROM users " +
        "WHERE user_id = ? AND role = 'ADMIN'";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(authSQL)) {

        pst.setLong(1, currentUserId);

        try (ResultSet rs = pst.executeQuery()) {

            if (!rs.next() ||
                !verifyPassword(
                    adminPassword,
                    rs.getString("password_hash")
                )) {

                showMessage(
                    "Authentication Failed",
                    "Incorrect administrator password. Reset cancelled."
                );
                return;
            }
        }

    } catch (Exception ex) {
        ex.printStackTrace();
        showMessage(
            "Error",
            "Admin authentication failed."
        );
        return;
    }

    // UPDATE CUSTOMER PASSWORD

    String sql =
        "UPDATE users SET password_hash = ? " +
        "WHERE user_id = (" +
        "SELECT c.user_id FROM clients c " +
        "JOIN users u ON c.user_id = u.user_id " +
        "WHERE c.client_id = ? AND u.role = 'CUSTOMER')";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, hashPassword(password));
        pst.setLong(2, clientId);

        int updated = pst.executeUpdate();

        if (updated > 0) {
            showMessage(
                "Success",
                "Customer password has been reset successfully."
            );
        } else {
            showMessage(
                "Error",
                "Customer account was not found."
            );
        }

    } catch (Exception ex) {
        ex.printStackTrace();
        showMessage(
            "Database Error",
            "Could not reset customer password."
        );
    }
}





private void showOwnerDocuments(BorderPane root) {

    // ================= PAGE HEADING =================

    Label heading = new Label("DOCUMENT MANAGEMENT");
    heading.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    Label description = new Label(
        "Review, approve, reject and permanently delete customer documents."
    );

    description.setStyle(
        "-fx-font-size: 14px;" +
        "-fx-text-fill: #64748B;"
    );

    TextField searchField = new TextField();
    searchField.setPromptText("Search by customer or document name...");
    searchField.setPrefWidth(300);

    TableView<String[]> table = new TableView<>();

    TableColumn<String[], String> idColumn =
        new TableColumn<>("Document ID");
    idColumn.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[0])
    );

    TableColumn<String[], String> clientColumn =
        new TableColumn<>("Customer Name");
    clientColumn.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[1])
    );

    TableColumn<String[], String> nameColumn =
        new TableColumn<>("Document Name");
    nameColumn.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[2])
    );

    TableColumn<String[], String> typeColumn =
        new TableColumn<>("Type");
    typeColumn.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[3])
    );

    TableColumn<String[], String> statusColumn =
        new TableColumn<>("Status");
    statusColumn.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[4])
    );

    TableColumn<String[], String> dateColumn =
        new TableColumn<>("Uploaded At");
    dateColumn.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[5])
    );

    TableColumn<String[], String> commentColumn =
        new TableColumn<>("Admin Comment");
    commentColumn.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(data.getValue()[6])
    );

    table.getColumns().addAll(
        idColumn,
        clientColumn,
        nameColumn,
        typeColumn,
        statusColumn,
        dateColumn,
        commentColumn
    );

    table.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    // ================= LOAD DOCUMENTS =================

    Runnable loadDocuments = () -> {

        table.getItems().clear();

        String sql =
            "SELECT d.document_id, u.full_name, d.document_name, " +
            "d.document_type, d.upload_status, d.uploaded_at, " +
            "d.owner_comment " +
            "FROM documents d " +
            "JOIN clients c ON d.client_id = c.client_id " +
            "JOIN users u ON c.user_id = u.user_id " +
            "WHERE u.role = 'CUSTOMER' AND (" +
            "LOWER(u.full_name) LIKE ? " +
            "OR LOWER(d.document_name) LIKE ?) " +
            "ORDER BY d.uploaded_at DESC";

        try (Connection con = getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                String search = "%" +
                    searchField.getText().trim().toLowerCase() + "%";

                ps.setString(1, search);
                ps.setString(2, search);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        table.getItems().add(new String[]{

                            String.valueOf(rs.getLong("document_id")),
                            rs.getString("full_name"),
                            rs.getString("document_name"),
                            rs.getString("document_type"),
                            rs.getString("upload_status"),
                            String.valueOf(rs.getTimestamp("uploaded_at")),
                            rs.getString("owner_comment") == null
                                ? "No comment"
                                : rs.getString("owner_comment")
                        });
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Database Error", e.getMessage());
        }
    };

    // ================= SEARCH =================

    Button searchButton = new Button("SEARCH");
    searchButton.setOnAction(event -> loadDocuments.run());

    // ================= REFRESH =================

    Button refreshButton = new Button("REFRESH");

    refreshButton.setOnAction(event -> {
        searchField.clear();
        loadDocuments.run();
    });

    // ================= OPEN DOCUMENT =================

    Button openButton = new Button("OPEN DOCUMENT");

    openButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("No Selection",
                "Please select a document first.");
            return;
        }

        String sql =
            "SELECT file_path FROM documents WHERE document_id = ?";

        try (Connection con = getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setLong(1, Long.parseLong(selected[0]));

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        String filePath = rs.getString("file_path");

                        if (filePath == null || filePath.trim().isEmpty()) {
                            showMessage("File Not Found",
                                "No file path is stored for this document.");
                            return;
                        }

                        java.io.File file = new java.io.File(filePath);

                        if (file.exists() &&
                            java.awt.Desktop.isDesktopSupported()) {

                            java.awt.Desktop.getDesktop().open(file);

                        } else {

                            showMessage("File Not Found",
                                "The document file could not be opened.");
                        }

                    } else {

                        showMessage("Not Found",
                            "Document record was not found.");
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Open Error", e.getMessage());
        }
    });

    // ================= APPROVE DOCUMENT =================

    Button approveButton = new Button("APPROVE");

    approveButton.setStyle(
        "-fx-background-color: #15803D;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    approveButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("No Selection",
                "Please select a document.");
            return;
        }

        if (!selected[4].equalsIgnoreCase("PENDING")) {
            showMessage("Already Reviewed",
                "Only pending documents can be approved.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Approve Document");
        dialog.setHeaderText("Approve " + selected[2]);
        dialog.setContentText("Enter your comment:");

        java.util.Optional<String> result = dialog.showAndWait();

        if (!result.isPresent()) {
            return;
        }

        String comment = result.get().trim();

        if (comment.isEmpty()) {
            showMessage("Missing Comment",
                "Please enter a comment.");
            return;
        }

        String sql =
            "UPDATE documents SET upload_status = 'APPROVED', " +
            "owner_comment = ?, reviewed_at = CURRENT_TIMESTAMP " +
            "WHERE document_id = ? AND upload_status = 'PENDING'";

        try (Connection con = getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, comment);
                ps.setLong(2, Long.parseLong(selected[0]));

                int updated = ps.executeUpdate();

                if (updated > 0) {
                    showMessage("Success",
                        "Document approved successfully.");
                } else {
                    showMessage("Not Updated",
                        "The document status has changed.");
                }
            }

            loadDocuments.run();

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Approval Error", e.getMessage());
        }
    });

    // ================= REJECT DOCUMENT =================

    Button rejectButton = new Button("REJECT");

    rejectButton.setStyle(
        "-fx-background-color: #DC2626;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    rejectButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("No Selection",
                "Please select a document.");
            return;
        }

        if (!selected[4].equalsIgnoreCase("PENDING")) {
            showMessage("Already Reviewed",
                "Only pending documents can be rejected.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Reject Document");
        dialog.setHeaderText("Reject " + selected[2]);
        dialog.setContentText("Enter rejection reason:");

        dialog.showAndWait().ifPresent(reason -> {

            if (reason.trim().isEmpty()) {
                showMessage("Missing Reason",
                    "Please enter a rejection reason.");
                return;
            }

            String sql =
                "UPDATE documents SET upload_status = 'REJECTED', " +
                "owner_comment = ?, reviewed_at = CURRENT_TIMESTAMP " +
                "WHERE document_id = ? AND upload_status = 'PENDING'";

            try (Connection con = getConnection()) {

                if (con == null) {
                    throw new SQLException("Database connection failed.");
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, reason.trim());
                    ps.setLong(2, Long.parseLong(selected[0]));

                    int updated = ps.executeUpdate();

                    if (updated > 0) {
                        showMessage("Success",
                            "Document rejected successfully.");
                    } else {
                        showMessage("Not Updated",
                            "The document status has changed.");
                    }
                }

                loadDocuments.run();

            } catch (SQLException e) {
                e.printStackTrace();
                showMessage("Rejection Error", e.getMessage());
            }
        });
    });

    // ================= DELETE DOCUMENT =================

    Button deleteButton = new Button("DELETE DOCUMENT");

    deleteButton.setStyle(
        "-fx-background-color: #991B1B;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    deleteButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("No Selection",
                "Please select a document to delete.");
            return;
        }

        // Confirm ADMIN permission
        try (Connection con = getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            String roleSql =
                "SELECT role FROM users WHERE user_id = ?";

            try (PreparedStatement rolePs =
                     con.prepareStatement(roleSql)) {

                rolePs.setLong(1, currentUserId);

                try (ResultSet roleRs = rolePs.executeQuery()) {

                    if (!roleRs.next() ||
                        !"ADMIN".equalsIgnoreCase(roleRs.getString("role"))) {

                        showMessage("Access Denied",
                            "Only ADMIN can permanently delete documents.");
                        return;
                    }
                }
            }

        } catch (SQLException ex) {
            showMessage("Permission Error", ex.getMessage());
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);

        confirm.setTitle("Delete Document");
        confirm.setHeaderText("Permanently delete this document?");
        confirm.setContentText(
            "Customer: " + selected[1] +
            "\nDocument: " + selected[2] +
            "\n\nThe database record and its uploaded file will be deleted."
        );

        confirm.showAndWait().ifPresent(response -> {

            if (response != ButtonType.OK) {
                return;
            }

            String filePath = null;
            boolean fileIsShared = false;

            try (Connection con = getConnection()) {

                if (con == null) {
                    throw new SQLException("Database connection failed.");
                }

                con.setAutoCommit(false);

                try {

                    // Read file path and check whether another record uses it
                    String selectSql =
                        "SELECT file_path FROM documents " +
                        "WHERE document_id = ? FOR UPDATE";

                    try (PreparedStatement ps =
                             con.prepareStatement(selectSql)) {

                        ps.setLong(1, Long.parseLong(selected[0]));

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                    "Document record no longer exists."
                                );
                            }

                            filePath = rs.getString("file_path");
                        }
                    }

                    if (filePath != null && !filePath.trim().isEmpty()) {

                        String sharedSql =
                            "SELECT COUNT(*) FROM documents " +
                            "WHERE file_path = ? AND document_id <> ?";

                        try (PreparedStatement ps =
                                 con.prepareStatement(sharedSql)) {

                            ps.setString(1, filePath);
                            ps.setLong(2, Long.parseLong(selected[0]));

                            try (ResultSet rs = ps.executeQuery()) {
                                if (rs.next()) {
                                    fileIsShared = rs.getLong(1) > 0;
                                }
                            }
                        }
                    }

                    // Delete only if the logged-in user is ADMIN
                    String deleteSql =
                        "DELETE FROM documents " +
                        "WHERE document_id = ? " +
                        "AND EXISTS (" +
                        "SELECT 1 FROM users " +
                        "WHERE user_id = ? AND role = 'ADMIN')";

                    try (PreparedStatement ps =
                             con.prepareStatement(deleteSql)) {

                        ps.setLong(1, Long.parseLong(selected[0]));
                        ps.setLong(2, currentUserId);

                        int deleted = ps.executeUpdate();

                        if (deleted == 0) {
                            throw new SQLException(
                                "Deletion failed. ADMIN permission is required."
                            );
                        }
                    }

                    con.commit();

                } catch (Exception ex) {

                    con.rollback();
                    throw ex;

                } finally {

                    con.setAutoCommit(true);
                }

                // Delete physical file after successful database commit
                boolean fileDeleted = false;

                if (filePath != null && !filePath.trim().isEmpty()
                    && !fileIsShared) {

                    java.nio.file.Path path =
                        java.nio.file.Paths.get(filePath);

                    if (java.nio.file.Files.isRegularFile(path)) {
                        fileDeleted =
                            java.nio.file.Files.deleteIfExists(path);
                    }
                }

                if (fileIsShared) {

                    showMessage("Document Deleted",
                        "Database record deleted. The physical file was kept " +
                        "because another document record uses it.");

                } else if (fileDeleted) {

                    showMessage("Document Deleted",
                        "Document record and uploaded file deleted successfully.");

                } else {

                    showMessage("Document Record Deleted",
                        "Database record deleted. No physical file was found " +
                        "or the file could not be deleted.");
                }

                loadDocuments.run();

            } catch (Exception ex) {

                ex.printStackTrace();

                showMessage("Delete Error",
                    "Could not complete document deletion: " +
                    ex.getMessage());
            }
        });
    });

    // ================= PAGE LAYOUT =================

    HBox searchRow = new HBox(
        10,
        searchField,
        searchButton,
        refreshButton
    );

    HBox actionRow = new HBox(
        12,
        openButton,
        approveButton,
        rejectButton,
        deleteButton
    );

    VBox page = new VBox(
        18,
        heading,
        description,
        searchRow,
        actionRow,
        table
    );

    page.setPadding(new Insets(25));
    page.setStyle("-fx-background-color: #F1F5F9;");

    VBox.setVgrow(table, Priority.ALWAYS);

    root.setCenter(page);

    loadDocuments.run();
}

private void showOwnerTaxSummary(BorderPane root) {

    Label heading = new Label("TAX SUMMARY MANAGEMENT");
    heading.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    TextField searchField = new TextField();
    searchField.setPromptText("Search customer name...");
    searchField.setPrefWidth(250);

    Button searchButton = new Button("SEARCH");
    Button refreshButton = new Button("REFRESH");
    Button newButton = new Button("NEW TAX SUMMARY");
    Button approveButton = new Button("APPROVE");
    Button rejectButton = new Button("REJECT");
    Button deleteButton = new Button("DELETE SUMMARY");

    approveButton.setStyle(
        "-fx-background-color: #15803D;" +
        "-fx-text-fill: white;"
    );

    rejectButton.setStyle(
        "-fx-background-color: #DC2626;" +
        "-fx-text-fill: white;"
    );

    deleteButton.setStyle(
        "-fx-background-color: #991B1B;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    // CHECK WHETHER CURRENT USER IS ADMIN
    boolean isAdmin = false;

    try (Connection conn = getConnection()) {

        if (conn == null) {
            throw new SQLException("Database connection failed.");
        }

        String roleSQL =
            "SELECT role FROM users WHERE user_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(roleSQL)) {

            ps.setLong(1, currentUserId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    isAdmin = "ADMIN".equalsIgnoreCase(
                        rs.getString("role")
                    );
                }
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
        showMessage("Permission Error", e.getMessage());
    }

    deleteButton.setVisible(isAdmin);
    deleteButton.setManaged(isAdmin);

    TableView<String[]> table = new TableView<>();

    String[] titles = {
        "ID",
        "Customer",
        "Year",
        "Total Income",
        "Taxable Income",
        "Tax Amount",
        "Status",
        "Admin Comment",
        "Payment ID",
        "Payment Status"
    };

    for (int i = 0; i < titles.length; i++) {

        final int index = i;

        TableColumn<String[], String> col =
            new TableColumn<>(titles[i]);

        col.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue()[index]
            )
        );

        table.getColumns().add(col);
    }

    table.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    // LOAD TAX SUMMARIES

    Runnable loadSummaries = () -> {

        table.getItems().clear();

        String sql =
            "SELECT ts.summary_id, u.full_name, ts.tax_year, " +
            "ts.total_income, ts.taxable_income, ts.tax_amount, " +
            "ts.tax_status, ts.owner_comment, " +
            "p.payment_id, p.payment_status " +
            "FROM tax_summaries ts " +
            "JOIN clients c ON ts.client_id = c.client_id " +
            "JOIN users u ON c.user_id = u.user_id " +
            "LEFT JOIN LATERAL (" +
            "SELECT payment_id, payment_status " +
            "FROM payments " +
            "WHERE summary_id = ts.summary_id " +
            "ORDER BY payment_id DESC LIMIT 1" +
            ") p ON TRUE " +
            "WHERE u.role = 'CUSTOMER' " +
            "AND LOWER(u.full_name) LIKE ? " +
            "ORDER BY ts.prepared_at DESC";

        try (Connection con = getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(
                    1,
                    "%" + searchField.getText().trim().toLowerCase() + "%"
                );

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        table.getItems().add(new String[] {

                            String.valueOf(rs.getLong("summary_id")),

                            rs.getString("full_name"),

                            String.valueOf(rs.getInt("tax_year")),

                            rs.getString("total_income"),

                            rs.getString("taxable_income"),

                            rs.getString("tax_amount"),

                            rs.getString("tax_status"),

                            rs.getString("owner_comment") == null
                                ? "No comment"
                                : rs.getString("owner_comment"),

                            rs.getString("payment_id") == null
                                ? "Not generated"
                                : rs.getString("payment_id"),

                            rs.getString("payment_status") == null
                                ? "Not created"
                                : rs.getString("payment_status")
                        });
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Load Error", e.getMessage());
        }
    };

    // SEARCH

    searchButton.setOnAction(event ->
        loadSummaries.run()
    );

    searchField.setOnAction(event ->
        loadSummaries.run()
    );

    // REFRESH

    refreshButton.setOnAction(event -> {
        searchField.clear();
        loadSummaries.run();
    });

    // APPROVE TAX SUMMARY

    approveButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Selection", "Select a tax summary first.");
            return;
        }

        if (!"PENDING".equalsIgnoreCase(selected[6])) {
            showMessage(
                "Status",
                "Only pending summaries can be approved."
            );
            return;
        }

        String paymentId = null;

        try (Connection con = getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            con.setAutoCommit(false);

            try {

                String checkSql =
                    "SELECT ts.tax_amount, ts.client_id, ts.tax_status, " +
                    "c.tin_number " +
                    "FROM tax_summaries ts " +
                    "JOIN clients c ON ts.client_id = c.client_id " +
                    "WHERE ts.summary_id = ? FOR UPDATE OF ts";

                java.math.BigDecimal taxAmount;
                long clientId;
                String tinNumber;

                try (PreparedStatement ps =
                    con.prepareStatement(checkSql)) {

                    ps.setLong(1, Long.parseLong(selected[0]));

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                "Tax summary not found."
                            );
                        }

                        if (!"PENDING".equalsIgnoreCase(
                                rs.getString("tax_status"))) {

                            throw new SQLException(
                                "This tax summary is no longer pending."
                            );
                        }

                        taxAmount = rs.getBigDecimal("tax_amount");
                        clientId = rs.getLong("client_id");
                        tinNumber = rs.getString("tin_number");
                    }
                }

                if (taxAmount == null || taxAmount.signum() <= 0) {
                    throw new SQLException(
                        "Tax amount must be greater than zero."
                    );
                }

                String approveSql =
                    "UPDATE tax_summaries " +
                    "SET tax_status = 'APPROVED', " +
                    "approved_at = CURRENT_TIMESTAMP " +
                    "WHERE summary_id = ? AND tax_status = 'PENDING'";

                try (PreparedStatement ps =
                    con.prepareStatement(approveSql)) {

                    ps.setLong(1, Long.parseLong(selected[0]));

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException(
                            "Tax summary approval failed."
                        );
                    }
                }

                String checkPaymentSql =
                    "SELECT payment_id FROM payments " +
                    "WHERE summary_id = ? " +
                    "ORDER BY payment_id DESC LIMIT 1";

                try (PreparedStatement ps =
                    con.prepareStatement(checkPaymentSql)) {

                    ps.setLong(1, Long.parseLong(selected[0]));

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            paymentId = rs.getString("payment_id");
                        }
                    }
                }

                if (paymentId == null || paymentId.isEmpty()) {

                    String insertPaymentSql =
                        "INSERT INTO payments " +
                        "(summary_id, client_id, amount, payment_method, " +
                        "payment_status, tin_number) " +
                        "VALUES (?, ?, ?, NULL, 'PENDING', ?) " +
                        "RETURNING payment_id";

                    try (PreparedStatement ps =
                        con.prepareStatement(insertPaymentSql)) {

                        ps.setLong(1, Long.parseLong(selected[0]));
                        ps.setLong(2, clientId);
                        ps.setBigDecimal(3, taxAmount);

                        if (tinNumber == null) {
                            ps.setNull(4, java.sql.Types.VARCHAR);
                        } else {
                            ps.setString(4, tinNumber);
                        }

                        try (ResultSet rs = ps.executeQuery()) {

                            if (rs.next()) {
                                paymentId = rs.getString("payment_id");
                            } else {
                                throw new SQLException(
                                    "Could not generate Payment ID."
                                );
                            }
                        }
                    }
                }

                con.commit();

                showMessage(
                    "Success",
                    "Tax summary approved successfully!\n" +
                    "Payment ID: " + paymentId +
                    "\nPayment Status: PENDING"
                );

                loadSummaries.run();

            } catch (Exception e) {

                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Approval Error", e.getMessage());
        }
    });

    // REJECT TAX SUMMARY

    rejectButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Selection", "Select a tax summary first.");
            return;
        }

        if (!"PENDING".equalsIgnoreCase(selected[6])) {
            showMessage(
                "Status",
                "Only pending summaries can be rejected."
            );
            return;
        }

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Reject Tax Summary");
        dialog.setHeaderText("Enter rejection reason:");

        dialog.showAndWait().ifPresent(reason -> {

            if (reason.trim().isEmpty()) {
                showMessage(
                    "Missing Reason",
                    "Enter a rejection reason."
                );
                return;
            }

            String sql =
                "UPDATE tax_summaries " +
                "SET tax_status = 'REJECTED', owner_comment = ? " +
                "WHERE summary_id = ? AND tax_status = 'PENDING'";

            try (Connection con = getConnection()) {

                if (con == null) {
                    throw new SQLException("Database connection failed.");
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, reason.trim());
                    ps.setLong(2, Long.parseLong(selected[0]));

                    int updated = ps.executeUpdate();

                    if (updated > 0) {
                        showMessage("Success", "Tax summary rejected.");
                    } else {
                        showMessage(
                            "Not Updated",
                            "The tax summary status has changed."
                        );
                    }
                }

                loadSummaries.run();

            } catch (SQLException e) {
                e.printStackTrace();
                showMessage("Rejection Error", e.getMessage());
            }
        });
    });

    // DELETE TAX SUMMARY - ADMIN ONLY

    deleteButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage(
                "Selection",
                "Select a tax summary to delete."
            );
            return;
        }

        Alert confirmation = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Permanent Deletion");
        confirmation.setHeaderText("Delete this tax summary?");
        confirmation.setContentText(
            "Customer: " + selected[1] +
            "\nTax Year: " + selected[2] +
            "\nTax Amount: " + selected[5] +
            "\n\nRelated payments and receipts will also be deleted." +
            "\nThis action cannot be undone."
        );

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        try (Connection con = getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            boolean oldAutoCommit = con.getAutoCommit();

            try {

                con.setAutoCommit(false);

                // VERIFY ADMIN ROLE

                boolean authorized = false;

                String roleSQL =
                    "SELECT role FROM users WHERE user_id = ?";

                try (PreparedStatement ps =
                    con.prepareStatement(roleSQL)) {

                    ps.setLong(1, currentUserId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            authorized = "ADMIN".equalsIgnoreCase(
                                rs.getString("role")
                            );
                        }
                    }
                }

                if (!authorized) {
                    throw new SQLException(
                        "Access denied. Only ADMIN can delete tax summaries."
                    );
                }

                long summaryId = Long.parseLong(selected[0]);

                // LOCK SUMMARY ROW AND VERIFY IT BELONGS TO A CUSTOMER

                String lockSQL =
                    "SELECT ts.summary_id " +
                    "FROM tax_summaries ts " +
                    "JOIN clients c ON ts.client_id = c.client_id " +
                    "JOIN users u ON c.user_id = u.user_id " +
                    "WHERE ts.summary_id = ? AND u.role = 'CUSTOMER' " +
                    "FOR UPDATE OF ts";

                boolean found = false;

                try (PreparedStatement ps =
                    con.prepareStatement(lockSQL)) {

                    ps.setLong(1, summaryId);

                    try (ResultSet rs = ps.executeQuery()) {
                        found = rs.next();
                    }
                }

                if (!found) {
                    throw new SQLException(
                        "Tax summary not found or customer account is unavailable."
                    );
                }

                // DELETE RECEIPTS FIRST

                String deleteReceiptsSQL =
                    "DELETE FROM receipts " +
                    "WHERE payment_id IN (" +
                    "SELECT payment_id FROM payments WHERE summary_id = ?)";

                try (PreparedStatement ps =
                    con.prepareStatement(deleteReceiptsSQL)) {

                    ps.setLong(1, summaryId);
                    ps.executeUpdate();
                }

                // DELETE RELATED PAYMENTS

                String deletePaymentsSQL =
                    "DELETE FROM payments WHERE summary_id = ?";

                try (PreparedStatement ps =
                    con.prepareStatement(deletePaymentsSQL)) {

                    ps.setLong(1, summaryId);
                    ps.executeUpdate();
                }

                // DELETE TAX SUMMARY WITH ADMIN DATABASE CHECK

                String deleteSummarySQL =
                    "DELETE FROM tax_summaries " +
                    "WHERE summary_id = ? " +
                    "AND EXISTS (" +
                    "SELECT 1 FROM users " +
                    "WHERE user_id = ? AND role = 'ADMIN')";

                int deleted;

                try (PreparedStatement ps =
                    con.prepareStatement(deleteSummarySQL)) {

                    ps.setLong(1, summaryId);
                    ps.setLong(2, currentUserId);

                    deleted = ps.executeUpdate();
                }

                if (deleted != 1) {
                    throw new SQLException(
                        "Tax summary could not be deleted."
                    );
                }

                con.commit();

                showMessage(
                    "Success",
                    "Tax summary and its related payments and receipts " +
                    "were permanently deleted."
                );

                loadSummaries.run();

            } catch (Exception e) {

                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(oldAutoCommit);
            }

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(
                "Deletion Error",
                "Could not delete tax summary: " + e.getMessage()
            );
        }
    });

    // NEW TAX SUMMARY

    newButton.setOnAction(event ->
        showOwnerTaxSummaryForm(root)
    );

    // SEARCH ROW

    HBox searchRow = new HBox(
        10,
        searchField,
        searchButton,
        refreshButton
    );

    searchRow.setAlignment(Pos.CENTER_LEFT);

    // ACTION ROW

    HBox actionRow = new HBox(
        12,
        newButton,
        approveButton,
        rejectButton,
        deleteButton
    );

    actionRow.setAlignment(Pos.CENTER_LEFT);

    VBox page = new VBox(
        18,
        heading,
        searchRow,
        actionRow,
        table
    );

    page.setPadding(new Insets(25));
    page.setStyle("-fx-background-color: #F1F5F9;");

    VBox.setVgrow(table, Priority.ALWAYS);

    root.setCenter(page);

    loadSummaries.run();
}

private void showOwnerTaxSummaryForm(BorderPane root) {

    Label heading = new Label("CREATE TAX SUMMARY");
    heading.setStyle(
        "-fx-font-size: 25px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    ComboBox<String> clientBox = new ComboBox<>();
    clientBox.setPromptText("Select customer");
    clientBox.setPrefWidth(350);

    // LOAD CUSTOMERS

    String clientSql =
        "SELECT c.client_id, u.full_name " +
        "FROM clients c " +
        "JOIN users u ON c.user_id = u.user_id " +
        "WHERE u.role = 'CUSTOMER' " +
        "ORDER BY u.full_name";

    try (Connection con = getConnection()) {

        if (con == null) {
            throw new SQLException("Database connection failed.");
        }

        try (PreparedStatement ps = con.prepareStatement(clientSql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                clientBox.getItems().add(
                    rs.getLong("client_id") + " - " +
                    rs.getString("full_name")
                );
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
        showMessage("Database Error", e.getMessage());
    }

    TextField yearField = new TextField();
    yearField.setPromptText("Tax year");

    TextField totalIncomeField = new TextField();
    totalIncomeField.setPromptText("Total income");

    TextField taxableIncomeField = new TextField();
    taxableIncomeField.setPromptText("Taxable income");

    TextField taxAmountField = new TextField();
    taxAmountField.setPromptText("Tax amount");

    TextArea commentField = new TextArea();
    commentField.setPromptText("Admin comment...");
    commentField.setPrefRowCount(3);

    Button saveButton = new Button("SAVE TAX SUMMARY");

    saveButton.setStyle(
        "-fx-background-color: #101F3D;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    Button backButton = new Button("BACK");

    backButton.setOnAction(event ->
        showOwnerTaxSummary(root)
    );

    // SAVE TAX SUMMARY

    saveButton.setOnAction(event -> {

        try {

            if (clientBox.getValue() == null ||
                yearField.getText().trim().isEmpty() ||
                totalIncomeField.getText().trim().isEmpty() ||
                taxableIncomeField.getText().trim().isEmpty() ||
                taxAmountField.getText().trim().isEmpty()) {

                showMessage(
                    "Missing Information",
                    "Complete all required fields."
                );
                return;
            }

            long clientId = Long.parseLong(
                clientBox.getValue().split(" - ")[0]
            );

            int year = Integer.parseInt(
                yearField.getText().trim()
            );

            java.math.BigDecimal total =
                new java.math.BigDecimal(
                    totalIncomeField.getText().trim()
                );

            java.math.BigDecimal taxable =
                new java.math.BigDecimal(
                    taxableIncomeField.getText().trim()
                );

            java.math.BigDecimal tax =
                new java.math.BigDecimal(
                    taxAmountField.getText().trim()
                );

            if (year < 2000 || year > 2200 ||
                total.signum() < 0 ||
                taxable.signum() < 0 ||
                tax.signum() < 0 ||
                taxable.compareTo(total) > 0) {

                showMessage(
                    "Invalid Information",
                    "Check the tax year and income amounts."
                );
                return;
            }

            String insertSql =
                "INSERT INTO tax_summaries " +
                "(client_id, tax_year, total_income, taxable_income, " +
                "tax_amount, tax_status, owner_comment, prepared_at) " +
                "VALUES (?, ?, ?, ?, ?, 'PENDING', ?, CURRENT_TIMESTAMP)";

            try (Connection con = getConnection()) {

                if (con == null) {
                    throw new SQLException("Database connection failed.");
                }

                try (PreparedStatement ps =
                    con.prepareStatement(insertSql)) {

                    ps.setLong(1, clientId);
                    ps.setInt(2, year);
                    ps.setBigDecimal(3, total);
                    ps.setBigDecimal(4, taxable);
                    ps.setBigDecimal(5, tax);
                    ps.setString(6, commentField.getText().trim());

                    ps.executeUpdate();
                }
            }

            showMessage(
                "Success",
                "Tax summary created successfully."
            );

            showOwnerTaxSummary(root);

        } catch (NumberFormatException e) {

            showMessage(
                "Invalid Input",
                "Enter valid numeric values."
            );

        } catch (SQLException e) {

            e.printStackTrace();
            showMessage("Database Error", e.getMessage());
        }
    });

    // FORM LAYOUT

    VBox form = new VBox(
        12,
        new Label("Select Customer"),
        clientBox,

        new Label("Tax Year"),
        yearField,

        new Label("Total Income"),
        totalIncomeField,

        new Label("Taxable Income"),
        taxableIncomeField,

        new Label("Tax Amount"),
        taxAmountField,

        new Label("Admin Comment"),
        commentField,

        new HBox(12, saveButton, backButton)
    );

    form.setMaxWidth(450);
    form.setPadding(new Insets(25));

    form.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 12;"
    );

    VBox page = new VBox(20, heading, form);
    page.setPadding(new Insets(30));
    page.setStyle("-fx-background-color: #F1F5F9;");

    ScrollPane scroll = new ScrollPane(page);
    scroll.setFitToWidth(true);

    root.setCenter(scroll);
}


private void showClientTaxSummary(BorderPane root) {

    Label heading = new Label("MY TAX SUMMARIES");
    heading.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    Label description = new Label(
        "View your tax information, payment ID and payment status."
    );

    TableView<String[]> table = new TableView<>();

    String[] titles = {
        "Tax Year", "Total Income", "Taxable Income",
        "Tax Amount", "Tax Status", "Admin Comment",
        "Prepared At", "Approved At", "Payment ID",
        "Payment Status"
    };

    for (int i = 0; i < titles.length; i++) {
        final int index = i;

        TableColumn<String[], String> column =
            new TableColumn<>(titles[i]);

        column.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue()[index]
            )
        );

        table.getColumns().add(column);
    }

    table.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    String sql =
        "SELECT ts.tax_year, ts.total_income, " +
        "ts.taxable_income, ts.tax_amount, " +
        "ts.tax_status, ts.owner_comment, " +
        "ts.prepared_at, ts.approved_at, " +
        "p.payment_id, p.payment_status " +
        "FROM tax_summaries ts " +
        "JOIN clients c ON ts.client_id = c.client_id " +
        "LEFT JOIN LATERAL ( " +
        "SELECT payment_id, payment_status FROM payments " +
        "WHERE summary_id = ts.summary_id " +
        "AND client_id = ts.client_id " +
        "ORDER BY payment_id DESC LIMIT 1 " +
        ") p ON TRUE " +
        "WHERE c.user_id = ? " +
        "ORDER BY ts.prepared_at DESC";

    try (Connection con = getConnection()) {

        if (con == null) {
            throw new SQLException("Database connection failed.");
        }

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, currentUserId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String paymentId = rs.getString("payment_id");
                    String paymentStatus = rs.getString("payment_status");

                    table.getItems().add(new String[] {

                        String.valueOf(rs.getInt("tax_year")),
                        rs.getString("total_income"),
                        rs.getString("taxable_income"),
                        rs.getString("tax_amount"),
                        rs.getString("tax_status"),

                        rs.getString("owner_comment") == null
                            ? "No comment"
                            : rs.getString("owner_comment"),

                        String.valueOf(rs.getTimestamp("prepared_at")),

                        rs.getTimestamp("approved_at") == null
                            ? "Not approved"
                            : String.valueOf(rs.getTimestamp("approved_at")),

                        paymentId == null ? "Not generated" : paymentId,

                        paymentStatus == null ? "Not created" : paymentStatus
                    });
                }
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
        showMessage("Tax Summary Error", e.getMessage());
    }

    Button refreshButton = new Button("REFRESH");

    refreshButton.setOnAction(event ->
        showClientTaxSummary(root)
    );

    Label note = new Label(
        "PENDING = Waiting for review | " +
        "APPROVED = Accepted | REJECTED = Requires attention"
    );

    note.setStyle("-fx-text-fill: #64748B;");

    VBox page = new VBox(
        18, heading, description, refreshButton, table, note
    );

    page.setPadding(new Insets(25));
    page.setStyle("-fx-background-color: #F1F5F9;");

    VBox.setVgrow(table, Priority.ALWAYS);

    root.setCenter(page);
}



private void showOwnerFinancialInformation(BorderPane root) {

    Label heading = new Label("CUSTOMER FINANCIAL INFORMATION");
    heading.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    Label subtitle = new Label(
        "View financial information submitted by registered customers."
    );

    TextField searchField = new TextField();
    searchField.setPromptText("Search by customer name or TIN...");
    searchField.setPrefWidth(300);

    Button searchButton = new Button("SEARCH");
    Button refreshButton = new Button("REFRESH");
    Button deleteButton = new Button("DELETE FINANCIAL INFO");

    deleteButton.setStyle(
        "-fx-background-color: #B91C1C;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    // CHECK ADMIN PERMISSION
    boolean isAdmin = false;

    try (Connection conn = DBConnection.getConnection()) {

        if (conn != null) {

            String roleSQL =
                "SELECT role FROM users WHERE user_id = ?";

            try (PreparedStatement ps = conn.prepareStatement(roleSQL)) {

                ps.setLong(1, currentUserId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        isAdmin = "ADMIN".equalsIgnoreCase(
                            rs.getString("role")
                        );
                    }
                }
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
        showMessage("Permission Error", e.getMessage());
    }

    deleteButton.setVisible(isAdmin);
    deleteButton.setManaged(isAdmin);

    TableView<String[]> table = new TableView<>();

    String[] titles = {
        "ID", "Customer Name", "Customer ID", "TIN Number",
        "Tax Year", "Tax Category", "Employment Type",
        "Business Name", "Monthly Income", "Annual Income",
        "Employment Income", "Business Income", "Other Income",
        "Monthly Expenses", "Annual Expenses", "Submitted At"
    };

    for (int i = 0; i < titles.length; i++) {

        final int index = i;

        TableColumn<String[], String> column =
            new TableColumn<>(titles[i]);

        column.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue()[index]
            )
        );

        column.setPrefWidth(145);
        table.getColumns().add(column);
    }

    table.setColumnResizePolicy(
        TableView.UNCONSTRAINED_RESIZE_POLICY
    );

    Runnable loadFinancialInformation = () -> {

        table.getItems().clear();

        String sql =
            "SELECT fi.financial_id, u.full_name, " +
            "fi.client_id, fi.tin_number, fi.tax_year, " +
            "fi.tax_category, fi.employment_type, " +
            "fi.business_name, fi.monthly_income, " +
            "fi.annual_income, fi.employment_income, " +
            "fi.business_income, fi.other_income, " +
            "fi.monthly_expenses, fi.annual_expenses, " +
            "fi.submitted_at " +
            "FROM financial_information fi " +
            "JOIN clients c ON fi.client_id = c.client_id " +
            "JOIN users u ON c.user_id = u.user_id " +
            "WHERE u.role = 'CUSTOMER' AND (" +
            "LOWER(u.full_name) LIKE ? " +
            "OR LOWER(COALESCE(fi.tin_number, '')) LIKE ?) " +
            "ORDER BY fi.submitted_at DESC";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                String search =
                    "%" + searchField.getText().trim().toLowerCase() + "%";

                ps.setString(1, search);
                ps.setString(2, search);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        table.getItems().add(new String[] {
                            rs.getString("financial_id"),
                            rs.getString("full_name"),
                            rs.getString("client_id"),
                            rs.getString("tin_number"),
                            rs.getString("tax_year"),
                            rs.getString("tax_category"),
                            rs.getString("employment_type"),
                            rs.getString("business_name"),
                            rs.getString("monthly_income"),
                            rs.getString("annual_income"),
                            rs.getString("employment_income"),
                            rs.getString("business_income"),
                            rs.getString("other_income"),
                            rs.getString("monthly_expenses"),
                            rs.getString("annual_expenses"),
                            rs.getString("submitted_at")
                        });
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Financial Information Error", e.getMessage());
        }
    };

    // DELETE FINANCIAL INFORMATION
    deleteButton.setOnAction(event -> {

       boolean authorized = false;

try (Connection checkConn = DBConnection.getConnection();
     PreparedStatement checkPS = checkConn.prepareStatement(
         "SELECT role FROM users WHERE user_id = ?")) {

    checkPS.setLong(1, currentUserId);

    try (ResultSet checkRS = checkPS.executeQuery()) {
        if (checkRS.next()) {
            authorized = "ADMIN".equalsIgnoreCase(
                checkRS.getString("role")
            );
        }
    }

} catch (SQLException ex) {
    showMessage("Permission Error", ex.getMessage());
    return;
}

if (!authorized) {
    showMessage(
        "Access Denied",
        "Only ADMIN can permanently delete financial information."
    );
    return;
}

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage(
                "No Selection",
                "Please select financial information to delete."
            );
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Confirm Permanent Deletion");
        confirmation.setHeaderText("Delete Financial Information?");
        confirmation.setContentText(
            "Customer: " + selected[1] +
            "\nTax Year: " + selected[4] +
            "\n\nThis financial information will be permanently deleted."
        );

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        String deleteSQL =
            "DELETE FROM financial_information " +
            "WHERE financial_id = ? " +
            "AND EXISTS (" +
            "SELECT 1 FROM users " +
            "WHERE user_id = ? AND role = 'ADMIN')";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Database connection failed.");
            }

            boolean oldAutoCommit = conn.getAutoCommit();

            try {

                conn.setAutoCommit(false);

                // Verify ADMIN permission again inside the transaction
                String roleSQL =
                    "SELECT role FROM users WHERE user_id = ?";

             

                try (PreparedStatement rolePS =
                        conn.prepareStatement(roleSQL)) {

                    rolePS.setLong(1, currentUserId);

                    try (ResultSet rs = rolePS.executeQuery()) {

                        if (rs.next()) {
                            authorized = "ADMIN".equalsIgnoreCase(
                                rs.getString("role")
                            );
                        }
                    }
                }

                if (!authorized) {
                    conn.rollback();

                    showMessage(
                        "Access Denied",
                        "Only ADMIN can delete financial information."
                    );
                    return;
                }

                try (PreparedStatement deletePS =
                        conn.prepareStatement(deleteSQL)) {

                    deletePS.setLong(1, Long.parseLong(selected[0]));
                    deletePS.setLong(2, currentUserId);

                    int deleted = deletePS.executeUpdate();

                    if (deleted == 1) {

                        conn.commit();

                        showMessage(
                            "Success",
                            "Financial information deleted successfully."
                        );

                        loadFinancialInformation.run();

                    } else {

                        conn.rollback();

                        showMessage(
                            "Deletion Failed",
                            "The record was not found or you do not have permission."
                        );
                    }
                }

            } catch (Exception ex) {

                conn.rollback();
                throw ex;

            } finally {
                conn.setAutoCommit(oldAutoCommit);
            }

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(
                "Deletion Error",
                "Could not delete financial information: " + e.getMessage()
            );
        }
    });

    searchButton.setOnAction(event ->
        loadFinancialInformation.run()
    );

    searchField.setOnAction(event ->
        loadFinancialInformation.run()
    );

    refreshButton.setOnAction(event -> {
        searchField.clear();
        loadFinancialInformation.run();
    });

    HBox searchBar = new HBox(
        10, searchField, searchButton, refreshButton, deleteButton
    );

    searchBar.setAlignment(Pos.CENTER_LEFT);

    VBox page = new VBox(
        18, heading, subtitle, searchBar, table
    );

    page.setPadding(new Insets(25));
    page.setStyle("-fx-background-color: #F1F5F9;");

    VBox.setVgrow(table, Priority.ALWAYS);

    root.setCenter(page);

    loadFinancialInformation.run();
}

private void showOwnerInterviews(BorderPane root) {

    Label heading = new Label("CUSTOMER INTERVIEWS");
    heading.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    Label subtitle = new Label(
        "Schedule, edit, delete and monitor customer interviews."
    );

    TextField searchField = new TextField();
    searchField.setPromptText("Search by customer name or TIN...");
    searchField.setPrefWidth(280);

    Button searchButton = new Button("SEARCH");
    Button addButton = new Button("ADD INTERVIEW");
    Button editButton = new Button("EDIT SELECTED");
    Button deleteButton = new Button("DELETE SELECTED");
    Button refreshButton = new Button("REFRESH");

    addButton.setStyle(
        "-fx-background-color: #101F3D; -fx-text-fill: white;"
    );

    editButton.setStyle(
        "-fx-background-color: #D4A72C; -fx-text-fill: white;"
    );

    deleteButton.setStyle(
        "-fx-background-color: #B91C1C; -fx-text-fill: white;"
    );

    TableView<String[]> table = new TableView<>();

    String[] titles = {
        "Interview ID", "Customer Name", "TIN Number",
        "Interview Date", "Interview Type", "Location",
        "Status", "Admin Notes", "Created At"
    };

    for (int i = 0; i < titles.length; i++) {
        final int index = i;

        TableColumn<String[], String> column =
            new TableColumn<>(titles[i]);

        column.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue()[index]
            )
        );

        column.setPrefWidth(150);
        table.getColumns().add(column);
    }

    table.setColumnResizePolicy(
        TableView.UNCONSTRAINED_RESIZE_POLICY
    );

    Runnable loadInterviews = () -> {

        table.getItems().clear();

        String sql =
            "SELECT i.interview_id, u.full_name, i.tin_number, " +
            "i.interview_date, i.interview_type, " +
            "i.interview_location, i.interview_status, " +
            "i.owner_notes, i.created_at " +
            "FROM interviews i " +
            "JOIN clients c ON i.client_id = c.client_id " +
            "JOIN users u ON c.user_id = u.user_id " +
            "WHERE u.role = 'CUSTOMER' AND (" +
            "LOWER(u.full_name) LIKE ? " +
            "OR LOWER(COALESCE(i.tin_number, '')) LIKE ?) " +
            "ORDER BY i.interview_date DESC";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                String search = "%" +
                    searchField.getText().trim().toLowerCase() + "%";

                ps.setString(1, search);
                ps.setString(2, search);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        table.getItems().add(new String[] {
                            rs.getString("interview_id"),
                            rs.getString("full_name"),
                            rs.getString("tin_number"),
                            String.valueOf(rs.getTimestamp("interview_date")),
                            rs.getString("interview_type"),
                            rs.getString("interview_location"),
                            rs.getString("interview_status"),
                            rs.getString("owner_notes") == null
                                ? ""
                                : rs.getString("owner_notes"),
                            String.valueOf(rs.getTimestamp("created_at"))
                        });
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Interview Error", e.getMessage());
        }
    };

    java.util.function.BiFunction<String, String, String> ask =
        (title, defaultValue) -> {

            TextInputDialog dialog =
                new TextInputDialog(defaultValue);

            dialog.setTitle(title);
            dialog.setHeaderText(title);
            dialog.setContentText("Enter value:");

            return dialog.showAndWait().orElse(null);
        };

    // ADD INTERVIEW

    addButton.setOnAction(event -> {

        String tin = ask.apply("CUSTOMER TIN", "");

        if (tin == null || tin.trim().isEmpty()) return;

        String date = ask.apply(
            "INTERVIEW DATE",
            java.time.LocalDateTime.now()
                .withSecond(0).withNano(0).toString()
        );

        if (date == null) return;

        String type = ask.apply("INTERVIEW TYPE", "TAX CONSULTATION");
        if (type == null || type.trim().isEmpty()) return;

        String location = ask.apply("INTERVIEW LOCATION", "");
        if (location == null || location.trim().isEmpty()) return;

        String status = ask.apply("INTERVIEW STATUS", "SCHEDULED");
        if (status == null || status.trim().isEmpty()) return;

        String notes = ask.apply("ADMIN NOTES", "");
        if (notes == null) return;

        try {

            java.time.LocalDateTime interviewDate =
                java.time.LocalDateTime.parse(date.trim());

            String sql =
                "INSERT INTO interviews " +
                "(client_id, tin_number, interview_date, " +
                "interview_type, interview_location, " +
                "interview_status, owner_notes, created_at) " +
                "SELECT c.client_id, c.tin_number, ?, ?, ?, ?, ?, " +
                "CURRENT_TIMESTAMP FROM clients c " +
                "JOIN users u ON c.user_id = u.user_id " +
                "WHERE c.tin_number = ? AND u.role = 'CUSTOMER'";

            try (Connection conn = DBConnection.getConnection()) {

                if (conn == null) {
                    throw new SQLException("Database connection failed.");
                }

                try (PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setTimestamp(
                        1, java.sql.Timestamp.valueOf(interviewDate)
                    );
                    ps.setString(2, type.trim());
                    ps.setString(3, location.trim());
                    ps.setString(4, status.trim());
                    ps.setString(5, notes.trim());
                    ps.setString(6, tin.trim());

                    int inserted = ps.executeUpdate();

                    if (inserted > 0) {
                        showMessage("Success",
                            "Interview scheduled successfully.");
                        loadInterviews.run();
                    } else {
                        showMessage("Not Found",
                            "No customer found with this TIN number.");
                    }
                }
            }

        } catch (java.time.format.DateTimeParseException e) {
            showMessage("Invalid Date",
                "Use this format: 2026-12-05T10:30");
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Database Error", e.getMessage());
        }
    });

    // EDIT INTERVIEW

    editButton.setOnAction(event -> {

        String[] selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Selection Required",
                "Select an interview first.");
            return;
        }

        String oldDate = selected[3].replace(" ", "T");

        if (oldDate.length() > 16) {
            oldDate = oldDate.substring(0, 16);
        }

        String date = ask.apply("EDIT INTERVIEW DATE", oldDate);
        if (date == null) return;

        String type = ask.apply("EDIT INTERVIEW TYPE", selected[4]);
        if (type == null || type.trim().isEmpty()) return;

        String location = ask.apply("EDIT LOCATION", selected[5]);
        if (location == null || location.trim().isEmpty()) return;

        String status = ask.apply("EDIT STATUS", selected[6]);
        if (status == null || status.trim().isEmpty()) return;

        String notes = ask.apply("EDIT ADMIN NOTES", selected[7]);
        if (notes == null) return;

        try {

            java.time.LocalDateTime interviewDate =
                java.time.LocalDateTime.parse(date.trim());

            String sql =
                "UPDATE interviews SET interview_date = ?, " +
                "interview_type = ?, interview_location = ?, " +
                "interview_status = ?, owner_notes = ? " +
                "WHERE interview_id = ?";

            try (Connection conn = DBConnection.getConnection()) {

                if (conn == null) {
                    throw new SQLException("Database connection failed.");
                }

                try (PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setTimestamp(
                        1, java.sql.Timestamp.valueOf(interviewDate)
                    );
                    ps.setString(2, type.trim());
                    ps.setString(3, location.trim());
                    ps.setString(4, status.trim());
                    ps.setString(5, notes.trim());
                    ps.setLong(6, Long.parseLong(selected[0]));

                    int updated = ps.executeUpdate();

                    if (updated > 0) {
                        showMessage("Success",
                            "Interview updated successfully.");
                        loadInterviews.run();
                    }
                }
            }

        } catch (java.time.format.DateTimeParseException e) {
            showMessage("Invalid Date",
                "Use this format: 2026-12-05T10:30");
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Database Error", e.getMessage());
        }
    });

    // DELETE INTERVIEW

    deleteButton.setOnAction(event -> {

        String[] selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Selection Required",
                "Select an interview first.");
            return;
        }

        javafx.scene.control.Alert confirmation =
            new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.CONFIRMATION
            );

        confirmation.setTitle("Delete Interview");
        confirmation.setHeaderText("Confirm interview deletion");
        confirmation.setContentText(
            "Delete interview ID " + selected[0] + "?"
        );

        if (confirmation.showAndWait().orElse(
                javafx.scene.control.ButtonType.CANCEL)
                != javafx.scene.control.ButtonType.OK) {
            return;
        }

        String sql =
            "DELETE FROM interviews WHERE interview_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setLong(1, Long.parseLong(selected[0]));

                int deleted = ps.executeUpdate();

                if (deleted > 0) {
                    showMessage("Success",
                        "Interview deleted successfully.");
                    loadInterviews.run();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Database Error", e.getMessage());
        }
    });

    searchButton.setOnAction(event -> loadInterviews.run());
    searchField.setOnAction(event -> loadInterviews.run());

    refreshButton.setOnAction(event -> {
        searchField.clear();
        loadInterviews.run();
    });

    HBox searchBar = new HBox(
        10, searchField, searchButton, refreshButton
    );
    searchBar.setAlignment(Pos.CENTER_LEFT);

    HBox actionBar = new HBox(
        10, addButton, editButton, deleteButton
    );
    actionBar.setAlignment(Pos.CENTER_LEFT);

    VBox page = new VBox(
        18, heading, subtitle, searchBar, actionBar, table
    );

    page.setPadding(new Insets(25));
    page.setStyle("-fx-background-color: #F1F5F9;");

    VBox.setVgrow(table, Priority.ALWAYS);

    root.setCenter(page);

    loadInterviews.run();
}



private void showOwnerPayments(BorderPane root) {

    Label heading = new Label("CUSTOMER PAYMENTS");
    heading.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    Label subtitle = new Label(
        "Review, verify and manage payments made by registered customers."
    );

    subtitle.setStyle(
        "-fx-font-size: 14px;" +
        "-fx-text-fill: #64748B;"
    );

    TextField searchField = new TextField();
    searchField.setPromptText("Search by customer name or TIN...");
    searchField.setPrefWidth(300);

    Button searchButton = new Button("SEARCH");
    Button viewButton = new Button("VIEW DETAILS");
    Button approveButton = new Button("APPROVE PAYMENT");
    Button rejectButton = new Button("REJECT PAYMENT");
    Button deleteButton = new Button("DELETE PAYMENT");
    Button refreshButton = new Button("REFRESH");

    approveButton.setStyle(
        "-fx-background-color: #15803D;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    rejectButton.setStyle(
        "-fx-background-color: #B91C1C;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    viewButton.setStyle(
        "-fx-background-color: #101F3D;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    deleteButton.setStyle(
        "-fx-background-color: #B91C1C;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    TableView<String[]> table = new TableView<>();

    String[] titles = {
        "Payment ID", "Customer Name", "TIN Number",
        "Summary ID", "Amount", "Payment Method",
        "Transaction Reference", "Payment Status", "Payment Date"
    };

    for (int i = 0; i < titles.length; i++) {

        final int index = i;

        TableColumn<String[], String> column =
            new TableColumn<>(titles[i]);

        column.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue()[index]
            )
        );

        column.setPrefWidth(160);
        table.getColumns().add(column);
    }

    table.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    Runnable loadPayments = () -> {

        table.getItems().clear();

        String sql =
            "SELECT p.payment_id, u.full_name, p.tin_number, " +
            "p.summary_id, p.amount, p.payment_method, " +
            "p.transaction_reference, p.payment_status, " +
            "p.payment_date " +
            "FROM payments p " +
            "JOIN clients c ON p.client_id = c.client_id " +
            "JOIN users u ON c.user_id = u.user_id " +
            "WHERE u.role = 'CUSTOMER' AND (" +
            "LOWER(u.full_name) LIKE ? " +
            "OR LOWER(COALESCE(p.tin_number, '')) LIKE ?) " +
            "ORDER BY p.payment_date DESC";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                String search = "%" +
                    searchField.getText().trim().toLowerCase() + "%";

                ps.setString(1, search);
                ps.setString(2, search);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        String databaseStatus =
                            rs.getString("payment_status");

                        String displayStatus;

                        if ("COMPLETED".equalsIgnoreCase(databaseStatus)) {
                            displayStatus = "APPROVED";
                        } else if ("FAILED".equalsIgnoreCase(databaseStatus)) {
                            displayStatus = "REJECTED";
                        } else {
                            displayStatus = databaseStatus;
                        }

                        table.getItems().add(new String[] {
                            rs.getString("payment_id"),
                            rs.getString("full_name"),
                            rs.getString("tin_number") == null
                                ? "Not Available"
                                : rs.getString("tin_number"),
                            rs.getString("summary_id"),
                            rs.getString("amount"),
                            rs.getString("payment_method") == null
                                ? "Not Selected"
                                : rs.getString("payment_method"),
                            rs.getString("transaction_reference") == null
                                ? "Not Available"
                                : rs.getString("transaction_reference"),
                            displayStatus,
                            String.valueOf(rs.getTimestamp("payment_date"))
                        });
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Payment Error", e.getMessage());
        }
    };

    // VIEW DETAILS

    viewButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Selection Required",
                "Please select a payment first.");
            return;
        }

        String details =
            "Payment ID: " + selected[0] +
            "\nCustomer Name: " + selected[1] +
            "\nTIN Number: " + selected[2] +
            "\nSummary ID: " + selected[3] +
            "\nAmount: " + selected[4] +
            "\nPayment Method: " + selected[5] +
            "\nTransaction Reference: " + selected[6] +
            "\nPayment Status: " + selected[7] +
            "\nPayment Date: " + selected[8];

        javafx.scene.control.Alert alert =
            new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION
            );

        alert.setTitle("Payment Details");
        alert.setHeaderText("CUSTOMER PAYMENT INFORMATION");
        alert.setContentText(details);
        alert.showAndWait();
    });

    // APPROVE PAYMENT

    approveButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Selection Required",
                "Please select a payment first.");
            return;
        }

        if ("APPROVED".equalsIgnoreCase(selected[7])) {
            showMessage("Already Approved",
                "This payment has already been approved.");
            return;
        }

        if (!"PENDING".equalsIgnoreCase(selected[7])) {
            showMessage("Cannot Approve",
                "Only pending payments can be approved.");
            return;
        }

        javafx.scene.control.Alert confirm =
            new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.CONFIRMATION
            );

        confirm.setTitle("Approve Payment");
        confirm.setHeaderText("Confirm Payment Approval");
        confirm.setContentText(
            "Approve payment ID " + selected[0] +
            " for " + selected[1] + "?"
        );

        if (confirm.showAndWait().orElse(
                javafx.scene.control.ButtonType.CANCEL)
                != javafx.scene.control.ButtonType.OK) {
            return;
        }

        String sql =
            "UPDATE payments SET payment_status = 'COMPLETED' " +
            "WHERE payment_id = ? AND payment_status = 'PENDING'";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setLong(1, Long.parseLong(selected[0]));

                int updated = ps.executeUpdate();

                if (updated > 0) {
                    showMessage("Success",
                        "Payment approved successfully.");
                    loadPayments.run();
                } else {
                    showMessage("Not Updated",
                        "Payment status has changed. Refresh and try again.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Payment Error", e.getMessage());
        }
    });

    // REJECT PAYMENT

    rejectButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Selection Required",
                "Please select a payment first.");
            return;
        }

        if ("REJECTED".equalsIgnoreCase(selected[7])) {
            showMessage("Already Rejected",
                "This payment has already been rejected.");
            return;
        }

        if (!"PENDING".equalsIgnoreCase(selected[7])) {
            showMessage("Cannot Reject",
                "Only pending payments can be rejected.");
            return;
        }

        javafx.scene.control.Alert confirm =
            new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.CONFIRMATION
            );

        confirm.setTitle("Reject Payment");
        confirm.setHeaderText("Confirm Payment Rejection");
        confirm.setContentText(
            "Reject payment ID " + selected[0] +
            " for " + selected[1] + "?"
        );

        if (confirm.showAndWait().orElse(
                javafx.scene.control.ButtonType.CANCEL)
                != javafx.scene.control.ButtonType.OK) {
            return;
        }

        String sql =
            "UPDATE payments SET payment_status = 'FAILED' " +
            "WHERE payment_id = ? AND payment_status = 'PENDING'";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setLong(1, Long.parseLong(selected[0]));

                int updated = ps.executeUpdate();

                if (updated > 0) {
                    showMessage("Success",
                        "Payment rejected successfully.");
                    loadPayments.run();
                } else {
                    showMessage("Not Updated",
                        "Payment status has changed. Refresh and try again.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Payment Error", e.getMessage());
        }
    });

    // DELETE PAYMENT - ADMIN ONLY

    deleteButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Selection Required",
                "Please select a payment first.");
            return;
        }

        javafx.scene.control.Alert confirm =
            new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.CONFIRMATION
            );

        confirm.setTitle("Delete Payment");
        confirm.setHeaderText("Permanently Delete Payment");
        confirm.setContentText(
            "Delete payment ID " + selected[0] +
            " and its related receipt records?"
        );

        if (confirm.showAndWait().orElse(
                javafx.scene.control.ButtonType.CANCEL)
                != javafx.scene.control.ButtonType.OK) {
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Database connection failed.");
            }

            boolean oldAutoCommit = conn.getAutoCommit();

            try {

                conn.setAutoCommit(false);

                // CHECK ADMIN PERMISSION

                boolean isAdmin = false;

                String roleSQL =
                    "SELECT role FROM users WHERE user_id = ?";

                try (PreparedStatement rolePS =
                        conn.prepareStatement(roleSQL)) {

                    rolePS.setLong(1, currentUserId);

                    try (ResultSet rs = rolePS.executeQuery()) {

                        if (rs.next()) {
                            isAdmin = "ADMIN".equalsIgnoreCase(
                                rs.getString("role")
                            );
                        }
                    }
                }

                if (!isAdmin) {
                    conn.rollback();

                    showMessage("Access Denied",
                        "Only ADMIN can delete payments.");

                    return;
                }

                long paymentId =
                    Long.parseLong(selected[0]);

                // DELETE RELATED RECEIPTS FIRST

                String receiptSQL =
                    "DELETE FROM receipts WHERE payment_id = ?";

                try (PreparedStatement receiptPS =
                        conn.prepareStatement(receiptSQL)) {

                    receiptPS.setLong(1, paymentId);
                    receiptPS.executeUpdate();
                }

                // DELETE PAYMENT

                String paymentSQL =
                    "DELETE FROM payments " +
                    "WHERE payment_id = ? " +
                    "AND EXISTS (" +
                    "SELECT 1 FROM users " +
                    "WHERE user_id = ? AND role = 'ADMIN')";

                int deleted;

                try (PreparedStatement paymentPS =
                        conn.prepareStatement(paymentSQL)) {

                    paymentPS.setLong(1, paymentId);
                    paymentPS.setLong(2, currentUserId);

                    deleted = paymentPS.executeUpdate();
                }

                if (deleted > 0) {

                    conn.commit();

                    showMessage("Success",
                        "Payment and related receipt records deleted successfully.");

                    loadPayments.run();

                } else {

                    conn.rollback();

                    showMessage("Not Deleted",
                        "Payment was not found or deletion was denied.");
                }

            } catch (Exception ex) {

                conn.rollback();
                throw ex;

            } finally {
                conn.setAutoCommit(oldAutoCommit);
            }

        } catch (Exception e) {

            e.printStackTrace();

            showMessage("Deletion Error", e.getMessage());
        }
    });

    searchButton.setOnAction(event -> loadPayments.run());
    searchField.setOnAction(event -> loadPayments.run());

    refreshButton.setOnAction(event -> {
        searchField.clear();
        loadPayments.run();
    });

    HBox searchBar = new HBox(
        10, searchField, searchButton, refreshButton
    );

    searchBar.setAlignment(Pos.CENTER_LEFT);

    HBox actionBar = new HBox(
        10, viewButton, approveButton, rejectButton, deleteButton
    );

    actionBar.setAlignment(Pos.CENTER_LEFT);

    VBox page = new VBox(
        18, heading, subtitle, searchBar, actionBar, table
    );

    page.setPadding(new Insets(25));
    page.setStyle("-fx-background-color: #F1F5F9;");

    VBox.setVgrow(table, Priority.ALWAYS);

    root.setCenter(page);

    loadPayments.run();
}

// ============================================================
// ADMIN RECEIPTS
// ============================================================


private void showOwnerReceipts(BorderPane root) {

    Label heading = new Label("CLIENT RECEIPTS");
    heading.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    Label subtitle = new Label(
        "Generate, view and monitor receipts issued for client payments."
    );
    subtitle.setStyle(
        "-fx-font-size: 14px;" +
        "-fx-text-fill: #64748B;"
    );

    TextField searchField = new TextField();
    searchField.setPromptText(
        "Search by client name, TIN or receipt number..."
    );
    searchField.setPrefWidth(350);

    Button searchButton = new Button("SEARCH");
    Button generateButton = new Button("GENERATE RECEIPT");
    Button viewButton = new Button("VIEW RECEIPT");
    Button deleteButton = new Button("DELETE RECEIPT");
    Button refreshButton = new Button("REFRESH");
    Button downloadButton = new Button("DOWNLOAD PDF");

    generateButton.setStyle(
        "-fx-background-color: #101F3D;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    viewButton.setStyle(
        "-fx-background-color: #D4A72C;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    deleteButton.setStyle(
        "-fx-background-color: #B91C1C;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    TableView<String[]> table = new TableView<>();

    downloadButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage(
                "Selection Required",
                "Please select a receipt first."
            );
            return;
        }

        downloadReceiptPdf(selected, true);
    });

    String[] titles = {
        "Receipt ID",
        "Receipt Number",
        "Payment ID",
        "Client Name",
        "TIN Number",
        "Amount",
        "Payment Method",
        "Payment Status",
        "Issued At",
        "Receipt Notes"
    };

    for (int i = 0; i < titles.length; i++) {

        final int index = i;

        TableColumn<String[], String> column =
            new TableColumn<>(titles[i]);

        column.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue()[index]
            )
        );

        column.setPrefWidth(160);
        table.getColumns().add(column);
    }

    table.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    Runnable loadReceipts = () -> {

        table.getItems().clear();

        String sql =
            "SELECT r.receipt_id, r.receipt_number, " +
            "p.payment_id, u.full_name, c.tin_number, " +
            "p.amount, p.payment_method, p.payment_status, " +
            "r.issued_at, r.receipt_notes " +
            "FROM receipts r " +
            "JOIN payments p ON r.payment_id = p.payment_id " +
            "JOIN clients c ON p.client_id = c.client_id " +
            "JOIN users u ON c.user_id = u.user_id " +
            "WHERE u.role = 'CUSTOMER' AND (" +
            "LOWER(u.full_name) LIKE ? " +
            "OR LOWER(COALESCE(c.tin_number, '')) LIKE ? " +
            "OR LOWER(r.receipt_number) LIKE ?) " +
            "ORDER BY r.issued_at DESC";

        try (java.sql.Connection conn =
                DBConnection.getConnection()) {

            if (conn == null) {
                throw new java.sql.SQLException(
                    "Database connection failed."
                );
            }

            try (java.sql.PreparedStatement ps =
                    conn.prepareStatement(sql)) {

                String search = "%" +
                    searchField.getText().trim().toLowerCase() + "%";

                ps.setString(1, search);
                ps.setString(2, search);
                ps.setString(3, search);

                try (java.sql.ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        String databaseStatus =
                            rs.getString("payment_status");

                        String displayStatus;

                        if ("COMPLETED".equalsIgnoreCase(databaseStatus)) {
                            displayStatus = "APPROVED";
                        } else if ("FAILED".equalsIgnoreCase(databaseStatus)) {
                            displayStatus = "REJECTED";
                        } else {
                            displayStatus = databaseStatus;
                        }

                        table.getItems().add(new String[] {
                            rs.getString("receipt_id"),
                            rs.getString("receipt_number"),
                            rs.getString("payment_id"),
                            rs.getString("full_name"),
                            rs.getString("tin_number") == null
                                ? "Not Available"
                                : rs.getString("tin_number"),
                            rs.getString("amount"),
                            rs.getString("payment_method") == null
                                ? "Not Selected"
                                : rs.getString("payment_method"),
                            displayStatus,
                            String.valueOf(rs.getTimestamp("issued_at")),
                            rs.getString("receipt_notes") == null
                                ? "No notes"
                                : rs.getString("receipt_notes")
                        });
                    }
                }
            }

        } catch (java.sql.SQLException e) {
            e.printStackTrace();
            showMessage("Receipt Error", e.getMessage());
        }
    };

    // GENERATE RECEIPT

    generateButton.setOnAction(event -> {

        javafx.scene.control.TextInputDialog paymentDialog =
            new javafx.scene.control.TextInputDialog();

        paymentDialog.setTitle("Generate Receipt");
        paymentDialog.setHeaderText("GENERATE CLIENT RECEIPT");
        paymentDialog.setContentText("Enter approved Payment ID:");

        String paymentIdText =
            paymentDialog.showAndWait().orElse(null);

        if (paymentIdText == null ||
                paymentIdText.trim().isEmpty()) {
            return;
        }

        long paymentId;

        try {
            paymentId = Long.parseLong(paymentIdText.trim());
        } catch (NumberFormatException e) {
            showMessage(
                "Invalid Payment ID",
                "Please enter a valid numeric Payment ID."
            );
            return;
        }

        javafx.scene.control.TextInputDialog notesDialog =
            new javafx.scene.control.TextInputDialog();

        notesDialog.setTitle("Receipt Notes");
        notesDialog.setHeaderText("RECEIPT INFORMATION");
        notesDialog.setContentText("Enter receipt notes:");

        String notes = notesDialog.showAndWait().orElse(null);

        if (notes == null) {
            return;
        }

        String checkPayment =
            "SELECT payment_status FROM payments WHERE payment_id = ?";

        String checkReceipt =
            "SELECT receipt_id FROM receipts WHERE payment_id = ?";

        String nextIdSql =
            "SELECT COALESCE(MAX(receipt_id), 0) + 1 FROM receipts";

        String insertSql =
            "INSERT INTO receipts " +
            "(receipt_id, payment_id, receipt_number, " +
            "issued_at, receipt_notes) " +
            "VALUES (?, ?, ?, CURRENT_TIMESTAMP, ?)";

        try (java.sql.Connection conn =
                DBConnection.getConnection()) {

            if (conn == null) {
                throw new java.sql.SQLException(
                    "Database connection failed."
                );
            }

            conn.setAutoCommit(false);

            try {

                try (java.sql.Statement lock =
                        conn.createStatement()) {

                    lock.execute(
                        "LOCK TABLE receipts IN EXCLUSIVE MODE"
                    );
                }

                String paymentStatus = null;

                try (java.sql.PreparedStatement ps =
                        conn.prepareStatement(checkPayment)) {

                    ps.setLong(1, paymentId);

                    try (java.sql.ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            paymentStatus = rs.getString("payment_status");
                        }
                    }
                }

                if (paymentStatus == null) {
                    conn.rollback();
                    showMessage(
                        "Payment Not Found",
                        "No payment exists with this ID."
                    );
                    return;
                }

                if (!"COMPLETED".equalsIgnoreCase(paymentStatus)) {
                    conn.rollback();
                    showMessage(
                        "Payment Not Approved",
                        "A receipt can only be generated for an approved payment."
                    );
                    return;
                }

                try (java.sql.PreparedStatement ps =
                        conn.prepareStatement(checkReceipt)) {

                    ps.setLong(1, paymentId);

                    try (java.sql.ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            conn.rollback();
                            showMessage(
                                "Receipt Exists",
                                "A receipt already exists for this payment."
                            );
                            return;
                        }
                    }
                }

                long receiptId = 1;

                try (java.sql.PreparedStatement ps =
                        conn.prepareStatement(nextIdSql);
                     java.sql.ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        receiptId = rs.getLong(1);
                    }
                }

                String receiptNumber =
                    "RCT-" +
                    java.time.LocalDate.now().format(
                        java.time.format.DateTimeFormatter.BASIC_ISO_DATE
                    ) +
                    "-" + paymentId;

                try (java.sql.PreparedStatement ps =
                        conn.prepareStatement(insertSql)) {

                    ps.setLong(1, receiptId);
                    ps.setLong(2, paymentId);
                    ps.setString(3, receiptNumber);
                    ps.setString(4, notes.trim());

                    ps.executeUpdate();
                }

                conn.commit();

                showMessage(
                    "Success",
                    "Receipt generated successfully.\n" +
                    "Receipt Number: " + receiptNumber
                );

                loadReceipts.run();

            } catch (java.sql.SQLException e) {
                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (java.sql.SQLException e) {
            e.printStackTrace();
            showMessage("Receipt Error", e.getMessage());
        }
    });

    // VIEW RECEIPT

    viewButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage(
                "Selection Required",
                "Please select a receipt first."
            );
            return;
        }

        String details =
            "RECEIPT INFORMATION\n\n" +
            "Receipt ID: " + selected[0] +
            "\nReceipt Number: " + selected[1] +
            "\nPayment ID: " + selected[2] +
            "\nClient Name: " + selected[3] +
            "\nTIN Number: " + selected[4] +
            "\nAmount: " + selected[5] +
            "\nPayment Method: " + selected[6] +
            "\nPayment Status: " + selected[7] +
            "\nIssued At: " + selected[8] +
            "\nReceipt Notes: " + selected[9];

        javafx.scene.control.Alert alert =
            new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION
            );

        alert.setTitle("View Receipt");
        alert.setHeaderText("CLIENT PAYMENT RECEIPT");
        alert.setContentText(details);
        alert.showAndWait();
    });

    // DELETE RECEIPT - ADMIN ONLY

    deleteButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage(
                "Selection Required",
                "Please select a receipt first."
            );
            return;
        }

        javafx.scene.control.Alert confirm =
            new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.CONFIRMATION
            );

        confirm.setTitle("Delete Receipt");
        confirm.setHeaderText("Permanently Delete Receipt");
        confirm.setContentText(
            "Delete receipt " + selected[1] + "?"
        );

        if (confirm.showAndWait().orElse(
                javafx.scene.control.ButtonType.CANCEL)
                != javafx.scene.control.ButtonType.OK) {
            return;
        }

        try (java.sql.Connection conn =
                DBConnection.getConnection()) {

            if (conn == null) {
                throw new java.sql.SQLException(
                    "Database connection failed."
                );
            }

            // CHECK ADMIN PERMISSION

            boolean isAdmin = false;

            String roleSQL =
                "SELECT role FROM users WHERE user_id = ?";

            try (java.sql.PreparedStatement rolePS =
                    conn.prepareStatement(roleSQL)) {

                rolePS.setLong(1, currentUserId);

                try (java.sql.ResultSet rs = rolePS.executeQuery()) {

                    if (rs.next()) {
                        isAdmin = "ADMIN".equalsIgnoreCase(
                            rs.getString("role")
                        );
                    }
                }
            }

            if (!isAdmin) {
                showMessage(
                    "Access Denied",
                    "Only ADMIN can permanently delete receipts."
                );
                return;
            }

            String deleteSQL =
                "DELETE FROM receipts " +
                "WHERE receipt_id = ? " +
                "AND EXISTS (" +
                "SELECT 1 FROM users " +
                "WHERE user_id = ? AND role = 'ADMIN')";

            try (java.sql.PreparedStatement deletePS =
                    conn.prepareStatement(deleteSQL)) {

                deletePS.setLong(
                    1,
                    Long.parseLong(selected[0])
                );

                deletePS.setLong(2, currentUserId);

                int deleted = deletePS.executeUpdate();

                if (deleted > 0) {

                    showMessage(
                        "Success",
                        "Receipt deleted permanently."
                    );

                    loadReceipts.run();

                } else {
                    showMessage(
                        "Not Deleted",
                        "Receipt was not found or deletion was denied."
                    );
                }
            }

        } catch (java.sql.SQLException e) {
            e.printStackTrace();
            showMessage("Deletion Error", e.getMessage());
        }
    });

    searchButton.setOnAction(event -> loadReceipts.run());

    searchField.setOnAction(event -> loadReceipts.run());

    refreshButton.setOnAction(event -> {
        searchField.clear();
        loadReceipts.run();
    });

    HBox searchBar = new HBox(
        10, searchField, searchButton, refreshButton, downloadButton
    );
    searchBar.setAlignment(Pos.CENTER_LEFT);

    HBox actionBar = new HBox(
        10, generateButton, viewButton, deleteButton
    );
    actionBar.setAlignment(Pos.CENTER_LEFT);

    VBox page = new VBox(
        18, heading, subtitle, searchBar, actionBar, table
    );

    page.setPadding(new Insets(25));
    page.setStyle("-fx-background-color: #F1F5F9;");

    VBox.setVgrow(table, Priority.ALWAYS);

    root.setCenter(page);

    loadReceipts.run();
}


// ============================================================
// CUSTOMER INTERVIEWS
// ============================================================

private void showClientInterviews(BorderPane root) {

    Label title = new Label("MY INTERVIEWS");
    title.setStyle(
        "-fx-font-size: 28px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    Label subtitle = new Label(
        "View your interview schedule and status."
    );
    subtitle.setStyle("-fx-text-fill: #64748B;");

    Button viewButton = new Button("VIEW DETAILS");
    Button refreshButton = new Button("REFRESH");

    viewButton.setStyle(
        "-fx-background-color: #101F3D;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 20;"
    );

    refreshButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101B2D;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 20;"
    );

    TableView<String[]> table = new TableView<>();

    String[] headings = {
        "Interview ID",
        "Interview Date",
        "Interview Type",
        "Location",
        "Status",
        "Admin Notes",
        "Created At"
    };

    for (int i = 0; i < headings.length; i++) {

        final int index = i;

        TableColumn<String[], String> column =
            new TableColumn<>(headings[i]);

        column.setCellValueFactory(data ->
            new javafx.beans.property.ReadOnlyStringWrapper(
                data.getValue()[index]
            )
        );

        column.setPrefWidth(145);
        table.getColumns().add(column);
    }

    table.setColumnResizePolicy(
        TableView.UNCONSTRAINED_RESIZE_POLICY
    );

    Runnable loadInterviews = () -> {

        table.getItems().clear();

        String sql =
            "SELECT i.interview_id, i.interview_date, " +
            "i.interview_type, i.interview_location, " +
            "i.interview_status, i.owner_notes, i.created_at " +
            "FROM interviews i " +
            "JOIN clients c ON i.client_id = c.client_id " +
            "WHERE c.user_id = ? " +
            "ORDER BY i.interview_date DESC";

        try (java.sql.Connection con =
                DBConnection.getConnection()) {

            if (con == null) {
                throw new java.sql.SQLException(
                    "Database connection failed."
                );
            }

            try (java.sql.PreparedStatement pst =
                    con.prepareStatement(sql)) {

                pst.setLong(1, currentUserId);

                try (java.sql.ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {

                        String[] row = {
                            rs.getString("interview_id"),
                            rs.getString("interview_date"),
                            rs.getString("interview_type"),
                            rs.getString("interview_location"),
                            rs.getString("interview_status"),
                            rs.getString("owner_notes"),
                            rs.getString("created_at")
                        };

                        table.getItems().add(row);
                    }
                }
            }

        } catch (java.sql.SQLException e) {
            e.printStackTrace();

            showMessage(
                "Database Error",
                "Could not load your interviews: " + e.getMessage()
            );
        }
    };

    viewButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage(
                "Selection Required",
                "Please select an interview first."
            );
            return;
        }

        String details =
            "INTERVIEW INFORMATION\n\n" +
            "Interview ID: " + selected[0] +
            "\nInterview Date: " + selected[1] +
            "\nInterview Type: " + selected[2] +
            "\nLocation: " + selected[3] +
            "\nStatus: " + selected[4] +
            "\nAdmin Notes: " + selected[5] +
            "\nCreated At: " + selected[6];

        javafx.scene.control.Alert alert =
            new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION
            );

        alert.setTitle("My Interview");
        alert.setHeaderText("INTERVIEW DETAILS");
        alert.setContentText(details);
        alert.showAndWait();
    });

    refreshButton.setOnAction(event -> loadInterviews.run());

    HBox top = new HBox(20, title, refreshButton);
    top.setAlignment(Pos.CENTER_LEFT);

    HBox actionBar = new HBox(10, viewButton);
    actionBar.setAlignment(Pos.CENTER_LEFT);

    VBox page = new VBox(
        20, top, subtitle, actionBar, table
    );

    page.setPadding(new Insets(35));
    page.setStyle("-fx-background-color: #F1F5F9;");

    VBox.setVgrow(table, Priority.ALWAYS);

    root.setCenter(page);

    loadInterviews.run();
}


// ============================================================
// CUSTOMER PAYMENTS
// ============================================================


private void showClientPayments(BorderPane root) {

    Label title = new Label("MY PAYMENTS");
    title.setStyle(
        "-fx-font-size: 28px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    Label subtitle = new Label(
        "Submit payments and view your payment history."
    );
    subtitle.setStyle("-fx-text-fill: #64748B;");

    Button makePaymentButton = new Button("MAKE PAYMENT");
    Button viewButton = new Button("VIEW DETAILS");
    Button refreshButton = new Button("REFRESH");

    makePaymentButton.setStyle(
        "-fx-background-color: #101F3D;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 20;"
    );

    viewButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101B2D;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 20;"
    );

    refreshButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101B2D;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 20;"
    );

    // ================= PAYMENT TABLE =================

    TableView<String[]> table = new TableView<>();

    String[] headings = {
        "Payment ID",
        "Summary ID",
        "Amount",
        "Payment Method",
        "Transaction Reference",
        "Payment Status",
        "Payment Date"
    };

    for (int i = 0; i < headings.length; i++) {

        final int index = i;

        TableColumn<String[], String> column =
            new TableColumn<>(headings[i]);

        column.setCellValueFactory(data ->
            new javafx.beans.property.ReadOnlyStringWrapper(
                data.getValue()[index]
            )
        );

        column.setPrefWidth(160);
        table.getColumns().add(column);
    }

    table.setColumnResizePolicy(
        TableView.UNCONSTRAINED_RESIZE_POLICY
    );

    // ================= LOAD PAYMENTS =================

    Runnable loadPayments = () -> {

        table.getItems().clear();

        String sql =
            "SELECT p.payment_id, p.summary_id, p.amount, " +
            "p.payment_method, p.transaction_reference, " +
            "p.payment_status, p.payment_date " +
            "FROM payments p " +
            "JOIN clients c ON p.client_id = c.client_id " +
            "WHERE c.user_id = ? " +
            "ORDER BY p.payment_date DESC";

        try (java.sql.Connection con =
                DBConnection.getConnection();
             java.sql.PreparedStatement pst =
                con.prepareStatement(sql)) {

            pst.setLong(1, currentUserId);

            try (java.sql.ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    table.getItems().add(new String[]{
                        rs.getString("payment_id"),
                        rs.getString("summary_id"),
                        rs.getString("amount"),
                        rs.getString("payment_method"),
                        rs.getString("transaction_reference"),
                        rs.getString("payment_status"),
                        rs.getString("payment_date")
                    });
                }
            }

        } catch (java.sql.SQLException e) {

            e.printStackTrace();

            showMessage(
                "Database Error",
                "Could not load payments: " + e.getMessage()
            );
        }
    };

    // ================= MAKE PAYMENT BY PAYMENT ID =================

    makePaymentButton.setOnAction(event -> {

        javafx.scene.control.TextInputDialog paymentDialog =
            new javafx.scene.control.TextInputDialog();

        paymentDialog.setTitle("Make Payment");
        paymentDialog.setHeaderText("PAYMENT BY PAYMENT ID");

        paymentDialog.setContentText(
            "Enter your Payment ID:"
        );

        String paymentText =
            paymentDialog.showAndWait().orElse(null);

        if (paymentText == null ||
                paymentText.trim().isEmpty()) {
            return;
        }

        long paymentId;

        try {

            paymentId = Long.parseLong(paymentText.trim());

        } catch (NumberFormatException e) {

            showMessage(
                "Invalid Payment ID",
                "Please enter a valid numeric Payment ID."
            );

            return;
        }

        // ================= PAYMENT METHOD =================

        java.util.List<String> methods =
            java.util.Arrays.asList(
                "CASH",
                "BANK_TRANSFER",
                "MOBILE_MONEY"
            );

        javafx.scene.control.ChoiceDialog<String> methodDialog =
            new javafx.scene.control.ChoiceDialog<>(
                "BANK_TRANSFER",
                methods
            );

        methodDialog.setTitle("Payment Method");
        methodDialog.setHeaderText("SELECT PAYMENT METHOD");
        methodDialog.setContentText(
            "Choose your payment method:"
        );

        String method =
            methodDialog.showAndWait().orElse(null);

        if (method == null) {
            return;
        }

        // ================= TRANSACTION REFERENCE =================

        javafx.scene.control.TextInputDialog referenceDialog =
            new javafx.scene.control.TextInputDialog();

        referenceDialog.setTitle("Transaction Reference");
        referenceDialog.setHeaderText("PAYMENT REFERENCE");

        referenceDialog.setContentText(
            "Enter transaction reference (optional):"
        );

        String reference =
            referenceDialog.showAndWait().orElse(null);

        if (reference == null) {
            return;
        }

        reference = reference.trim();

        if (reference.isEmpty()) {
            reference = null;
        }

        if (reference != null && reference.length() > 255) {

            showMessage(
                "Invalid Reference",
                "Transaction reference is too long."
            );

            return;
        }

        // ================= FIND PAYMENT =================

        String findSql =
            "SELECT payment_id, payment_status " +
            "FROM payments p " +
            "JOIN clients c ON p.client_id = c.client_id " +
            "WHERE p.payment_id = ? " +
            "AND c.user_id = ? " +
            "FOR UPDATE OF p";

        String updateSql =
            "UPDATE payments " +
            "SET payment_method = ?, " +
            "transaction_reference = ?, " +
            "payment_status = 'PENDING', " +
            "payment_date = CURRENT_TIMESTAMP " +
            "WHERE payment_id = ?";

        try (java.sql.Connection con =
                DBConnection.getConnection()) {

            if (con == null) {
                throw new java.sql.SQLException(
                    "Database connection failed."
                );
            }

            con.setAutoCommit(false);

            try {

                String status;

                try (java.sql.PreparedStatement pst =
                        con.prepareStatement(findSql)) {

                    pst.setLong(1, paymentId);
                    pst.setLong(2, currentUserId);

                    try (java.sql.ResultSet rs =
                            pst.executeQuery()) {

                        if (!rs.next()) {

                            con.rollback();

                            showMessage(
                                "Payment Not Found",
                                "This Payment ID does not exist " +
                                "or does not belong to your account."
                            );

                            return;
                        }

                        status = rs.getString("payment_status");
                    }
                }

                if ("COMPLETED".equalsIgnoreCase(status)) {

                    con.rollback();

                    showMessage(
                        "Already Paid",
                        "This payment has already been completed."
                    );

                    return;
                }

                if ("CANCELLED".equalsIgnoreCase(status) ||
                        "REJECTED".equalsIgnoreCase(status)) {

                    con.rollback();

                    showMessage(
                        "Payment Unavailable",
                        "This payment cannot be submitted. " +
                        "Please contact the administrator."
                    );

                    return;
                }

                try (java.sql.PreparedStatement pst =
                        con.prepareStatement(updateSql)) {

                    pst.setString(1, method);

                    if (reference == null) {
                        pst.setNull(2, java.sql.Types.VARCHAR);
                    } else {
                        pst.setString(2, reference);
                    }

                    pst.setLong(3, paymentId);

                    int updated = pst.executeUpdate();

                    if (updated != 1) {
                        throw new java.sql.SQLException(
                            "Payment could not be updated."
                        );
                    }
                }

                con.commit();

                showMessage(
                    "Payment Submitted",
                    "Your payment was submitted successfully.\n\n" +
                    "Payment ID: " + paymentId +
                    "\nPayment Method: " + method +
                    "\nStatus: PENDING"
                );

                loadPayments.run();

            } catch (java.sql.SQLException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }

        } catch (java.sql.SQLException e) {

            e.printStackTrace();

            showMessage(
                "Payment Error",
                e.getMessage()
            );
        }
    });

    // ================= VIEW DETAILS =================

    viewButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {

            showMessage(
                "Selection Required",
                "Please select a payment first."
            );

            return;
        }

        String details =
            "PAYMENT INFORMATION\n\n" +
            "Payment ID: " + selected[0] +
            "\nTax Summary ID: " + selected[1] +
            "\nAmount: " + selected[2] +
            "\nPayment Method: " + selected[3] +
            "\nTransaction Reference: " + selected[4] +
            "\nPayment Status: " + selected[5] +
            "\nPayment Date: " + selected[6];

        javafx.scene.control.Alert alert =
            new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION
            );

        alert.setTitle("My Payment");
        alert.setHeaderText("PAYMENT DETAILS");
        alert.setContentText(details);
        alert.showAndWait();
    });

    // ================= REFRESH =================

    refreshButton.setOnAction(event ->
        loadPayments.run()
    );

    // ================= PAGE LAYOUT =================

    HBox top = new HBox(20, title, refreshButton);
    top.setAlignment(Pos.CENTER_LEFT);

    HBox actionBar = new HBox(
        10,
        makePaymentButton,
        viewButton
    );

    actionBar.setAlignment(Pos.CENTER_LEFT);

    VBox page = new VBox(
        20,
        top,
        subtitle,
        actionBar,
        table
    );

    page.setPadding(new Insets(35));
    page.setStyle("-fx-background-color: #F1F5F9;");

    VBox.setVgrow(table, Priority.ALWAYS);

    root.setCenter(page);

    loadPayments.run();
}

// ============================================================
// CUSTOMER RECEIPTS
// ============================================================


private void showClientReceipts(BorderPane root) {

    Label title = new Label("MY RECEIPTS");
    title.setStyle(
        "-fx-font-size: 28px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101B2D;"
    );

    Label subtitle = new Label(
        "View your issued payment receipts."
    );
    subtitle.setStyle("-fx-text-fill: #64748B;");

    Button viewButton = new Button("VIEW SELECTED");
    viewButton.setStyle(
        "-fx-background-color: #101B2D;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 20;"
    );

    Button refreshButton = new Button("REFRESH");
    refreshButton.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101B2D;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 20;"
    );

    Button downloadButton = new Button("DOWNLOAD PDF");
    downloadButton.setStyle(
        "-fx-background-color: #198754;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 20;"
    );

    // ================= RECEIPT TABLE =================

    TableView<String[]> table = new TableView<>();

    String[] headings = {
        "Receipt ID",
        "Receipt Number",
        "Payment ID",
        "Amount",
        "Payment Method",
        "Payment Status",
        "Issued At",
        "Receipt Notes"
    };

    for (int i = 0; i < headings.length; i++) {

        final int index = i;

        TableColumn<String[], String> column =
            new TableColumn<>(headings[i]);

        column.setCellValueFactory(data ->
            new javafx.beans.property.ReadOnlyStringWrapper(
                data.getValue()[index] == null
                    ? ""
                    : data.getValue()[index]
            )
        );

        column.setPrefWidth(160);
        table.getColumns().add(column);
    }

    // ================= LOAD RECEIPTS =================

    Runnable loadReceipts = () -> {

        table.getItems().clear();

        String sql =
            "SELECT r.receipt_id, r.receipt_number, " +
            "p.payment_id, p.amount, p.payment_method, " +
            "p.payment_status, r.issued_at, r.receipt_notes " +
            "FROM receipts r " +
            "JOIN payments p ON r.payment_id = p.payment_id " +
            "JOIN clients c ON p.client_id = c.client_id " +
            "WHERE c.user_id = ? " +
            "ORDER BY r.issued_at DESC";

        try (java.sql.Connection con =
                DBConnection.getConnection()) {

            if (con == null) {
                throw new java.sql.SQLException(
                    "Database connection failed."
                );
            }

            try (java.sql.PreparedStatement pst =
                    con.prepareStatement(sql)) {

                pst.setLong(1, currentUserId);

                try (java.sql.ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {

                        String[] row = {
                            rs.getString("receipt_id"),
                            rs.getString("receipt_number"),
                            rs.getString("payment_id"),
                            rs.getString("amount"),
                            rs.getString("payment_method"),
                            rs.getString("payment_status"),
                            rs.getString("issued_at"),
                            rs.getString("receipt_notes")
                        };

                        table.getItems().add(row);
                    }
                }
            }

        } catch (java.sql.SQLException e) {
            e.printStackTrace();

            showMessage(
                "Database Error",
                "Could not load your receipts: " + e.getMessage()
            );
        }
    };

    // ================= VIEW RECEIPT =================

    viewButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage(
                "No Selection",
                "Please select a receipt first."
            );
            return;
        }

        String details =
            "RECEIPT DETAILS\n\n" +
            "Receipt ID: " + selected[0] + "\n" +
            "Receipt Number: " + selected[1] + "\n" +
            "Payment ID: " + selected[2] + "\n" +
            "Amount: " + selected[3] + "\n" +
            "Payment Method: " + selected[4] + "\n" +
            "Payment Status: " + selected[5] + "\n" +
            "Issued At: " + selected[6] + "\n" +
            "Receipt Notes: " + selected[7];

        javafx.scene.control.Alert alert =
            new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION
            );

        alert.setTitle("My Receipt");
        alert.setHeaderText("Payment Receipt");
        alert.setContentText(details);
        alert.showAndWait();
    });

    // ================= DOWNLOAD PDF =================

    downloadButton.setOnAction(event -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage(
                "Selection Required",
                "Please select a receipt first."
            );
            return;
        }

        downloadReceiptPdf(selected, false);
    });

    // ================= REFRESH =================

    refreshButton.setOnAction(event -> loadReceipts.run());

    // ================= PAGE LAYOUT =================

    HBox top = new HBox(
        15,
        title,
        viewButton,
        refreshButton,
        downloadButton
    );

    top.setAlignment(Pos.CENTER_LEFT);

    VBox page = new VBox(
        20,
        top,
        subtitle,
        table
    );

    page.setPadding(new Insets(35));
    page.setStyle("-fx-background-color: #F1F5F9;");

    VBox.setVgrow(table, Priority.ALWAYS);

    root.setCenter(page);

    loadReceipts.run();
}


// ============================================================
// STAFF DASHBOARD
// ============================================================

private void showAdminDashboard() {

    BorderPane root = new BorderPane();
    root.setStyle("-fx-background-color: #F1F5F9;");

    // SIDEBAR

    VBox sidebar = new VBox(15);
    sidebar.setPadding(new Insets(25, 15, 25, 15));
    sidebar.setPrefWidth(240);
    sidebar.setStyle("-fx-background-color: #101F3D;");

    Label logo = new Label("TAX MANAGEMENT");
    logo.setStyle(
        "-fx-font-size: 19px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #D4AF37;"
    );

    Label roleLabel = new Label("STAFF PANEL");
    roleLabel.setStyle(
        "-fx-font-size: 13px;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    sidebar.getChildren().addAll(logo, roleLabel);

    // CONTENT

    BorderPane content = new BorderPane();
    content.setStyle("-fx-background-color: #F1F5F9;");

    Label welcome = new Label("Welcome, Staff Member");
    welcome.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    Label description = new Label(
        "Manage assigned taxpayer services and monitor tax activities."
    );
    description.setStyle("-fx-text-fill: #64748B;");

    VBox header = new VBox(8, welcome, description);
    header.setPadding(new Insets(30));

    content.setTop(header);

    VBox overview = new VBox(20);
    overview.setPadding(new Insets(10, 30, 30, 30));

    Label heading = new Label("STAFF DASHBOARD OVERVIEW");
    heading.setStyle(
        "-fx-font-size: 23px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    Label subtitle = new Label(
        "Overview of taxpayer management activities."
    );
    subtitle.setStyle("-fx-text-fill: #64748B;");

    GridPane cards = new GridPane();
    cards.setHgap(20);
    cards.setVgap(20);

    cards.add(createAdminStatCard(
        "TOTAL CUSTOMERS",
        getAdminCount(
            "SELECT COUNT(*) FROM users WHERE role = 'CUSTOMER'"
        ),
        "#101F3D"
    ), 0, 0);

    cards.add(createAdminStatCard(
        "ACTIVE CUSTOMERS",
        getAdminCount(
            "SELECT COUNT(*) FROM users " +
            "WHERE role = 'CUSTOMER' " +
            "AND account_status = 'ACTIVE'"
        ),
        "#15803D"
    ), 1, 0);

    cards.add(createAdminStatCard(
        "INACTIVE CUSTOMERS",
        getAdminCount(
            "SELECT COUNT(*) FROM users " +
            "WHERE role = 'CUSTOMER' " +
            "AND account_status = 'INACTIVE'"
        ),
        "#DC2626"
    ), 2, 0);

    cards.add(createAdminStatCard(
        "PENDING DOCUMENTS",
        getAdminCount(
            "SELECT COUNT(*) FROM documents " +
            "WHERE LOWER(upload_status) = 'pending'"
        ),
        "#D97706"
    ), 0, 1);

    cards.add(createAdminStatCard(
        "PENDING TAX SUMMARIES",
        getAdminCount(
            "SELECT COUNT(*) FROM tax_summaries " +
            "WHERE tax_status = 'PENDING'"
        ),
        "#7C3AED"
    ), 1, 1);

    cards.add(createAdminStatCard(
        "TOTAL PAYMENTS",
        getAdminCount(
            "SELECT COUNT(*) FROM payments"
        ),
        "#0369A1"
    ), 2, 1);

    overview.getChildren().addAll(
        heading,
        subtitle,
        cards
    );

    content.setCenter(overview);

    // NAVIGATION

    Button dashboardBtn = createAdminButton("Dashboard");
    Button clientsBtn = createAdminButton("Manage Clients");
    Button documentsBtn = createAdminButton("Manage Documents");
    Button financialBtn = createAdminButton("Financial Information");
    Button taxBtn = createAdminButton("Tax Summary");
    Button interviewsBtn = createAdminButton("Interviews");
    Button paymentsBtn = createAdminButton("Payments");
    Button receiptsBtn = createAdminButton("Receipts");

    dashboardBtn.setOnAction(e -> {
        content.setCenter(overview);
    });

    clientsBtn.setOnAction(e -> showAdminClients(content));

    documentsBtn.setOnAction(e -> showOwnerDocuments(content));

    financialBtn.setOnAction(
        e -> showOwnerFinancialInformation(content)
    );

    taxBtn.setOnAction(e -> showOwnerTaxSummary(content));

    interviewsBtn.setOnAction(e -> showOwnerInterviews(content));

    paymentsBtn.setOnAction(e -> showOwnerPayments(content));

    receiptsBtn.setOnAction(e -> showOwnerReceipts(content));

    sidebar.getChildren().addAll(
        dashboardBtn,
        clientsBtn,
        documentsBtn,
        financialBtn,
        taxBtn,
        interviewsBtn,
        paymentsBtn,
        receiptsBtn
    );

    Region spacer = new Region();
    VBox.setVgrow(spacer, Priority.ALWAYS);
    sidebar.getChildren().add(spacer);

    Button logoutBtn = new Button("LOGOUT");
    logoutBtn.setMaxWidth(Double.MAX_VALUE);

    logoutBtn.setStyle(
        "-fx-background-color: #D4AF37;" +
        "-fx-text-fill: #101F3D;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12;" +
        "-fx-cursor: hand;"
    );

    logoutBtn.setOnAction(e -> {
        currentUserId = 0;
        showWelcomePage();
    });

    sidebar.getChildren().add(logoutBtn);

    root.setLeft(sidebar);
    root.setCenter(content);

    Scene scene = new Scene(root, 1200, 750);

    primaryStage.setScene(scene);
    primaryStage.setTitle("Staff Dashboard");
    primaryStage.setMaximized(true);
    primaryStage.show();
}


// ============================================================
// ADMIN BUTTON
// ============================================================

private Button createAdminButton(String text) {

    Button button = new Button(text);
    button.setMaxWidth(Double.MAX_VALUE);
    button.setAlignment(Pos.CENTER_LEFT);

    button.setStyle(
        "-fx-background-color: transparent;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 14px;" +
        "-fx-padding: 12 10 12 10;" +
        "-fx-cursor: hand;"
    );

    return button;
}


// ============================================================
// ADMIN OVERVIEW CARD
// ============================================================

private VBox createAdminStatCard(
        String title,
        long value,
        String numberColor) {

    VBox card = new VBox(15);
    card.setPadding(new Insets(22));
    card.setPrefWidth(250);
    card.setPrefHeight(125);

    card.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 12;" +
        "-fx-border-radius: 12;" +
        "-fx-effect: dropshadow(gaussian, #CBD5E1, 8, 0.15, 0, 3);"
    );

    Label titleLabel = new Label(title);
    titleLabel.setStyle(
        "-fx-font-size: 12px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #64748B;"
    );

    Label numberLabel = new Label(String.valueOf(value));
    numberLabel.setStyle(
        "-fx-font-size: 29px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: " + numberColor + ";"
    );

    card.getChildren().addAll(titleLabel, numberLabel);

    return card;
}


// ============================================================
// DATABASE COUNT
// ============================================================

private long getAdminCount(String sql) {

    try (java.sql.Connection connection =
             DBConnection.getConnection()) {

        if (connection == null) {
            throw new java.sql.SQLException(
                "Database connection failed."
            );
        }

        try (java.sql.PreparedStatement statement =
                 connection.prepareStatement(sql);
             java.sql.ResultSet result =
                 statement.executeQuery()) {

            if (result.next()) {
                return result.getLong(1);
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return 0;
}


private void downloadReceiptPdf(String[] data, boolean isAdmin) {

    // ================= FILE SAVE DIALOG =================

    javafx.stage.FileChooser chooser =
        new javafx.stage.FileChooser();

    chooser.setTitle("Save Receipt as PDF");

    chooser.getExtensionFilters().add(
        new javafx.stage.FileChooser.ExtensionFilter(
            "PDF Files", "*.pdf"
        )
    );

    String receiptNumber = data[1];

    chooser.setInitialFileName(
        "Receipt_" + receiptNumber + ".pdf"
    );

    javafx.stage.Window window =
        javafx.stage.Window.getWindows()
            .stream()
            .filter(javafx.stage.Window::isShowing)
            .findFirst()
            .orElse(null);

    java.io.File file = chooser.showSaveDialog(window);

    if (file == null) {
        return;
    }

    // ================= RECEIPT INFORMATION =================

    try {

        java.util.List<String> lines =
            new java.util.ArrayList<>();

        lines.add("TAX MANAGEMENT SYSTEM");
        lines.add("OFFICIAL PAYMENT RECEIPT");
        lines.add("------------------------------------------");
        lines.add("Receipt ID: " + data[0]);
        lines.add("Receipt Number: " + data[1]);
        lines.add("Payment ID: " + data[2]);

        if (isAdmin) {

            lines.add("Customer Name: " + data[3]);
            lines.add("TIN Number: " + data[4]);
            lines.add("Amount: " + data[5]);
            lines.add("Payment Method: " + data[6]);
            lines.add("Payment Status: " + data[7]);
            lines.add("Issued At: " + data[8]);
            lines.add("Receipt Notes: " + data[9]);

        } else {

            lines.add("Amount: " + data[3]);
            lines.add("Payment Method: " + data[4]);
            lines.add("Payment Status: " + data[5]);
            lines.add("Issued At: " + data[6]);
            lines.add("Receipt Notes: " + data[7]);
        }

        lines.add("------------------------------------------");
        lines.add("Thank you for your payment.");

        // ================= PDF CONTENT =================

        StringBuilder stream = new StringBuilder();

        stream.append("BT\n/F1 16 Tf\n50 790 Td\n");

        boolean first = true;

        for (String line : lines) {

            if (!first) {
                stream.append("0 -25 Td\n");
            }

            String safeLine = line
                .replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)")
                .replace("\r", " ")
                .replace("\n", " ");

            stream.append("(")
                .append(safeLine)
                .append(") Tj\n");

            if (first) {
                stream.append("/F1 11 Tf\n");
                first = false;
            }
        }

        stream.append("ET");

        byte[] content =
            stream.toString().getBytes(
                java.nio.charset.StandardCharsets.ISO_8859_1
            );

        // ================= CREATE PDF FILE =================

        java.io.ByteArrayOutputStream pdf =
            new java.io.ByteArrayOutputStream();

        java.util.List<Integer> offsets =
            new java.util.ArrayList<>();

        java.util.function.Consumer<String> write =
            value -> {
                try {
                    pdf.write(
                        value.getBytes(
                            java.nio.charset.StandardCharsets.ISO_8859_1
                        )
                    );
                } catch (java.io.IOException ex) {
                    throw new RuntimeException(ex);
                }
            };

        write.accept("%PDF-1.4\n");

        offsets.add(pdf.size());

        write.accept(
            "1 0 obj\n" +
            "<< /Type /Catalog /Pages 2 0 R >>\n" +
            "endobj\n"
        );

        offsets.add(pdf.size());

        write.accept(
            "2 0 obj\n" +
            "<< /Type /Pages /Kids [3 0 R] /Count 1 >>\n" +
            "endobj\n"
        );

        offsets.add(pdf.size());

        write.accept(
            "3 0 obj\n" +
            "<< /Type /Page /Parent 2 0 R " +
            "/MediaBox [0 0 595 842] " +
            "/Resources << /Font << /F1 4 0 R >> >> " +
            "/Contents 5 0 R >>\n" +
            "endobj\n"
        );

        offsets.add(pdf.size());

        write.accept(
            "4 0 obj\n" +
            "<< /Type /Font /Subtype /Type1 " +
            "/BaseFont /Helvetica >>\n" +
            "endobj\n"
        );

        offsets.add(pdf.size());

        write.accept(
            "5 0 obj\n" +
            "<< /Length " + content.length + " >>\n" +
            "stream\n"
        );

        pdf.write(content);

        write.accept("\nendstream\nendobj\n");

        // ================= PDF CROSS REFERENCE =================

        int xrefPosition = pdf.size();

        write.accept("xref\n0 6\n");
        write.accept("0000000000 65535 f \n");

        for (int offset : offsets) {

            write.accept(
                String.format(
                    java.util.Locale.US,
                    "%010d 00000 n \n",
                    offset
                )
            );
        }

        write.accept(
            "trailer\n" +
            "<< /Size 6 /Root 1 0 R >>\n" +
            "startxref\n" +
            xrefPosition +
            "\n%%EOF"
        );

        // ================= SAVE PDF =================

        try (
            java.io.FileOutputStream output =
                new java.io.FileOutputStream(file)
        ) {
            pdf.writeTo(output);
        }

        showMessage(
            "PDF Saved",
            "Receipt PDF saved successfully:\n" +
            file.getAbsolutePath()
        );

    } catch (Exception ex) {

        ex.printStackTrace();

        showMessage(
            "PDF Error",
            "Could not create receipt PDF: " +
            ex.getMessage()
        );
    }
}


private void showDeleteManagement(BorderPane root) {

    // ================= ADMIN PERMISSION =================

    try (Connection con = DBConnection.getConnection()) {

        if (con == null) {
            throw new SQLException("Database connection failed.");
        }

        String roleSql =
            "SELECT role FROM users WHERE user_id = ?";

        try (PreparedStatement pst = con.prepareStatement(roleSql)) {

            pst.setLong(1, currentUserId);

            try (ResultSet rs = pst.executeQuery()) {

                if (!rs.next() ||
                    !"ADMIN".equalsIgnoreCase(rs.getString("role"))) {

                    new Alert(
                        Alert.AlertType.ERROR,
                        "Access denied. Only ADMIN can open Delete Management."
                    ).showAndWait();

                    return;
                }
            }
        }

    } catch (SQLException ex) {

        new Alert(
            Alert.AlertType.ERROR,
            "Permission verification failed: " + ex.getMessage()
        ).showAndWait();

        return;
    }

    // ================= PAGE HEADING =================

    Label heading = new Label("DELETE MANAGEMENT");

    heading.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    Label subtitle = new Label(
        "Manage permanent deletion and review deleted record history."
    );

    subtitle.setStyle(
        "-fx-font-size: 14px;" +
        "-fx-text-fill: #64748B;"
    );

    // ================= DELETE RECORDS TAB =================

    ComboBox<String> categoryBox = new ComboBox<>();

    categoryBox.getItems().addAll(
        "CUSTOMERS",
        "FINANCIAL INFORMATION",
        "DOCUMENTS",
        "TAX SUMMARIES",
        "INTERVIEWS",
        "PAYMENTS",
        "RECEIPTS"
    );

    categoryBox.setValue("CUSTOMERS");
    categoryBox.setPrefWidth(230);

    TextField searchField = new TextField();
    searchField.setPromptText("Search records...");
    searchField.setPrefWidth(250);

    TableView<String[]> recordTable = new TableView<>();

    TableColumn<String[], String> idCol =
        new TableColumn<>("Record ID");

    idCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
            data.getValue()[0]
        )
    );

    TableColumn<String[], String> nameCol =
        new TableColumn<>("Name");

    nameCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
            data.getValue()[1]
        )
    );

    TableColumn<String[], String> detailsCol =
        new TableColumn<>("Details");

    detailsCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
            data.getValue()[2]
        )
    );

    recordTable.getColumns().addAll(
        idCol,
        nameCol,
        detailsCol
    );

    recordTable.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    // ================= LOAD RECORDS =================

    Runnable loadRecords = () -> {

        recordTable.getItems().clear();

        String category = categoryBox.getValue();

        String innerSql = "";

        switch (category) {

            case "CUSTOMERS":

                innerSql =
                    "SELECT c.client_id AS id, " +
                    "u.full_name AS name, " +
                    "CONCAT('TIN: ', COALESCE(c.tin_number,''), " +
                    "' | Email: ', COALESCE(u.email,'')) AS details " +
                    "FROM clients c " +
                    "JOIN users u ON c.user_id = u.user_id " +
                    "WHERE u.role = 'CUSTOMER'";

                break;

            case "FINANCIAL INFORMATION":

                innerSql =
                    "SELECT fi.financial_id AS id, " +
                    "u.full_name AS name, " +
                    "CONCAT('Year: ', fi.tax_year, " +
                    "' | Income: ', fi.annual_income, " +
                    "' | TIN: ', COALESCE(fi.tin_number,'')) AS details " +
                    "FROM financial_information fi " +
                    "JOIN clients c ON fi.client_id = c.client_id " +
                    "JOIN users u ON c.user_id = u.user_id";

                break;

            case "DOCUMENTS":

                innerSql =
                    "SELECT d.document_id AS id, " +
                    "u.full_name AS name, " +
                    "CONCAT('Document: ', d.document_name, " +
                    "' | Status: ', d.upload_status) AS details " +
                    "FROM documents d " +
                    "JOIN clients c ON d.client_id = c.client_id " +
                    "JOIN users u ON c.user_id = u.user_id";

                break;

            case "TAX SUMMARIES":

                innerSql =
                    "SELECT ts.summary_id AS id, " +
                    "u.full_name AS name, " +
                    "CONCAT('Year: ', ts.tax_year, " +
                    "' | Tax: ', ts.tax_amount, " +
                    "' | Status: ', ts.tax_status) AS details " +
                    "FROM tax_summaries ts " +
                    "JOIN clients c ON ts.client_id = c.client_id " +
                    "JOIN users u ON c.user_id = u.user_id";

                break;

            case "INTERVIEWS":

                innerSql =
                    "SELECT i.interview_id AS id, " +
                    "u.full_name AS name, " +
                    "CONCAT('Date: ', i.interview_date, " +
                    "' | Status: ', i.interview_status) AS details " +
                    "FROM interviews i " +
                    "JOIN clients c ON i.client_id = c.client_id " +
                    "JOIN users u ON c.user_id = u.user_id";

                break;

            case "PAYMENTS":

                innerSql =
                    "SELECT p.payment_id AS id, " +
                    "u.full_name AS name, " +
                    "CONCAT('Amount: ', p.amount, " +
                    "' | Status: ', p.payment_status) AS details " +
                    "FROM payments p " +
                    "JOIN clients c ON p.client_id = c.client_id " +
                    "JOIN users u ON c.user_id = u.user_id";

                break;

            case "RECEIPTS":

                innerSql =
                    "SELECT r.receipt_id AS id, " +
                    "u.full_name AS name, " +
                    "CONCAT('Receipt: ', r.receipt_number, " +
                    "' | Payment ID: ', r.payment_id) AS details " +
                    "FROM receipts r " +
                    "JOIN payments p ON r.payment_id = p.payment_id " +
                    "JOIN clients c ON p.client_id = c.client_id " +
                    "JOIN users u ON c.user_id = u.user_id";

                break;
        }

        String sql =
            "SELECT * FROM (" + innerSql + ") records " +
            "WHERE LOWER(COALESCE(name,'') || ' ' || " +
            "COALESCE(details,'')) LIKE LOWER(?) " +
            "ORDER BY id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(
                1,
                "%" + searchField.getText().trim() + "%"
            );

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    recordTable.getItems().add(new String[]{
                        String.valueOf(rs.getLong("id")),
                        rs.getString("name"),
                        rs.getString("details")
                    });
                }
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            new Alert(
                Alert.AlertType.ERROR,
                "Error loading records: " + ex.getMessage()
            ).showAndWait();
        }
    };

    Button searchButton = new Button("SEARCH");
    searchButton.setOnAction(e -> loadRecords.run());

    Button refreshButton = new Button("REFRESH");

    refreshButton.setOnAction(e -> {
        searchField.clear();
        loadRecords.run();
    });

    categoryBox.setOnAction(e -> loadRecords.run());

    // ================= HISTORY LOADER REFERENCE =================

    // This allows the delete button to refresh history safely.
    Runnable[] loadHistoryRef = new Runnable[1];

    // ================= DELETE SELECTED RECORD =================

    Button deleteButton = new Button("PERMANENTLY DELETE");

    deleteButton.setStyle(
        "-fx-background-color: #DC2626;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;"
    );

    deleteButton.setOnAction(e -> {

        String[] selected =
            recordTable.getSelectionModel().getSelectedItem();

        if (selected == null) {

            new Alert(
                Alert.AlertType.WARNING,
                "Please select a record first."
            ).showAndWait();

            return;
        }

        String category = categoryBox.getValue();
        long recordId = Long.parseLong(selected[0]);

        Alert confirm = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirm.setTitle("Permanent Deletion");
        confirm.setHeaderText(
            "Are you sure you want to delete this record?"
        );

        confirm.setContentText(
            "Category: " + category +
            "\nRecord ID: " + recordId +
            "\nName: " + selected[1] +
            "\n\nThis action cannot be undone."
        );

        confirm.showAndWait().ifPresent(response -> {

            if (response != ButtonType.OK) {
                return;
            }

            java.util.List<String> documentPaths =
                new java.util.ArrayList<>();

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    throw new SQLException("Database connection failed.");
                }

                con.setAutoCommit(false);

                try {

                    // VERIFY ADMIN AGAIN

                    String adminSql =
                        "SELECT role FROM users " +
                        "WHERE user_id = ? FOR UPDATE";

                    try (PreparedStatement pst =
                             con.prepareStatement(adminSql)) {

                        pst.setLong(1, currentUserId);

                        try (ResultSet rs = pst.executeQuery()) {

                            if (!rs.next() ||
                                !"ADMIN".equalsIgnoreCase(rs.getString("role"))) {

                                throw new SQLException(
                                    "Only ADMIN can delete records."
                                );
                            }
                        }
                    }

                    // SAVE DOCUMENT PATHS BEFORE DELETION

                    if (category.equals("DOCUMENTS") ||
                        category.equals("CUSTOMERS")) {

                        String fileSql;

                        if (category.equals("DOCUMENTS")) {

                            fileSql =
                                "SELECT file_path FROM documents " +
                                "WHERE document_id = ?";

                        } else {

                            fileSql =
                                "SELECT file_path FROM documents " +
                                "WHERE client_id = ?";
                        }

                        try (PreparedStatement pst =
                                 con.prepareStatement(fileSql)) {

                            pst.setLong(1, recordId);

                            try (ResultSet rs = pst.executeQuery()) {

                                while (rs.next()) {

                                    String path = rs.getString("file_path");

                                    if (path != null &&
                                        !path.trim().isEmpty()) {

                                        documentPaths.add(path);
                                    }
                                }
                            }
                        }
                    }

                    // SAVE DELETION HISTORY

                    String historySql =
                        "INSERT INTO deletion_history " +
                        "(record_category, original_record_id, " +
                        "record_name, deletion_details, deleted_by) " +
                        "VALUES (?, ?, ?, ?, ?)";

                    try (PreparedStatement pst =
                             con.prepareStatement(historySql)) {

                        pst.setString(1, category);
                        pst.setLong(2, recordId);
                        pst.setString(3, selected[1]);
                        pst.setString(4, selected[2]);
                        pst.setLong(5, currentUserId);

                        pst.executeUpdate();
                    }

                    int deletedCount = 0;

                    // ================= DELETE BY CATEGORY =================

                    switch (category) {

                        case "CUSTOMERS": {

                            long userId;

                            String findUser =
                                "SELECT c.user_id FROM clients c " +
                                "JOIN users u ON c.user_id = u.user_id " +
                                "WHERE c.client_id = ? " +
                                "AND u.role = 'CUSTOMER' " +
                                "FOR UPDATE OF c, u";

                            try (PreparedStatement pst =
                                     con.prepareStatement(findUser)) {

                                pst.setLong(1, recordId);

                                try (ResultSet rs = pst.executeQuery()) {

                                    if (!rs.next()) {
                                        throw new SQLException(
                                            "Customer not found."
                                        );
                                    }

                                    userId = rs.getLong("user_id");
                                }
                            }

                            String[] customerDeletes = {

                                "DELETE FROM receipts WHERE payment_id IN " +
                                "(SELECT payment_id FROM payments WHERE client_id = ?)",

                                "DELETE FROM payments WHERE client_id = ?",

                                "DELETE FROM documents WHERE client_id = ?",

                                "DELETE FROM financial_information WHERE client_id = ?",

                                "DELETE FROM interviews WHERE client_id = ?",

                                "DELETE FROM tax_summaries WHERE client_id = ?",

                                "DELETE FROM taxpayer_classifications WHERE client_id = ?",

                                "DELETE FROM clients WHERE client_id = ?"
                            };

                            for (String deleteSql : customerDeletes) {

                                try (PreparedStatement pst =
                                         con.prepareStatement(deleteSql)) {

                                    pst.setLong(1, recordId);
                                    pst.executeUpdate();
                                }
                            }

                            String deleteUser =
                                "DELETE FROM users WHERE user_id = ? " +
                                "AND role = 'CUSTOMER'";

                            try (PreparedStatement pst =
                                     con.prepareStatement(deleteUser)) {

                                pst.setLong(1, userId);

                                if (pst.executeUpdate() != 1) {
                                    throw new SQLException(
                                        "Could not delete customer account."
                                    );
                                }
                            }

                            deletedCount = 1;
                            break;
                        }

                        case "FINANCIAL INFORMATION":

                            try (PreparedStatement pst =
                                     con.prepareStatement(
                                         "DELETE FROM financial_information " +
                                         "WHERE financial_id = ?")) {

                                pst.setLong(1, recordId);
                                deletedCount = pst.executeUpdate();
                            }

                            break;

                        case "DOCUMENTS":

                            try (PreparedStatement pst =
                                     con.prepareStatement(
                                         "DELETE FROM documents " +
                                         "WHERE document_id = ?")) {

                                pst.setLong(1, recordId);
                                deletedCount = pst.executeUpdate();
                            }

                            break;

                        case "TAX SUMMARIES":

                            try (PreparedStatement pst =
                                     con.prepareStatement(
                                         "DELETE FROM receipts WHERE payment_id IN " +
                                         "(SELECT payment_id FROM payments " +
                                         "WHERE summary_id = ?)")) {

                                pst.setLong(1, recordId);
                                pst.executeUpdate();
                            }

                            try (PreparedStatement pst =
                                     con.prepareStatement(
                                         "DELETE FROM payments WHERE summary_id = ?")) {

                                pst.setLong(1, recordId);
                                pst.executeUpdate();
                            }

                            try (PreparedStatement pst =
                                     con.prepareStatement(
                                         "DELETE FROM tax_summaries " +
                                         "WHERE summary_id = ?")) {

                                pst.setLong(1, recordId);
                                deletedCount = pst.executeUpdate();
                            }

                            break;

                        case "INTERVIEWS":

                            try (PreparedStatement pst =
                                     con.prepareStatement(
                                         "DELETE FROM interviews " +
                                         "WHERE interview_id = ?")) {

                                pst.setLong(1, recordId);
                                deletedCount = pst.executeUpdate();
                            }

                            break;

                        case "PAYMENTS":

                            try (PreparedStatement pst =
                                     con.prepareStatement(
                                         "DELETE FROM receipts WHERE payment_id = ?")) {

                                pst.setLong(1, recordId);
                                pst.executeUpdate();
                            }

                            try (PreparedStatement pst =
                                     con.prepareStatement(
                                         "DELETE FROM payments WHERE payment_id = ?")) {

                                pst.setLong(1, recordId);
                                deletedCount = pst.executeUpdate();
                            }

                            break;

                        case "RECEIPTS":

                            try (PreparedStatement pst =
                                     con.prepareStatement(
                                         "DELETE FROM receipts " +
                                         "WHERE receipt_id = ?")) {

                                pst.setLong(1, recordId);
                                deletedCount = pst.executeUpdate();
                            }

                            break;
                    }

                    if (deletedCount != 1) {
                        throw new SQLException(
                            "Record was not deleted. It may no longer exist."
                        );
                    }

                    con.commit();

                } catch (Exception ex) {

                    con.rollback();
                    throw ex;

                } finally {

                    con.setAutoCommit(true);
                }

            } catch (Exception ex) {

                ex.printStackTrace();

                new Alert(
                    Alert.AlertType.ERROR,
                    "Deletion failed:\n" + ex.getMessage() +
                    "\n\nThe database transaction was rolled back."
                ).showAndWait();

                return;
            }

            // DELETE PHYSICAL DOCUMENT FILES AFTER DATABASE COMMIT

            int filesDeleted = 0;

            for (String path : documentPaths) {

                try (Connection fileCon = DBConnection.getConnection()) {

                    String checkSql =
                        "SELECT COUNT(*) FROM documents WHERE file_path = ?";

                    boolean stillUsed = false;

                    try (PreparedStatement pst =
                             fileCon.prepareStatement(checkSql)) {

                        pst.setString(1, path);

                        try (ResultSet rs = pst.executeQuery()) {

                            if (rs.next()) {
                                stillUsed = rs.getLong(1) > 0;
                            }
                        }
                    }

                    if (!stillUsed) {

                        java.nio.file.Path file =
                            java.nio.file.Paths.get(path);

                        if (java.nio.file.Files.deleteIfExists(file)) {
                            filesDeleted++;
                        }
                    }

                } catch (Exception fileEx) {

                    System.err.println(
                        "Could not delete file: " + path +
                        " - " + fileEx.getMessage()
                    );
                }
            }

            loadRecords.run();

            // REFRESH DELETION HISTORY

            if (loadHistoryRef[0] != null) {
                loadHistoryRef[0].run();
            }

            new Alert(
                Alert.AlertType.INFORMATION,
                "Record deleted successfully." +
                "\nDeletion history saved." +
                "\nDocument files deleted: " + filesDeleted
            ).showAndWait();
        });
    });

    HBox recordControls = new HBox(
        10,
        categoryBox,
        searchField,
        searchButton,
        refreshButton
    );

    HBox deleteActions = new HBox(
        10,
        deleteButton
    );

    VBox deleteContent = new VBox(
        15,
        recordControls,
        recordTable,
        deleteActions
    );

    deleteContent.setPadding(new Insets(20));

    // ================= DELETED RECORDS TAB =================

    TableView<String[]> historyTable = new TableView<>();

    TableColumn<String[], String> historyIdCol =
        new TableColumn<>("Deletion ID");

    historyIdCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
            data.getValue()[0]
        )
    );

    TableColumn<String[], String> historyCategoryCol =
        new TableColumn<>("Category");

    historyCategoryCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
            data.getValue()[1]
        )
    );

    TableColumn<String[], String> historyRecordIdCol =
        new TableColumn<>("Original Record ID");

    historyRecordIdCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
            data.getValue()[2]
        )
    );

    TableColumn<String[], String> historyNameCol =
        new TableColumn<>("Record Name");

    historyNameCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
            data.getValue()[3]
        )
    );

    TableColumn<String[], String> historyDetailsCol =
        new TableColumn<>("Details");

    historyDetailsCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
            data.getValue()[4]
        )
    );

    TableColumn<String[], String> deletedByCol =
        new TableColumn<>("Deleted By (ADMIN ID)");

    deletedByCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
            data.getValue()[5]
        )
    );

    TableColumn<String[], String> deletedAtCol =
        new TableColumn<>("Deleted At");

    deletedAtCol.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
            data.getValue()[6]
        )
    );

    historyTable.getColumns().addAll(
        historyIdCol,
        historyCategoryCol,
        historyRecordIdCol,
        historyNameCol,
        historyDetailsCol,
        deletedByCol,
        deletedAtCol
    );

    historyTable.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    TextField historySearch = new TextField();
    historySearch.setPromptText("Search deletion history...");

    // ================= LOAD DELETION HISTORY =================

    loadHistoryRef[0] = () -> {

        historyTable.getItems().clear();

        String sql =
            "SELECT deletion_id, record_category, " +
            "original_record_id, record_name, deletion_details, " +
            "deleted_by, deleted_at " +
            "FROM deletion_history " +
            "WHERE LOWER(COALESCE(record_name,'') || ' ' || " +
            "COALESCE(record_category,'') || ' ' || " +
            "COALESCE(deletion_details,'')) LIKE LOWER(?) " +
            "ORDER BY deleted_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(
                1,
                "%" + historySearch.getText().trim() + "%"
            );

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    historyTable.getItems().add(new String[]{
                        String.valueOf(rs.getLong("deletion_id")),
                        rs.getString("record_category"),
                        String.valueOf(rs.getLong("original_record_id")),
                        rs.getString("record_name"),
                        rs.getString("deletion_details"),
                        String.valueOf(rs.getLong("deleted_by")),
                        String.valueOf(rs.getTimestamp("deleted_at"))
                    });
                }
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            new Alert(
                Alert.AlertType.ERROR,
                "Error loading deletion history: " + ex.getMessage()
            ).showAndWait();
        }
    };

    // ================= HISTORY BUTTONS =================

    Button searchHistoryButton = new Button("SEARCH");

    searchHistoryButton.setOnAction(
        e -> loadHistoryRef[0].run()
    );

    Button refreshHistoryButton = new Button("REFRESH");

    refreshHistoryButton.setOnAction(e -> {
        historySearch.clear();
        loadHistoryRef[0].run();
    });

    HBox historyControls = new HBox(
        10,
        historySearch,
        searchHistoryButton,
        refreshHistoryButton
    );

    VBox historyContent = new VBox(
        15,
        historyControls,
        historyTable
    );

    historyContent.setPadding(new Insets(20));

    // ================= TABS =================

    Tab deleteTab = new Tab(
        "DELETE RECORDS",
        deleteContent
    );

    deleteTab.setClosable(false);

    Tab historyTab = new Tab(
        "DELETED RECORDS",
        historyContent
    );

    historyTab.setClosable(false);

    TabPane tabPane = new TabPane(
        deleteTab,
        historyTab
    );

    VBox mainContent = new VBox(
        15,
        heading,
        subtitle,
        tabPane
    );

    mainContent.setPadding(new Insets(25));

    mainContent.setStyle(
        "-fx-background-color: #F4F6F9;"
    );

    root.setCenter(mainContent);

    // LOAD BOTH TABLES WHEN THE PAGE OPENS

    loadRecords.run();
    loadHistoryRef[0].run();
}

private void showBackupManagement(BorderPane root) {

    Label heading = new Label("BACKUP MANAGEMENT");
    heading.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    Label description = new Label(
        "Create, view and restore your PostgreSQL database backups."
    );

    Label folderTitle = new Label("BACKUP LOCATION");
    folderTitle.setStyle("-fx-font-weight: bold;");

    File[] backupDirectory = {
        new File(System.getProperty("user.home"),
                 "Documents/TaxManagementBackups")
    };

    backupDirectory[0].mkdirs();

    Label folderLabel = new Label(backupDirectory[0].getAbsolutePath());
    folderLabel.setWrapText(true);

    Button chooseFolderButton = new Button("CHOOSE FOLDER");

    Button createBackupButton = new Button("CREATE BACKUP");
    Button refreshButton = new Button("REFRESH HISTORY");
    Button restoreButton = new Button("RESTORE BACKUP");

    String buttonStyle =
        "-fx-background-color: #101F3D;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 18 10 18;";

    chooseFolderButton.setStyle(buttonStyle);
    createBackupButton.setStyle(buttonStyle);
    refreshButton.setStyle(buttonStyle);
    restoreButton.setStyle(buttonStyle);

    Label usernameLabel = new Label("PostgreSQL Username:");

    TextField usernameField = new TextField();
    usernameField.setPromptText("Enter PostgreSQL username");

    Label passwordLabel = new Label("PostgreSQL Password:");

    PasswordField passwordField = new PasswordField();
    passwordField.setPromptText("Enter PostgreSQL password");

    Label historyTitle = new Label("BACKUP HISTORY");
    historyTitle.setStyle(
        "-fx-font-size: 18px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #101F3D;"
    );

    ListView<String> historyList = new ListView<>();
    historyList.setPrefHeight(220);

    Label statusLabel = new Label("Ready.");
    statusLabel.setStyle(
        "-fx-text-fill: #101F3D;" +
        "-fx-font-weight: bold;"
    );

    TextArea outputArea = new TextArea();
    outputArea.setEditable(false);
    outputArea.setPromptText("Backup and restore messages will appear here.");
    outputArea.setPrefRowCount(5);

    Runnable refreshHistory = () -> {

        historyList.getItems().clear();

        File[] files = backupDirectory[0].listFiles(
            (dir, name) -> name.toLowerCase().endsWith(".backup")
        );

        if (files == null || files.length == 0) {
            historyList.getItems().add("No backup files found.");
            return;
        }

        java.util.Arrays.sort(
            files,
            (a, b) -> Long.compare(
                b.lastModified(),
                a.lastModified()
            )
        );

        for (File file : files) {
            historyList.getItems().add(
                file.getName() + "  |  " +
                new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")
                    .format(new java.util.Date(file.lastModified()))
            );
        }
    };

    chooseFolderButton.setOnAction(e -> {

        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Choose Backup Folder");
        chooser.setInitialDirectory(
            backupDirectory[0].exists()
                ? backupDirectory[0]
                : new File(System.getProperty("user.home"))
        );

        File selected = chooser.showDialog(root.getScene().getWindow());

        if (selected != null) {
            backupDirectory[0] = selected;
            folderLabel.setText(selected.getAbsolutePath());
            refreshHistory.run();
            statusLabel.setText("Backup folder selected.");
        }
    });

    createBackupButton.setOnAction(e -> {

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showMessage(
                "Missing Information",
                "Enter your PostgreSQL username and password."
            );
            return;
        }

        if (!backupDirectory[0].exists()) {
            backupDirectory[0].mkdirs();
        }

        String timestamp = new java.text.SimpleDateFormat(
            "yyyyMMdd_HHmmss"
        ).format(new java.util.Date());

        File backupFile = new File(
            backupDirectory[0],
            "TaxManagement_" + timestamp + ".backup"
        );

        java.util.List<String> command = new java.util.ArrayList<>();

        command.add("C:\\Program Files\\PostgreSQL\\19\\bin\\pg_dump.exe");
        command.add("-h");
        command.add("localhost");
        command.add("-p");
        command.add("5432");
        command.add("-U");
        command.add(username);
        command.add("-F");
        command.add("c");
        command.add("-b");
        command.add("-v");
        command.add("-f");
        command.add(backupFile.getAbsolutePath());
        command.add("tax_management");

        statusLabel.setText("Creating database backup...");
        outputArea.clear();

        boolean success = runPostgresCommand(
            command, password, outputArea
        );

        if (success && backupFile.exists()
                && backupFile.length() > 0) {

            statusLabel.setText("Backup created successfully!");

            outputArea.appendText(
                "\nBackup saved at:\n" +
                backupFile.getAbsolutePath()
            );

            refreshHistory.run();

        } else {

            statusLabel.setText("Backup failed.");

            if (backupFile.exists() && backupFile.length() == 0) {
                backupFile.delete();
            }

            showMessage(
                "Backup Failed",
                "The database backup could not be completed. Check the output messages."
            );
        }
    });

    refreshButton.setOnAction(e -> {
        refreshHistory.run();
        statusLabel.setText("Backup history refreshed.");
    });

    restoreButton.setOnAction(e -> {

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showMessage(
                "Missing Information",
                "Enter your PostgreSQL username and password."
            );
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Database Backup");

        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "PostgreSQL Backup Files",
                "*.backup"
            )
        );

        if (backupDirectory[0].exists()) {
            chooser.setInitialDirectory(backupDirectory[0]);
        }

        File selectedBackup = chooser.showOpenDialog(
            root.getScene().getWindow()
        );

        if (selectedBackup == null) {
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Confirm Database Restore");
        confirmation.setHeaderText("WARNING: Restore Database?");
        confirmation.setContentText(
            "Restoring this backup can replace existing database objects " +
            "and data in tax_management.\n\n" +
            "Make sure you have a recent backup before continuing.\n\n" +
            "Selected file: " + selectedBackup.getName()
        );

        java.util.Optional<ButtonType> answer =
            confirmation.showAndWait();

        if (!answer.isPresent()
                || answer.get() != ButtonType.OK) {
            return;
        }

        java.util.List<String> command = new java.util.ArrayList<>();

        command.add("C:\\Program Files\\PostgreSQL\\19\\bin\\pg_restore.exe");
        command.add("--clean");
        command.add("--if-exists");
        command.add("--no-owner");
        command.add("--exit-on-error");
        command.add("-h");
        command.add("localhost");
        command.add("-p");
        command.add("5432");
        command.add("-U");
        command.add(username);
        command.add("-d");
        command.add("tax_management");
        command.add(selectedBackup.getAbsolutePath());

        statusLabel.setText("Restoring database...");
        outputArea.clear();

        boolean success = runPostgresCommand(
            command, password, outputArea
        );

        if (success) {
            statusLabel.setText("Database restore completed.");
            showMessage(
                "Restore Completed",
                "The restore command completed successfully. Restart the application and verify your records."
            );
        } else {
            statusLabel.setText("Database restore failed.");
            showMessage(
                "Restore Failed",
                "The database restore did not complete. Check the output messages."
            );
        }
    });

    VBox content = new VBox(15);

    content.setPadding(new Insets(25));
    content.setStyle("-fx-background-color: #F1F5F9;");

    HBox folderRow = new HBox(
        10,
        chooseFolderButton
    );

    VBox folderBox = new VBox(
        8,
        folderTitle,
        folderLabel,
        folderRow
    );

    VBox credentialsBox = new VBox(
        8,
        usernameLabel,
        usernameField,
        passwordLabel,
        passwordField
    );

    HBox actionButtons = new HBox(
        10,
        createBackupButton,
        refreshButton,
        restoreButton
    );

    content.getChildren().addAll(
        heading,
        description,
        new Separator(),
        folderBox,
        new Separator(),
        credentialsBox,
        actionButtons,
        new Separator(),
        historyTitle,
        historyList,
        statusLabel,
        outputArea
    );

    ScrollPane scrollPane = new ScrollPane(content);
    scrollPane.setFitToWidth(true);

    root.setCenter(scrollPane);

    refreshHistory.run();
}


// ================= POSTGRESQL COMMAND =================

private boolean runPostgresCommand(
        java.util.List<String> command,
        String password,
        TextArea outputArea) {

    try {

        ProcessBuilder builder = new ProcessBuilder(command);

        builder.redirectErrorStream(true);

        // Password is supplied through the process environment.
        builder.environment().put("PGPASSWORD", password);

        Process process = builder.start();

        try (
            java.io.BufferedReader reader =
                new java.io.BufferedReader(
                    new java.io.InputStreamReader(
                        process.getInputStream()
                    )
                )
        ) {

            String line;

            while ((line = reader.readLine()) != null) {
                outputArea.appendText(line + "\n");
            }
        }

        int exitCode = process.waitFor();

        return exitCode == 0;

    } catch (Exception ex) {

        outputArea.appendText(
            "\nERROR: " + ex.getMessage()
        );

        return false;
    }
}

}