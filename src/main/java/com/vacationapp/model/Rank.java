package com.vacationapp.model;

public class Rank {
    private Long id;
    private String name;
    private Integer annualVacation;
    private boolean canManageUsers;
    private String description;
    private boolean canApprove;

    //Constructors

    public Rank(){}

    public Rank (String name, Integer annualVacation, boolean canManageUsers, String description, boolean canApprove){
        this.name = name;
        this.annualVacation = annualVacation;
        this.canManageUsers = canManageUsers;
        this.canApprove = canApprove;
        this.description = description;
    }

    //getters / setters

    public Long getId(){return id;}
    public void setId(Long id){this.id = id;}
    public String getName(){return name;}
    public void setName(String name){this.name=name;}
    public Integer getAnnualVacation(){return annualVacation;}
    public void setAnnualVacation(Integer annualVacation){this.annualVacation = annualVacation;}
    public String getDescription(){return description;}
    public void setDescription(String description){this.description = description;}
    public boolean canManageUsers(){return canManageUsers;}
    public void setCanManageUsers(boolean newCanManageUsers){this.canManageUsers = newCanManageUsers;}
    public boolean getCanApprove (){return canApprove;}
    public void setCanApprove (boolean canApprove){this.canApprove = canApprove;}

    @Override
    public boolean equals(Object other){
        if (this == other){
            return true;
        }
        if (!(other instanceof Rank rank)){
            return false;
        }
        return id != null && id.equals(rank.id);
    }

    @Override
    public int hashCode(){
        return getClass().hashCode();
    }
}
