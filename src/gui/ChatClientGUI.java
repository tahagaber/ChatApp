package gui;

import gui.components.ChatArea;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.ScrollPane;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import util.IDUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatClientGUI extends Application {

    // --- Components ---
    private ChatArea chatArea;

    // --- Networking Components ---
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;

    // --- Sidebar Components ---
    private Label onlineBadge;
    private VBox userListContainer;

    @Override
    public void start(Stage primaryStage) {
        // Auto-generate username (e.g., "User_57")
        this.username = "User_" + (int) (Math.random() * 1000);
        initGUI(primaryStage);
        connectToServer();
    }

    private void initGUI(Stage stage) {
        HBox root = new HBox();
        root.getStyleClass().add("root");

        // 1. Side Rail
        VBox sideRail = createSideRail();
        
        // 2. Main Content Container
        BorderPane mainContainer = new BorderPane();
        HBox.setHgrow(mainContainer, Priority.ALWAYS);

        // 2a. Top App Bar
        mainContainer.setTop(createTopAppBar());

        // 2b. Main Body (Sidebar + Chat)
        HBox mainBody = new HBox();
        VBox.setVgrow(mainBody, Priority.ALWAYS);

        VBox userSidebar = createUserSidebar();
        chatArea = new ChatArea(this::sendMessage);
        HBox.setHgrow(chatArea, Priority.ALWAYS);

        mainBody.getChildren().addAll(userSidebar, chatArea);
        mainContainer.setCenter(mainBody);

        root.getChildren().addAll(sideRail, mainContainer);

        Scene scene = new Scene(root, 1280, 800);

        File cssFile = new File("src/gui/style.css");
        if (cssFile.exists()) {
            scene.getStylesheets().add(cssFile.toURI().toString());
        }

        stage.setTitle("Chat App");
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> disconnect());
        stage.show();
    }

    private VBox createSideRail() {
        VBox rail = new VBox(25);
        rail.getStyleClass().add("side-rail");
        rail.setPrefWidth(72);
        rail.setAlignment(Pos.TOP_CENTER);

        Label logo = new Label("⌨");
        logo.setStyle("-fx-font-size: 28px; -fx-text-fill: -app-tertiary;");
        rail.getChildren().add(logo);

        String[] icons = {"⌂", "🗨", "🖧", "⚙", "👤"};
        for (int i = 0; i < icons.length; i++) {
            Button btn = new Button(icons[i]);
            btn.getStyleClass().add("rail-button");
            if (i == 1) btn.getStyleClass().add("rail-button-active");
            rail.getChildren().add(btn);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        rail.getChildren().add(spacer);

        Circle avatar = new Circle(18);
        avatar.setFill(Color.web("#c6c6cc"));
        avatar.setStroke(Color.web("#00daf3", 0.3));
        avatar.setStrokeWidth(2);
        rail.getChildren().add(avatar);

        return rail;
    }

    private HBox createTopAppBar() {
        HBox topBar = new HBox(25);
        topBar.getStyleClass().add("top-app-bar");
        topBar.setPrefHeight(64);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Chat App");
        title.getStyleClass().add("app-title");

        HBox searchBox = new HBox(10);
        searchBox.getStyleClass().add("search-box");
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPrefWidth(300);
        Label searchIcon = new Label("🔍");
        searchIcon.setStyle("-fx-text-fill: -app-on-surface-variant;");
        TextField searchField = new TextField();
        searchField.setPromptText("Search kernels...");
        searchField.getStyleClass().add("input-field-custom");
        searchBox.getChildren().addAll(searchIcon, searchField);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox actions = new HBox(20);
        actions.setAlignment(Pos.CENTER);
        String[] actionIcons = {"🔔", "❓", "⏏"};
        for (String icon : actionIcons) {
            Label l = new Label(icon);
            l.setStyle("-fx-text-fill: -app-on-surface-variant; -fx-font-size: 18px; -fx-cursor: hand;");
            actions.getChildren().add(l);
        }

        Label userBadge = new Label("JD");
        userBadge.setStyle("-fx-background-color: #dee2f4; -fx-text-fill: #161b28; -fx-padding: 6 12; -fx-background-radius: 15; -fx-font-weight: bold;");

        topBar.getChildren().addAll(title, searchBox, spacer, actions, userBadge);
        return topBar;
    }

    private VBox createUserSidebar() {
        VBox sidebar = new VBox();
        sidebar.getStyleClass().add("user-sidebar");
        sidebar.setPrefWidth(280);

        HBox header = new HBox();
        header.getStyleClass().add("sidebar-header");
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("ACTIVE NODES");
        title.getStyleClass().add("sidebar-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        onlineBadge = new Label("0 ONLINE");
        onlineBadge.getStyleClass().add("online-badge");
        header.getChildren().addAll(title, spacer, onlineBadge);

        userListContainer = new VBox(2);
        userListContainer.setPadding(new Insets(10));
        
        ScrollPane scrollPane = new ScrollPane(userListContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        // Add some mock users initially
        userListContainer.getChildren().addAll(
            createUserItem("root_access", "Writing Go routine..."),
            createUserItem("latency_zero", "Idle"),
            createUserItem("byte_master", "Offline")
        );

        Button inviteBtn = new Button("+ INVITE COLLEAGUE");
        inviteBtn.setStyle("-fx-background-color: -app-tertiary; -fx-text-fill: #001f24; -fx-font-weight: bold; -fx-background-radius: 4; -fx-pref-width: 250;");
        VBox inviteBox = new VBox(inviteBtn);
        inviteBox.setPadding(new Insets(15));
        inviteBox.setAlignment(Pos.CENTER);
        inviteBox.setStyle("-fx-border-color: -app-outline-variant; -fx-border-width: 1 0 0 0;");

        sidebar.getChildren().addAll(header, scrollPane, inviteBox);
        return sidebar;
    }

    private HBox createUserItem(String name, String status) {
        HBox item = new HBox(12);
        item.setPadding(new Insets(8));
        item.setAlignment(Pos.CENTER_LEFT);
        item.setStyle("-fx-background-radius: 8; -fx-cursor: hand;");
        item.setOnMouseEntered(e -> item.setStyle("-fx-background-color: rgba(51, 53, 53, 0.5); -fx-background-radius: 8; -fx-cursor: hand;"));
        item.setOnMouseExited(e -> item.setStyle("-fx-background-color: transparent; -fx-background-radius: 8; -fx-cursor: hand;"));

        StackPane avatarStack = new StackPane();
        Circle avatar = new Circle(18, Color.web("#333535"));
        avatar.setStroke(Color.web("white", 0.1));
        Circle statusDot = new Circle(5, Color.web("#00daf3"));
        statusDot.setStroke(Color.web("#0d0e0f"));
        statusDot.setStrokeWidth(2);
        StackPane.setAlignment(statusDot, Pos.BOTTOM_RIGHT);
        avatarStack.getChildren().addAll(avatar, statusDot);

        VBox details = new VBox(2);
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-text-fill: -app-on-surface; -fx-font-weight: bold; -fx-font-size: 13px;");
        Label statusLabel = new Label(status);
        statusLabel.setStyle("-fx-text-fill: rgba(198, 198, 203, 0.7); -fx-font-size: 10px;");
        details.getChildren().addAll(nameLabel, statusLabel);

        item.getChildren().addAll(avatarStack, details);
        return item;
    }

    private void connectToServer() {
        int port = IDUtils.generatePort("2220550");
        String host = "localhost";

        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println(username);

            Thread listenerThread = new Thread(() -> {
                try {
                    String message;
                    while ((message = in.readLine()) != null) {
                        handleIncomingMessage(message);
                    }
                } catch (IOException e) {
                    Platform.runLater(() -> chatArea.addServerMessage("Transmission Link Terminated."));
                }
            });
            listenerThread.setDaemon(true);
            listenerThread.start();

        } catch (IOException e) {
            Platform.runLater(() -> chatArea.addServerMessage("Quantum Link Failure at port " + port));
        }
    }

    private void handleIncomingMessage(String message) {
        if (message.startsWith("USERLIST:")) {
            parseAndDisplayUsers(message);
        } else {
            parseAndDisplayChat(message);
        }
    }

    private void parseAndDisplayUsers(String message) {
        String userListString = message.substring(9);
        String[] users = userListString.isEmpty() ? new String[0] : userListString.split(",");
        Platform.runLater(() -> {
            if (onlineBadge != null) onlineBadge.setText(users.length + " ONLINE");
            if (userListContainer != null) {
                userListContainer.getChildren().clear();
                for (String user : users) {
                    userListContainer.getChildren().add(createUserItem(user, "Active"));
                }
            }
        });
    }

    private void parseAndDisplayChat(String message) {
        Platform.runLater(() -> {
            Pattern pattern = Pattern.compile("^\\[(.*?)\\] (.*?): (.*)$");
            Matcher matcher = pattern.matcher(message);

            if (matcher.matches()) {
                String rawTime = matcher.group(1);
                String sender = matcher.group(2);
                String content = matcher.group(3);

                String formattedTime = rawTime;
                try {
                    java.time.LocalTime t = java.time.LocalTime.parse(rawTime,
                            java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
                    formattedTime = t.format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a"));
                } catch (Exception ignored) {
                }

                if (sender.equals("Server")) {
                    chatArea.addServerMessage(content);
                } else if (sender.equals(username)) {
                    chatArea.addMyMessage(formattedTime, content);
                } else {
                    chatArea.addOtherMessage(sender, formattedTime, content);
                }
            } else {
                chatArea.addServerMessage(message);
            }
        });
    }

    private void sendMessage() {
        String message = chatArea.getInputText().trim();
        if (!message.isEmpty()) {
            if (out != null) {
                out.println(message);
                chatArea.clearInputText();
            } else {
                chatArea.addServerMessage("Offline. Pulse failed.");
            }
        }
    }

    private void disconnect() {
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
