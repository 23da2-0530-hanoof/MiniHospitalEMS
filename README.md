# Mini Hospital Emergency Management System (EMS) 🏥

A modern, high-performance Hospital Emergency Management System powered by custom **Java Data Structures** engine and an interactive **Web Visualizer Dashboard**.

---

## 📌 Overview

**MiniHospitalEMS** demonstrates real-world application of foundational computer science data structures in a healthcare environment. The application handles patient registration, emergency triage queuing, treatment tracking, and visit histories using zero external data structure libraries.

It features:
- A pure **Java Backend Engine** operating custom data structures in memory.
- An embedded **HTTP REST Server** providing real-time JSON APIs.
- A modern **Web Dashboard** with real-time graphical visualization of Binary Search Trees, FIFO Queues, LIFO Stacks, and Singly Linked Lists.
- An automated **Unit Test Suite** covering all data structure operations.

---

## ⚡ Data Structures & Algorithm Complexities

The core system relies on four fundamental data structures designed from scratch:

| Data Structure | Implementation File | Primary Use Case | Time Complexity |
| :--- | :--- | :--- | :--- |
| **Binary Search Tree (BST)** | [`src/datastructures/BinarySearchTree.java`](src/datastructures/BinarySearchTree.java) | Fast patient lookup, insertion, and ordered indexing by Patient ID. | **Insert**: $O(\log n)$<br>**Search**: $O(\log n)$<br>**Delete**: $O(\log n)$<br>**In-Order**: $O(n)$ |
| **Emergency Queue (FIFO)** | [`src/datastructures/EmergencyQueue.java`](src/datastructures/EmergencyQueue.java) | Triage emergency queue managing incoming patients (First-In, First-Out). | **Enqueue**: $O(1)$<br>**Dequeue**: $O(1)$<br>**Peek**: $O(1)$ |
| **Treatment Stack (LIFO)** | [`src/datastructures/TreatmentStack.java`](src/datastructures/TreatmentStack.java) | Completed treatment history log and undo mechanism (Last-In, First-Out). | **Push**: $O(1)$<br>**Pop**: $O(1)$<br>**Peek**: $O(1)$ |
| **Singly Linked List** | [`src/datastructures/SinglyLinkedList.java`](src/datastructures/SinglyLinkedList.java) | Per-patient sequential record of historical hospital visits. | **Add**: $O(1)$<br>**Search**: $O(n)$<br>**Remove**: $O(n)$ |

### Detailed Breakdown

#### 1. Binary Search Tree (BST)
- **Node Structure**: `BSTNode` contains `Patient` data, `left` child, and `right` child pointers.
- **Key Features**:
  - Insert patient with automatic binary search positioning based on numeric `patientId`.
  - Duplicate Patient ID rejection.
  - Delete operation supporting all three cases: **leaf node**, **single-child node**, and **two-children node** (using in-order successor).
  - In-order traversal returning sorted patient array.
  - Hierarchical JSON exporter for visual tree rendering.

#### 2. Emergency Queue (FIFO)
- **Node Structure**: `QueueNode` contains `Patient` data and `next` node pointer.
- **Key Features**:
  - Enqueue adds new patient to `rear`.
  - Dequeue removes urgent patient from `front`.
  - Constant time $O(1)$ operation for both enqueue and dequeue.

#### 3. Treatment Stack (LIFO)
- **Node Structure**: `StackNode` contains `TreatmentRecord` data and `next` node pointer.
- **Key Features**:
  - Push adds completed treatment record to `top`.
  - Pop removes and returns most recent treatment from `top`.
  - Provides history tracking and undo capabilities for recent medical actions.

#### 4. Singly Linked List
- **Node Structure**: `Node` contains `VisitRecord` data and `next` node pointer.
- **Key Features**:
  - Dynamic visit history attached directly inside each `Patient` object.
  - New visits inserted at head ($O(1)$ prepend).
  - Case-insensitive search and removal by `visitId`.

---

## 📁 Repository Structure

```text
MiniHospitalEMS/
├── bin/                             # Output directory for compiled .class files
├── src/                             # Backend Java source files
│   ├── Main.java                    # Entry point: Server launcher & CLI test mode
│   ├── datastructures/              # Custom Data Structure implementations
│   │   ├── BinarySearchTree.java    # BST implementation
│   │   ├── EmergencyQueue.java      # Emergency Queue (FIFO)
│   │   ├── TreatmentStack.java      # Treatment Stack (LIFO)
│   │   └── SinglyLinkedList.java    # Singly Linked List
│   ├── model/                       # Domain Entities
│   │   ├── Patient.java             # Patient entity
│   │   ├── VisitRecord.java         # Visit record entity
│   │   └── TreatmentRecord.java     # Treatment record entity
│   ├── service/                     # Service Layer
│   │   └── HospitalManager.java     # Core manager bridging data structures
│   └── server/                      # HTTP Server Layer
│       └── HospitalHttpServer.java  # Embedded Sun HTTP Server & REST endpoints
├── test/                            # Unit Test Suite
│   ├── TestRunner.java              # Automated Test Suite Runner
│   └── datastructures/              # Data structure test cases
│       ├── BinarySearchTreeTest.java
│       ├── EmergencyQueueTest.java
│       ├── TreatmentStackTest.java
│       └── SinglyLinkedListTest.java
├── web/                             # Web Frontend Visualizer
│   ├── index.html                   # Visualizer Dashboard UI
│   ├── styles.css                   # Glassmorphism dark mode styles
│   └── app.js                       # Interactive JS controller
├── .gitignore                       # Git ignore configuration
├── run.bat                          # Batch script to compile & run application
├── test.bat                         # Batch script to compile & run unit tests
└── README.md                        # Documentation
```

---

## 🚀 Getting Started

### Prerequisites
- **Java Development Kit (JDK 11 or higher)** installed and configured in your system `PATH`.

---

### 🏃 Running the Application

#### Method 1: Using `run.bat` (Windows)
Double-click `run.bat` or run in terminal:
```cmd
run.bat
```

#### Method 2: Manual Terminal Commands
Compile all Java source files:
```bash
javac -d bin src/model/*.java src/datastructures/*.java src/service/*.java src/server/*.java src/Main.java
```
Run the application server:
```bash
java -cp bin Main
```

Once running, open your web browser at:
👉 **`http://localhost:8080`**

---

### 🧪 Running Unit Tests

The repository includes standalone unit tests for **BST**, **Queue**, **Stack**, and **Singly Linked List**.

#### Method 1: Using `test.bat` (Windows)
```cmd
test.bat
```

#### Method 2: Manual Terminal Test Command
Compile source files and test suite:
```bash
javac -d bin src/model/*.java src/datastructures/*.java src/service/*.java src/server/*.java test/datastructures/*.java test/TestRunner.java
```
Run the test runner:
```bash
java -cp bin test.TestRunner
```

#### Method 3: CLI Verification Mode
You can also run quick CLI verification mode via `Main`:
```bash
java -cp bin Main --test
```

---

## 📡 REST API Specifications

The embedded HTTP server exposes the following JSON API endpoints on port `8080`:

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/patients` | Returns list of all patients (in-order BST order). |
| `GET` | `/api/patients/search?id={id}` | Search patient by ID from BST. |
| `POST` | `/api/patients/add` | Register new patient into BST & Emergency Queue. |
| `POST` | `/api/patients/delete` | Delete patient by ID from BST. |
| `GET` | `/api/queue` | Returns current Emergency Queue (FIFO). |
| `POST` | `/api/queue/treat` | Dequeue front patient, process treatment, and push to Treatment Stack. |
| `GET` | `/api/stack` | Returns Treatment History Stack (LIFO). |
| `POST` | `/api/stack/pop` | Pop top treatment record from Stack. |
| `GET` | `/api/visits?patientId={id}` | Get visit history linked list for a patient. |
| `POST` | `/api/visits/add` | Add a new visit record to a patient's Singly Linked List. |
| `POST` | `/api/visits/delete` | Remove a visit record from a patient's Singly Linked List. |
| `GET` | `/api/bst/tree` | Export hierarchical tree structure as JSON for graphical tree visualizer. |

---

## 🎨 Interactive Web Visualizer Dashboard

The included web visualizer provides:
1. **Interactive BST Canvas**: Dynamically renders nodes, left/right child edges, and root structure.
2. **Real-time Queue & Stack Monitors**: Displays FIFO queue order and LIFO stack states.
3. **Visit History Manager**: Allows expanding any patient to view their linked list of medical visits.
4. **Patient Management Panel**: Add, search, delete patients, and process emergency treatments seamlessly.

---

## 📝 License

Distributed under the MIT License. Feel free to use and modify for educational and project purposes.
