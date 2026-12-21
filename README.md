EXPERIMENT #15: OPEN-ENDED LAB REPORT
Developing a TODO List Application in Java (Using Swing)

1. Abstract 
This lab implements a desktop TODO list application in Java using Swing. The application demonstrates object-oriented design (classes, encapsulation, simple use of polymorphism and composition), GUI programming, basic persistence (serialization), and common UI/UX functions: create, read, update, delete (CRUD), categorize tasks, set due dates, set priorities, sorting, toggle completion, and a light/dark theme. The project fulfills CLO-2 (design & requirements) and CLO-4 (implementation & demonstration).
	
2. Objectives (mapped to CLOs)
•	Functional objective: Build a working TODO list app that supports creating, reading, updating, deleting, prioritizing, categorizing, and persisting tasks. (CLO 2, CLO 4)
•	Design objective: Apply OOP concepts (classes, encapsulation, simple composition). (CLO 2)
•	Implementation objective: Create a Swing GUI and implement persistence and sorting. (CLO 4)
•	Project management: Use Git for version control (recommended). (CLO 4)

3. Tools & Technologies
•	Java SE 8+ (tested with Java 11+)
•	Swing (javax.swing) for GUI
•	Standard Java Serializable for persistence
•	IDE: Eclipse / IntelliJ IDEA/ NetBeans (recommended)
•	Git (for version control)
•	File system (user home) for storage file

4. Requirements & Features (complete and precise)
 
4.1 Functional Requirements
1.	Create / Add Task — User can create a task with:
o	Title (required)
o	Description (optional)
o	Category (one of: General, Work, Personal, Shopping, Other; user-selectable)
o	Due Date (yyyy-MM-dd)
o	Priority (LOW, MEDIUM, HIGH)
o	Completed flag (true/false)
2.	Read / View Tasks — Tasks are displayed in a scrollable list with a custom renderer showing title, category, priority, due date, description preview, and a colored icon that conveys priority.
 
3.	Update / Edit Task — Double-click a list item (or select and click Edit) to open an edit dialog where all fields can be updated. Changes immediately reflect in the list.
 
4.	Delete Task — Select a task and press Delete; confirmation dialog is shown before removal.
 
5.	Toggle Complete — Mark or unmark a task completed. Completed tasks visually differ (e.g., green title or checkmark).
 
6.	Persist Data — Save to disk in the user home directory at ~/.todoapp_task.dat using Java object serialization. Load at startup.
7.	Sort Tasks — Sorting options available: None, Priority, Due Date, Title. Sorting rearranges the in-memory list and updates the UI.
 
8.	Due Date Selection — JSpinner configured to edit date in yyyy-MM-dd format.
 
9.	Simple Icons & Priority Color — Left colored square (renderer) indicates priority: red for HIGH, orange for MEDIUM, green for LOW.
10.	Light/Dark Theme — A button toggles UIManager color overrides and updates the look and feel for a simple dark mode.
 
11.	Keyboard and Mouse Interaction — Double-click to edit, selection via mouse/keyboard, buttons for primary actions.
4.2 Non-Functional Requirements
•	Usability: Clear labels, validation for required title field, confirmation dialogs for destructive actions.
•	Portability: Runs on any platform with Java SE.
•	Persistence robustness: Basic (if file unreadable, app starts with empty list and prints stack trace to console).
•	Simplicity: No external libraries; minimal dependencies.
5. Architecture & Design
5.1 High-level view
•	UI Layer: TodoApp — builds Swing GUI, handles events, renders tasks via TaskCellRenderer.
•	Model Layer: Task class — data container for tasks.
•	Persistence Layer: Storage — load/save methods using Java serialization.
•	Data store (runtime): List<Task> tasks in TodoApp as the authoritative in-memory list; DefaultListModel<Task> used to back JList for display.
5.2 Class diagram (textual)
+----------------+          +---------------+          +------------+
|    TodoApp     |<>------->|   Task        |<--serial->| Storage    |
| - model:DLModel|          | - title:String|          | - file:Path|
| - list:JList   |          | - desc:String |          | +load():List|
| - tasks:List   |          | - category    |          | +save(...):void|
| +addTask()     |          | - dueDate     |          +------------+
| +editTask()    |          | - priority    |
| +deleteTask()  |          | - completed   |
+----------------+          +---------------+
•	<> indicates composition (TodoApp composes Task instances).
•	Storage uses serialized Task objects.
5.3 Data structures
•	ArrayList<Task> tasks for ordered collection, allows sorting and fast iteration.
•	DefaultListModel<Task> model for Swing’s JList integration.

6. Detailed Class Descriptions & Methods
6.1 Task (file: Task.java)
Purpose: model object that encapsulates task data.
Fields
•	String title — primary human label (required).
•	String description — optional detailed info.
•	String category — category string.
•	LocalDate dueDate — Java 8 date representing due date (can’t be null ideally — app uses current date if needed).
•	Priority priority — enum: LOW, MEDIUM, HIGH.
•	boolean completed — completion state.
•	Implements Serializable for persistence.
Important methods
•	getters/setters for each field (getTitle, setTitle, etc.)
•	public String toString() — summary used by list (includes completion, priority, due date, category). The renderer uses the Task fields directly but toString acts as fallback and for debugging.
Design notes
•	Using LocalDate avoids timezone problems for simple date-only fields.
•	serialVersionUID added for serialization stability.
6.2 Storage (file: Storage.java)
Purpose: Read/write ArrayList<Task> to disk.
Key fields
•	Path file — default location: Path.of(System.getProperty("user.home"), ".todoapp_task.dat").
Methods
•	ArrayList<Task> load() — if file exists, reads an ObjectInputStream and returns deserialized ArrayList<Task>. On error returns new empty list.
•	void save(ArrayList<Task> tasks) — writes tasks using ObjectOutputStream.
Design & safety
•	Basic error handling: exceptions are caught and printed (for lab scope). Production code should log and possibly migrate file versions or attempt recovery.
6.3 TodoApp (file: TodoApp.java)
Purpose: GUI and controller in one class (Option A: simple multi-file application).
Major instance variables
•	DefaultListModel<Task> model — list model for JList.
•	JList<Task> list — display component.
•	ArrayList<Task> tasks — backing list containing tasks.
•	GUI components: titleField, descField, categoryBox, priorityBox, dueSpinner, completedBox, sortBox, themeBtn.
Major methods
•	initComponents() — constructs GUI: layout, panels, listeners, cell renderer.
•	addTask() — reads fields, validates title, creates Task, appends to tasks, updates model.
•	editSelectedTask() — obtains selected Task, populates input fields, shows edit dialog, writes back changes on OK, then updates model.
•	deleteSelectedTask() — confirms deletion, removes from tasks, refreshes model.
•	toggleCompleteSelected() — toggles completion flag for selected task and refreshes model.
•	applySort() — sorts tasks depending on sortBox selection:
o	Priority: sort by Task.getPriority() (HIGH first), uses comparator and possibly .reversed().
o	Due Date: use Comparator.comparing(Task::getDueDate, Comparator.nullsLast(LocalDate::compareTo)).
o	Title: Comparator.comparing(Task::getTitle, String.CASE_INSENSITIVE_ORDER).
•	loadTasks() and saveTasks() — use Storage to persist tasks.
•	toggleTheme() — switches darkMode boolean and sets a series of UIManager values, then calls SwingUtilities.updateComponentTreeUI(this).
UI behavior
•	Double-clicking a list row triggers edit (MouseListener).
•	Window closing saves tasks (WindowAdapter on windowClosing).
Renderer
•	TaskCellRenderer (inner class) implements ListCellRenderer<Task> and builds a small panel per list item:
o	Left square (leftIcon) colored according to priority.
o	Title (bold), meta label with category/priority/due date, description in smaller gray text.
o	If selected, panel background changes; if completed, title gets greenish color.
•	This renderer provides a richer visualization than plain string items.
7. Persistence Format & Rationale
7.1 Format used
•	Java object serialization (ObjectOutputStream / ObjectInputStream) storing a ArrayList<Task>.
•	File: ~/.todoapp_task.dat
7.2 Why this format
•	Simplicity for lab scope, no external dependencies.
•	Keeps object graph intact (LocalDate, enums, strings).
•	Easy read/write with Serializable.
7.3 Limitations & improvements
•	Binary format → not human-readable.
•	Not forward/backward version-safe by default; if class changes, serialVersionUID helps but more advanced versioning is needed for production.
•	Suggested improvements:
o	Use JSON (Jackson / Gson) for human-readable persistence.
o	Use SQLite for structured queries.
o	Provide export/import (CSV/JSON).
8. User Manual / How to Run & Use (exact steps)
8.1 Project setup (Eclipse/IntelliJ)
1.	Create new Java project named TodoApp.
2.	In src create package todoapp (recommended).
3.	Add three files: Task.java, Storage.java, TodoApp.java with provided code.
4.	Set Java SDK to 8+ or 11+ in project settings.
8.2 Compilation
•	In IDE: build will compile automatically.
•	From command line (if using javac):
•	javac -d out src/*.java
•	java -cp out TodoApp
(adjust paths as needed)
8.3 Running
•	Run TodoApp.main() (right-click → Run As → Java Application in IDE).
•	The main window appears.
8.4 Normal usage flow
1.	Fill Title (required) — must not be blank.
2.	Optionally fill Description.
3.	Choose Category from dropdown.
4.	Choose Priority (LOW/MEDIUM/HIGH).
5.	Set Due Date using spinner (format yyyy-MM-dd).
6.	Optionally check Completed.
7.	Click Add Task — item appears in list.
8.	Edit: double-click an item or select + click Edit Task. Change fields in dialog; click OK.
9.	Delete: select and click Delete Task — confirm deletion.
10.	Toggle completion: select and click Toggle Complete (or edit and change Completed flag).
11.	Sorting: choose from Sort by dropdown to reorder tasks.
12.	Dark mode toggle: click Dark Mode / Light Mode button — UI updates.
8.5 Data persistence
•	On normal application close, tasks are automatically saved to ~/.todoapp_task.dat.
•	On next start, saved tasks are loaded automatically.
8.6 Git – Version Control Usage
Git was used to manage version control for the TODO List application by tracking changes made during development. The project’s Git repository was initialized inside NetBeans, allowing each update—such as adding new features, modifying code, or fixing errors—to be committed with meaningful messages. This helped maintain a clear history of progress and ensured that earlier versions could be restored if needed. By using Git’s built-in tools in NetBeans, the development process became more organized, traceable, and reliable, fulfilling the requirement of implementing proper version control within the project.
 

9. Testing Plan & Example Test Cases
9.1 Unit / Manual test cases (exhaustive)
1.	Add valid task
o	Steps: enter title "Buy milk", select priority HIGH, press Add.
o	Expected: Task appears, colored left icon red, title visible, no error.
2.	Add empty title
o	Steps: leave title empty, press Add.
o	Expected: Error dialog "Title is required", no add to list.
3.	Edit task
o	Steps: add task "A", select and edit to "B", change priority to LOW, click OK.
o	Expected: List shows "B" with green icon.
4.	Delete task
o	Steps: add then select delete.
o	Expected: Confirm dialog; after Yes, task removed.
5.	Toggle completed
o	Steps: select item, toggle complete.
o	Expected: Visual change (title color), internal flag completed flips.
6.	Persistence
o	Steps: create tasks, close app, re-open app.
o	Expected: Previously created tasks reappear.
7.	Sorting
o	Steps: add tasks with different priorities/dates/titles, choose each sort mode.
o	Expected: Order in list matches chosen sort.
8.	Dark mode
o	Steps: click dark mode.
o	Expected: UI background/text colors change, still functional.
9.	Double-click edit
o	Steps: double-click item.
o	Expected: Opens same edit dialog as Edit button.
10.	Malformed data file
o	Steps: manually replace data file with garbage then start app.
o	Expected: App catches exception, prints stack trace, and starts with empty list (no crash). (Current code prints stack trace; for better UX, show user-friendly error).
9.2 Edge cases
•	Null due date: current code always sets a date via spinner; we could allow null to mean "no due date".
•	Long descriptions: renderer truncates visually but supports full description in Task object.
•	Large number of tasks: JList handles many items but performance should be tested (10k+ might degrade UI responsiveness).
10. Algorithms & Complexity Analysis
•	Add Task: O(1) append to ArrayList and DefaultListModel. Rendering cost is linear in number of visible items when painting; negligible for small lists.
•	Delete Task: O(n) to remove from ArrayList (shift elements), O(1) in DefaultListModel.
•	Edit Task: O(1) update a task references; UI repaint is O(m) where m is visible rows.
•	Sort: Uses Collections.sort() which is O(n log n) comparisons.
•	Load / Save: Serialization cost O(n) proportional to number of tasks and size of object graph.
11. Security & Robustness Considerations
•	Serialization security: Deserializing untrusted data can be dangerous. This app assumes local trusted files. For production, prefer JSON or safe deserialization with class filtering.
•	File location: Uses user home. Permissions apply. Handle exceptions when unreadable.
•	Input validation: Only title required. More validation (due date in future, max lengths) can be added.
•	Concurrent access: Single-user app; no concurrency control. If multiple instances edit the same file, last write wins and data corruption may occur.




## Security hardening (assignment update)

- Deserialization is restricted with a Java `ObjectInputFilter` allowlist and limits on depth, references, arrays, and file size.
- Loaded task objects are validated before use.
- Task titles, descriptions, and categories have maximum lengths (120, 1000, and 60 characters).
- Task files are written through a temporary file and atomic replacement where supported. POSIX owner-only file permissions are applied where the platform supports them.
- `.gitignore` excludes build output, IDE metadata, logs, temporary files, and the local task data file.
- A CodeQL workflow is included for Java static analysis on pushes, pull requests, and a weekly schedule. It must be pushed to GitHub and its first run checked in the Actions/Security tabs.

The task file is not encrypted by this application. Protect the operating-system account and use full-disk encryption where available.
