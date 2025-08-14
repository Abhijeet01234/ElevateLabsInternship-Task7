package com.empdbapp;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class EmployeeDBApp {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/employee";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Password657890";//The password will vary User to User
    
    public static void main(String[] args) {

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            System.out.println("Connected to the database successfully!");
            
            Scanner sc = new Scanner(System.in);
            int choice;
            
            do {
                System.out.println("\nEmployee Database Management System");
                System.out.println("-----------------------------------");
                System.out.println("1. Add Employee");
                System.out.println("2. View All Employees");
                System.out.println("3. Update Employee");
                System.out.println("4. Delete Employee");
                System.out.println("5. Exit");
                System.out.print("\nEnter your choice: ");
                
                choice = sc.nextInt();
                sc.nextLine(); //It will Consume a newline
                
                switch (choice) {
                    case 1:
                        addEmployee(connection, sc);
                        break;
                    case 2:
                        viewAllEmployees(connection);
                        break;
                    case 3:
                        updateEmployee(connection, sc);
                        break;
                    case 4:
                        deleteEmployee(connection, sc);
                        break;
                    case 5:
                        System.out.println("Exiting...");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } while (choice != 5);
            
        } catch (SQLException e) {
            //Using System.err insteadd of System.out method to get the error
            System.err.println("Database connection error: " + e.getMessage());
        }
    }
    
    private static void addEmployee(Connection connection, Scanner sc) throws SQLException {
        System.out.println("\n=== Add New Employee ===");
        System.out.print("Enter employee name: ");
        String name = sc.nextLine();
        
        System.out.print("Enter position: ");
        String position = sc.nextLine();
        
        System.out.print("Enter department: ");
        String department = sc.nextLine();
        
        System.out.print("Enter salary: ");
        double salary = sc.nextDouble();
        sc.nextLine(); //It will again Consume a newline
        
        System.out.print("Enter hire date (YYYY-MM-DD): ");
        String hireDate = sc.nextLine();
        
        String sql = "INSERT INTO employees (name, position, department, salary, hire_date) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, position);
            statement.setString(3, department);
            statement.setDouble(4, salary);
            statement.setString(5, hireDate);
            
            int rowsInserted = statement.executeUpdate();
            if (rowsInserted > 0) {
                System.out.println("\nEmployee added successfully!");
            }
        }
    }
    
    private static void viewAllEmployees(Connection connection) throws SQLException {
        System.out.println("\nEmployee List");
        System.out.println("-----------------------------------------------------------------------------");
        System.out.printf("%-5s %-20s %-15s %-15s %-10s %-12s%n", 
                          "ID", "Name", "Position", "Department", "Salary", "Hire Date");
        System.out.println("-----------------------------------------------------------------------------");        
        String sql = "SELECT * FROM employees";
        
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String name = resultSet.getString("name");
                String position = resultSet.getString("position");
                String department = resultSet.getString("department");
                double salary = resultSet.getDouble("salary");
                Date hireDate = resultSet.getDate("hire_date");
                
                System.out.printf("%-5d %-20s %-15s %-15s %-10.2f %-12s%n", 
                                  id, name, position, department, salary, hireDate);
            }
        }
    }
    
    private static void updateEmployee(Connection connection, Scanner sc) throws SQLException {
        System.out.println("\n=== Update Employee ===");
        System.out.print("Enter employee ID to update: ");
        int id = sc.nextInt();
        sc.nextLine();//still for new line
        
        //Checking if employee exists
        if (!employeeExists(connection, id)) {
            System.out.println("Employee with ID " + id + " does not exist.");
            return;
        }
        
        System.out.print("Enter new name (leave blank to keep current): ");
        String name = sc.nextLine();
        
        System.out.print("Enter new position (leave blank to keep current): ");
        String position = sc.nextLine();
        
        System.out.print("Enter new department (leave blank to keep current): ");
        String department = sc.nextLine();
        
        System.out.print("Enter new salary (enter 0 to keep current): ");
        double salary = sc.nextDouble();
        sc.nextLine(); //again for new line
        
        System.out.print("Enter new hire date (YYYY-MM-DD, leave blank to keep current): ");
        String hireDate = sc.nextLine();
        
        String sql = "UPDATE employees SET name = COALESCE(NULLIF(?, ''), name), " +
                     "position = COALESCE(NULLIF(?, ''), position), " +
                     "department = COALESCE(NULLIF(?, ''), department), " +
                     "salary = CASE WHEN ? = 0 THEN salary ELSE ? END, " +
                     "hire_date = COALESCE(NULLIF(?, ''), hire_date) " +
                     "WHERE id = ?";
        
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.isEmpty() ? null : name);
            statement.setString(2, position.isEmpty() ? null : position);
            statement.setString(3, department.isEmpty() ? null : department);
            statement.setDouble(4, salary);
            statement.setDouble(5, salary);
            statement.setString(6, hireDate.isEmpty() ? null : hireDate);
            statement.setInt(7, id);
            
            int rowsUpdated = statement.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("\nEmployee record updated successfully!");
            } else {
                System.out.println("\nNothing changed made into the employee record");
            }
        }
    }
    
    private static void deleteEmployee(Connection connection, Scanner sc) throws SQLException {
        System.out.println("\n=== Delete Employee ===");
        System.out.print("Enter employee ID to delete: ");
        int id = sc.nextInt();
        sc.nextLine(); //Consume a newline
        
        //Checking whether if employee exists or not
        if (!employeeExists(connection, id)) {
            System.out.println("\nEmployee with ID " + id + " does not exist");
            return;
        }
        
        System.out.print("\nAre you sure you want to delete this employee? (yes/no): ");
        String confirmation = sc.nextLine();
        
        if (confirmation.equalsIgnoreCase("yes")) {
            String sql = "DELETE FROM employees WHERE id = ?";
            
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, id);
                
                int rowsDeleted = statement.executeUpdate();
                if (rowsDeleted > 0) {
                    System.out.println("\nEmployee record deleted successfully!");
                }
            }
        } else {
            System.out.println("\nDeletion cancelled !!!");
        }
    }
    
    private static boolean employeeExists(Connection connection, int id) throws SQLException {
        String sql = "SELECT id FROM employees WHERE id = ?";
        
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }
}
