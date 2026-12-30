import java.util.*;

class Expense {
    final String payer;
    final double amount;
    final String description;
    final List<String> participants;

    Expense(String payer, double amount, String description, List<String> participants) {
        this.payer = payer;
        this.amount = amount;
        this.description = description;
        this.participants = participants;
    }
}

public class MessBillSplitter {
    public static void main(String[] args) {
        List<String> members = Arrays.asList("Amit", "Suresh", "Dev");
        List<Expense> expenses = new ArrayList<>();
        expenses.add(new Expense("Amit", 600.0, "Dinner", members));
        expenses.add(new Expense("Suresh", 300.0, "Milk & Tea", members));

        Map<String, Double> balances = new HashMap<>();
        for (String m : members) balances.put(m, 0.0);

        for (Expense e : expenses) {
            balances.put(e.payer, balances.get(e.payer) + e.amount);
            double share = e.amount / e.participants.size();
            for (String p : e.participants) {
                balances.put(p, balances.get(p) - share);
            }
        }

        List> debtors = new ArrayList<>();
        List> creditors = new ArrayList<>();
        for (Map.Entry<String, Double> entry : balances.entrySet()) {
            double val = Math.round(entry.getValue() * 100.0) / 100.0;
            if (val < -0.01) debtors.add(new AbstractMap.SimpleEntry<>(entry.getKey(), -val));
            else if (val > 0.01) creditors.add(new AbstractMap.SimpleEntry<>(entry.getKey(), val));
        }

        int i = 0, j = 0;
        System.out.println("=== Settlement Summary ===");
        while (i < debtors.size() && j < creditors.size()) {
            var debtor = debtors.get(i);
            var creditor = creditors.get(j);
            double settle = Math.min(debtor.getValue(), creditor.getValue());
            settle = Math.round(settle * 100.0) / 100.0;

            System.out.printf("%s owes %s: %.2f%n", debtor.getKey(), creditor.getKey(), settle);

            debtor.setValue(debtor.getValue() - settle);
            creditor.setValue(creditor.getValue() - settle);
            if (debtor.getValue() <= 0.01) i++;
            if (creditor.getValue() <= 0.01) j++;
        }
    }
}
