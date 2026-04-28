# 📝 Java Swing Todo Application

A comprehensive, fully functional To-Do List application built using **Java** and the **Swing GUI framework**. This application features task management, priority-based color coding, and persistent data storage.

## ✨ Features

- **Core Task Management**: Add, edit, delete, and track the status of your tasks.
- **Priority System**: Categorize tasks by priority (Low, Medium, High) with visual color indicators.
- **Persistent Storage**: Tasks are automatically saved to `tasks.dat` and loaded upon startup.
- **Search & Filtering**: Quickly find tasks using the built-in search functionality.
- **Progress Tracking**: Visual indicators for task completion.
- **Responsive UI**: A clean and modern desktop interface built with Java Swing.

## 🚀 Getting Started

### Prerequisites

- **Java Development Kit (JDK) 8 or higher** installed on your system.

### How to Run

1.  **Clone the repository**:
    ```bash
    git clone https://github.com/abhishek-kr07/to-do-app.git
    cd to-do-app
    ```

2.  **Run the application**:
    On Windows, you can simply run the provided batch file:
    ```cmd
    run.bat
    ```
    Alternatively, compile and run manually:
    ```bash
    javac -d out src/*.java src/model/*.java src/manager/*.java src/ui/*.java
    java -cp out Main
    ```

## 📂 Project Structure

- `src/Main.java`: The entry point of the application.
- `src/model/`: Contains data models like `Task`, `Priority`, and `Status`.
- `src/manager/`: Handles logic and data persistence (`TaskManager`).
- `src/ui/`: Contains the GUI components (`MainFrame`, `TaskDialog`, `TaskTableModel`).
- `tasks.dat`: The local data file where tasks are stored.

## 🛠️ Built With

- **Java** - Programming language.
- **Swing** - GUI Toolkit.

## 👤 Author

- **Abhishek** - [abhishek-kr07](https://github.com/abhishek-kr07)

---
*Created as part of a Java development project.*
