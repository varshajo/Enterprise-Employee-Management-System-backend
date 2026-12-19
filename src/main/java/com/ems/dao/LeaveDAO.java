
package com.ems.dao;

import com.ems.entity.AuditLog;
import com.ems.entity.LeaveRequest;
import org.hibernate.Session;
import java.util.List;

public class LeaveDAO {
    public void saveLeaveRequest(Session session, LeaveRequest lr) {
        session.persist(lr);
    }

    public LeaveRequest getLeaveById(Session session, int leaveId) {
        return session.get(LeaveRequest.class, leaveId);
    }

    public List<LeaveRequest> getPendingLeaves(Session session) {
        return session.createQuery("FROM LeaveRequest WHERE status = 'PENDING'", LeaveRequest.class).list();
    }

    public void updateLeave(Session session, LeaveRequest lr) {
        session.merge(lr);
        session.persist(new AuditLog("LEAVE_" + lr.getStatus(),
                "Leave ID " + lr.getLeaveId() + " for Emp " + lr.getEmployee().getName()));
    }
}
