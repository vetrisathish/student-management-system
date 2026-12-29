import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Keeps students in memory and saves them to a tab separated file. */
public class StudentStore {
    private final Path file;
    private final Map<String, Student> students = new LinkedHashMap<>();

    StudentStore(String fileName) throws IOException {
        file = Paths.get(fileName);
        if (!Files.exists(file)) return;
        for (String line : Files.readAllLines(file)) {
            String[] p = line.split("\t");
            if (p.length == 4) {
                students.put(p[0], new Student(p[0], p[1], p[2], Double.parseDouble(p[3])));
            }
        }
    }

    boolean exists(String roll) {
        return students.containsKey(roll);
    }

    Collection<Student> all() {
        return students.values();
    }

    void put(Student s) throws IOException {
        students.put(s.roll, s);
        save();
    }

    void remove(String roll) throws IOException {
        students.remove(roll);
        save();
    }

    private void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Student s : students.values()) {
            lines.add(String.join("\t", s.roll, s.name, s.dept, String.valueOf(s.mark)));
        }
        Files.write(file, lines);
    }
}
