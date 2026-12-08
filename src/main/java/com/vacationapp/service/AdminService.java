package com.vacationapp.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.vacationapp.model.AuditActionType;
import com.vacationapp.model.AuditLog;
import com.vacationapp.model.Department;
import com.vacationapp.model.Rank;
import com.vacationapp.model.User;

public class AdminService {
    private List<AuditLog> auditLogs = new ArrayList<>();
    private List<Department> departments = new ArrayList<>();
    private List<Rank> ranks = new ArrayList<>();

    public User createUser(String adminId, String fullName, String email, String employeeId, LocalDate hireDate, String phone, String departmentName){
        User admin = findUserById(adminId);
        Department department = findDepartmentByName(departmentName);
        ensureCanManage(admin);


        User newUser = new User(fullName, email, employeeId, hireDate, phone);
        department.addMember(newUser); // addMember also calls newUser.setDepartment(department)
        AuditLog auditLog = new AuditLog(AuditActionType.CREATE_USER, "Added a new User: " + employeeId, admin);
        auditLogs.add(auditLog);
        return newUser;

    }

    public void deactivateUser(String adminId, String employeeId){
        User emp = findUserById(employeeId);
        User admin = findUserById(adminId);
        ensureCanManage(admin);

        emp.deactivateUser();
        AuditLog auditLog = new AuditLog(AuditActionType.DEACTIVATE_USER, "Deactivated User: " + employeeId, admin);
        auditLogs.add(auditLog);


    }

    public void assignRank(String adminId, String employeeId, String rankName){
        User admin = findUserById(adminId);
        User employee = findUserById(employeeId);
        Rank rank = findRankByName(rankName);

        ensureCanManage(admin);
        employee.setRank(rank);
        AuditLog auditLog = new AuditLog(AuditActionType.ASSIGN_RANK, "Assigned Rank " + rankName + " to User: " + employeeId, admin);
        auditLogs.add(auditLog);
    }

    public List<AuditLog> getAuditLogs(){
         return List.copyOf(auditLogs);
    }

    private void ensureCanManage(User admin){
        if (admin == null || admin.getRank() == null || !admin.getRank().canManageUsers()){
            throw new IllegalArgumentException("User does not have the required rank to manage users");
        }
    }

    private User findUserById(String employeeId) {
    for (Department dept : departments) {
        for (User user : dept.getMembers()) {
            if (user.getEmployeeId().equals(employeeId)) {
                return user;
            }
        }
    }
    throw new IllegalArgumentException("No user found with ID: " + employeeId);
    }

    private Department findDepartmentByName(String name) {
    for (Department dept : departments) {
        if (dept.getDepName().equals(name)) {
            return dept;
        }
    }
    throw new IllegalArgumentException("No department found: " + name);
    }

    private Rank findRankByName (String rankName){
        for (Rank rank : ranks){
            if(rank.getName().equals(rankName)){
                return rank;
            }
        }
        throw new IllegalArgumentException("No rank found: " + rankName);
    }
}
