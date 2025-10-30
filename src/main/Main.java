package main;

import config.config;
import java.util.Scanner;

public class Main {

    public static void viewUser() {
        String Query = "SELECT * FROM tbl_user";
        String[] votersHeaders = {"UID", "Name", "Email", "Contact", "Password", "Role", "Status"};
        String[] votersColumns = {"u_id", "u_name", "u_email", "u_contact", "u_password", "u_role", "u_status"};
        config conf = new config();
        conf.viewRecords(Query, votersHeaders, votersColumns);
    }

    public static void registerUser(config conf, Scanner sc) {
        System.out.println("=== REGISTER ACCOUNT ===");
        System.out.print("Enter Name: ");
        String name = sc.next();
        System.out.print("Enter Email: ");
        String email = sc.next();
        System.out.print("Enter Contact: ");
        String contact = sc.next();
        System.out.print("Enter Password: ");
        String password = sc.next();
        System.out.print("Enter Role (admin/cashier): ");
        String role = sc.next();

        // Check if email already exists
        String checkSql = "SELECT * FROM tbl_user WHERE u_email = ?";
        java.util.List<java.util.Map<String, Object>> existing = conf.fetchRecords(checkSql, email);

        if (!existing.isEmpty()) {
            System.out.println("The Email is Already Exist, Please Enter Another Email");
            return;
        }

        // Add user with default status = Pending
        String sql = "INSERT INTO tbl_user (u_name, u_email, u_contact, u_password, u_role, u_status) VALUES (?, ?, ?, ?, ?, ?)";
        conf.addRecord(sql, name, email, contact, password, role, "Pending");
        System.out.println("Registration successful! Waiting for admin approval.");
    }

    public static String loginUser(config conf, Scanner sc) {
        System.out.println("=== LOGIN ===");
        System.out.print("Enter Email: ");
        String email = sc.next();
        System.out.print("Enter Password: ");
        String password = sc.next();

        String sql = "SELECT u_role, u_status FROM tbl_user WHERE u_email = ? AND u_password = ?";
        java.util.List<java.util.Map<String, Object>> result = conf.fetchRecords(sql, email, password);

        if (result.isEmpty()) {
            System.out.println("Invalid email or password!");
            return null;
        }

        String role = (String) result.get(0).get("u_role");
        String status = (String) result.get(0).get("u_status");

        if ("Pending".equalsIgnoreCase(status)) {
            System.out.println("Account pending approval. Please wait for admin approval.");
            return null;
        }

        System.out.println("Login successful! Role: " + role);
        return role;
    }

    public static void adminMenu(config conf, Scanner sc) {
        int choice;
        do {
            System.out.println("\n=== ADMIN MENU ===");
            System.out.println("1. Manage Users");
            System.out.println("2. Add Products");
            System.out.println("3. Add Order");
            System.out.println("4. Order Item");
            System.out.println("5. Payment");
            System.out.println("6. Logout");
            System.out.print("Enter Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    int userchoice;
                    System.out.println("==== USER MENU ===");
                    System.out.println("1. Add User");
                    System.out.println("2. View User");
                    System.out.println("3. Update User");
                    System.out.println("4. Delete User");
                    System.out.println("5. Back");
                    userchoice = sc.nextInt();

                    switch (userchoice) {
                        case 1:
                            System.out.print("Enter Name: ");
                            String name = sc.next();
                            System.out.print("Enter Email: ");
                            String email = sc.next();
                            System.out.print("Enter Contact: ");
                            String contact = sc.next();
                            System.out.print("Enter Password: ");
                            String password = sc.next();
                            System.out.print("Enter Role (admin/cashier): ");
                            String role = sc.next();
                            System.out.print("Enter Status (Pending/Approved): ");
                            String status = sc.next();

                            String sql = "INSERT INTO tbl_user (u_name, u_email, u_contact, u_password, u_role, u_status) VALUES (?, ?, ?, ?, ?, ?)";
                            conf.addRecord(sql, name, email, contact, password, role, status);
                            break;

                        case 2:
                            viewUser();
                            break;

                        case 3:
                            viewUser();
                            System.out.print("Enter id to update: ");
                            int id = sc.nextInt();
                            System.out.print("Enter new Name: ");
                            name = sc.next();
                            System.out.print("Enter new Email: ");
                            email = sc.next();
                            System.out.print("Enter new Contact: ");
                            contact = sc.next();
                            System.out.print("Enter new Role: ");
                            role = sc.next();
                            System.out.print("Enter new Status (Pending/Approved): ");
                            status = sc.next();

                            String qry = "UPDATE tbl_user SET u_name = ?, u_email = ?, u_contact = ?, u_role = ?, u_status = ? WHERE u_id = ?";
                            conf.updateRecord(qry, name, email, contact, role, status, id);
                            viewUser();
                            break;

                        case 4:
                            viewUser();
                            System.out.print("Enter id to delete: ");
                            id = sc.nextInt();
                            qry = "DELETE FROM tbl_user WHERE u_id = ?";
                            conf.deleteRecord(qry, id);
                            break;

                        case 5:
                            break;
                        default:
                            System.out.println("Invalid Choice");
                    }
                    break;

                case 6:
                    System.out.println("Logging out...");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        } while (choice != 6);
    }

    public static void cashierMenu(config conf, Scanner sc) {
        int choice;
        do {
            System.out.println("\n=== CASHIER MENU ===");
            System.out.println("1. View Users");
            System.out.println("2. Add Order");
            System.out.println("3. Payment");
            System.out.println("4. Logout");
            System.out.print("Enter Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    viewUser();
                    break;
                case 2:
                    System.out.println("Add Order function here...");
                    break;
                case 3:
                    System.out.println("Payment function here...");
                    break;
                case 4:
                    System.out.println("Logging out...");
                    break;
                default:
                    System.out.println("Invalid Choice!");
            }
        } while (choice != 4);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        config conf = new config();

        int choice;
        do {
            System.out.println("\n=== LOGIN SYSTEM ===");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    registerUser(conf, sc);
                    break;
                case 2:
                    String role = loginUser(conf, sc);
                    if (role != null) {
                        if (role.equalsIgnoreCase("admin")) {
                            adminMenu(conf, sc);
                        } else if (role.equalsIgnoreCase("cashier")) {
                            cashierMenu(conf, sc);
                        } else {
                            System.out.println("Unknown role. Contact admin.");
                        }
                    }
                    break;
                case 3:
                    System.out.println("Exiting program...");
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        } while (choice != 3);

        sc.close();
    }
}
