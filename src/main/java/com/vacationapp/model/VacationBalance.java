package com.vacationapp.model;

public class VacationBalance {
    private Long id;
    private Integer year;
    private Integer totalDays = 0;
    private Integer usedDays = 0;
    private Integer pendingDays = 0;
    private Integer remainingDays = 0;
    private Integer carriedOverDays = 0;
    private String notes; //Optional
    private User owner;

    public void recalculateRemaining(){
        remainingDays = totalDays + carriedOverDays - usedDays - pendingDays;
    }

    public void reserveDays(int days){
        if (days > remainingDays){
            throw new IllegalStateException("Not enough vacation days in " + year + ": " + remainingDays + " left, " + days + " requested");
        }
        setPendingDays(pendingDays + days);
    }

    public void releaseDays(int days){
        if (days > pendingDays){
            throw new IllegalStateException("Cannot release " + days + " days, only " + pendingDays + " are pending");
        }
        setPendingDays(pendingDays - days);
    }

    public void confirmDays(int days){
        releaseDays(days);
        setUsedDays(usedDays + days);
    }

    public VacationBalance(){}

    public VacationBalance (Integer year, Integer totalDays, Integer carriedOverDays, User owner){
        this.year = year;
        this.totalDays = totalDays;
        this.usedDays = 0;
        this.pendingDays = 0;
        this.carriedOverDays = carriedOverDays;
        this.owner = owner;
        recalculateRemaining();
    }

    public Long getId(){return id;}
    public void setId(Long id){this.id = id;}

    public Integer getYear(){return year;}
    public void setYear(Integer year){this.year = year;}

    public Integer getTotalDays(){return totalDays;}
    public void setTotalDays(Integer totalDays){this.totalDays = totalDays;recalculateRemaining();}

    public Integer getUsedDays(){return usedDays;}
    public void setUsedDays(Integer usedDays){this.usedDays = usedDays;recalculateRemaining();}

    public Integer getPendingDays(){return pendingDays;}
    public void setPendingDays(Integer pendingDays){this.pendingDays = pendingDays;recalculateRemaining();}

    public Integer getRemainingDays(){return remainingDays;}

    public Integer getCarriedOverDays (){return carriedOverDays;}
    public void setCarriedOverDays (Integer carriedOverDays){this.carriedOverDays = carriedOverDays;recalculateRemaining();}

    public String getNotes (){return notes;}
    public void setNotes (String notes){this.notes = notes;}

    public User getOwner(){return owner;}
    public void setOwner(User owner){this.owner = owner;}

    public String toString() {
        return "VacationBalance{id=" + id + ", year=" + year + ", total=" + totalDays + ", used=" + usedDays + ", pending=" + pendingDays + ", remaining=" + remainingDays + ", carriedOver=" + carriedOverDays + "}";
    }

    @Override
    public boolean equals(Object other){
        if (this == other){
            return true;
        }
        if (!(other instanceof VacationBalance balance)){
            return false;
        }
        return id != null && id.equals(balance.id);
    }

    @Override
    public int hashCode(){
        return getClass().hashCode();
    }
}
