package com.ems.service;

import com.ems.dao.AttendanceDAO;
import com.ems.dao.EmployeeDAO;
import com.ems.dao.PayrollDAO;
import com.ems.entity.Employee;
import com.ems.entity.Payroll;
import com.ems.exception.EMSException;
import com.ems.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

public class PayrollService {
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final PayrollDAO payrollDAO = new PayrollDAO();

    public Payroll generateMonthlyPayroll(int empId, int month, int year) throws EMSException {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Employee emp = employeeDAO.getEmployeeById(session, empId);
            if (emp == null) throw new EMSException("Employee not found!");

            // Duplicate Payroll Prevention
            if (payrollDAO.isPayrollAlreadyGenerated(session, empId, month, year)) {
                throw new EMSException("Payroll already generated for " + emp.getName() + " (" + month + "/" + year + ")!");
            }

            int totalWorkingDays = 22;
            int presentDays = attendanceDAO.getPresentDaysCount(session, empId, month, year).intValue();

            double baseSalary = emp.getBaseSalary();
            double perDaySalary = baseSalary / totalWorkingDays;

            int absentDays = Math.max(0, totalWorkingDays - presentDays);
            double lopDeduction = absentDays * perDaySalary;

            double earnedGross = baseSalary - lopDeduction;
            double pfAndTax = earnedGross * 0.17;

            double totalDeductions = lopDeduction + pfAndTax;
            double netSalary = Math.max(0, baseSalary - totalDeductions);

            Payroll payroll = new Payroll(emp, month, year, presentDays, baseSalary, totalDeductions, netSalary);
            payrollDAO.savePayroll(session, payroll);

            // Export Printable Payslip Receipt File
            exportPayslipToFile(emp, month, year, presentDays, totalWorkingDays, baseSalary, lopDeduction, pfAndTax, netSalary);

            tx.commit();
            return payroll;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new EMSException("Payroll Generation Failed: " + e.getMessage());
        }
    }

    private void exportPayslipToFile(Employee emp, int month, int year, int present, int totalDays,
                                     double gross, double lop, double pfTax, double net) throws IOException {
        String fileName = String.format("Payslip_%s_%d_%d.txt", emp.getName().replaceAll("\\s+", "_"), month, year);
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("====================================================\n");
            writer.write("           ENTERPRISE CORP - SALARY SLIP            \n");
            writer.write("====================================================\n");
            writer.write(String.format("Pay Period   : %02d / %d%n", month, year));
            writer.write(String.format("Generated On : %s%n", LocalDateTime.now()));
            writer.write("----------------------------------------------------\n");
            writer.write(String.format("Employee ID  : %d%n", emp.getEmpId()));
            writer.write(String.format("Name         : %s%n", emp.getName()));
            writer.write(String.format("Department   : %s%n", emp.getDepartment().getDeptName()));
            writer.write(String.format("Designation  : %s%n", emp.getDesignation()));
            writer.write("----------------------------------------------------\n");
            writer.write(String.format("Working Days : %d / %d Present%n", present, totalDays));
            writer.write(String.format("Base Salary  : Rs. %.2f%n", gross));
            writer.write(String.format("LOP Deducted : Rs. %.2f%n", lop));
            writer.write(String.format("PF & Tax(17%%): Rs. %.2f%n", pfTax));
            writer.write("====================================================\n");
            writer.write(String.format("NET PAYABLE  : Rs. %.2f%n", net));
            writer.write("====================================================\n");
        }
        System.out.println("-> Payslip exported to file: " + fileName);
    }

    public List<Payroll> getEmployeePayslips(int empId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return payrollDAO.getPayrollsByEmpId(session, empId);
        }
    }
}


