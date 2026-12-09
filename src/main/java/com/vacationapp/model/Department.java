package com.vacationapp.model;

import java.util.ArrayList;
import java.util.List;

public class Department {
    private Long id;
    private String depName;
    private List<User> members = new ArrayList<>();

    public Department (){}

    public Department (String depName){
        this.depName = depName;
    }

    public Long getId(){return id;}
    public void setId(Long id){this.id = id;}

    public String getDepName(){return depName;}
    public void setDepName(String name){this.depName = name;}

    public List<User> getMembers(){return members;}
    public void setMembers(List<User>members){this.members = members;}


    public void addMember (User employee){
        if (!members.contains(employee)){
            members.add(employee);
            employee.setDepartment(this);
        }
    }

    public void removeMember (User employee){
        employee.setDepartment(null);
        members.remove(employee);

    }

    public String toString(){
        return "Department{id=" + id + ", name = '" + depName + "', members=" + members.size() + "}";
    }

    @Override
    public boolean equals(Object other){
        if (this == other){
            return true;
        }
        if (!(other instanceof Department department)){
            return false;
        }
        return id != null && id.equals(department.id);
    }

    @Override
    public int hashCode(){
        return getClass().hashCode();
    }
}
