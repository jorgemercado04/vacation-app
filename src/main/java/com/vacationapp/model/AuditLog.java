package com.vacationapp.model;

import java.time.LocalDateTime;

public class AuditLog {
    private Long id;
    private AuditActionType actionType;
    private LocalDateTime timestamp;
    private String description;
    private User performedBy;

    public AuditLog(){}

    public AuditLog(AuditActionType actionType, String description, User performedBy){
        this.actionType = actionType;
        this.description = description;
        this.performedBy = performedBy;
        this.timestamp = LocalDateTime.now();
    }

    public Long getId(){return id;}
    public void setId(Long id){this.id = id;}
    public AuditActionType getActionType(){return actionType;}
    public void setActionType(AuditActionType actionType){this.actionType = actionType;}
    public LocalDateTime getTimestamp(){return timestamp;}
    public void setTimestamp(LocalDateTime timestamp){this.timestamp = timestamp;}
    public String getDescription(){return description;}
    public void setDescription(String description){this.description = description ;}
    public User getPerformedBy(){return performedBy ;}
    public void setPerformedBy (User performedBy){this.performedBy = performedBy ;}

    public String toString() {
        return "AuditLog{id=" + id + ", actionType='" + actionType + "', timestamp=" + timestamp + ", description='" + description + "'}";
    }

    @Override
    public boolean equals(Object other){
        if (this == other){
            return true;
        }
        if (!(other instanceof AuditLog log)){
            return false;
        }
        return id != null && id.equals(log.id);
    }

    @Override
    public int hashCode(){
        return getClass().hashCode();
    }
}
