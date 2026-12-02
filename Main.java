import java.util.*;

public class Main {
    public static void main(String[] args) {
        StudentApp app = new StudentApp();
        app.setVisible(true);
        app.render();
        Scenario.run(app);
    }
}

class EventLog {
    private static int counter = 0;

    static void log(String type, String message) {
        counter++;
        System.out.println(String.format("[%03d %-7s] %s", counter, type, message));
    }

    static int total() {
        return counter;
    }
}

abstract class AWTEvent {
    protected final Component source;

    AWTEvent(Component source) {
        this.source = source;
    }

    Component getSource() {
        return source;
    }
}

class ActionEvent extends AWTEvent {
    private final String command;

    ActionEvent(Component source, String command) {
        super(source);
        this.command = command;
    }

    String getActionCommand() {
        return command;
    }
}

class ItemEvent extends AWTEvent {
    private final String item;
    private final boolean selected;

    ItemEvent(Component source, String item, boolean selected) {
        super(source);
        this.item = item;
        this.selected = selected;
    }

    String getItem() {
        return item;
    }

    boolean isSelected() {
        return selected;
    }
}

class ChangeEvent extends AWTEvent {
    private final int value;

    ChangeEvent(Component source, int value) {
        super(source);
        this.value = value;
    }

    int getValue() {
        return value;
    }
}

class MouseEvent extends AWTEvent {
    private final int x, y, clickCount;

    MouseEvent(Component source, int x, int y, int clickCount) {
        super(source);
        this.x = x;
        this.y = y;
        this.clickCount = clickCount;
    }

    int getClickCount() {
        return clickCount;
    }

    int getX() {
        return x;
    }

    int getY() {
        return y;
    }
}

interface ActionListener {
    void actionPerformed(ActionEvent e);
}

interface ItemListener {
    void itemStateChanged(ItemEvent e);
}

interface ChangeListener {
    void stateChanged(ChangeEvent e);
}

interface MouseListener {
    void mouseClicked(MouseEvent e);

    void mouseEntered(MouseEvent e);

    void mouseExited(MouseEvent e);
}

abstract class MouseAdapter implements MouseListener {
    public void mouseClicked(MouseEvent e) {
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
    }
}

abstract class Component {
    protected final String name;
    protected boolean enabled = true;
    private final List<MouseListener> mouseListeners = new ArrayList<>();

    Component(String name) {
        this.name = name;
    }

    String getName() {
        return name;
    }

    void setEnabled(boolean enabled) {
        this.enabled = enabled;
        EventLog.log("STATE", describe() + (enabled ? " enabled" : " disabled"));
    }

    void addMouseListener(MouseListener l) {
        mouseListeners.add(l);
    }

    void mouseClick(int x, int y, int count) {
        if (!enabled) {
            EventLog.log("BLOCKED", describe() + " is disabled");
            return;
        }
        EventLog.log("MOUSE", "click(" + x + "," + y + ") x" + count + " on " + describe());
        MouseEvent e = new MouseEvent(this, x, y, count);
        for (MouseListener l : mouseListeners) l.mouseClicked(e);
    }

    void mouseEnter() {
        EventLog.log("MOUSE", "pointer entered " + describe());
        MouseEvent e = new MouseEvent(this, 0, 0, 0);
        for (MouseListener l : mouseListeners) l.mouseEntered(e);
    }

    void mouseExit() {
        EventLog.log("MOUSE", "pointer left " + describe());
        MouseEvent e = new MouseEvent(this, 0, 0, 0);
        for (MouseListener l : mouseListeners) l.mouseExited(e);
    }

    String describe() {
        return getClass().getSimpleName() + " '" + name + "'";
    }
}

class Label extends Component {
    private String text;

    Label(String name, String text) {
        super(name);
        this.text = text;
    }

    void setText(String text) {
        this.text = text;
        EventLog.log("STATUS", name + ": " + text);
    }

    String getText() {
        return text;
    }
}

class Button extends Component {
    private final List<ActionListener> listeners = new ArrayList<>();

    Button(String text) {
        super(text);
    }

    void addActionListener(ActionListener l) {
        listeners.add(l);
    }

    void click() {
        if (!enabled) {
            EventLog.log("BLOCKED", describe() + " is disabled");
            return;
        }
        EventLog.log("ACTION", "Button '" + name + "' clicked");
        fire(name);
    }

    protected void fire(String command) {
        ActionEvent e = new ActionEvent(this, command);
        for (ActionListener l : listeners) l.actionPerformed(e);
    }
}

class MenuItem extends Button {
    MenuItem(String label) {
        super(label);
    }

    void select() {
        EventLog.log("MENU", "item '" + name + "' selected");
        fire(name);
    }
}

class Menu extends Component {
    private final List<MenuItem> items = new ArrayList<>();

    Menu(String name) {
        super(name);
    }

    MenuItem add(MenuItem item) {
        items.add(item);
        return item;
    }

    MenuItem find(String label) {
        for (MenuItem m : items) if (m.getName().equals(label)) return m;
        throw new IllegalArgumentException("No menu item " + label);
    }

    List<MenuItem> getItems() {
        return items;
    }
}

class MenuBar extends Component {
    private final List<Menu> menus = new ArrayList<>();

    MenuBar() {
        super("menuBar");
    }

    Menu add(Menu m) {
        menus.add(m);
        return m;
    }

    void choose(String menu, String item) {
        for (Menu m : menus) {
            if (m.getName().equals(menu)) {
                EventLog.log("MENU", "menu '" + menu + "' opened");
                m.find(item).select();
                return;
            }
        }
        throw new IllegalArgumentException("No menu " + menu);
    }

    List<Menu> getMenus() {
        return menus;
    }
}

class TextField extends Component {
    private String text = "";
    private final int maxLength;

    TextField(String name, int maxLength) {
        super(name);
        this.maxLength = maxLength;
    }

    void setText(String t) {
        if (t.length() > maxLength) {
            t = t.substring(0, maxLength);
            EventLog.log("INPUT", name + " text truncated to " + maxLength + " characters");
        }
        text = t;
        EventLog.log("INPUT", name + " = \"" + t + "\"");
    }

    String getText() {
        return text;
    }
}

class TextArea extends Component {
    private final StringBuilder text = new StringBuilder();

    TextArea(String name) {
        super(name);
    }

    void setText(String t) {
        text.setLength(0);
        text.append(t);
        EventLog.log("INPUT", name + " = \"" + t + "\"");
    }

    String getText() {
        return text.toString();
    }
}

class ComboBox extends Component {
    private final List<String> items = new ArrayList<>();
    private final List<ItemListener> listeners = new ArrayList<>();
    private int selected = -1;

    ComboBox(String name, String... items) {
        super(name);
        this.items.addAll(Arrays.asList(items));
    }

    void addItemListener(ItemListener l) {
        listeners.add(l);
    }

    void select(int index) {
        selected = index;
        if (index < 0) {
            EventLog.log("INPUT", name + " selection cleared");
            return;
        }
        EventLog.log("INPUT", name + " = \"" + items.get(index) + "\"");
        ItemEvent e = new ItemEvent(this, items.get(index), true);
        for (ItemListener l : listeners) l.itemStateChanged(e);
    }

    void select(String item) {
        select(items.indexOf(item));
    }

    String getSelectedItem() {
        return selected < 0 ? null : items.get(selected);
    }
}

class CheckBox extends Component {
    private boolean selected;
    private final List<ItemListener> listeners = new ArrayList<>();

    CheckBox(String name) {
        super(name);
    }

    void addItemListener(ItemListener l) {
        listeners.add(l);
    }

    void setSelected(boolean value) {
        if (selected == value) return;
        selected = value;
        EventLog.log("INPUT", name + " = " + value);
        ItemEvent e = new ItemEvent(this, name, value);
        for (ItemListener l : listeners) l.itemStateChanged(e);
    }

    boolean isSelected() {
        return selected;
    }
}

class RadioButton extends Component {
    private boolean selected;
    private final ButtonGroup group;

    RadioButton(String name, ButtonGroup group) {
        super(name);
        this.group = group;
        group.add(this);
    }

    void click() {
        group.select(this);
    }

    void setSelected(boolean value) {
        selected = value;
    }

    boolean isSelected() {
        return selected;
    }
}

class ButtonGroup {
    private final List<RadioButton> buttons = new ArrayList<>();

    void add(RadioButton b) {
        buttons.add(b);
    }

    void select(RadioButton chosen) {
        for (RadioButton b : buttons) b.setSelected(b == chosen);
        EventLog.log("INPUT", "RadioButton '" + chosen.getName() + "' selected");
    }

    void clear() {
        for (RadioButton b : buttons) b.setSelected(false);
    }

    String getSelectedName() {
        for (RadioButton b : buttons) if (b.isSelected()) return b.getName();
        return null;
    }
}

class Slider extends Component {
    private final int min, max;
    private int value;
    private final List<ChangeListener> listeners = new ArrayList<>();

    Slider(String name, int min, int max, int value) {
        super(name);
        this.min = min;
        this.max = max;
        this.value = value;
    }

    void addChangeListener(ChangeListener l) {
        listeners.add(l);
    }

    void setValue(int v) {
        value = Math.max(min, Math.min(max, v));
        EventLog.log("INPUT", name + " = " + value);
        ChangeEvent e = new ChangeEvent(this, value);
        for (ChangeListener l : listeners) l.stateChanged(e);
    }

    int getValue() {
        return value;
    }
}

class ListBox extends Component {
    private List<String> items = new ArrayList<>();
    private final List<ItemListener> listeners = new ArrayList<>();
    private int selected = -1;

    ListBox(String name) {
        super(name);
    }

    void addItemListener(ItemListener l) {
        listeners.add(l);
    }

    void setItems(List<String> newItems) {
        items = new ArrayList<>(newItems);
        selected = -1;
    }

    List<String> getItems() {
        return items;
    }

    void clickItem(int index, int count) {
        if (index < 0 || index >= items.size()) {
            EventLog.log("LIST", "click outside the items");
            return;
        }
        selected = index;
        EventLog.log("LIST", name + " item " + (index + 1) + " selected");
        ItemEvent e = new ItemEvent(this, items.get(index), true);
        for (ItemListener l : listeners) l.itemStateChanged(e);
        mouseClick(10, index * 16, count);
    }
}

class Panel extends Component {
    protected final String layout;
    protected final List<Component> children = new ArrayList<>();

    Panel(String name, String layout) {
        super(name);
        this.layout = layout;
    }

    <T extends Component> T add(T c) {
        children.add(c);
        return c;
    }

    String describe() {
        return getClass().getSimpleName() + " '" + name + "' [" + layout + "]";
    }

    void print(String indent) {
        System.out.println(indent + describe());
        for (Component c : children) {
            if (c instanceof Panel) ((Panel) c).print(indent + "    ");
            else System.out.println(indent + "    " + c.describe());
        }
    }
}

class Frame extends Panel {
    protected final String title;

    Frame(String title) {
        super(title, "BorderLayout");
        this.title = title;
    }

    void setVisible(boolean visible) {
        System.out.println("=== Window '" + title + "' " + (visible ? "shown" : "closed") + " ===");
    }

    void render() {
        System.out.println("\n--- Window layout (component tree) ---");
        print("");
        System.out.println();
    }
}

class ValidationException extends Exception {
    ValidationException(String message) {
        super(message);
    }
}

class Student {
    int id;
    String name, gender, course, notes;
    int age;
    double gpa;
    boolean scholarship;

    Student(String name, int age, String gender, String course, double gpa, boolean scholarship, String notes) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.course = course;
        this.gpa = gpa;
        this.scholarship = scholarship;
        this.notes = notes;
    }

    String row() {
        return String.format("%d | %-16s | %-9s | GPA %.1f%s", id, name, course, gpa, scholarship ? " *" : "");
    }

    String csv() {
        return id + "," + name + "," + age + "," + gender + "," + course + "," + gpa + "," + scholarship;
    }
}

class Validator {
    static void check(String name, String ageText, String gender, String course, double gpa, boolean scholarship)
            throws ValidationException {
        if (name == null || name.trim().length() < 2)
            throw new ValidationException("Name must have at least 2 characters.");
        if (!name.matches("[A-Za-z ]+"))
            throw new ValidationException("Name may contain letters and spaces only.");
        int age;
        try {
            age = Integer.parseInt(ageText.trim());
        } catch (NumberFormatException ex) {
            throw new ValidationException("Age must be a number.");
        }
        if (age < 16 || age > 60)
            throw new ValidationException("Age must be between 16 and 60.");
        if (gender == null)
            throw new ValidationException("Please choose a gender.");
        if (course == null)
            throw new ValidationException("Please choose a course.");
        if (scholarship && gpa < 3.5)
            throw new ValidationException("Scholarship requires a GPA of 3.5 or higher.");
    }
}

class StudentRepository {
    private final List<Student> students = new ArrayList<>();
    private int nextId = 1001;

    Student add(Student s) {
        s.id = nextId++;
        students.add(s);
        return s;
    }

    Student find(int id) {
        for (Student s : students) if (s.id == id) return s;
        return null;
    }

    boolean remove(int id) {
        return students.removeIf(s -> s.id == id);
    }

    List<Student> filter(String text) {
        List<Student> result = new ArrayList<>();
        for (Student s : students) if (s.name.toLowerCase().contains(text.toLowerCase())) result.add(s);
        return result;
    }

    List<Student> sorted(Comparator<Student> c) {
        List<Student> copy = new ArrayList<>(students);
        copy.sort(c);
        return copy;
    }

    List<Student> all() {
        return students;
    }

    double averageGpa() {
        double sum = 0;
        for (Student s : students) sum += s.gpa;
        return students.isEmpty() ? 0 : sum / students.size();
    }

    Student top() {
        Student best = null;
        for (Student s : students) if (best == null || s.gpa > best.gpa) best = s;
        return best;
    }

    Map<String, Integer> countByCourse() {
        Map<String, Integer> map = new TreeMap<>();
        for (Student s : students) map.merge(s.course, 1, Integer::sum);
        return map;
    }

    int scholarshipCount() {
        int n = 0;
        for (Student s : students) if (s.scholarship) n++;
        return n;
    }
}

class StudentApp extends Frame implements ActionListener, ItemListener, ChangeListener {
    private final StudentRepository repo = new StudentRepository();
    private final TextField nameField = new TextField("Name", 16);
    private final TextField ageField = new TextField("Age", 3);
    private final TextField searchField = new TextField("Search", 16);
    private final ButtonGroup genderGroup = new ButtonGroup();
    private final RadioButton male = new RadioButton("Male", genderGroup);
    private final RadioButton female = new RadioButton("Female", genderGroup);
    private final ComboBox courseBox = new ComboBox("Course", "Java", "Python", "Databases");
    private final Slider gpaSlider = new Slider("GPA x10", 0, 40, 0);
    private final Label gpaLabel = new Label("gpaLabel", "GPA: 0.0");
    private final CheckBox scholarshipBox = new CheckBox("Scholarship");
    private final TextArea notesArea = new TextArea("Notes");
    private final ListBox studentList = new ListBox("Students");
    private final Label statusLabel = new Label("Status", "Ready");
    private final Button addButton = new Button("Add");
    private final Button updateButton = new Button("Update");
    private final Button deleteButton = new Button("Delete");
    private final Button clearButton = new Button("Clear");
    private final Button searchButton = new Button("Search");
    private final MenuBar menuBar = new MenuBar();
    private int selectedId = -1;
    private String savedData = "";

    StudentApp() {
        super("Student Management System");
        buildMenus();
        buildLayout();
        for (Button b : new Button[]{addButton, updateButton, deleteButton, clearButton, searchButton})
            b.addActionListener(this);
        courseBox.addItemListener(this);
        scholarshipBox.addItemListener(this);
        studentList.addItemListener(this);
        gpaSlider.addChangeListener(this);
        addButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                statusLabel.setText("Add a new student to the list");
            }

            public void mouseExited(MouseEvent e) {
                statusLabel.setText("Ready");
            }
        });
        studentList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) loadSelected();
            }
        });
    }

    private void buildMenus() {
        Menu file = menuBar.add(new Menu("File"));
        Menu edit = menuBar.add(new Menu("Edit"));
        Menu help = menuBar.add(new Menu("Help"));
        for (String s : new String[]{"Save", "Export Report", "Exit"}) file.add(new MenuItem(s)).addActionListener(this);
        for (String s : new String[]{"Sort by Name", "Sort by GPA"}) edit.add(new MenuItem(s)).addActionListener(this);
        help.add(new MenuItem("About")).addActionListener(this);
    }

    private void buildLayout() {
        add(menuBar);
        Panel form = add(new Panel("formPanel", "GridLayout 7x2"));
        form.add(nameField);
        form.add(ageField);
        Panel gender = form.add(new Panel("genderPanel", "FlowLayout"));
        gender.add(male);
        gender.add(female);
        form.add(courseBox);
        Panel gpa = form.add(new Panel("gpaPanel", "FlowLayout"));
        gpa.add(gpaSlider);
        gpa.add(gpaLabel);
        form.add(scholarshipBox);
        form.add(notesArea);
        Panel buttons = add(new Panel("buttonPanel", "FlowLayout"));
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        Panel center = add(new Panel("listPanel", "BorderLayout"));
        Panel searchPanel = center.add(new Panel("searchPanel", "FlowLayout"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        center.add(studentList);
        add(statusLabel);
    }

    MenuBar getMenuBar() {
        return menuBar;
    }

    TextField nameField() { return nameField; }
    TextField ageField() { return ageField; }
    TextField searchField() { return searchField; }
    RadioButton male() { return male; }
    RadioButton female() { return female; }
    ComboBox courseBox() { return courseBox; }
    Slider gpaSlider() { return gpaSlider; }
    CheckBox scholarshipBox() { return scholarshipBox; }
    TextArea notesArea() { return notesArea; }
    ListBox studentList() { return studentList; }
    Button addButton() { return addButton; }
    Button updateButton() { return updateButton; }
    Button deleteButton() { return deleteButton; }
    Button clearButton() { return clearButton; }
    Button searchButton() { return searchButton; }

    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "Add": handleAdd(); break;
            case "Update": handleUpdate(); break;
            case "Delete": handleDelete(); break;
            case "Clear": clearForm(); statusLabel.setText("Form cleared"); break;
            case "Search": handleSearch(); break;
            case "Save": handleSave(); break;
            case "Export Report": printReport(); break;
            case "Sort by Name": refreshList(repo.sorted(Comparator.comparing(s -> s.name)), "sorted by name"); break;
            case "Sort by GPA": refreshList(repo.sorted((a, b) -> Double.compare(b.gpa, a.gpa)), "sorted by GPA"); break;
            case "About": dialog("Student Management System v1.0 - event-driven demo"); break;
            case "Exit": setVisible(false); break;
        }
    }

    public void itemStateChanged(ItemEvent e) {
        Component src = e.getSource();
        if (src == courseBox) statusLabel.setText("Course chosen: " + e.getItem());
        else if (src == scholarshipBox) statusLabel.setText("Scholarship " + (e.isSelected() ? "requested" : "removed"));
        else if (src == studentList) selectedId = Integer.parseInt(e.getItem().split(" \\|")[0].trim());
    }

    public void stateChanged(ChangeEvent e) {
        gpaLabel.setText(String.format("GPA: %.1f", e.getValue() / 10.0));
    }

    private void dialog(String message) {
        EventLog.log("DIALOG", message);
    }

    private Student readForm() throws ValidationException {
        double gpa = gpaSlider.getValue() / 10.0;
        Validator.check(nameField.getText(), ageField.getText(), genderGroup.getSelectedName(),
                courseBox.getSelectedItem(), gpa, scholarshipBox.isSelected());
        return new Student(nameField.getText().trim(), Integer.parseInt(ageField.getText().trim()),
                genderGroup.getSelectedName(), courseBox.getSelectedItem(), gpa,
                scholarshipBox.isSelected(), notesArea.getText());
    }

    private void handleAdd() {
        try {
            Student s = repo.add(readForm());
            dialog("Student added with id " + s.id);
            clearForm();
            refreshList(repo.all(), "all students");
        } catch (ValidationException ex) {
            dialog("Error: " + ex.getMessage());
        }
    }

    private void handleUpdate() {
        Student target = repo.find(selectedId);
        if (target == null) {
            dialog("Error: select a student first.");
            return;
        }
        try {
            Student data = readForm();
            target.name = data.name;
            target.age = data.age;
            target.gender = data.gender;
            target.course = data.course;
            target.gpa = data.gpa;
            target.scholarship = data.scholarship;
            target.notes = data.notes;
            dialog("Student " + target.id + " updated");
            clearForm();
            refreshList(repo.all(), "all students");
        } catch (ValidationException ex) {
            dialog("Error: " + ex.getMessage());
        }
    }

    private void handleDelete() {
        if (repo.find(selectedId) == null) {
            dialog("Error: select a student first.");
            return;
        }
        repo.remove(selectedId);
        dialog("Student " + selectedId + " deleted");
        clearForm();
        refreshList(repo.all(), "all students");
    }

    private void handleSearch() {
        String text = searchField.getText().trim();
        List<Student> found = repo.filter(text);
        refreshList(found, "search '" + text + "' found " + found.size());
    }

    private void handleSave() {
        StringBuilder sb = new StringBuilder("id,name,age,gender,course,gpa,scholarship\n");
        for (Student s : repo.all()) sb.append(s.csv()).append("\n");
        savedData = sb.toString();
        dialog("Saved " + repo.all().size() + " records (" + savedData.length() + " characters)");
    }

    private void loadSelected() {
        Student s = repo.find(selectedId);
        if (s == null) return;
        nameField.setText(s.name);
        ageField.setText(String.valueOf(s.age));
        (s.gender.equals("Male") ? male : female).click();
        courseBox.select(s.course);
        gpaSlider.setValue((int) Math.round(s.gpa * 10));
        scholarshipBox.setSelected(s.scholarship);
        notesArea.setText(s.notes);
        statusLabel.setText("Editing student " + s.id);
    }

    private void clearForm() {
        nameField.setText("");
        ageField.setText("");
        genderGroup.clear();
        courseBox.select(-1);
        gpaSlider.setValue(0);
        scholarshipBox.setSelected(false);
        notesArea.setText("");
        selectedId = -1;
    }

    private void refreshList(List<Student> students, String description) {
        List<String> rows = new ArrayList<>();
        for (Student s : students) rows.add(s.row());
        studentList.setItems(rows);
        System.out.println("   List (" + description + "):");
        if (rows.isEmpty()) System.out.println("     (empty)");
        for (int i = 0; i < rows.size(); i++) System.out.println("     " + (i + 1) + ". " + rows.get(i));
    }

    void printReport() {
        System.out.println("\n=========== STUDENT REPORT ===========");
        System.out.println("Total students     : " + repo.all().size());
        System.out.println(String.format("Average GPA        : %.2f", repo.averageGpa()));
        Student top = repo.top();
        System.out.println("Top student        : " + (top == null ? "-" : top.name + " (" + top.gpa + ")"));
        System.out.println("Scholarships       : " + repo.scholarshipCount());
        System.out.println("Students per course:");
        for (Map.Entry<String, Integer> en : repo.countByCourse().entrySet())
            System.out.println("   " + String.format("%-10s", en.getKey()) + " " + en.getValue());
        System.out.println("======================================");
        EventLog.log("DIALOG", "Report exported");
    }

    int events() {
        return EventLog.total();
    }
}

class Scenario {
    static void heading(String text) {
        System.out.println("\n##### " + text + " #####");
    }

    static void fill(StudentApp a, String name, String age, boolean male, String course, int gpaTimes10, String notes) {
        a.nameField().setText(name);
        a.ageField().setText(age);
        (male ? a.male() : a.female()).click();
        a.courseBox().select(course);
        a.gpaSlider().setValue(gpaTimes10);
        a.notesArea().setText(notes);
    }

    static void run(StudentApp a) {
        heading("Step 1: add a valid student with a scholarship");
        fill(a, "Ahmed Alharbi", "20", true, "Java", 36, "Top of the class");
        a.scholarshipBox().setSelected(true);
        a.addButton().click();

        heading("Step 2: scholarship rule rejects a low GPA");
        fill(a, "Sara Alotaibi", "22", false, "Python", 32, "Transfer student");
        a.scholarshipBox().setSelected(true);
        a.addButton().click();
        a.scholarshipBox().setSelected(false);
        a.addButton().click();

        heading("Step 3: invalid age and invalid name");
        fill(a, "Omar Alzahrani", "15", true, "Databases", 30, "");
        a.addButton().click();
        a.nameField().setText("Omar123");
        a.ageField().setText("19");
        a.addButton().click();
        a.nameField().setText("Omar Alzahrani");
        a.addButton().click();

        heading("Step 4: more students");
        fill(a, "Noura Alsubaie", "21", false, "Java", 39, "Research assistant");
        a.scholarshipBox().setSelected(true);
        a.addButton().click();
        fill(a, "Fahad Aldosari", "23", true, "Python", 25, "");
        a.addButton().click();
        fill(a, "Khalid Alqahtani", "19", true, "Databases", 28, "");
        a.addButton().click();

        heading("Step 5: search");
        a.searchField().setText("al");
        a.searchButton().click();
        a.searchField().setText("noura");
        a.searchButton().click();
        a.searchField().setText("");
        a.searchButton().click();

        heading("Step 6: mouse events - hover and double-click to edit");
        a.addButton().mouseEnter();
        a.addButton().mouseExit();
        a.studentList().clickItem(1, 2);
        a.courseBox().select("Databases");
        a.gpaSlider().setValue(33);
        a.updateButton().click();

        heading("Step 7: delete a selected student");
        a.studentList().clickItem(2, 1);
        a.deleteButton().click();

        heading("Step 8: delete with nothing selected");
        a.deleteButton().click();

        heading("Step 9: menus - sorting");
        a.getMenuBar().choose("Edit", "Sort by GPA");
        a.getMenuBar().choose("Edit", "Sort by Name");

        heading("Step 10: disabled component");
        a.deleteButton().setEnabled(false);
        a.deleteButton().click();
        a.deleteButton().mouseClick(5, 5, 1);
        a.deleteButton().setEnabled(true);

        heading("Step 11: menus - save, report, about");
        a.getMenuBar().choose("File", "Save");
        a.getMenuBar().choose("File", "Export Report");
        a.getMenuBar().choose("Help", "About");

        heading("Step 12: exit");
        a.getMenuBar().choose("File", "Exit");
        System.out.println("\nTotal events processed: " + a.events());
    }
}
