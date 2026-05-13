# Chat App - Socket Application 🚀

This project is a comprehensive Real-time Chat Application built using **Java**, **JavaFX** for the graphical user interface, and **TCP/IP Sockets** for network communication.

---

## 1. Technologies Used 🛠️
*   **Java (JDK 17+):** The core programming language.
*   **JavaFX:** Used to build a modern and responsive Graphical User Interface (GUI).
*   **Java Sockets (TCP/IP):** For real-time, reliable message delivery between the Client and Server.
*   **CSS (JavaFX CSS):** To implement the "Modern Dark Mode" design system.
*   **Multithreading:** Enabling the Server to handle multiple concurrent user connections without performance degradation.

---

## 2. System Architecture 🧠

### A. Client-Server Model:
1.  **Server:** Acts as the central communication hub. It listens on a specific port and manages incoming connections. For every connected client, it spawns a dedicated thread to handle their communication.
2.  **Client:** The user-facing application. It connects to the server, sends messages, and receives broadcasts from other users instantly.

### B. UI Component Logic:
The interface is modularized into several key components:
*   **Side Rail:** A slim vertical navigation bar containing utility icons.
*   **User Sidebar:** Displays the list of currently active nodes (online users).
*   **Chat Area:** The primary interaction zone, featuring a scrollable message list and a stylized input panel.
*   **Message Bubbles:** A dynamic factory system that generates visual containers for messages based on the sender (Self, Other, or Server).

---

## 3. Design Philosophy ✨
The application features a professional **Modern Dark Mode**:
*   **Background:** Deep dark tones (#0b0c0d) are used to reduce eye strain and provide a premium feel.
*   **Light Bubbles:** Messages are rendered in high-contrast light colors (Off-white for incoming, Cyan for outgoing) to ensure perfect readability.
*   **Layouts:** Utilizing `HBox` and `VBox` containers for a flexible and structured layout.

---

## 4. Code Breakdown 💻

### `src/gui/ChatClientGUI.java`
The main client-side controller responsible for:
1.  Building the application layout and UI hierarchy.
2.  Establishing the Socket connection to the server.
3.  Updating UI components safely via `Platform.runLater()` when new data arrives from the network thread.

### `src/gui/style.css`
Contains the entire design system, including color palettes, glassmorphism effects, and component styling.

### `src/server/ServerApp.java`
Manages the `ServerSocket`, handles user registration, and broadcasts messages to all connected clients.

---

## 5. How to Run 🏃‍♂️
1.  **Start the Server:** Run `ServerApp.java` first to open the communication port.
2.  **Launch Clients:** Run `Main.java` one or more times to open multiple user instances.
3.  **Start Chatting:** Every message sent will be broadcasted to all active instances in real-time.

---

## 6. Key Features 🌟
*   **Real-time Broadcasting:** Instant delivery of messages to all connected users.
*   **Premium UI:** A sleek, Discord-inspired design with modern aesthetics.
*   **Dynamic User Tracking:** The sidebar updates automatically as users join or leave the chat.
*   **Robust Networking:** Built-in error handling to manage connection drops gracefully.

---
**This project serves as a practical implementation of advanced network programming and modern UI design patterns.**
