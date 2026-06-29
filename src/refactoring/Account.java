public class Account {
    private double balance;
    private String phone;

    public Account(double balance, String phone) {
        this.balance = balance;
        this.phone = phone;
    }

    public double getBalance() { return balance; }
    public String getPhone() { return phone; }
}