package emp_proj;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class MainApp {
    private static final EmployeeDAO dao = new EmployeeDAO();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        boolean running = true;
        System.out.println("=== Employee CRUD (MySQL) ===");

        while (running) {
            printMenu();
            System.out.print("Option: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1": create(sc); break;
                    case "2": listAll(); break;
                    case "3": viewById(sc); break;
                    case "4": update(sc); break;
                    case "5": delete(sc); break;
                    case "6": running = false; break;
                    default: System.out.println("Invalid option.");
                }
            } catch (SQLException ex) {
                System.out.println("Database error: " + ex.getMessage());
                ex.printStackTrace(System.out);
            }
            System.out.println();
        }

        sc.close();
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("1. Create employee");
        System.out.println("2. List all employees");
        System.out.println("3. View employee by ID");
        System.out.println("4. Update employee");
        System.out.println("5. Delete employee");
        System.out.println("6. Exit");
    }

    private static void create(Scanner sc) throws SQLException {
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Role: ");
        String role = sc.nextLine().trim();
        double salary = readDouble(sc, "Salary: ");
        Employee emp = new Employee(name, role, salary);
        Employee created = dao.create(emp);
        System.out.println("Created: " + created);
    }

    private static void listAll() throws SQLException {
        List<Employee> all = dao.findAll();
        if (all.isEmpty()) System.out.println("No employees found.");
        else all.forEach(System.out::println);
    }

    private static void viewById(Scanner sc) throws SQLException {
        int id = readInt(sc, "Enter ID: ");
        Optional<Employee> opt = dao.findById(id);
        System.out.println(opt.map(Employee::toString).orElse("Not found"));
    }

    private static void update(Scanner sc) throws SQLException {
        int id = readInt(sc, "Enter ID to update: ");
        Optional<Employee> opt = dao.findById(id);
        if (opt.isEmpty()) { System.out.println("Employee not found."); return; }
        Employee e = opt.get();
        System.out.println("Current: " + e);
        System.out.print("New name (leave blank to keep): ");
        String name = sc.nextLine().trim();
        if (!name.isEmpty()) e.setName(name);
        System.out.print("New role (leave blank to keep): ");
        String role = sc.nextLine().trim();
        if (!role.isEmpty()) e.setRole(role);
        String sSalary;
        System.out.print("New salary (leave blank to keep): ");
        sSalary = sc.nextLine().trim();
        if (!sSalary.isEmpty()) e.setSalary(Double.parseDouble(sSalary));
        boolean ok = dao.update(e);
        System.out.println(ok ? "Updated." : "Update failed.");
    }

    private static void delete(Scanner sc) throws SQLException {
        int id = readInt(sc, "Enter ID to delete: ");
        boolean ok = dao.delete(id);
        System.out.println(ok ? "Deleted." : "Employee not found.");
    }

    private static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try { return Integer.parseInt(line); }
            catch (NumberFormatException ex) { System.out.println("Enter a valid integer."); }
        }
    }

    private static double readDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try { return Double.parseDouble(line); }
            catch (NumberFormatException ex) { System.out.println("Enter a valid number."); }
        }
    }
}