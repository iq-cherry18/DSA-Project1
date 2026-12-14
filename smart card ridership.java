import java.util.*;
import java.io.*;
import java.time.*;

class SmartCardRidership {

    // Passenger class
    static class Passenger implements Serializable {
        String card, name;
        long balance;

        Passenger(String card, String name) {
            this.card = card;
            this.name = name;
            this.balance = 0;
        }
    }

    // Journey class
    static class Journey implements Serializable {
        String card, from, to;
        LocalDateTime time;
        long fare;

        Journey(String c, String f, String t, long fare) {
            card = c;
            from = f;
            to = t;
            this.fare = fare;
            time = LocalDateTime.now();
        }

        public String toString() {
            return card + " | " + from + " -> " + to
                    + " | Rs. " + fare
                    + " | " + time.withNano(0);
        }
    }

    // Data Structures
    static class Data implements Serializable {
        HashMap<String, Passenger> passengers = new HashMap<>();
        LinkedList<Journey> journeys = new LinkedList<>();
    }

    static final String FILE = "ridership.dat";
    static final Scanner sc = new Scanner(System.in);
    static Data data = new Data();

    // Read and validate input
    static String read(String prompt) {
        System.out.print(prompt);
        String s = sc.nextLine().trim();

        if (s.isEmpty()) {
            throw new IllegalArgumentException(
                    "Input cannot be empty.");
        }

        return s;
    }

    // Validate amount
    static long amount(String prompt) {
        long n = Long.parseLong(read(prompt));

        if (n <= 0 || n > 1000000) {
            throw new IllegalArgumentException(
                    "Enter an amount from 1 to 1000000.");
        }

        return n;
    }

    // Search passenger using HashMap
    static Passenger find() {
        String card = read("Card number: ")
                .toUpperCase(Locale.ROOT);

        Passenger p = data.passengers.get(card);

        if (p == null) {
            throw new IllegalArgumentException(
                    "Card not found.");
        }

        return p;
    }

    // Display passenger details
    static void show(Passenger p) {
        System.out.println(
                "Card Number: " + p.card
                + " | Name: " + p.name
                + " | Balance: Rs. " + p.balance);
    }

    // Save data permanently
    static void save() throws IOException {
        try (ObjectOutputStream out =
                     new ObjectOutputStream(
                             new FileOutputStream(FILE))) {

            out.writeObject(data);
        }
    }

    // Load previously saved data
    static void load()
            throws IOException, ClassNotFoundException {

        if (new File(FILE).exists()) {
            try (ObjectInputStream in =
                         new ObjectInputStream(
                                 new FileInputStream(FILE))) {

                data = (Data) in.readObject();
            }
        }
    }

    // 1. Register a new passenger
    static void register() throws IOException {

        String card = read("Enter your New card number: ")
                .toUpperCase(Locale.ROOT);

        if (data.passengers.containsKey(card)) {
            throw new IllegalArgumentException(
                    "Card already exists.");
        }

        String name = read("Passenger name: ");

        data.passengers.put(
                card, new Passenger(card, name));

        save();

        System.out.println(
                "Passenger registered successfully!");
    }

    // 2. Recharge smart card
    static void recharge() throws IOException {

        Passenger p = find();

        long rechargeAmount =
                amount("Recharge amount (Rs.): ");

        p.balance = Math.addExact(
                p.balance, rechargeAmount);

        save();

        System.out.println("Recharge successful!");
        show(p);
    }

    // 3. Record passenger journey
    static void travel() throws IOException {

        Passenger p = find();

        String from = read("Boarding station: ");
        String to = read("Destination station: ");

        if (from.equalsIgnoreCase(to)) {
            throw new IllegalArgumentException(
                    "Boarding and destination stations must differ.");
        }

        long fare = amount("Journey fare (Rs.): ");

        if (p.balance < fare) {
            throw new IllegalArgumentException(
                    "Insufficient balance. Please recharge your card.");
        }

        // Deduct journey fare
        p.balance -= fare;

        // Create journey record
        Journey j = new Journey(
                p.card, from, to, fare);

        // Insert journey into LinkedList
        data.journeys.add(j);

        save();

        System.out.println(
                "Journey recorded successfully!");

        System.out.println(j);

        System.out.println(
                "Remaining balance: Rs. " + p.balance);
    }

    // Merge Sort Algorithm
    static void mergeSort(
            ArrayList<Passenger> a, int l, int r) {

        if (l >= r) {
            return;
        }

        int m = l + (r - l) / 2;

        mergeSort(a, l, m);
        mergeSort(a, m + 1, r);

        ArrayList<Passenger> temp = new ArrayList<>();

        int i = l;
        int j = m + 1;

        while (i <= m && j <= r) {

            if (a.get(i).name.compareToIgnoreCase(
                    a.get(j).name) <= 0) {

                temp.add(a.get(i));
                i++;

            } else {

                temp.add(a.get(j));
                j++;
            }
        }

        while (i <= m) {
            temp.add(a.get(i));
            i++;
        }

        while (j <= r) {
            temp.add(a.get(j));
            j++;
        }

        for (int k = 0; k < temp.size(); k++) {
            a.set(l + k, temp.get(k));
        }
    }

    // 6. Sort and display passenger records
    static void sorted() {

        ArrayList<Passenger> a =
                new ArrayList<>(data.passengers.values());

        mergeSort(a, 0, a.size() - 1);

        System.out.println(
                "\n===== SORTED PASSENGER RECORDS =====");

        if (a.isEmpty()) {
            System.out.println("No passengers registered.");
        }

        for (Passenger p : a) {
            show(p);
        }
    }

    // 7. Retrieve individual journey history
    // Linear Search Algorithm
    static void history() {

        Passenger p = find();
        int count = 0;

        System.out.println(
                "\n===== PASSENGER JOURNEY HISTORY =====");

        System.out.println("Passenger: " + p.name);

        for (Journey j : data.journeys) {

            if (j.card.equals(p.card)) {
                System.out.println(j);
                count++;
            }
        }

        if (count == 0) {
            System.out.println("No journey records found.");
        }

        System.out.println("Total journeys: " + count);
    }

    // 8. Ridership analysis and reporting
    static void report() {

        LocalDate start = LocalDate.parse(
                read("Start date (YYYY-MM-DD): "));

        LocalDate end = LocalDate.parse(
                read("End date (YYYY-MM-DD): "));

        if (end.isBefore(start)) {
            throw new IllegalArgumentException(
                    "Invalid date range.");
        }

        // HashMap for route frequency
        HashMap<String, Integer> routes =
                new HashMap<>();

        // HashMap for passenger usage
        HashMap<String, Integer> usage =
                new HashMap<>();

        // TreeMap for date-wise ridership
        TreeMap<LocalDate, Integer> daily =
                new TreeMap<>();

        long revenue = 0;
        int count = 0;

        for (Journey j : data.journeys) {

            LocalDate d = j.time.toLocalDate();

            if (d.isBefore(start) || d.isAfter(end)) {
                continue;
            }

            count++;
            revenue += j.fare;

            String route =
                    j.from.toLowerCase(Locale.ROOT)
                    + " -> "
                    + j.to.toLowerCase(Locale.ROOT);

            routes.merge(route, 1, Integer::sum);

            usage.merge(j.card, 1, Integer::sum);

            daily.merge(d, 1, Integer::sum);
        }

        System.out.println(
                "\n========================================");
        System.out.println(
                "           RIDERSHIP DASHBOARD");
        System.out.println(
                "========================================");

        System.out.println(
                "Total registered passengers : "
                + data.passengers.size());

        System.out.println(
                "Total journeys              : " + count);

        System.out.println(
                "Unique passengers travelled : "
                + usage.size());

        System.out.println(
                "Total revenue               : Rs. "
                + revenue);

        System.out.println(
                "Unique routes               : "
                + routes.size());

        System.out.println(
                "\n===== FREQUENTLY USED ROUTES =====");

        routes.entrySet()
                .stream()
                .sorted(
                        Map.Entry.<String, Integer>
                                comparingByValue()
                                .reversed()
                                .thenComparing(
                                        Map.Entry.comparingByKey()))
                .forEach(e -> System.out.println(
                        e.getKey() + " : "
                        + e.getValue() + " journeys"));

        System.out.println(
                "\n===== PASSENGER USAGE PATTERNS =====");

        for (Map.Entry<String, Integer> e
                : usage.entrySet()) {

            Passenger p = data.passengers.get(e.getKey());

            System.out.println(
                    e.getKey() + " | "
                    + p.name + " | "
                    + e.getValue() + " journeys");
        }

        System.out.println(
                "\n===== DATE-WISE RIDERSHIP =====");

        for (Map.Entry<LocalDate, Integer> e
                : daily.entrySet()) {

            System.out.println(
                    e.getKey() + " : "
                    + e.getValue() + " journeys");
        }

        if (count == 0) {
            System.out.println(
                    "No journeys found in the selected period.");
        }

        System.out.println(
                "========================================");
    }

    // Main method
    public static void main(String[] args) {

        try {
            load();

        } catch (Exception e) {

            System.out.println(
                    "Cannot load saved data: "
                    + e.getMessage());

            return;
        }

        System.out.println(
                "============================================");
        System.out.println(
                "   SMART CARD RIDERSHIP MANAGEMENT SYSTEM");
        System.out.println(
                "============================================");

        while (true) {

            System.out.println("\n========== MAIN MENU ==========");

            System.out.println("1. New Register");
            System.out.println("2. Recharge Smart Card");
            System.out.println("3. Record Journey");
            System.out.println("4. Search Passenger");
            System.out.println("5. Update Passenger");
            System.out.println("6. Sort and Display Passengers");
            System.out.println("7. Passenger Journey History");
            System.out.println("8. Ridership Analysis Report");
            System.out.println("9. Display All Journeys");
            System.out.println("0. Exit");

            System.out.println(
                    "===============================");

            if (!sc.hasNextLine()) {
                return;
            }

            try {

                switch (read(" ")) {

                    case "1":
                        register();
                        break;

                    case "2":
                        recharge();
                        break;

                    case "3":
                        travel();
                        break;

                    case "4":
                        System.out.println(
                                "\n===== PASSENGER DETAILS =====");
                        show(find());
                        break;

                    case "5":
                        Passenger p = find();
                        p.name = read("Enter new name: ");
                        save();

                        System.out.println(
                                "Passenger details updated successfully!");

                        show(p);
                        break;

                    case "6":
                        sorted();
                        break;

                    case "7":
                        history();
                        break;

                    case "8":
                        report();
                        break;

                    case "9":
                        System.out.println(
                                "\n===== ALL JOURNEY RECORDS =====");

                        for (Journey j : data.journeys) {
                            System.out.println(j);
                        }

                        System.out.println(
                                "Total journeys: "
                                + data.journeys.size());
                        break;

                    case "0":
                        System.out.println(
                                "Thank you for using Smart Card Ridership Management System!");

                        return;

                    default:
                        System.out.println(
                                "Invalid choice. Please try again.");
                }

            } catch (Exception e) {

                System.out.println(
                        "Error: " + e.getMessage());
            }
        }
    }
}
