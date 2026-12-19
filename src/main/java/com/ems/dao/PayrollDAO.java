package com.ems.dao;

import com.ems.entity.AuditLog;
import com.ems.entity.Payroll;
import org.hibernate.Session;
import java.util.List;

public class PayrollDAO {
    public void savePayroll(Session session, Payroll payroll) {
        session.persist(payroll);
        session.persist(new AuditLog("PAYROLL_GENERATED", payroll.toString()));
    }

    // Duplicate Check: Same employee, same month & year payroll already generated?
    public boolean isPayrollAlreadyGenerated(Session session, int empId, int month, int year) {
        String hql = "SELECT COUNT(p) FROM Payroll p WHERE p.employee.empId = :empId AND p.month = :month AND p.year = :year";
        Long count = session.createQuery(hql, Long.class)
                .setParameter("empId", empId)
                .setParameter("month", month)
                .setParameter("year", year)
                .uniqueResult();
        return count != null && count > 0;
    }

    public List<Payroll> getPayrollsByEmpId(Session session, int empId) {
        return session.createQuery("FROM Payroll WHERE employee.empId = :id", Payroll.class)
                .setParameter("id", empId)
                .list();
    }
}

