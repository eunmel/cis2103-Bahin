package bahin;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

/**
 * The text menu (a rough interface for Progress 1). It only talks to the user
 * and calls the other classes; it holds no money rules itself.
 */
public class ConsoleApp {

    /** Thrown when the input ends (for example Ctrl+D), so the app can exit cleanly. */
    private static class InputEndedException extends RuntimeException {
    }

    private final Scanner scanner;
    private final PrintStream out;
    private final BalanceCalculator calculator = new BalanceCalculator();
    private final SettlementPlanner planner = new SettlementPlanner();
    private Group group;

    public ConsoleApp(Scanner scanner, PrintStream out) {
        this.scanner = scanner;
        this.out = out;
    }

    public static void main(String[] args) {
        PrintStream utf8Out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        Scanner utf8In = new Scanner(System.in, StandardCharsets.UTF_8);
        new ConsoleApp(utf8In, utf8Out).run();
    }

    public void run() {
        out.println("=== Bahin: shared expenses and chores (console prototype) ===");
        out.println("Payments and reminders are simulated. No real money moves.");
        try {
            group = chooseStartingGroup();
            boolean running = true;
            while (running) {
                showMenu();
                String choice = readLine("Choose an option: ").trim();
                try {
                    switch (choice) {
                        case "1": showMembers(); break;
                        case "2": addMember(); break;
                        case "3": addBill(); break;
                        case "4": showBills(); break;
                        case "5": showBalances(); break;
                        case "6": settleUp(); break;
                        case "7": showActivityLog(); break;
                        case "0": running = false; break;
                        default: out.println("Please choose a number from the menu.");
                    }
                } catch (ValidationException e) {
                    out.println("Error: " + e.getMessage());
                }
            }
        } catch (InputEndedException e) {
            out.println();
        }
        out.println("Goodbye!");
    }

    // ---------- menu screens ----------

    private Group chooseStartingGroup() {
        while (true) {
            out.println();
            out.println("1) Load demo data (Sunrise Boarding House)");
            out.println("2) Start a new empty group");
            String choice = readLine("Choose 1 or 2: ").trim();
            if (choice.equals("1")) {
                return DemoData.createSunriseBoardingHouse();
            }
            if (choice.equals("2")) {
                while (true) {
                    try {
                        return new Group(readLine("Group name: "));
                    } catch (ValidationException e) {
                        out.println("Error: " + e.getMessage());
                    }
                }
            }
            out.println("Please enter 1 or 2.");
        }
    }

    private void showMenu() {
        out.println();
        out.println("--- " + group.getName() + " ---");
        out.println("1) View members");
        out.println("2) Add member");
        out.println("3) Add shared bill");
        out.println("4) View bills");
        out.println("5) View balances");
        out.println("6) Settle up (simulated)");
        out.println("7) Activity log");
        out.println("0) Exit");
    }

    private void showMembers() {
        if (group.getMembers().isEmpty()) {
            out.println("No members yet. Choose 2 to add one.");
            return;
        }
        printNumberedMembers();
    }

    private void addMember() {
        Member member = group.addMember(readLine("New member's name: "));
        out.println("Added " + member.getName() + ". They will only be part of bills added from now on.");
    }

    private void addBill() {
        if (group.getMembers().isEmpty()) {
            throw new ValidationException("Add at least one member before adding a bill.");
        }
        out.println("--- Add a shared bill ---");
        String description = readRequired("What is the bill for (e.g. VECO electricity)? ");
        String category = readRequired("Category (e.g. Electricity): ");
        Money amount = readPositiveMoney("Amount in pesos (e.g. 1299.00): ");
        LocalDate date = readDate();
        printNumberedMembers();
        Member payer = chooseMember("Who paid? (number): ");
        List<Member> included = chooseIncludedMembers();

        Bill bill = new Bill(description, category, payer, amount, date, included, new EqualSplitRule());
        group.addBill(bill);
        out.println("Bill saved. Shares (" + bill.getRule().getName() + "):");
        printShares(bill);
    }

    private void showBills() {
        if (group.getBills().isEmpty()) {
            out.println("No bills yet. Choose 3 to add one.");
            return;
        }
        Money total = Money.ZERO;
        for (Bill bill : group.getBills()) {
            out.println(bill.getDate() + "  " + bill.getDescription() + " [" + bill.getCategory()
                    + "] paid by " + bill.getPayer() + ": " + bill.getAmount());
            printShares(bill);
            total = total.plus(bill.getAmount());
        }
        out.println("Total of all bills: " + total);
    }

    private void showBalances() {
        Map<Member, Money> balances = calculator.calculate(group);
        Money check = Money.ZERO;
        for (Map.Entry<Member, Money> entry : balances.entrySet()) {
            Money balance = entry.getValue();
            String text;
            if (balance.isPositive()) {
                text = "is owed " + balance;
            } else if (balance.isNegative()) {
                text = "owes " + balance.negate();
            } else {
                text = "is settled up";
            }
            out.println("  " + entry.getKey() + " " + text);
            check = check.plus(balance);
        }
        out.println("Sum of all balances: " + check + " (always zero)");
    }

    private void settleUp() {
        out.println("Method: match the biggest debtor with the biggest creditor until everyone is at zero.");
        out.println("This always settles everyone; it does not promise the fewest possible payments.");
        while (true) {
            List<Payment> suggestions = planner.suggest(calculator.calculate(group));
            if (suggestions.isEmpty()) {
                out.println("Everyone is settled up.");
                return;
            }
            out.println("Suggested payments (simulated):");
            for (int i = 0; i < suggestions.size(); i++) {
                Payment p = suggestions.get(i);
                out.println("  " + (i + 1) + ") " + p.getFrom() + " pays " + p.getTo() + " "
                        + p.getAmount() + " via " + p.getMethod());
            }
            int choice = readInt("Mark which one as paid? (number, or 0 to go back): ", 0, suggestions.size());
            if (choice == 0) {
                return;
            }
            group.recordPayment(suggestions.get(choice - 1));
            out.println("Recorded as paid (simulated). No real money moved.");
        }
    }

    private void showActivityLog() {
        List<String> lines = group.getActivityLog().describeNewestFirst();
        if (lines.isEmpty()) {
            out.println("No activity yet.");
            return;
        }
        for (String line : lines) {
            out.println("  " + line);
        }
    }

    // ---------- printing helpers ----------

    private void printNumberedMembers() {
        List<Member> members = group.getMembers();
        for (int i = 0; i < members.size(); i++) {
            out.println("  " + (i + 1) + ") " + members.get(i));
        }
    }

    private void printShares(Bill bill) {
        for (Map.Entry<Member, Money> share : bill.calculateShares().entrySet()) {
            out.println("     " + share.getKey() + ": " + share.getValue());
        }
    }

    // ---------- input helpers (each one repeats until the input is valid) ----------

    private String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        if (!scanner.hasNextLine()) {
            throw new InputEndedException();
        }
        return scanner.nextLine();
    }

    private String readRequired(String prompt) {
        while (true) {
            String text = readLine(prompt).trim();
            if (!text.isEmpty()) {
                return text;
            }
            out.println("This cannot be blank.");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(readLine(prompt).trim());
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // fall through to the message below
            }
            out.println("Please enter a whole number from " + min + " to " + max + ".");
        }
    }

    private Money readPositiveMoney(String prompt) {
        while (true) {
            try {
                Money amount = Money.parse(readLine(prompt));
                if (amount.isPositive()) {
                    return amount;
                }
                out.println("The amount must be greater than zero.");
            } catch (ValidationException e) {
                out.println(e.getMessage());
            }
        }
    }

    private LocalDate readDate() {
        while (true) {
            String text = readLine("Date (yyyy-MM-dd, blank = today): ").trim();
            if (text.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(text);
            } catch (DateTimeParseException e) {
                out.println("Please use the format yyyy-MM-dd, for example 2026-11-15.");
            }
        }
    }

    private Member chooseMember(String prompt) {
        int number = readInt(prompt, 1, group.getMembers().size());
        return group.getMembers().get(number - 1);
    }

    private List<Member> chooseIncludedMembers() {
        List<Member> members = group.getMembers();
        while (true) {
            String text = readLine("Split among (numbers separated by commas, or 'all'): ").trim();
            if (text.equalsIgnoreCase("all")) {
                return new ArrayList<>(members);
            }
            List<Member> chosen = new ArrayList<>();
            Set<Integer> seen = new LinkedHashSet<>();
            boolean valid = true;
            for (String part : text.split(",")) {
                try {
                    int number = Integer.parseInt(part.trim());
                    if (number < 1 || number > members.size() || !seen.add(number)) {
                        valid = false;
                        break;
                    }
                    chosen.add(members.get(number - 1));
                } catch (NumberFormatException e) {
                    valid = false;
                    break;
                }
            }
            if (valid) {
                return chosen;
            }
            out.println("Enter valid member numbers, each at most once, like 1,2,4 - or 'all'.");
        }
    }
}
