package com.vacationapp.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.vacationapp.dao.AuditLogDao;
import com.vacationapp.dao.DepartmentDao;
import com.vacationapp.dao.RankDao;
import com.vacationapp.dao.UserDao;
import com.vacationapp.dao.VacationBalanceDao;
import com.vacationapp.db.TransactionRunner;
import com.vacationapp.model.AuditActionType;
import com.vacationapp.model.AuditLog;
import com.vacationapp.model.Department;
import com.vacationapp.model.Rank;
import com.vacationapp.model.User;
import com.vacationapp.model.VacationBalance;
import com.vacationapp.util.PasswordHasher;

public class AdminService {
    private TransactionRunner transactions;
    private UserDao userDao;
    private RankDao rankDao;
    private DepartmentDao departmentDao;
    private VacationBalanceDao balanceDao;
    private AuditLogDao auditLogDao;

    public AdminService(TransactionRunner transactions, UserDao userDao, RankDao rankDao, DepartmentDao departmentDao, VacationBalanceDao balanceDao, AuditLogDao auditLogDao){
        this.transactions = transactions;
        this.userDao = userDao;
        this.rankDao = rankDao;
        this.departmentDao = departmentDao;
        this.balanceDao = balanceDao;
        this.auditLogDao = auditLogDao;
    }

    public User createUser(String adminId, String fullName, String email, String employeeId, LocalDate hireDate, String phone, String departmentName, String rankName, String password){
        String passwordHash = PasswordHasher.hash(password);

        return transactions.call(connection -> {
            User admin = findUserById(connection, adminId);
            ensureCanManage(admin);
            if (userDao.findByEmployeeId(connection, employeeId).isPresent()){
                throw new IllegalArgumentException("Employee ID already in use: " + employeeId);
            }
            if (userDao.findByEmail(connection, email).isPresent()){
                throw new IllegalArgumentException("Email already in use: " + email);
            }
            Department department = findDepartmentByName(connection, departmentName);
            Rank rank = findRankByName(connection, rankName);

            User newUser = new User(fullName, email, employeeId, hireDate, phone);
            newUser.setPasswordHash(passwordHash);
            newUser.setRank(rank);
            newUser.setDepartment(department);
            userDao.insert(connection, newUser);

            VacationBalance balance = new VacationBalance(LocalDate.now().getYear(), rank.getAnnualVacation(), 0, newUser);
            balanceDao.insert(connection, balance);
            newUser.getBalances().add(balance);

            AuditLog auditLog = new AuditLog(AuditActionType.CREATE_USER, "Added a new User: " + employeeId + " with rank " + rankName, admin);
            auditLogDao.insert(connection, auditLog);
            return newUser;
        });
    }

    public void deactivateUser(String adminId, String employeeId){
        transactions.run(connection -> {
            User admin = findUserById(connection, adminId);
            ensureCanManage(admin);
            User emp = findUserById(connection, employeeId);
            if (emp.equals(admin)){
                throw new IllegalArgumentException("Admins cannot deactivate themselves");
            }
            if (!emp.getIsActive()){
                throw new IllegalStateException("User " + employeeId + " is already inactive");
            }

            emp.deactivateUser();
            userDao.update(connection, emp);
            AuditLog auditLog = new AuditLog(AuditActionType.DEACTIVATE_USER, "Deactivated User: " + employeeId, admin);
            auditLogDao.insert(connection, auditLog);
        });
    }

    public void assignRank(String adminId, String employeeId, String rankName){
        transactions.run(connection -> {
            User admin = findUserById(connection, adminId);
            ensureCanManage(admin);
            User employee = findUserById(connection, employeeId);
            if (employee.equals(admin)){
                throw new IllegalArgumentException("Admins cannot change their own rank");
            }
            Rank rank = findRankByName(connection, rankName);

            employee.setRank(rank);
            userDao.update(connection, employee);
            AuditLog auditLog = new AuditLog(AuditActionType.ASSIGN_RANK, "Assigned Rank " + rankName + " to User: " + employeeId, admin);
            auditLogDao.insert(connection, auditLog);
        });
    }

    public VacationBalance setBalance(String adminId, String employeeId, int year, int totalDays, int carriedOverDays){
        if (totalDays < 0 || carriedOverDays < 0){
            throw new IllegalArgumentException("Vacation days cannot be negative");
        }

        return transactions.call(connection -> {
            User admin = findUserById(connection, adminId);
            ensureCanManage(admin);
            User employee = findUserById(connection, employeeId);

            VacationBalance balance;
            Optional<VacationBalance> existing = balanceDao.findByUserAndYear(connection, employee.getId(), year);
            if (existing.isPresent()){
                balance = existing.get();
                balance.setTotalDays(totalDays);
                balance.setCarriedOverDays(carriedOverDays);
                if (balance.getRemainingDays() < 0){
                    throw new IllegalStateException(employeeId + " already has " + balance.getUsedDays() + " used and " + balance.getPendingDays() + " pending days in " + year);
                }
                balanceDao.update(connection, balance);
            } else {
                balance = new VacationBalance(year, totalDays, carriedOverDays, employee);
                balanceDao.insert(connection, balance);
            }

            AuditLog auditLog = new AuditLog(AuditActionType.SET_BALANCE, "Set " + year + " balance of User: " + employeeId + " to " + totalDays + " days + " + carriedOverDays + " carried over", admin);
            auditLogDao.insert(connection, auditLog);
            return balance;
        });
    }

    public List<AuditLog> getAuditLogs(String adminId){
        return transactions.call(connection -> {
            ensureCanManage(findUserById(connection, adminId));
            return auditLogDao.findAll(connection);
        });
    }

    public List<User> listUsers(String adminId){
        return transactions.call(connection -> {
            ensureCanManage(findUserById(connection, adminId));
            return userDao.findAll(connection);
        });
    }

    public List<Rank> listRanks(String adminId){
        return transactions.call(connection -> {
            ensureCanManage(findUserById(connection, adminId));
            return rankDao.findAll(connection);
        });
    }

    private void ensureCanManage(User admin){
        if (admin == null || !admin.getIsActive() || admin.getRank() == null || !admin.getRank().canManageUsers()){
            throw new IllegalArgumentException("User does not have the required rank to manage users");
        }
    }

    private User findUserById(Connection connection, String employeeId) throws SQLException{
        return userDao.findByEmployeeId(connection, employeeId)
            .orElseThrow(() -> new IllegalArgumentException("No user found with ID: " + employeeId));
    }

    private Department findDepartmentByName(Connection connection, String name) throws SQLException{
        return departmentDao.findByName(connection, name)
            .orElseThrow(() -> new IllegalArgumentException("No department found: " + name));
    }

    private Rank findRankByName(Connection connection, String rankName) throws SQLException{
        return rankDao.findByName(connection, rankName)
            .orElseThrow(() -> new IllegalArgumentException("No rank found: " + rankName));
    }
}
