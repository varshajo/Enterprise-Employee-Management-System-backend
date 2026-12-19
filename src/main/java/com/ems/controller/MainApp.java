package com.ems.controller;

import com.ems.entity.Employee;
import com.ems.entity.LeaveRequest;
import com.ems.entity.Payroll;
import com.ems.service.AttendanceLeaveService;
import com.ems.service.EmployeeService;
import com.ems.service.PayrollService;
import com.ems.util.HibernateUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class MainApp {
    private static final EmployeeService empService = new EmployeeService();
    private static final AttendanceLeaveService attLeaveService = new AttendanceLeaveService();
    private static final PayrollService payrollService = new PayrollService();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("===================================================");
        System.out.println("   ENTERPRISE EMPLOYEE MANAGEMENT SYSTEM (RBAC)    ");
        System.out.println("===================================================");

        boolean systemRunning = true;

        while (systemRunning) {
            System.out.println("\nSelect Login Role:");
            System.out.println("1. HR Admin Login");
            System.out.println("2. Employee Self-Service Login");
            System.out.println("0. Shutdown System");
            System.out.print("Enter Choice: ");

            int roleChoice = sc.nextInt();
            sc.nextLine();

            switch (roleChoice) {
                case 1 -> {
                    System.out.print("Enter HR Admin Password: ");
                    String pass = sc.nextLine();
                    if ("admin123".equals(pass)) {
                        System.out.println("-> HR Admin Authenticated!");
                        showAdminMenu();
                    } else {
                        System.err.println("ACCESS DENIED: Invalid Admin Password!");
                    }
                }
                case 2 -> {
                    System.out.print("Enter Your Employee ID: ");
                    int empId = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Your Registered Email: ");
                    String email = sc.nextLine();

                    Employee loggedInEmp = authenticateEmployee(empId, email);
                    if (loggedInEmp != null) {
                        System.out.println("-> Welcome, " + loggedInEmp.getName() + " (" + loggedInEmp.getDesignation() + ")!");
                        showEmployeeMenu(loggedInEmp);
                    } else {
                        System.err.println("ACCESS DENIED: Invalid Employee ID or Email!");
                    }
                }
                case 0 -> {
                    systemRunning = false;
                    HibernateUtil.shutdown();
                    System.out.println("System closed safely.");
                }
                default -> System.out.println("Invalid role selection!");
            }
        }
    }

    private static Employee authenticateEmployee(int empId, String email) {
        return empService.getAllEmployees().stream()
                .filter(e -> e.getEmpId() == empId && e.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    // ==================== HR ADMIN MENU (FULL ACCESS) ====================
    private static void showAdminMenu() {
        boolean adminSession = true;
        while (adminSession) {
            System.out.println("\n--- [HR ADMIN PORTAL] ---");
            System.out.println("1. Add New Employee");
            System.out.println("2. View All Employees");
            System.out.println("3. Filter Employees by Department (HQL)");
            System.out.println("4. Update Employee Salary");
            System.out.println("5. Approve Pending Leaves");
            System.out.println("6. Generate Monthly Payroll & Export Slip");
            System.out.println("7. HR Department Analytics Dashboard (HQL)");
            System.out.println("8. View System Audit Logs");
            System.out.println("9. Logout to Main Menu");
            System.out.print("Enter Choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            try {
                switch (choice) {
                    case 1 -> {
                        System.out.print("Name: "); String name = sc.nextLine();
                        System.out.print("Email: "); String email = sc.nextLine();
                        System.out.print("Designation: "); String role = sc.nextLine();
                        System.out.print("Monthly Base Salary: "); double sal = sc.nextDouble();
                        sc.nextLine();
                        System.out.print("Department Name: "); String dept = sc.nextLine();
                        empService.addEmployee(name, email, role, sal, dept);
                        System.out.println("Employee added successfully!");
                    }
                    case 2 -> empService.getAllEmployees().forEach(System.out::println);
                    case 3 -> {
                        System.out.print("Enter Department Name: ");
                        String dept = sc.nextLine();
                        empService.getEmployeesByDept(dept).forEach(System.out::println);
                    }
                    case 4 -> {
                        System.out.print("Employee ID: "); int id = sc.nextInt();
                        System.out.print("New Salary: "); double newSal = sc.nextDouble();
                        empService.updateSalary(id, newSal);
                        System.out.println("Salary updated & logged!");
                    }
                    case 5 -> {
                        List<LeaveRequest> pending = attLeaveService.getPendingLeaves();
                        if (pending.isEmpty()) {
                            System.out.println("No pending leaves.");
                        } else {
                            pending.forEach(l -> System.out.println("Leave ID: " + l.getLeaveId() + " | Emp: " + l.getEmployee().getName() + " | Days: " + l.getDays()));
                            System.out.print("Enter Leave ID to Approve: ");
                            int lId = sc.nextInt();
                            attLeaveService.approveLeave(lId);
                            System.out.println("Leave Approved & Balance Deducted!");
                        }
                    }
                    case 6 -> {
                        System.out.print("Employee ID: "); int id = sc.nextInt();
                        System.out.print("Month (1-12): "); int month = sc.nextInt();
                        System.out.print("Year (e.g. 2026): "); int year = sc.nextInt();
                        Payroll p = payrollService.generateMonthlyPayroll(id, month, year);
                        System.out.println("Generated: " + p);
                    }
                    case 7 -> empService.printDepartmentAnalytics();
                    case 8 -> empService.viewAuditLogs().forEach(System.out::println);
                    case 9 -> {
                        adminSession = false;
                        System.out.println("Logged out from HR Admin.");
                    }
                    default -> System.out.println("Invalid choice!");
                }
            } catch (Exception e) {
                System.err.println("ERROR: " + e.getMessage());
            }
        }
    }

    // ==================== EMPLOYEE SELF-SERVICE MENU (RESTRICTED ACCESS) ====================
    private static void showEmployeeMenu(Employee emp) {
        boolean empSession = true;
        while (empSession) {
            System.out.println("\n--- [EMPLOYEE PORTAL: " + emp.getName() + "] ---");
            System.out.println("1. View My Profile & Leave Balance");
            System.out.println("2. Mark Today's Attendance");
            System.out.println("3. Apply for Leave");
            System.out.println("4. View My Payslips");
            System.out.println("5. Logout to Main Menu");
            System.out.print("Enter Choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            try {
                switch (choice) {
                    case 1 -> {
                        // Fetch fresh data from DB
                        Employee fresh = authenticateEmployee(emp.getEmpId(), emp.getEmail());
                        System.out.println(fresh);
                    }
                    case 2 -> {
                        System.out.print("Date (YYYY-MM-DD): "); LocalDate date = LocalDate.parse(sc.nextLine());
                        System.out.print("Status (PRESENT/ABSENT): "); String status = sc.nextLine();
                        attLeaveService.markAttendance(emp.getEmpId(), date, status);
                        System.out.println("Attendance recorded!");
                    }
                    case 3 -> {
                        System.out.print("Start Date (YYYY-MM-DD): "); LocalDate date = LocalDate.parse(sc.nextLine());
                        System.out.print("Number of Days: "); int days = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Reason: "); String reason = sc.nextLine();
                        attLeaveService.applyLeave(emp.getEmpId(), date, days, reason);
                        System.out.println("Leave request submitted for HR approval!");
                    }
                    case 4 -> {
                        List<Payroll> slips = payrollService.getEmployeePayslips(emp.getEmpId());
                        if (slips.isEmpty()) System.out.println("No payslips generated yet.");
                        else slips.forEach(System.out::println);
                    }
                    case 5 -> {
                        empSession = false;
                        System.out.println("Logged out successfully.");
                    }
                    default -> System.out.println("Invalid choice!");
                }
                } catch (Exception e) {
                System.err.println("ERROR: " + e.getMessage());
                }
                }
                }
                }

