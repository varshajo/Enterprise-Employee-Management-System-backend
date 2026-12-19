package com.ems.dao;

import com.ems.entity.Attendance;
import org.hibernate.Session;
import org.hibernate.query.Query;
import java.time.LocalDate;

public class AttendanceDAO {
    public void saveAttendance(Session session, Attendance attendance) {
        session.persist(attendance);
    }

    // Duplicate Check: Same employee & same date already marked?
    public boolean isAttendanceAlreadyMarked(Session session, int empId, LocalDate date) {
        String hql = "SELECT COUNT(a) FROM Attendance a WHERE a.employee.empId = :empId AND a.date = :date";
        Long count = session.createQuery(hql, Long.class)
                .setParameter("empId", empId)
                .setParameter("date", date)
                .uniqueResult();
        return count != null && count > 0;
    }

    public Long getPresentDaysCount(Session session, int empId, int month, int year) {
        String hql = "SELECT COUNT(a) FROM Attendance a WHERE a.employee.empId = :empId " +
                     "AND MONTH(a.date) = :month AND YEAR(a.date) = :year AND a.status = 'PRESENT'";
        Query<Long> query = session.createQuery(hql, Long.class);
        query.setParameter("empId", empId);
        query.setParameter("month", month);
        query.setParameter("year", year);
        return query.uniqueResult();
    }
}

