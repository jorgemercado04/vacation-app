package com.vacationapp.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class User {

    private Long id;
    private String fullName;
    private String email;
    private String employeeId;
    private String passwordHash;
    private boolean isActive;
    private LocalDate hireDate;
    private String phone;
    private Rank rank;
    private Department department;
    private List<VacationBalance> balances = new ArrayList<>();
    private List<VacationRequest> requests = new ArrayList<>();

    //Constructors:

    public User () {}

    public User (String fullName, String email, String employeeId, LocalDate hireDate, String phone){
        this.fullName = fullName;
        this.email = email;
        this.employeeId = employeeId;
        this.hireDate = hireDate;
        this.phone = phone;
        this.isActive = true;
    }

    // getters & setters:

    public Long getId(){return id;}
    public void setId(Long id){this.id = id;}
    public String getName(){return fullName;}
    public void setName(String name){this.fullName = name;}
    public String getEmail(){return email;}
    public void setEmail(String email){this.email = email;}
    public String getEmployeeId(){return employeeId;}
    public void setEmployeeId(String employeeId){this.employeeId = employeeId;}
    public String getPasswordHash(){return passwordHash;}
    public void setPasswordHash(String passwordHash){this.passwordHash = passwordHash;}
    public boolean getIsActive(){return isActive;}
    public void setIsActive(boolean isActive){this.isActive = isActive;}
    public LocalDate getHireDate(){return hireDate;}
    public void setHireDate(LocalDate hireDate){this.hireDate = hireDate;}
    public String getPhone(){return phone;}
    public void setPhone(String phone){this.phone = phone;}
    public Rank getRank(){return rank;}
    public void setRank(Rank rank){this.rank = rank;}
    public Department getDepartment(){return department;}
    public void setDepartment(Department department){this.department = department;}
    public List<VacationBalance> getBalances(){ return balances; }
    public void setBalances(List<VacationBalance> b){ this.balances = b; }
    public List<VacationRequest> getRequests(){ return requests; }
    public void setRequests(List<VacationRequest> r){ this.requests = r; }
    public void deactivateUser(){this.isActive = false; }

    //Methods:


    public VacationRequest makeRequest(LocalDate startDate, LocalDate endDate, String reason){
        VacationRequest request = new VacationRequest(startDate,endDate,reason,this);
        requests.add(request);
        return request;
    }

    public void cancelRequest(VacationRequest request){
        if (!requests.contains(request)){
            throw new IllegalArgumentException ("Request does not belong to user");
        }
        request.cancel();
    }

    public String toString() {
        return "User{id=" + id + ", employeeId='" + employeeId + "', fullName='" + fullName +   "', email='" + email + "', active=" + isActive + "}";
    }

    @Override
    public boolean equals(Object other){
        if (this == other){
            return true;
        }
        if (!(other instanceof User user)){
            return false;
        }
        return id != null && id.equals(user.id);
    }

    @Override
    public int hashCode(){
        return getClass().hashCode();
    }
}
