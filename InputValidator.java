import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// ================================================================
// InputValidator - all console input reading and validation
// ================================================================
public class InputValidator {
    private Scanner sc;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public InputValidator(Scanner sc) {
        this.sc = sc;
    }

    public String readString(String prompt) {
        String v = "";
        while (v.trim().isEmpty()) {
            System.out.print("  " + prompt);
            v = sc.nextLine();
            if (v.trim().isEmpty())
                System.out.println("  [!] Cannot be empty.");
        }
        return v.trim();
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print("  " + prompt);
            try {
                int v = Integer.parseInt(sc.nextLine().trim());
                if (v >= min && v <= max)
                    return v;
                System.out.printf("  [!] Enter %d to %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  [!] Numbers only.");
            }
        }
    }

    public double readAmount(String prompt) {
        while (true) {
            System.out.print("  " + prompt + " (PHP): ");
            try {
                double v = Double.parseDouble(sc.nextLine().trim());
                if (v >= 0)
                    return v;
                System.out.println("  [!] Cannot be negative.");
            } catch (NumberFormatException e) {
                System.out.println("  [!] Enter a number.");
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            System.out.print("  " + prompt + " (Y/N): ");
            String a = sc.nextLine().trim().toUpperCase();
            if (a.equals("Y"))
                return true;
            if (a.equals("N"))
                return false;
            System.out.println("  [!] Enter Y or N.");
        }
    }

    // Returns validated DD/MM/YYYY string
    public String readDate(String prompt) {
        while (true) {
            System.out.print("  " + prompt + " (DD/MM/YYYY): ");
            String v = sc.nextLine().trim();
            try {
                LocalDate.parse(v, DATE_FMT);
                return v;
            } catch (Exception e) {
                System.out.println("  [!] Use DD/MM/YYYY format e.g. 25/06/2025");
            }
        }
    }

    public String readPassword(String prompt) {
        System.out.print("  " + prompt);
        return sc.nextLine().trim();
    }

    public int readMenuChoice(int max) {
        return readInt("Enter choice [0-" + max + "]: ", 0, max);
    }

    public String readPaymentMethod() {
        System.out.println("\n  [1] GCash   [2] Bank Transfer");
        System.out.println("  (Cash payments are not accepted)");
        int c = readInt("Select method: ", 1, 2);
        if (c == 1)
            return "GCASH";
        return "BANK_TRANSFER";
    }

    public boolean isValidUsername(String u) {
        return u != null && u.matches("[a-zA-Z0-9_]{4,20}");
    }

    public boolean isValidPassword(String p) {
        return p != null && p.length() >= 6;
    }

    public boolean isValidEmail(String e) {
        return e != null && e.matches("^[\\w.+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$");
    }

    public boolean isValidContact(String c) {
        return c != null && c.matches("0[0-9]{10}");
    }

    public void pause() {
        System.out.print("\n  Press ENTER to continue...");
        sc.nextLine();
    }

    public void printDivider() {
        System.out.println("  " + "=".repeat(66));
    }

    public void printHeader(String title) {
        System.out.println();
        printDivider();
        System.out.printf("  %s%n", title);
        printDivider();
    }
}