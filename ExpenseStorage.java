
    import java.io.*;
import java.util.*;

public class ExpenseStorage {

    private String fileName;

    public ExpenseStorage(String fileName) {
        this.fileName = fileName;
    }

    public void save(List<Expense> expenses) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            for (Expense e : expenses) {
                pw.println(
                    e.getId() + "," +
                    e.getItem() + "," +
                    e.getCategory() + "," +
                    e.getAmount() + "," +
                    e.getDate()
                );
            }
        }
    }

    public List<Expense> load() throws IOException {
        List<Expense> list = new ArrayList<>();
        File f = new File(fileName);
        if (!f.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", -1);
                if (p.length >= 5) {
                    int id = Integer.parseInt(p[0]);
                    String item = p[1];
                    String cat = p[2];
                    double amt = Double.parseDouble(p[3]);
                    String date = p[4];
                    list.add(new Expense(id, item, cat, amt, date));
                }
            }
        }
        return list;
    }
}


