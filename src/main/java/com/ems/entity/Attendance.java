
package com.ems.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "attendance")
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int attId;

    @ManyToOne
    @JoinColumn(name = "emp_id", nullable = false)
    private Employee employee;

    private LocalDate date;
    private String status; // PRESENT, ABSENT, HALF_DAY

    public Attendance() {}
    public Attendance(Employee employee, LocalDate date, String status) {
        this.employee = employee;
        this.date = date;
        this.status = status;
    }

    public int getAttId() { return attId; }
    public Employee getEmployee() { return employee; }
    public LocalDate getDate() { return date; }
    public String getStatus() { return status; }
}
