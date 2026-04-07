package grill_foodie_system;

import java.io.*;
import java.util.*;

class Food {
    String name, category, description;
    double price;

    Food(String name, String category, double price, String description) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.description = description;
    }

    public String toFile() {
        return category + "|" + name + "|" + price + "|" + description;
    }
}

public class GrillFoodieSystem {

    static Scanner sc = new Scanner(System.in);
    static ArrayList<Food> menu = new ArrayList<>();
    static final String FILE = "food.txt";
    static String currentSort = "NONE";

    public static void main(String[] args) {
        loadData();
        preload();

        while (true) {
            printHeader("GRILL FOODIE SYSTEM");
            System.out.println("1. Admin Login");
            System.out.println("2. User Access");
            System.out.println("3. Exit");

            switch (getInt("Choose: ")) {
                case 1 -> adminLogin();
                case 2 -> userMenu();
                case 3 -> {
                    saveData();
                    System.out.println("Goodbye!");
                    return;
                }
                default -> error();
            }
        }
    }

    // ================= LOGIN =================
    static void adminLogin() {
        System.out.print("Username: ");
        String u = sc.nextLine();

        String p = readPassword("Password: ");

        if (u.equals("admin") && p.equals("1234")) {
            adminMenu();
        } else {
            System.out.println("Invalid login!");
        }
    }

    // ================= PASSWORD MASK =================
    static String readPassword(String prompt) {
        System.out.print(prompt);
        StringBuilder pass = new StringBuilder();

        try {
            while (true) {
                int ch = System.in.read();

                if (ch == '\n' || ch == '\r') break;

                if (ch == 8) { // backspace
                    if (pass.length() > 0) {
                        pass.deleteCharAt(pass.length() - 1);
                        System.out.print("\b \b");
                    }
                } else {
                    pass.append((char) ch);
                    System.out.print("*");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        System.out.println();
        return pass.toString();
    }

    // ================= MENUS =================
    static void adminMenu() {
        while (true) {
            printHeader("ADMIN MENU");
            System.out.println("1. View Catalog");
            System.out.println("2. Add Food");
            System.out.println("3. Update Food");
            System.out.println("4. Delete Food");
            System.out.println("5. Search");
            System.out.println("6. Sort (" + nextSort() + ")");
            System.out.println("7. Filter by Category");
            System.out.println("8. Back");

            switch (getInt("Choose: ")) {
                case 1 -> display(menu);
                case 2 -> addFood();
                case 3 -> updateFood();
                case 4 -> deleteFood();
                case 5 -> search();
                case 6 -> sort();
                case 7 -> filterCategory();
                case 8 -> { return; }
                default -> error();
            }
        }
    }

    static void userMenu() {
        while (true) {
            printHeader("USER MENU");
            System.out.println("1. View Catalog");
            System.out.println("2. Search");
            System.out.println("3. Sort (" + nextSort() + ")");
            System.out.println("4. Filter by Category");
            System.out.println("5. Back");

            switch (getInt("Choose: ")) {
                case 1 -> display(menu);
                case 2 -> search();
                case 3 -> sort();
                case 4 -> filterCategory();
                case 5 -> { return; }
                default -> error();
            }
        }
    }

    // ================= DISPLAY =================
    static void display(List<Food> list) {
        printHeader("FOOD CATALOG (Sorted: " + currentSort + ")");
        System.out.printf("%-5s %-15s %-20s %-10s %-25s\n",
                "No.", "Category", "Name", "Price", "Description");
        System.out.println("--------------------------------------------------------------------------");

        int i = 1;
        for (Food f : list) {
            System.out.printf("%-5d %-15s %-20s $%-9.2f %-25s\n",
                    i++, f.category, f.name, f.price, f.description);
        }
    }

    // ================= CATEGORY CHOICE =================
    static String chooseCategory() {
        Set<String> categories = new LinkedHashSet<>();
        for (Food f : menu) categories.add(f.category);

        System.out.println("Choose Category:");
        int i = 1;
        List<String> list = new ArrayList<>(categories);

        for (String c : list) {
            System.out.println(i++ + ". " + c);
        }

        System.out.println(i + ". Add New Category");

        int choice = getInt("Choice: ");

        if (choice >= 1 && choice <= list.size()) {
            return list.get(choice - 1);
        } else {
            System.out.print("Enter new category: ");
            return capitalize(sc.nextLine());
        }
    }

    // ================= CRUD =================
    static void addFood() {
        String name = capitalize(input("Name: "));
        String cat = chooseCategory();
        double price = getDouble("Price: ");

        while (price <= 0) {
            System.out.println("Invalid Input");
            price = getDouble("Price: ");
        }

        String desc = capitalize(input("Description: "));

        menu.add(new Food(name, cat, price, desc));
        saveData();
        System.out.println("Added!");
    }

    static void updateFood() {
        display(menu);
        int i = getInt("Select #: ") - 1;

        if (validIndex(i)) {
            Food f = menu.get(i);

            f.name = capitalize(input("New Name: "));
            f.category = chooseCategory();
            f.price = getDouble("New Price: ");

            while (f.price <= 0) {
                System.out.println("Invalid Input");
                f.price = getDouble("Price: ");
            }

            f.description = capitalize(input("New Description: "));
            saveData();
            System.out.println("Updated!");
        } else error();
    }

    static void deleteFood() {
        display(menu);
        int i = getInt("Delete #: ") - 1;

        if (validIndex(i)) {
            menu.remove(i);
            saveData();
            System.out.println("Deleted!");
        } else error();
    }

    // ================= SEARCH =================
    static void search() {
        String s = input("Search name: ").toLowerCase();
        List<Food> result = new ArrayList<>();

        for (Food f : menu) {
            if (f.name.toLowerCase().contains(s)) {
                result.add(f);
            }
        }

        display(result);
    }

    // ================= SORT =================
    static void sort() {
        if (currentSort.equals("PRICE")) {
            menu.sort(Comparator.comparing(f -> f.category.toLowerCase()));
            currentSort = "CATEGORY";
            System.out.println("Sorted by Category!");
        } else {
            menu.sort(Comparator.comparingDouble(f -> f.price));
            currentSort = "PRICE";
            System.out.println("Sorted by Price!");
        }

        display(menu);
    }

    static String nextSort() {
        return currentSort.equals("PRICE") ? "Category" : "Price";
    }

    // ================= FILTER =================
    static void filterCategory() {
        String cat = input("Enter category: ").toLowerCase();
        List<Food> result = new ArrayList<>();

        for (Food f : menu) {
            if (f.category.toLowerCase().contains(cat)) {
                result.add(f);
            }
        }

        display(result);
    }

    // ================= FILE =================
    static void saveData() {
        try (FileWriter fw = new FileWriter(FILE)) {
            for (Food f : menu) {
                fw.write(f.toFile() + "\n");
            }
        } catch (Exception e) {
            System.out.println("Save error!");
        }
    }

    static void loadData() {
        try (Scanner file = new Scanner(new File(FILE))) {
            while (file.hasNextLine()) {
                String[] d = file.nextLine().split("\\|");
                menu.add(new Food(d[1], d[0],
                        Double.parseDouble(d[2]), d[3]));
            }
        } catch (Exception e) {
            System.out.println("No data found.");
        }
    }

    // ================= UTIL =================
    static String input(String msg) {
        System.out.print(msg);
        return sc.nextLine();
    }

    static String capitalize(String text) {
        if (text.isEmpty()) return text;
        return text.substring(0,1).toUpperCase() + text.substring(1).toLowerCase();
    }

    static int getInt(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                return Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Numbers only!");
            }
        }
    }

    static double getDouble(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                return Double.parseDouble(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Invalid number!");
            }
        }
    }

    static boolean validIndex(int i) {
        return i >= 0 && i < menu.size();
    }

    static void error() {
        System.out.println("Invalid choice!");
    }

    static void printHeader(String title) {
        System.out.println("\n====================================");
        System.out.println("   " + title);
        System.out.println("====================================");
    }

    // ================= PRELOAD =================
    static void preload() {
        if (menu.isEmpty()) {
            menu.add(new Food("Chicken Steak", "Main Course", 15, "Grilled chicken"));
            menu.add(new Food("Beef Steak", "Main Course", 20, "Juicy beef"));
            menu.add(new Food("Pork Steak", "Main Course", 18, "Tender pork"));
            menu.add(new Food("Soy Sauce", "Appetizer", 2, "Savory sauce"));
            menu.add(new Food("BBQ Sauce", "Appetizer", 3, "BBQ flavor"));
            menu.add(new Food("Paprika", "Appetizer", 4, "Spicy"));
            menu.add(new Food("Soda", "Drinks", 1, "Cold drink"));
            menu.add(new Food("Lemon", "Drinks", 2, "Fresh"));
            menu.add(new Food("Green Tea", "Drinks", 3, "Healthy"));
            saveData();
        }
    }
}
