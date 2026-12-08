package com.vacationapp.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.vacationapp.util.WorkingDays;

public class VacationRequest {
    private Long id;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer daysRequested;
    private RequestStatus status;
    private String reason;
    private User employee;
    private User reviewedBy;
    private String reviewerComment;
    private LocalDateTime createdAt;


    public VacationRequest(){}

    // Creates a NEW request. daysRequested is calculated from the dates (working days),
    // never passed in by the caller. The DAO uses the empty constructor + setters to load existing ones.
    public VacationRequest(LocalDate startDate, LocalDate endDate, String reason, User employee){
        validateDates(startDate, endDate);
        int workingDays = WorkingDays.between(startDate, endDate);
        if (workingDays == 0){
            throw new IllegalArgumentException("Request from " + startDate + " to " + endDate + " contains no working days");
        }

        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        this.daysRequested = workingDays;
        this.status = RequestStatus.PENDING;
        this.employee = employee;
        this.createdAt = LocalDateTime.now();
    }

    // Rules that only depend on the request itself. Rules that need other data
    // (overlaps, enough days left, who may approve) belong in the service layer.
    private static void validateDates(LocalDate startDate, LocalDate endDate){
        if (startDate == null || endDate == null){
            throw new IllegalArgumentException("Start and end date are required");
        }
        if (endDate.isBefore(startDate)){
            throw new IllegalArgumentException("End date " + endDate + " is before start date " + startDate);
        }
        if (startDate.getYear() != endDate.getYear()){
            throw new IllegalArgumentException("A request must start and end in the same year; split it into two requests");
        }
    }

    public Long getId(){return id;}
    public void setId(Long id){this.id = id;}

    public LocalDate getStartDate(){return startDate;}
    public void setStartDate(LocalDate startDate){this.startDate = startDate;}

    public LocalDate getEndDate(){return endDate ;}
    public void setEndDate(LocalDate endDate){this.endDate = endDate ;}

    public Integer getDaysRequested(){return daysRequested ;}
    public void setDaysRequested(int daysRequested){this.daysRequested = daysRequested;}

    public RequestStatus getStatus(){return status ;}
    public void setStatus(RequestStatus status){this.status = status;}

    public String getReason(){return reason ;}
    public void setReason(String reason){this.reason = reason ;}

    public User getEmployee(){return employee;}
    public void setEmployee(User employee){this.employee = employee ;}

    public User getReviewedBy(){return reviewedBy ;}
    public void setReviewedBy(User reviewedBy){this.reviewedBy = reviewedBy ;}

    public String getReviewerComment(){return reviewerComment;}
    public void setReviewerComment(String reviewerComment){this.reviewerComment = reviewerComment;}

    public LocalDateTime getCreatedAt(){return createdAt;}
    public void setCreatedAt(LocalDateTime createdAt){this.createdAt = createdAt;}

    //methods:

    public void approve(User approver){
        if (status != RequestStatus.PENDING){
            throw new IllegalStateException("Only PENDING requests can be approved or rejected" + " Current status: " + status);
        }
        if (approver == null || approver.getRank() == null || approver.getRank().getCanApprove() != true){
            throw new IllegalArgumentException("Approver does not have the required rank to approve requests");
        }
        this.reviewedBy = approver;
        this.status = RequestStatus.APPROVED;
    }

    public void reject (User approver){
        if (status != RequestStatus.PENDING){
            throw new IllegalStateException("Only PENDING requests can be approved or rejected" + " Current status: " + status);
        }
        if (approver == null || approver.getRank() == null || approver.getRank().getCanApprove() != true){
            throw new IllegalArgumentException("Approver does not have the required rank to approve requests");
        }
        this.reviewedBy = approver;
        this.status = RequestStatus.REJECTED;
    }

    public String toString() {
        return "VacationRequest{id=" + id + ", employee='" + (employee != null ? employee.getName() : "N/A") + "', start=" + startDate + ", end=" + endDate + ", days=" + daysRequested + ", status='" + status + "'}";
    }

}
