package calculator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.List;

public class TodoApp extends JFrame {

    private DefaultListModel<Task> model = new DefaultListModel<>();
    private JList<Task> list = new JList<>(model);
    private Storage storage = new Storage();
    private List<Task> tasks;

    private JTextField titleField = new JTextField(20);
    private JTextField descField = new JTextField(20);
    private JComboBox<String> categoryBox = new JComboBox<>(new String[]{"General", "Work", "Personal", "Shopping", "Other"});
    private JComboBox<Task.Priority> priorityBox = new JComboBox<>(Task.Priority.values());
    private JSpinner dueSpinner;
    private JCheckBox completedBox = new JCheckBox("Completed");

    private JComboBox<String> sortBox = new JComboBox<>(new String[]{"None", "Priority", "Due Date", "Title"});
    private JButton themeBtn = new JButton("Dark Mode");

    private boolean darkMode = false;

    public TodoApp() {
        setTitle("TODO List - Swing Enhanced");
        setSize(700, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        loadTasks();

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                saveTasks();
            }
        });
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(root);

        list.setCellRenderer(new TaskCellRenderer());
        JScrollPane scroll = new JScrollPane(list);
        root.add(scroll, BorderLayout.CENTER);

        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setPreferredSize(new Dimension(320, 0));

        right.add(buildInputPanel());
        right.add(Box.createVerticalStrut(10));
        right.add(buildButtonsPanel());
        right.add(Box.createVerticalStrut(10));
        right.add(buildSortThemePanel());
        right.add(Box.createVerticalGlue());

        root.add(right, BorderLayout.EAST);

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) editSelectedTask();
            }
        });
    }

    private JPanel buildInputPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        p.add(new JLabel("Title:"), c);
        c.gridx = 1;
        p.add(titleField, c);

        c.gridx = 0; c.gridy = 1;
        p.add(new JLabel("Description:"), c);
        c.gridx = 1;
        p.add(descField, c);

        c.gridx = 0; c.gridy = 2;
        p.add(new JLabel("Category:"), c);
        c.gridx = 1;
        p.add(categoryBox, c);

        c.gridx = 0; c.gridy = 3;
        p.add(new JLabel("Priority:"), c);
        c.gridx = 1;
        p.add(priorityBox, c);

        c.gridx = 0; c.gridy = 4;
        p.add(new JLabel("Due Date:"), c);

        Date initDate = new Date();
        SpinnerDateModel sdm = new SpinnerDateModel(initDate, null, null, Calendar.DAY_OF_MONTH);
        dueSpinner = new JSpinner(sdm);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dueSpinner, "yyyy-MM-dd");
        dueSpinner.setEditor(editor);
        c.gridx = 1;
        p.add(dueSpinner, c);

        c.gridx = 1; c.gridy = 5;
        p.add(completedBox, c);

        return p;
    }

    private JPanel buildButtonsPanel() {
        JPanel p = new JPanel(new GridLayout(2, 2, 6, 6));

        JButton addBtn = new JButton("Add Task");
        JButton editBtn = new JButton("Edit Tasks");
        JButton delBtn = new JButton("Delete Task");
        JButton markBtn = new JButton("Toggle Complete");

        addBtn.addActionListener(e -> addTask());
        editBtn.addActionListener(e -> editSelectedTask());
        delBtn.addActionListener(e -> deleteSelectedTask());
        markBtn.addActionListener(e -> toggleCompleteSelected());

        p.add(addBtn); p.add(editBtn); p.add(delBtn); p.add(markBtn);
        return p;
    }

    private JPanel buildSortThemePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        p.add(new JLabel("Sort by:"), c);
        c.gridx = 1;
        p.add(sortBox, c);

        c.gridx = 0; c.gridy = 1;
        p.add(themeBtn, c);

        sortBox.addActionListener(e -> applySort());
        themeBtn.addActionListener(e -> toggleTheme());

        return p;
    }

    private void addTask() {
        String title = titleField.getText().trim();
        String desc = descField.getText().trim();
        String cat = (String) categoryBox.getSelectedItem();
        if (!validateTaskInput(title, desc, cat)) return;
        Date d = (Date) dueSpinner.getValue();
        LocalDate due = Instant.ofEpochMilli(d.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
        Task.Priority pr = (Task.Priority) priorityBox.getSelectedItem();

        Task t = new Task(title, desc, cat, due, pr);
        tasks.add(t);
        refreshModel();
        clearInputs();
    }

    private boolean validateTaskInput(String title, String description, String category) {
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title is required.");
            return false;
        }
        if (title.length() > Task.MAX_TITLE_LENGTH) {
            JOptionPane.showMessageDialog(this, "Title cannot exceed " + Task.MAX_TITLE_LENGTH + " characters.");
            return false;
        }
        if (description.length() > Task.MAX_DESCRIPTION_LENGTH) {
            JOptionPane.showMessageDialog(this, "Description cannot exceed " + Task.MAX_DESCRIPTION_LENGTH + " characters.");
            return false;
        }
        if (category != null && category.length() > Task.MAX_CATEGORY_LENGTH) {
            JOptionPane.showMessageDialog(this, "Category cannot exceed " + Task.MAX_CATEGORY_LENGTH + " characters.");
            return false;
        }
        return true;
    }

    private void editSelectedTask() {
        int idx = list.getSelectedIndex();
        if (idx == -1) {
            JOptionPane.showMessageDialog(this, "Select a task to edit");
            return;
        }

        Task t = model.getElementAt(idx);

        titleField.setText(t.getTitle());
        descField.setText(t.getDescription());
        categoryBox.setSelectedItem(t.getCategory());
        priorityBox.setSelectedItem(t.getPriority());
        completedBox.setSelected(t.isCompleted());

        Date date = Date.from(t.getDueDate().atStartOfDay(ZoneId.systemDefault()).toInstant());
        dueSpinner.setValue(date);

        int option = JOptionPane.showConfirmDialog(this, buildInputPanelForDialog(),
                "Edit Task", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            String newTitle = titleField.getText().trim();
            String newDescription = descField.getText().trim();
            String newCategory = (String) categoryBox.getSelectedItem();
            if (!validateTaskInput(newTitle, newDescription, newCategory)) return;

            t.setTitle(newTitle);
            t.setDescription(newDescription);
            t.setCategory(newCategory);
            Date d = (Date) dueSpinner.getValue();
            t.setDueDate(Instant.ofEpochMilli(d.getTime()).atZone(ZoneId.systemDefault()).toLocalDate());
            t.setPriority((Task.Priority) priorityBox.getSelectedItem());
            t.setCompleted(completedBox.isSelected());

            refreshModel();
            clearInputs();
        } else {
            clearInputs();
        }
    }

    private JPanel buildInputPanelForDialog() {
        return buildInputPanel();
    }

    private void deleteSelectedTask() {
        int idx = list.getSelectedIndex();
        if (idx == -1) {
            JOptionPane.showMessageDialog(this, "Select a task to delete");
            return;
        }

        Task t = model.getElementAt(idx);
        int r = JOptionPane.showConfirmDialog(this, "Delete task: " + t.getTitle() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);

        if (r == JOptionPane.YES_OPTION) {
            tasks.remove(t);
            refreshModel();
        }
    }

    private void toggleCompleteSelected() {
        int idx = list.getSelectedIndex();
        if (idx == -1) {
            JOptionPane.showMessageDialog(this, "Select a task");
            return;
        }
        Task t = model.getElementAt(idx);
        t.setCompleted(!t.isCompleted());
        refreshModel();
    }

    private void clearInputs() {
        titleField.setText("");
        descField.setText("");
        categoryBox.setSelectedIndex(0);
        priorityBox.setSelectedIndex(1);
        dueSpinner.setValue(new Date());
        completedBox.setSelected(false);
    }

    private void loadTasks() {
        tasks = storage.load();
        refreshModel();
    }

    private void saveTasks() {
        storage.save(new ArrayList<>(tasks));
    }

    private void refreshModel() {
        model.clear();
        for (Task t : tasks) model.addElement(t);
    }

    private void applySort() {
        String s = (String) sortBox.getSelectedItem();
        if ("Priority".equals(s)) {
            tasks.sort(Comparator.comparing(Task::getPriority).reversed());
        } else if ("Due Date".equals(s)) {
            tasks.sort(Comparator.comparing(Task::getDueDate));
        } else if ("Title".equals(s)) {
            tasks.sort(Comparator.comparing(Task::getTitle, String.CASE_INSENSITIVE_ORDER));
        }
        refreshModel();
    }

    private void toggleTheme() {
        darkMode = !darkMode;

        if (darkMode) {
            themeBtn.setText("Light Mode");
            UIManager.put("Panel.background", new Color(45, 45, 45));
            UIManager.put("List.background", new Color(60, 60, 60));
            UIManager.put("List.foreground", Color.WHITE);
            UIManager.put("Label.foreground", Color.WHITE);
            UIManager.put("Button.background", new Color(80, 80, 80));
            UIManager.put("Button.foreground", Color.WHITE);
            UIManager.put("TextField.background", new Color(70, 70, 70));
            UIManager.put("TextField.foreground", Color.WHITE);
            UIManager.put("ComboBox.background", new Color(70, 70, 70));
            UIManager.put("ComboBox.foreground", Color.WHITE);

        } else {
            themeBtn.setText("Dark Mode");

            Color bg = new Color(245, 245, 250);
            Color controlBg = new Color(255, 255, 255);
            Color fg = new Color(30, 30, 30);
            Color buttonBg = new Color(240, 240, 255);
            Color highlight = new Color(220, 235, 255);

            UIManager.put("Panel.background", bg);
            UIManager.put("List.background", controlBg);
            UIManager.put("List.foreground", fg);
            UIManager.put("Label.foreground", fg);
            UIManager.put("Button.background", buttonBg);
            UIManager.put("Button.foreground", fg);
            UIManager.put("TextField.background", controlBg);
            UIManager.put("TextField.foreground", fg);
            UIManager.put("ComboBox.background", controlBg);
            UIManager.put("ComboBox.foreground", fg);

            UIManager.put("List.selectionBackground", highlight);
            UIManager.put("List.selectionForeground", fg);
        }

        SwingUtilities.updateComponentTreeUI(this);
        this.repaint();
    }

    private class TaskCellRenderer extends JPanel implements ListCellRenderer<Task> {

        private JLabel title = new JLabel();
        private JLabel meta = new JLabel();
        private JLabel desc = new JLabel();
        private JPanel leftIcon = new JPanel() {
            public Dimension getPreferredSize() {
                return new Dimension(14, 14);
            }
        };

        public TaskCellRenderer() {
            setLayout(new BorderLayout(6, 6));

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);

            title.setFont(title.getFont().deriveFont(Font.BOLD, 13f));
            meta.setFont(meta.getFont().deriveFont(Font.PLAIN, 11f));
            desc.setFont(desc.getFont().deriveFont(Font.PLAIN, 11f));

            top.add(title, BorderLayout.WEST);
            top.add(meta, BorderLayout.EAST);

            JPanel center = new JPanel(new BorderLayout());
            center.setOpaque(false);
            center.add(top, BorderLayout.NORTH);
            center.add(desc, BorderLayout.SOUTH);

            leftIcon.setBorder(new EmptyBorder(6, 6, 6, 6));

            add(leftIcon, BorderLayout.WEST);
            add(center, BorderLayout.CENTER);
            setBorder(new EmptyBorder(6, 6, 6, 6));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Task> list, Task value, int index, boolean isSelected, boolean cellHasFocus) {

            title.setText(value.getTitle());
            meta.setText(value.getCategory() + " • " + value.getPriority() + " • " + value.getDueDate());
            desc.setText(value.getDescription());

            if (value.isCompleted()) {
                title.setForeground(new Color(120, 180, 120));
            } else {
                title.setForeground(isSelected ? list.getSelectionForeground() : list.getForeground());
            }

            Color bg;
            if (value.getPriority() == Task.Priority.HIGH) bg = new Color(200, 50, 50);
            else if (value.getPriority() == Task.Priority.MEDIUM) bg = new Color(220, 140, 20);
            else bg = new Color(80, 160, 80);

            leftIcon.setBackground(bg);
            leftIcon.setOpaque(true);

            setBackground(isSelected ? list.getSelectionBackground() : list.getBackground());

            return this;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            TodoApp app = new TodoApp();
            app.setVisible(true);
        });
    }
}
