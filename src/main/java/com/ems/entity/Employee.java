
package com.ems.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int empId;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private String designation;
    private double baseSalary; // Monthly Base Salary
    private int leaveBalance = 12; // Default 12 Paid Leaves per year

    @ManyToOne
    @JoinColumn(name = "dept_id")
    private Department department;

    public Employee() {}

    public Employee(String name, String email, String designation, double baseSalary, Department department) {
        this.name = name;
        this.email = email;
        this.designation = designation;
        this.baseSalary = baseSalary;
        this.department = department;
    }

    // Getters and Setters
    public int getEmpId() { return empId; }
    public void setEmpId(int empId) { this.empId = empId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public double getBaseSalary() { return baseSalary; }
    public void setBaseSalary(double baseSalary) { this.baseSalary = baseSalary; }
    public int getLeaveBalance() { return leaveBalance; }
    public void setLeaveBalance(int leaveBalance) { this.leaveBalance = leaveBalance; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Dept: %s | Role: %s | Base Salary: %.2f | Leave Bal: %d",
                empId, name, (department != null ? department.getDeptName() : "N/A"), designation, baseSalary, leaveBalance);
    }
}
