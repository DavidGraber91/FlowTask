# FlowTask-Navigator
A dynamic Android project workflow manager where the user chooses the next step instead of following a fixed pipeline. Built in Kotlin with AI-assisted developmen


![Android](https://img.shields.io/badge/platform-Android-green)
![Kotlin](https://img.shields.io/badge/language-Kotlin-blue)
![SQLite](https://img.shields.io/badge/database-SQLite-orange)
![Status](https://img.shields.io/badge/status-experimental-yellow)

TaskFlow Navigator is a dynamic project workflow manager for Android.

Unlike traditional task managers that enforce a fixed workflow, this application allows the user to **decide the next step of a project at any moment**.

The result is a flexible system that adapts to real-world workflows where the next action is often determined only after completing the previous one.

---

# Important Note

**All the code in this project was generated with the assistance of Large Language Models (LLMs).**

During development I made a conscious effort to:

- understand the architecture
- follow the logic of the implementation
- learn the development principles behind the generated code

The goal of this project is both **functional software** and **a learning experiment in AI-assisted development**.

---

# Screenshots

*(Add screenshots here after uploading images to the repo)*

Example structure:


Then reference them:

![Main Screen](screenshots/main_screen.png)

---

# Concept

Most task management tools assume a predefined pipeline.

This application follows a different model:

1. Every project always has **one current task**
2. When a task is completed, the user chooses **the next step**
3. Every step is stored in a **task history**

This creates a **dynamic workflow system**.

---

# Main Features

## Project List

The main screen displays all projects.

Features:

- Tab filtering by current task
- "All projects" tab
- Automatic tabs for every task type
- Floating button to create a new project

Each project card displays:

- Project name
- Current task
- Edit button
- Delete button

---

## Project Details

This is the central screen of the application.

Display:

- Project name
- Current task (highlighted)
- Task-specific note
- General project note

---

## Completing a Task

Pressing **Done** opens a dialog:

Options:

- Select next task
- Mark project as completed
- Edit master task list

When a task is selected:

- A new entry is inserted into the project history
- The task becomes the current step

---

## Task History Navigation

The application stores the **full history of project tasks**.

Interaction:

Swipe on the task title:

- Swipe right → previous task
- Swipe back → return to current task

History view is **read-only**.

---

## Navigation Between Filtered Projects

When entering a project from a filtered list:

Arrow buttons allow navigation to:

- next project with the same status
- previous project with the same status

---
