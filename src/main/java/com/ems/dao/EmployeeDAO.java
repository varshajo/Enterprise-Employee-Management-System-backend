
package com.ems.dao;

import com.ems.entity.AuditLog;
import com.ems.entity.Department;
import com.ems.entity.Employee;
import org.hibernate.Session;
import org.hibernate.query.Query;
import java.util.List;

public class EmployeeDAO {

    public void saveDepartment(Session session, Department dept) {
        session.persist(dept);
    }

    public Department getDepartmentByName(Session session, String name) {
        Query<Department> query = session.createQuery("FROM Department WHERE deptName = :name", Department.class);
        query.setParameter("name", name);
        return query.uniqueResult();
    }

    public void saveEmployee(Session session, Employee emp) {
        session.persist(emp);
        session.persist(new AuditLog("CREATE_EMP", "Added employee: " + emp.getName()));
    }

    public Employee getEmployeeById(Session session, int empId) {
        return session.get(Employee.class, empId);
    }

    public List<Employee> getAllEmployees(Session session) {
        return session.createQuery("FROM Employee", Employee.class).list();
    }

    // HQL Query with Join / Relationship filter
    public List<Employee> getEmployeesByDepartment(Session session, String deptName) {
        String hql = "FROM Employee e WHERE e.department.deptName = :dName";
        Query<Employee> query = session.createQuery(hql, Employee.class);
        query.setParameter("dName", deptName);
        return query.list();
    }

    public void updateEmployeeSalary(Session session, Employee emp, double newSalary) {
        double oldSalary = emp.getBaseSalary();
        emp.setBaseSalary(newSalary);
        session.merge(emp);
        session.persist(new AuditLog("SALARY_UPDATE",
                "Emp ID " + emp.getEmpId() + " salary changed from " + oldSalary + " to " + newSalary));
    }

    public void deleteEmployee(Session session, Employee emp) {
        session.remove(emp);
        session.persist(new AuditLog("DELETE_EMP", "Deleted employee: " + emp.getName()));
    }

    public List<AuditLog> getAuditLogs(Session session) {
        return session.createQuery("FROM AuditLog ORDER BY timestamp DESC", AuditLog.class).list();
    }
    // HQL GROUP BY & Aggregate Functions for HR Analytics Dashboard
    public List<Object[]> getDepartmentAnalytics(Session session) {
        String hql = "SELECT d.deptName, COUNT(e), COALESCE(SUM(e.baseSalary), 0), COALESCE(AVG(e.baseSalary), 0) " +
                     "FROM Department d LEFT JOIN d.employees e GROUP BY d.deptName";
        return session.createQuery(hql, Object[].class).list();
    }

}
