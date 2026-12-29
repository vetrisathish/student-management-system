import java.awt.*;
import java.io.IOException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Main {
    private final StudentStore store;
    private final JFrame frame = new JFrame("Student Management System");
    private final JTextField roll = new JTextField();
    private final JTextField name = new JTextField();
    private final JTextField dept = new JTextField();
    private final JTextField mark = new JTextField();
    private final JTextField search = new JTextField(15);
    private final DefaultTableModel model =
        new DefaultTableModel(new String[] {"Roll No", "Name", "Department", "Mark"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    private final JTable table = new JTable(model);

    Main(StudentStore store) {
        this.store = store;

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        String[] labels = {"Roll No", "Name", "Department", "Mark (0-100)"};
        JTextField[] fields = {roll, name, dept, mark};
        for (int i = 0; i < labels.length; i++) {
            form.add(new JLabel(labels[i]));
            form.add(fields[i]);
        }

        JPanel buttons = new JPanel();
        button(buttons, "Add", () -> saveStudent(false));
        button(buttons, "Update", () -> saveStudent(true));
        button(buttons, "Delete", this::delete);
        button(buttons, "Clear", this::clear);
        buttons.add(new JLabel("Search:"));
        buttons.add(search);
        button(buttons, "Go", this::refresh);

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> fillForm());

        frame.add(top, BorderLayout.NORTH);
        frame.add(new JScrollPane(table), BorderLayout.CENTER);
        frame.setSize(700, 450);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        refresh();
        frame.setVisible(true);
    }

    private void button(JPanel panel, String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        panel.add(b);
    }

    private static String text(JTextField f) {
        return f.getText().trim().replace('\t', ' ');
    }

    private void message(String msg) {
        JOptionPane.showMessageDialog(frame, msg);
    }

    private void saveStudent(boolean update) {
        String r = text(roll), n = text(name), d = text(dept);
        if (r.isEmpty() || n.isEmpty() || d.isEmpty()) {
            message("Fill all fields.");
            return;
        }
        if (store.exists(r) != update) {
            message(update ? "Student not found." : "Roll No already exists.");
            return;
        }
        try {
            double m = Double.parseDouble(text(mark));
            if (!(m >= 0 && m <= 100)) throw new NumberFormatException();
            store.put(new Student(r, n, d, m));
            clear();
        } catch (NumberFormatException e) {
            message("Mark must be a number from 0 to 100.");
        } catch (IOException e) {
            message("Could not save: " + e.getMessage());
        }
    }

    private void delete() {
        String r = text(roll);
        if (!store.exists(r)) {
            message("Select a student first.");
            return;
        }
        if (JOptionPane.showConfirmDialog(frame, "Delete " + r + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            store.remove(r);
            clear();
        } catch (IOException e) {
            message("Could not save: " + e.getMessage());
        }
    }

    private void clear() {
        for (JTextField f : new JTextField[] {roll, name, dept, mark, search}) f.setText("");
        refresh();
    }

    private void refresh() {
        String q = text(search).toLowerCase();
        model.setRowCount(0);
        for (Student s : store.all()) {
            if (s.roll.toLowerCase().contains(q) || s.name.toLowerCase().contains(q)) {
                model.addRow(new Object[] {s.roll, s.name, s.dept, s.mark});
            }
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        JTextField[] fields = {roll, name, dept, mark};
        for (int i = 0; i < fields.length; i++) {
            fields[i].setText(String.valueOf(model.getValueAt(row, i)));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new Main(new StudentStore("students.tsv"));
            } catch (IOException | NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Could not load data: " + e.getMessage());
            }
        });
    }
}
