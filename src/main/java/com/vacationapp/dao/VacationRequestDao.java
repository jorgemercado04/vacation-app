package com.vacationapp.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.vacationapp.model.RequestStatus;
import com.vacationapp.model.VacationRequest;

public interface VacationRequestDao {
    Optional<VacationRequest> findById(Connection connection, long id) throws SQLException;
    List<VacationRequest> findByEmployee(Connection connection, long employeeId) throws SQLException;
    List<VacationRequest> findByDepartment(Connection connection, long departmentId) throws SQLException;
    List<VacationRequest> findByStatus(Connection connection, RequestStatus status) throws SQLException;
    List<VacationRequest> findAll(Connection connection) throws SQLException;
    List<VacationRequest> findOverlapping(Connection connection, long employeeId, LocalDate startDate, LocalDate endDate) throws SQLException;
    void insert(Connection connection, VacationRequest request) throws SQLException;
    void updateStatus(Connection connection, VacationRequest request) throws SQLException;
}
