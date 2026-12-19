package com.ems.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "payrolls")
public class Payroll {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int payrollId;

    @ManyToOne
    @JoinColumn(name = "emp_id", nullable = false)
    private Employee employee;

    private int month;
    private int year;
    private int daysPresent;
    private double grossSalary;
    private double deductions; // PF + Tax + LOP
    private double netSalary;

    public Payroll() {}
    public Payroll(Employee employee, int month, int year, int daysPresent, double grossSalary, double deductions, double netSalary) {
        this.employee = employee;
        this.month = month;
        this.year = year;
        this.daysPresent = daysPresent;
        this.grossSalary = grossSalary;
        this.deductions = deductions;
        this.netSalary = netSalary;
    }

    @Override
    public String toString() {
        return String.format("Payroll [%d/%d] -> Emp: %s | Present: %d days | Gross: %.2f | Deductions: %.2f | Net Pay: %.2f",
                month, year, employee.getName(), daysPresent, grossSalary, deductions, netSalary);
    }
}
