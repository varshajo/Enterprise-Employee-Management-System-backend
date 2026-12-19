
package com.ems.service;

import com.ems.dao.EmployeeDAO;
import com.ems.entity.AuditLog;
import com.ems.entity.Department;
import com.ems.entity.Employee;
import com.ems.exception.EMSException;
import com.ems.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

public class EmployeeService {
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    public void addEmployee(String name, String email, String designation, double salary, String deptName) throws EMSException {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            if (salary <= 0) {
                throw new EMSException("Salary must be greater than zero!");
            }

            Department dept = employeeDAO.getDepartmentByName(session, deptName);
            if (dept == null) {
                dept = new Department(deptName);
                employeeDAO.saveDepartment(session, dept);
            }

            Employee emp = new Employee(name, email, designation, salary, dept);
            employeeDAO.saveEmployee(session, emp);

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new EMSException("Failed to add employee: " + e.getMessage());
        }
    }

    public List<Employee> getAllEmployees() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return employeeDAO.getAllEmployees(session);
        }
    }

    public List<Employee> getEmployeesByDept(String deptName) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return employeeDAO.getEmployeesByDepartment(session, deptName);
        }
    }

    public void updateSalary(int empId, double newSalary) throws EMSException {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Employee emp = employeeDAO.getEmployeeById(session, empId);
            if (emp == null) throw new EMSException("Employee not found!");

            employeeDAO.updateEmployeeSalary(session, emp, newSalary);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new EMSException(e.getMessage());
        }
    }

    public List<AuditLog> viewAuditLogs() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return employeeDAO.getAuditLogs(session);
        }
    }
    public void printDepartmentAnalytics() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Object[]> stats = employeeDAO.getDepartmentAnalytics(session);
            System.out.println("\n================ HR DEPARTMENT ANALYTICS ================");
            System.out.printf("%-15s | %-10s | %-15s | %-15s%n", "Department", "Headcount", "Total Budget", "Avg Salary");
            System.out.println("---------------------------------------------------------");
            for (Object[] row : stats) {
                System.out.printf("%-15s | %-10d | %-15.2f | %-15.2f%n",
                        row[0], (Long) row[1], (Double) row[2], (Double) row[3]);
            }
            System.out.println("=========================================================");
        }
    }

}
