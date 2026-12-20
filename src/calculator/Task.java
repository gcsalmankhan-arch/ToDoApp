package calculator;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Task implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int MAX_TITLE_LENGTH = 120;
    public static final int MAX_DESCRIPTION_LENGTH = 1000;
    public static final int MAX_CATEGORY_LENGTH = 60;

    public enum Priority { LOW, MEDIUM, HIGH }

    private String title;
    private String description;
    private String category;
    private LocalDate dueDate;
    private Priority priority;
    private boolean completed;

    public Task(String title, String description, String category, LocalDate dueDate, Priority priority) {
        setTitle(title);
        setDescription(description);
        setCategory(category);
        setDueDate(dueDate);
        setPriority(priority);
        this.completed = false;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public LocalDate getDueDate() { return dueDate; }
    public Priority getPriority() { return priority; }
    public boolean isCompleted() { return completed; }

    public void setTitle(String title) {
        String value = title == null ? "" : title.trim();
        if (value.isEmpty() || value.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Title must contain 1-" + MAX_TITLE_LENGTH + " characters.");
        }
        this.title = value;
    }

    public void setDescription(String description) {
        String value = description == null ? "" : description.trim();
        if (value.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException("Description cannot exceed " + MAX_DESCRIPTION_LENGTH + " characters.");
        }
        this.description = value;
    }

    public void setCategory(String category) {
        String value = category == null ? "General" : category.trim();
        if (value.isEmpty()) value = "General";
        if (value.length() > MAX_CATEGORY_LENGTH) {
            throw new IllegalArgumentException("Category cannot exceed " + MAX_CATEGORY_LENGTH + " characters.");
        }
        this.category = value;
    }

    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public void setPriority(Priority priority) {
        if (priority == null) throw new IllegalArgumentException("Priority is required.");
        this.priority = priority;
    }

    public void setCompleted(boolean completed) { this.completed = completed; }

    public boolean hasValidData() {
        return title != null && !title.trim().isEmpty() && title.length() <= MAX_TITLE_LENGTH
                && description != null && description.length() <= MAX_DESCRIPTION_LENGTH
                && category != null && !category.trim().isEmpty() && category.length() <= MAX_CATEGORY_LENGTH
                && priority != null;
    }

    @Override
    public String toString() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String due = dueDate == null ? "No due" : dueDate.format(f);
        String c = category == null || category.isEmpty() ? "General" : category;
        return (completed ? "[✓] " : "[ ] ") + title + "  • " + c + " • " + priority + " • " + due;
    }
}
