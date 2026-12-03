import java.util.Scanner;
import java.util.HashSet;
class MetroPulseCO1 {
static long bruteComparisons = 0;
static long optimizedChecks = 0;

// Brute Force Approach - O(n^2)
static boolean bruteForce(int[] transactions) {

    for (int i = 0; i < transactions.length; i++) {

        for (int j = i + 1; j < transactions.length; j++) {

            bruteComparisons++;

            if (transactions[i] == transactions[j]) {
                return true;
            }
        }
    }

    return false;
}

// Optimized Approach using HashSet - O(n)
static boolean optimized(int[] transactions) {

    HashSet<Integer> seen = new HashSet<>();

    for (int id : transactions) {

        optimizedChecks++;

        if (!seen.add(id)) {
            return true;
        }
    }

    return false;
}

public static void main(String[] args) {

    Scanner sc = new Scanner(System.in);

    System.out.println("==================================");
    System.out.println("          METRO PULSE");
    System.out.println("      SMART CARD RIDERSHIP");
    System.out.println("==================================");

    System.out.print("Enter number of transactions: ");
    int n = sc.nextInt();

    if (n < 1) {
        System.out.println("Invalid number of transactions.");
        sc.close();
        return;
    }

    int[] transactions = new int[n];

    System.out.println("Enter transaction IDs:");

    for (int i = 0; i < n; i++) {
        transactions[i] = sc.nextInt();
    }

    // Brute Force Execution
    boolean bruteResult = bruteForce(transactions);

    // Optimized Execution
    boolean optimizedResult = optimized(transactions);

    System.out.println("\n========== RESULTS ==========");

    System.out.println("\nBRUTE FORCE APPROACH");
    System.out.println("Duplicate Found: " + bruteResult);
    System.out.println("Comparisons: " + bruteComparisons);
    System.out.println("Time Complexity: O(n^2)");
    System.out.println("Space Complexity: O(1)");

    System.out.println("\nOPTIMIZED APPROACH");
    System.out.println("Duplicate Found: " + optimizedResult);
    System.out.println("Checks: " + optimizedChecks);
    System.out.println("Time Complexity: O(n) Average");
    System.out.println("Space Complexity: O(n)");

    System.out.println("\n======= METRO PULSE REPORT =======");

    if (optimizedResult) {
        System.out.println("Repeated transaction detected!");
    } else {
        System.out.println("All transaction IDs are unique.");
    }

    System.out.println("Total Transactions: " + n);

    System.out.println("==================================");

    sc.close();
}
}