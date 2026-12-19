Enterprise Employee Management System

A robust, enterprise-grade Java backend application built using Layered Architecture, Hibernate 6 ORM, HQL, and MySQL relational database persistence. The system provides Role-Based Access Control (RBAC), Automated Payroll & Loss of Pay (LOP) Calculation with .txt Payslip Export, HR Department Analytics via HQL Aggregations, and Real-Time Enterprise Audit Logging.

📑 Project Title & Synopsis

• Project Title: Enterprise Employee Management System
• Domain: Enterprise HRTech / Java Backend Engineering

Synopsis

Manual employee record keeping, attendance tracking, and monthly payroll calculations often lead to salary discrepancies, duplicate attendance entries, unauthorized data modifications, and poor departmental budget visibility. The Enterprise Employee Management System solves these operational bottlenecks by providing a centralized, transaction-safe Java & Hibernate backend.
The system allows HR administrators and employees to manage departments, employee profiles, daily attendance, leave workflows, and automated monthly payrolls seamlessly. Built using strict Layered Architecture design patterns, the system enforces relational integrity through Jakarta Persistence entity mappings (@OneToMany, @ManyToOne) and guarantees ACID compliance using atomic Hibernate Transaction rollbacks.

❓ Problem Statement

• Manual Payroll & LOP Errors: Calculating monthly net pay, Provident Fund (PF), taxes, and Loss of Pay (LOP) manually across attendance records leads to human errors and payroll delays.
• Duplicate Data & Leave Balance Mismatches: Without real-time validation, duplicate attendance or duplicate monthly payrolls can be generated, and leave approvals may fail to sync with remaining leave balances.
• Lack of Access Control & Accountability: Unauthenticated access allows anyone to modify employee salaries, with no audit trail tracking who changed critical records.
• Limited Departmental Visibility: HR teams lack instant insights into department-wise headcount, total salary expenditure, and average compensation.

🛠️ Technologies Used

• Java (JDK 17): Core object-oriented programming language powering business services, custom exceptions, and file I/O.
• Hibernate ORM (6.4.4.Final): Object-Relational Mapping framework automating database persistence, entity relationships, and session management.
• HQL (Hibernate Query Language): Used for relational filtering, duplicate record checks, attendance counting, and GROUP BY department analytics.
• MySQL Database: Relational database storing persistent tables (departments, employees, attendance, leave_requests, payrolls, audit_logs).
• Maven: Dependency management and build automation tool (hibernate-core, mysql-connector-j).
• Eclipse IDE: Integrated Development Environment used for coding, Maven builds, debugging, and console execution.

✨ Features of the Project

• Role-Based Access Control (RBAC):
	• Separates privileged HR Admin Portal operations (employee onboarding, salary updates, leave approvals, payroll generation, analytics, audit logs) from the Employee Self-Service Portal (scoped strictly to the authenticated employee's own ID and email).
• Department & Employee Management:
	• Onboard employees linked to departments (@ManyToOne / @OneToMany), update salaries, and filter employees by department using HQL joins.
• Attendance & Leave Workflow Engine:
	• Blocks duplicate attendance entries for the same employee and date (isAttendanceAlreadyMarked).
	• Validates available leave balances before submitting leave requests and atomically deducts leave days upon HR approval.
• Automated Payroll & Payslip Export Engine:
	• Queries monthly present days via HQL COUNT(), computes Loss of Pay (LOP) for absent days, deducts 12% PF and 5% Tax, and blocks duplicate monthly payroll runs.
	• Automatically exports a formatted printable salary receipt (Payslip_<Name>_<Month>_<Year>.txt) using Java FileWriter.
• HR Department Analytics Dashboard (HQL GROUP BY):
	• Aggregates department-wise employee headcount (COUNT), total monthly salary budget (SUM), and average salary (AVG) in a clean tabular report.
• Enterprise Audit Logging & ACID Transactions:
	• Records critical actions (CREATE_EMP, SALARY_UPDATE, LEAVE_APPROVED, PAYROLL_GENERATED) with timestamps in audit_logs, rolling back transactions automatically via custom EMSException on any failure.

📐 Project Architecture & Flow

The application follows a clean Layered Architecture Pattern:
text
Console UI / User Input (RBAC Menu)
       ➔ Controller Layer (MainApp.java)
       ➔ Service Layer (Business Logic, Payroll Calc & Transaction Boundaries)
       ➔ DAO Layer (HQL Queries & Persistence Operations)
       ➔ MySQL Database (enterprise_ems)
Use code with caution.

📂 Project Structure

Show Code
Download diagram SVG

🗄️ Database Setup (MySQL Configuration)

Hibernate automatically generates the relational tables via schema auto-update (hibernate.hbm2ddl.auto=update). Ensure MySQL Server is running, create the enterprise_ems database, and configure src/main/resources/hibernate.cfg.xml:
xml
<?xml version="1.0" encoding="UTF-8"?>
<hibernate-configuration>
    <session-factory>
        <!-- MySQL Database Connection -->
        <property name="hibernate.connection.driver_class">com.mysql.cj.jdbc.Driver</property>
        <property name="hibernate.connection.url">jdbc:mysql://localhost:3306/enterprise_ems?useSSL=false&amp;allowPublicKeyRetrieval=true</property>
        <property name="hibernate.connection.username">root</property>
        <property name="hibernate.connection.password">YOUR_MYSQL_PASSWORD</property>

        <!-- Hibernate Settings -->
        <property name="hibernate.dialect">org.hibernate.dialect.MySQLDialect</property>
        <property name="hibernate.show_sql">false</property>
        <property name="hibernate.hbm2ddl.auto">update</property>

        <!-- Entity Mappings -->
        <mapping class="com.ems.entity.Department"/>
        <mapping class="com.ems.entity.Employee"/>
        <mapping class="com.ems.entity.Attendance"/>
        <mapping class="com.ems.entity.LeaveRequest"/>
        <mapping class="com.ems.entity.Payroll"/>
        <mapping class="com.ems.entity.AuditLog"/>
    </session-factory>
</hibernate-configuration>
Use code with caution.

💻 How to Run the Project

1. Clone or Import Project: Open EnterpriseEMS as an Existing Maven Project in Eclipse IDE.
2. Create Database: Run CREATE DATABASE enterprise_ems; in MySQL Workbench.
3. Database Configuration: Update your MySQL username and password in src/main/resources/hibernate.cfg.xml.
4. Run Application: Right-click com.ems.controller.MainApp.java ➔ Run As ➔ Java Application.
5. Login Credentials:
	• HR Admin Login: Password is admin123
	• Employee Self-Service Login: Enter registered Employee ID and Email

🖼️ Application Output & Flow

• Role-Based Console Execution: Demonstrates separate login flows for HR Administrators and Employees with validation guards.
• Automated Payroll & .txt Slip Export: Shows real-time LOP, PF, and tax deductions alongside the generated local payslip file.
• MySQL Workbench Table Output: Verifies persisted records across departments, employees, attendance, leave_requests, payrolls, and audit_logs tables.

🔮 Future Enhancements

• Spring Boot REST API Migration: Expose the layered services as RESTful endpoints with JSON payloads.
• Soft Delete & Offboarding: Archive resigned employees (ACTIVE / RESIGNED status) instead of permanent record deletion to preserve historical audit trails.
• Bulk CSV Attendance Import: Parse daily attendance sheets using Hibernate batch inserts for high-volume processing.
• PDF Payslip Generation: Upgrade .txt salary receipts to formatted PDF payslips using OpenPDF or iText.

🏁 Conclusion

The Enterprise Employee Management System replaces error-prone manual HR and payroll workflows with a structured, scalable Java backend. By combining Layered Architecture, Hibernate ORM relationships, HQL aggregations, RBAC security, and atomic transaction rollbacks, the system ensures data consistency, prevents duplicate entries, and automates enterprise payroll and audit tracking.