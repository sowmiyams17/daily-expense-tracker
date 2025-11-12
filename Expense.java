public class Expense {
    private int id;
    private String item;
    private String category;
    private double amount;
    private String date;

    public Expense(int id, String item, String category, double amount, String date) {
        this.id = id;
        this.item = item;
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    public int getId() { return id; }
    public String getItem() { return item; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }
}
