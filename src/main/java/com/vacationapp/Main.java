package com.vacationapp;

import java.util.Scanner;

import com.vacationapp.console.ConsoleApp;
import com.vacationapp.dao.AuditLogDao;
import com.vacationapp.dao.DepartmentDao;
import com.vacationapp.dao.RankDao;
import com.vacationapp.dao.UserDao;
import com.vacationapp.dao.VacationBalanceDao;
import com.vacationapp.dao.VacationRequestDao;
import com.vacationapp.dao.sqlite.SqliteAuditLogDao;
import com.vacationapp.dao.sqlite.SqliteDepartmentDao;
import com.vacationapp.dao.sqlite.SqliteRankDao;
import com.vacationapp.dao.sqlite.SqliteUserDao;
import com.vacationapp.dao.sqlite.SqliteVacationBalanceDao;
import com.vacationapp.dao.sqlite.SqliteVacationRequestDao;
import com.vacationapp.db.ConnectionFactory;
import com.vacationapp.db.DatabaseInitializer;
import com.vacationapp.db.TransactionRunner;
import com.vacationapp.service.AdminService;
import com.vacationapp.service.VacationService;

public class Main {

    public static void main(String[] args){
        ConnectionFactory connectionFactory = ConnectionFactory.fromEnvironment();
        new DatabaseInitializer(connectionFactory).initialize();
        System.out.println("Database: " + connectionFactory.getDbFile().toAbsolutePath());

        TransactionRunner transactions = new TransactionRunner(connectionFactory);
        UserDao userDao = new SqliteUserDao();
        RankDao rankDao = new SqliteRankDao();
        DepartmentDao departmentDao = new SqliteDepartmentDao();
        VacationBalanceDao balanceDao = new SqliteVacationBalanceDao(userDao);
        VacationRequestDao requestDao = new SqliteVacationRequestDao(userDao);
        AuditLogDao auditLogDao = new SqliteAuditLogDao(userDao);

        VacationService vacationService = new VacationService(transactions, userDao, departmentDao, balanceDao, requestDao, auditLogDao);
        AdminService adminService = new AdminService(transactions, userDao, rankDao, departmentDao, balanceDao, auditLogDao);

        new ConsoleApp(vacationService, adminService, new Scanner(System.in)).start();
    }
}
