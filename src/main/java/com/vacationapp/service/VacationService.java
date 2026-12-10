package com.vacationapp.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import com.vacationapp.dao.AuditLogDao;
import com.vacationapp.dao.DepartmentDao;
import com.vacationapp.dao.UserDao;
import com.vacationapp.dao.VacationBalanceDao;
import com.vacationapp.dao.VacationRequestDao;
import com.vacationapp.db.TransactionRunner;
import com.vacationapp.model.AuditActionType;
import com.vacationapp.model.AuditLog;
import com.vacationapp.model.Department;
import com.vacationapp.model.RequestStatus;
import com.vacationapp.model.User;
import com.vacationapp.model.VacationBalance;
import com.vacationapp.model.VacationRequest;

public class VacationService {
    private TransactionRunner transactions;
    private UserDao userDao;
    private DepartmentDao departmentDao;
    private VacationBalanceDao balanceDao;
    private VacationRequestDao requestDao;
    private AuditLogDao auditLogDao;

    public VacationService(TransactionRunner transactions, UserDao userDao, DepartmentDao departmentDao, VacationBalanceDao balanceDao, VacationRequestDao requestDao, AuditLogDao auditLogDao){
        this.transactions = transactions;
        this.userDao = userDao;
        this.departmentDao = departmentDao;
        this.balanceDao = balanceDao;
        this.requestDao = requestDao;
        this.auditLogDao = auditLogDao;
    }

    public VacationRequest createRequest(String employeeId, LocalDate startDate, LocalDate endDate, String reason){
        return transactions.call(connection -> {
            User employee = findActiveUser(connection, employeeId);
            VacationRequest request = new VacationRequest(startDate, endDate, reason, employee);

            if (!requestDao.findOverlapping(connection, employee.getId(), startDate, endDate).isEmpty()){
                throw new IllegalStateException("Request from " + startDate + " to " + endDate + " overlaps another pending or approved request");
            }

            VacationBalance balance = findBalance(connection, employee, startDate.getYear());
            balance.reserveDays(request.getDaysRequested());
            balanceDao.update(connection, balance);
            requestDao.insert(connection, request);
            return request;
        });
    }

    public void cancelRequest(String employeeId, long requestId){
        transactions.run(connection -> {
            User employee = findActiveUser(connection, employeeId);
            VacationRequest request = findRequest(connection, requestId);
            if (!request.getEmployee().equals(employee)){
                throw new IllegalArgumentException("Request " + requestId + " does not belong to user " + employeeId);
            }

            request.cancel();
            VacationBalance balance = findBalance(connection, employee, request.getStartDate().getYear());
            balance.releaseDays(request.getDaysRequested());

            requestDao.updateStatus(connection, request);
            balanceDao.update(connection, balance);
            AuditLog auditLog = new AuditLog(AuditActionType.CANCEL_REQUEST, "Employee " + employeeId + " cancelled request " + requestId, employee);
            auditLogDao.insert(connection, auditLog);
        });
    }

    public void approveRequest(String approverId, long requestId, String comment){
        transactions.run(connection -> {
            User approver = findApprover(connection, approverId);
            VacationRequest request = findRequestToReview(connection, approver, requestId);

            request.approve(approver);
            request.setReviewerComment(comment);
            VacationBalance balance = findBalance(connection, request.getEmployee(), request.getStartDate().getYear());
            balance.confirmDays(request.getDaysRequested());

            requestDao.updateStatus(connection, request);
            balanceDao.update(connection, balance);
            AuditLog auditLog = new AuditLog(AuditActionType.APPROVE_REQUEST, "Approved request " + requestId + " of employee " + request.getEmployee().getEmployeeId(), approver);
            auditLogDao.insert(connection, auditLog);
        });
    }

    public void rejectRequest(String approverId, long requestId, String comment){
        transactions.run(connection -> {
            User approver = findApprover(connection, approverId);
            VacationRequest request = findRequestToReview(connection, approver, requestId);

            request.reject(approver);
            request.setReviewerComment(comment);
            VacationBalance balance = findBalance(connection, request.getEmployee(), request.getStartDate().getYear());
            balance.releaseDays(request.getDaysRequested());

            requestDao.updateStatus(connection, request);
            balanceDao.update(connection, balance);
            AuditLog auditLog = new AuditLog(AuditActionType.REJECT_REQUEST, "Rejected request " + requestId + " of employee " + request.getEmployee().getEmployeeId(), approver);
            auditLogDao.insert(connection, auditLog);
        });
    }

    public List<VacationRequest> listOwnRequests(String employeeId){
        return transactions.call(connection -> {
            User employee = findUser(connection, employeeId);
            return requestDao.findByEmployee(connection, employee.getId());
        });
    }

    public List<VacationRequest> listPendingRequests(String approverId){
        return transactions.call(connection -> {
            findApprover(connection, approverId);
            return requestDao.findByStatus(connection, RequestStatus.PENDING);
        });
    }

    public List<VacationRequest> listDepartmentRequests(String approverId, String departmentName){
        return transactions.call(connection -> {
            findApprover(connection, approverId);
            Department department = departmentDao.findByName(connection, departmentName)
                .orElseThrow(() -> new IllegalArgumentException("No department found: " + departmentName));
            return requestDao.findByDepartment(connection, department.getId());
        });
    }

    public List<VacationRequest> listAllRequests(String approverId){
        return transactions.call(connection -> {
            findApprover(connection, approverId);
            return requestDao.findAll(connection);
        });
    }

    public VacationBalance getBalance(String employeeId, int year){
        return transactions.call(connection -> findBalance(connection, findUser(connection, employeeId), year));
    }

    public User getActiveUser(String employeeId){
        return transactions.call(connection -> findActiveUser(connection, employeeId));
    }

    public List<Department> listDepartments(){
        return transactions.call(connection -> departmentDao.findAll(connection));
    }

    private User findUser(Connection connection, String employeeId) throws SQLException{
        return userDao.findByEmployeeId(connection, employeeId)
            .orElseThrow(() -> new IllegalArgumentException("No user found with ID: " + employeeId));
    }

    private User findActiveUser(Connection connection, String employeeId) throws SQLException{
        User user = findUser(connection, employeeId);
        if (!user.getIsActive()){
            throw new IllegalStateException("User " + employeeId + " is inactive");
        }
        return user;
    }

    private User findApprover(Connection connection, String approverId) throws SQLException{
        User approver = findActiveUser(connection, approverId);
        if (approver.getRank() == null || !approver.getRank().getCanApprove()){
            throw new IllegalArgumentException("User " + approverId + " does not have the required rank to approve requests");
        }
        return approver;
    }

    private VacationRequest findRequest(Connection connection, long requestId) throws SQLException{
        return requestDao.findById(connection, requestId)
            .orElseThrow(() -> new IllegalArgumentException("No vacation request found with ID: " + requestId));
    }

    private VacationRequest findRequestToReview(Connection connection, User approver, long requestId) throws SQLException{
        VacationRequest request = findRequest(connection, requestId);
        if (request.getEmployee().equals(approver)){
            throw new IllegalArgumentException("Nobody can approve or reject their own request");
        }
        return request;
    }

    private VacationBalance findBalance(Connection connection, User employee, int year) throws SQLException{
        return balanceDao.findByUserAndYear(connection, employee.getId(), year)
            .orElseThrow(() -> new IllegalStateException("User " + employee.getEmployeeId() + " has no vacation balance for " + year));
    }
}
