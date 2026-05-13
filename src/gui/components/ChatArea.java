package gui.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class ChatArea extends BorderPane {

    private VBox chatBox;
    private ScrollPane chatScrollPane;
    private TextField inputField;
    private Label activeMembersLabel;
    private int messageCount = 0;

    public ChatArea(Runnable onSendAction) {
        getStyleClass().add("chat-area-container");

        // 1. Chat Header
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("chat-header");
        header.setPrefHeight(64);

        Label hashIcon = new Label("#");
        hashIcon.setStyle("-fx-text-fill: -app-on-surface-variant; -fx-font-size: 24px; -fx-font-weight: bold;");

        VBox titleBox = new VBox(2);
        Label channelName = new Label("tcp-optimization");
        channelName.getStyleClass().add("chat-channel-name");
        Label channelDesc = new Label("Low-level stack discussions and performance tuning");
        channelDesc.getStyleClass().add("chat-channel-desc");
        titleBox.getChildren().addAll(channelName, channelDesc);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox rightIcons = new HBox(20);
        rightIcons.setAlignment(Pos.CENTER);
        String[] icons = {"📞", "📹", "📌", "⋮"};
        for (String icon : icons) {
            Label l = new Label(icon);
            l.setStyle("-fx-text-fill: -app-on-surface-variant; -fx-font-size: 18px; -fx-cursor: hand;");
            rightIcons.getChildren().add(l);
        }

        header.getChildren().addAll(hashIcon, titleBox, spacer, rightIcons);
        setTop(header);

        // 2. Message List (Center)
        chatBox = new VBox(20);
        chatBox.getStyleClass().add("message-list");
        chatBox.setStyle("-fx-background-color: transparent;");

        chatScrollPane = new ScrollPane(chatBox);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.getStyleClass().add("chat-scroll-pane");
        chatScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        chatBox.heightProperty().addListener((observable, oldValue, newValue) -> chatScrollPane.setVvalue(1.0));

        setCenter(chatScrollPane);

        // 3. Input Area (Bottom)
        VBox bottomWrapper = new VBox();
        bottomWrapper.setPadding(new Insets(20));
        bottomWrapper.setAlignment(Pos.CENTER);

        HBox inputContainer = new HBox(10);
        inputContainer.getStyleClass().add("input-area-glass");
        inputContainer.setAlignment(Pos.CENTER);
        inputContainer.setMaxWidth(1000);

        Button addBtn = new Button("+");
        addBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: -app-on-surface-variant; -fx-font-size: 20px;");

        inputField = new TextField();
        inputField.setPromptText("Send a message...");
        inputField.getStyleClass().add("input-field-custom");
        HBox.setHgrow(inputField, Priority.ALWAYS);

        HBox inputActions = new HBox(10);
        inputActions.setAlignment(Pos.CENTER);
        Label emoji = new Label("😊");
        Label attach = new Label("📎");
        emoji.setStyle("-fx-text-fill: -app-on-surface-variant; -fx-font-size: 18px; -fx-cursor: hand;");
        attach.setStyle("-fx-text-fill: -app-on-surface-variant; -fx-font-size: 18px; -fx-cursor: hand;");
        
        Button sendBtn = new Button("➤");
        sendBtn.getStyleClass().add("send-button");
        sendBtn.setPrefSize(40, 40);

        inputActions.getChildren().addAll(emoji, attach, sendBtn);
        inputContainer.getChildren().addAll(addBtn, inputField, inputActions);
        
        bottomWrapper.getChildren().add(inputContainer);
        setBottom(bottomWrapper);

        // Action Handlers
        sendBtn.setOnAction(e -> onSendAction.run());
        inputField.setOnAction(e -> onSendAction.run());
    }

    public void setActiveMembersCount(int count) {
        // This is now handled in the Sidebar in ChatClientGUI
    }

    public String getInputText() {
        return inputField.getText();
    }

    public void clearInputText() {
        inputField.clear();
    }

    public void addMyMessage(String time, String message) {
        VBox messageCard = MessageBubble.create("YOU", time, message, true);
        chatBox.getChildren().add(messageCard);
        messageCount++;
    }

    public void addOtherMessage(String sender, String time, String message) {
        VBox messageCard = MessageBubble.create(sender, time, message, false);
        chatBox.getChildren().add(messageCard);
        messageCount++;
    }

    public void addServerMessage(String message) {
        HBox container = new HBox();
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(10, 0, 10, 0));

        Label content = new Label(message.toUpperCase());
        content.getStyleClass().add("message-server");

        container.getChildren().add(content);
        chatBox.getChildren().add(container);
    }
}
