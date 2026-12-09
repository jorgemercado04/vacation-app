package com.vacationapp.dao.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.vacationapp.dao.UserDao;
import com.vacationapp.dao.VacationRequestDao;
import com.vacationapp.model.RequestStatus;
import com.vacationapp.model.User;
import com.vacationapp.model.VacationRequest;

public class SqliteVacationRequestDao implements VacationRequestDao {
    private static final String SELECT =
        "SELECT vr.id, vr.employee_id, vr.reviewed_by, vr.start_date, vr.end_date, vr.days_requested, " +
        "vr.status, vr.reason, vr.reviewer_comment, vr.created_at FROM vacation_requests vr";
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private UserDao userDao;

    public SqliteVacationRequestDao(UserDao userDao){
        this.userDao = userDao;
    }

    @Override
    public Optional<VacationRequest> findById(Connection connection, long id) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE vr.id = ?")){
            statement.setLong(1, id);
            List<VacationRequest> requests = findMany(connection, statement);
            if (requests.isEmpty()){
                return Optional.empty();
            }
            return Optional.of(requests.get(0));
        }
    }

    @Override
    public List<VacationRequest> findByEmployee(Connection connection, long employeeId) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE vr.employee_id = ? ORDER BY vr.start_date")){
            statement.setLong(1, employeeId);
            return findMany(connection, statement);
        }
    }

    @Override
    public List<VacationRequest> findByDepartment(Connection connection, long departmentId) throws SQLException{
        String sql = SELECT + " JOIN users u ON u.id = vr.employee_id WHERE u.department_id = ? ORDER BY vr.start_date";
        try (PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setLong(1, departmentId);
            return findMany(connection, statement);
        }
    }

    @Override
    public List<VacationRequest> findByStatus(Connection connection, RequestStatus status) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE vr.status = ? ORDER BY vr.created_at")){
            statement.setString(1, status.name());
            return findMany(connection, statement);
        }
    }

    @Override
    public List<VacationRequest> findAll(Connection connection) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY vr.id")){
            return findMany(connection, statement);
        }
    }

    @Override
    public List<VacationRequest> findOverlapping(Connection connection, long employeeId, LocalDate startDate, LocalDate endDate) throws SQLException{
        String sql = SELECT + " WHERE vr.employee_id = ? AND vr.status IN ('PENDING', 'APPROVED') " +
                     "AND vr.start_date <= ? AND vr.end_date >= ? ORDER BY vr.start_date";
        try (PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setLong(1, employeeId);
            statement.setString(2, endDate.toString());
            statement.setString(3, startDate.toString());
            return findMany(connection, statement);
        }
    }

    @Override
    public void insert(Connection connection, VacationRequest request) throws SQLException{
        if (request.getEmployee() == null || request.getEmployee().getId() == null){
            throw new SQLException("Vacation request needs a saved employee");
        }
        String sql = "INSERT INTO vacation_requests (employee_id, reviewed_by, start_date, end_date, days_requested, status, reason, reviewer_comment, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            statement.setLong(1, request.getEmployee().getId());
            setReviewer(statement, 2, request.getReviewedBy());
            statement.setString(3, request.getStartDate().toString());
            statement.setString(4, request.getEndDate().toString());
            statement.setInt(5, request.getDaysRequested());
            statement.setString(6, request.getStatus().name());
            statement.setString(7, request.getReason());
            statement.setString(8, request.getReviewerComment());
            statement.setString(9, request.getCreatedAt().withNano(0).format(TIMESTAMP));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()){
                keys.next();
                request.setId(keys.getLong(1));
            }
        }
    }

    @Override
    public void updateStatus(Connection connection, VacationRequest request) throws SQLException{
        String sql = "UPDATE vacation_requests SET status = ?, reviewed_by = ?, reviewer_comment = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1, request.getStatus().name());
            setReviewer(statement, 2, request.getReviewedBy());
            statement.setString(3, request.getReviewerComment());
            statement.setLong(4, request.getId());
            if (statement.executeUpdate() == 0){
                throw new SQLException("No vacation request with id " + request.getId());
            }
        }
    }

    private void setReviewer(PreparedStatement statement, int index, User reviewer) throws SQLException{
        if (reviewer == null){
            statement.setNull(index, Types.INTEGER);
        } else {
            statement.setLong(index, reviewer.getId());
        }
    }

    private List<VacationRequest> findMany(Connection connection, PreparedStatement statement) throws SQLException{
        List<VacationRequest> requests = new ArrayList<>();
        try (ResultSet result = statement.executeQuery()){
            while (result.next()){
                requests.add(mapRow(connection, result));
            }
        }
        return requests;
    }

    private VacationRequest mapRow(Connection connection, ResultSet result) throws SQLException{
        VacationRequest request = new VacationRequest();
        request.setId(result.getLong("id"));
        request.setStartDate(LocalDate.parse(result.getString("start_date")));
        request.setEndDate(LocalDate.parse(result.getString("end_date")));
        request.setDaysRequested(result.getInt("days_requested"));
        request.setStatus(RequestStatus.valueOf(result.getString("status")));
        request.setReason(result.getString("reason"));
        request.setReviewerComment(result.getString("reviewer_comment"));
        request.setCreatedAt(LocalDateTime.parse(result.getString("created_at")));
        request.setEmployee(findUser(connection, result.getLong("employee_id")));

        long reviewerId = result.getLong("reviewed_by");
        if (!result.wasNull()){
            request.setReviewedBy(findUser(connection, reviewerId));
        }
        return request;
    }

    private User findUser(Connection connection, long userId) throws SQLException{
        return userDao.findById(connection, userId)
            .orElseThrow(() -> new SQLException("User " + userId + " not found"));
    }
}
