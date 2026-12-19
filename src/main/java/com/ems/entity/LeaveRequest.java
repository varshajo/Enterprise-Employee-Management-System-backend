package com.ems.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "leave_requests")
public class LeaveRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int leaveId;

    @ManyToOne
    @JoinColumn(name = "emp_id", nullable = false)
    private Employee employee;

    private LocalDate startDate;
    private int days;
    private String reason;
    private String status; // PENDING, APPROVED, REJECTED

    public LeaveRequest() {}
    public LeaveRequest(Employee employee, LocalDate startDate, int days, String reason) {
        this.employee = employee;
        this.startDate = startDate;
        this.days = days;
        this.reason = reason;
        this.status = "PENDING";
    }

    public int getLeaveId() { return leaveId; }
    public Employee getEmployee() { return employee; }
    public LocalDate getStartDate() { return startDate; }
    public int getDays() { return days; }
    public String getReason() { return reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
