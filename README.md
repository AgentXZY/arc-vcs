# ARC VCS 🚀

A lightweight, custom Version Control System built from scratch in **Java** using **Spring Boot** and **Picocli**.

Built to learn how Git works under the hood—handling file hashing, staging index management, commit trees, and status tracking.

---

## 🛠️ Features

* **`arc init`** — Initializes a new `.arc` repository.
* **`arc add <file>`** — Stages files or directories into `.arc/index`.
* **`arc status`** — Shows untracked, staged, and modified files with ANSI colors.
* **`arc commit -m "msg"`** — Saves staged snapshots to internal objects and updates `HEAD`.
* **`arc log`** — Views commit history (supports the `--oneline` flag).
* **`.arcignore`** — Ignores designated files and folders during directory scans.

---

## 📁 Repository Architecture

```text
.arc/
├── HEAD       # Points to the latest commit hash
├── index      # Stores staged paths and SHA-1 hashes
└── objects/   # Contains raw file blobs and commit snapshots
```

---

## ⚙️ How to Run

Clone the repository or open the project in your preferred IDE:

* IntelliJ IDEA
* Eclipse
* VS Code

### Build with Maven

```bash
mvn clean install
```

### Run Commands

Pass commands as application arguments:

```bash
arc init
arc status
arc add .
arc commit -m "initial commit"
arc log
```

---

## 💻 Technical Details

| Technology            | Details              |
| --------------------- | -------------------- |
| **Language**          | Java 17+             |
| **Frameworks**        | Spring Boot, Picocli |
| **Build Tool**        | Maven                |
| **Hashing Algorithm** | SHA-1                |

---

## 🎯 Purpose

ARC VCS was built as a learning project to understand the fundamental concepts behind version control systems such as Git, including:

* Content-addressable storage
* File hashing
* Staging areas and indexes
* Blob storage
* Commit snapshots
* Commit history
* Repository state tracking
* Ignored file handling

The project focuses on implementing these concepts from scratch rather than relying on existing Git libraries.
