
package com.ems.service;

import com.ems.dao.AttendanceDAO;
import com.ems.dao.EmployeeDAO;
import com.ems.dao.LeaveDAO;
import com.ems.entity.Attendance;
import com.ems.entity.Employee;
import com.ems.entity.LeaveRequest;
import com.ems.exception.EMSException;
import com.ems.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.time.LocalDate;
import java.util.List;

public class AttendanceLeaveService {
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final LeaveDAO leaveDAO = new LeaveDAO();

    
    public void markAttendance(int empId, LocalDate date, String status) throws EMSException {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Employee emp = employeeDAO.getEmployeeById(session, empId);
            if (emp == null) throw new EMSException("Employee ID not found!");

            if (attendanceDAO.isAttendanceAlreadyMarked(session, empId, date)) {
                throw new EMSException("Duplicate Entry! Attendance already marked for " + emp.getName() + " on " + date);
            }

            Attendance att = new Attendance(emp, date, status.toUpperCase());
            attendanceDAO.saveAttendance(session, att);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new EMSException(e.getMessage());
        }
    }


    public void applyLeave(int empId, LocalDate startDate, int days, String reason) throws EMSException {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Employee emp = employeeDAO.getEmployeeById(session, empId);
            if (emp == null) throw new EMSException("Employee ID not found!");

            if (emp.getLeaveBalance() < days) {
                throw new EMSException("Insufficient Leave Balance! Available: " + emp.getLeaveBalance());
            }

            LeaveRequest lr = new LeaveRequest(emp, startDate, days, reason);
            leaveDAO.saveLeaveRequest(session, lr);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new EMSException(e.getMessage());
        }
    }

    public void approveLeave(int leaveId) throws EMSException {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            LeaveRequest lr = leaveDAO.getLeaveById(session, leaveId);
            if (lr == null || !lr.getStatus().equals("PENDING")) {
                throw new EMSException("Invalid or already processed Leave Request!");
            }

            Employee emp = lr.getEmployee();
            if (emp.getLeaveBalance() < lr.getDays()) {
                throw new EMSException("Employee no longer has enough leave balance!");
            }

            // Deduct leave balance and approve
            emp.setLeaveBalance(emp.getLeaveBalance() - lr.getDays());
            lr.setStatus("APPROVED");

            session.merge(emp);
            leaveDAO.updateLeave(session, lr);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new EMSException(e.getMessage());
        }
    }

    public List<LeaveRequest> getPendingLeaves() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return leaveDAO.getPendingLeaves(session);
        }
    }
}
