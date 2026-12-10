package com.vacationapp.console;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

import com.vacationapp.model.AuditLog;
import com.vacationapp.model.Department;
import com.vacationapp.model.Rank;
import com.vacationapp.model.RequestStatus;
import com.vacationapp.model.User;
import com.vacationapp.model.VacationBalance;
import com.vacationapp.model.VacationRequest;
import com.vacationapp.service.AdminService;
import com.vacationapp.service.VacationService;

public class ConsoleApp {
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private VacationService vacationService;
    private AdminService adminService;
    private Scanner scanner;

    public ConsoleApp(VacationService vacationService, AdminService adminService, Scanner scanner){
        this.vacationService = vacationService;
        this.adminService = adminService;
        this.scanner = scanner;
    }

    public void start(){
        System.out.println("=== Vacation Requests ===");
        try {
            User user = chooseUser();
            while (user != null){
                runMenu(user);
                user = chooseUser();
            }
        } catch (NoSuchElementException e){
            System.out.println();
        }
        System.out.println("Bye!");
    }

    private User chooseUser(){
        while (true){
            String employeeId = ask("\nEmployee ID (empty to exit): ").toUpperCase();
            if (employeeId.isEmpty()){
                return null;
            }
            try {
                User user = vacationService.getActiveUser(employeeId);
                System.out.println("Hello " + user.getName() + " (" + user.getRank().getName() + ", " + user.getDepartment().getDepName() + ")");
                return user;
            } catch (IllegalArgumentException | IllegalStateException e){
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void runMenu(User user){
        boolean canApprove = user.getRank().getCanApprove();
        boolean canManage = user.getRank().canManageUsers();

        while (true){
            printMenu(canApprove, canManage);
            String option = ask("Option: ");
            if (option.equals("0")){
                return;
            }
            try {
                if (!handle(user.getEmployeeId(), option, canApprove, canManage)){
                    System.out.println("Unknown option: " + option);
                }
            } catch (IllegalArgumentException | IllegalStateException e){
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu(boolean canApprove, boolean canManage){
        System.out.println("\n--- My vacations ---");
        System.out.println(" 1. My balance");
        System.out.println(" 2. My requests");
        System.out.println(" 3. New request");
        System.out.println(" 4. Cancel a request");
        if (canApprove){
            System.out.println("--- Approvals ---");
            System.out.println(" 5. Pending requests");
            System.out.println(" 6. Approve a request");
            System.out.println(" 7. Reject a request");
            System.out.println(" 8. All requests");
            System.out.println(" 9. Requests by department");
        }
        if (canManage){
            System.out.println("--- Users ---");
            System.out.println("10. List users");
            System.out.println("11. Create user");
            System.out.println("12. Deactivate user");
            System.out.println("13. Assign rank");
            System.out.println("14. Set balance");
            System.out.println("15. Audit log");
        }
        System.out.println(" 0. Switch user");
    }

    private boolean handle(String me, String option, boolean canApprove, boolean canManage){
        switch (option){
            case "1" -> showBalance(me);
            case "2" -> printRequests(vacationService.listOwnRequests(me));
            case "3" -> newRequest(me);
            case "4" -> cancelRequest(me);
            default -> {
                if (canApprove && handleApprovals(me, option)){
                    return true;
                }
                return canManage && handleUsers(me, option);
            }
        }
        return true;
    }

    private boolean handleApprovals(String me, String option){
        switch (option){
            case "5" -> printRequests(vacationService.listPendingRequests(me));
            case "6" -> reviewRequest(me, true);
            case "7" -> reviewRequest(me, false);
            case "8" -> printRequests(vacationService.listAllRequests(me));
            case "9" -> requestsByDepartment(me);
            default -> {
                return false;
            }
        }
        return true;
    }

    private boolean handleUsers(String me, String option){
        switch (option){
            case "10" -> printUsers(adminService.listUsers(me));
            case "11" -> createUser(me);
            case "12" -> deactivateUser(me);
            case "13" -> assignRank(me);
            case "14" -> setBalance(me);
            case "15" -> printAuditLogs(adminService.getAuditLogs(me));
            default -> {
                return false;
            }
        }
        return true;
    }

    private void showBalance(String employeeId){
        int year = askInt("Year [" + LocalDate.now().getYear() + "]: ", LocalDate.now().getYear());
        printBalance(vacationService.getBalance(employeeId, year));
    }

    private void newRequest(String me){
        LocalDate startDate = askDate("Start date (YYYY-MM-DD): ");
        LocalDate endDate = askDate("End date (YYYY-MM-DD): ");
        String reason = askOptional("Reason (optional): ");

        VacationRequest request = vacationService.createRequest(me, startDate, endDate, reason);
        System.out.println("Request " + request.getId() + " created: " + request.getDaysRequested() + " working days, status " + request.getStatus());
        printBalance(vacationService.getBalance(me, startDate.getYear()));
    }

    private void cancelRequest(String me){
        List<VacationRequest> pending = vacationService.listOwnRequests(me).stream()
            .filter(request -> request.getStatus() == RequestStatus.PENDING)
            .toList();
        if (pending.isEmpty()){
            System.out.println("You have no pending requests.");
            return;
        }
        printRequests(pending);
        long requestId = askInt("Request ID to cancel: ", null);
        vacationService.cancelRequest(me, requestId);
        System.out.println("Request " + requestId + " cancelled.");
    }

    private void reviewRequest(String me, boolean approve){
        List<VacationRequest> pending = vacationService.listPendingRequests(me);
        if (pending.isEmpty()){
            System.out.println("There are no pending requests.");
            return;
        }
        printRequests(pending);
        long requestId = askInt("Request ID to " + (approve ? "approve" : "reject") + ": ", null);
        String comment = askOptional("Comment (optional): ");

        if (approve){
            vacationService.approveRequest(me, requestId, comment);
            System.out.println("Request " + requestId + " approved.");
        } else {
            vacationService.rejectRequest(me, requestId, comment);
            System.out.println("Request " + requestId + " rejected.");
        }
    }

    private void requestsByDepartment(String me){
        String departmentName = chooseFromList("Department", vacationService.listDepartments().stream().map(Department::getDepName).toList());
        printRequests(vacationService.listDepartmentRequests(me, departmentName));
    }

    private void createUser(String me){
        String fullName = askRequired("Full name: ");
        String email = askRequired("Email: ");
        String employeeId = askRequired("Employee ID: ").toUpperCase();
        LocalDate hireDate = askDate("Hire date (YYYY-MM-DD): ");
        String phone = askOptional("Phone (optional): ");
        String departmentName = chooseFromList("Department", vacationService.listDepartments().stream().map(Department::getDepName).toList());
        String rankName = chooseFromList("Rank", adminService.listRanks(me).stream().map(Rank::getName).toList());
        String password = askRequired("Password: ");

        User user = adminService.createUser(me, fullName, email, employeeId, hireDate, phone, departmentName, rankName, password);
        System.out.println("User " + user.getEmployeeId() + " created with " + user.getRank().getAnnualVacation() + " vacation days for " + LocalDate.now().getYear() + ".");
    }

    private void deactivateUser(String me){
        String employeeId = askRequired("Employee ID to deactivate: ").toUpperCase();
        adminService.deactivateUser(me, employeeId);
        System.out.println("User " + employeeId + " deactivated.");
    }

    private void assignRank(String me){
        String employeeId = askRequired("Employee ID: ").toUpperCase();
        String rankName = chooseFromList("Rank", adminService.listRanks(me).stream().map(Rank::getName).toList());
        adminService.assignRank(me, employeeId, rankName);
        System.out.println("User " + employeeId + " now has rank " + rankName + ".");
    }

    private void setBalance(String me){
        String employeeId = askRequired("Employee ID: ").toUpperCase();
        int year = askInt("Year [" + LocalDate.now().getYear() + "]: ", LocalDate.now().getYear());
        int totalDays = askInt("Annual days: ", null);
        int carriedOverDays = askInt("Carried over days [0]: ", 0);
        printBalance(adminService.setBalance(me, employeeId, year, totalDays, carriedOverDays));
    }

    private void printBalance(VacationBalance balance){
        System.out.println("\nBalance " + balance.getYear() + " for " + balance.getOwner().getName());
        System.out.println("  Annual days:  " + balance.getTotalDays());
        System.out.println("  Carried over: " + balance.getCarriedOverDays());
        System.out.println("  Used:         " + balance.getUsedDays());
        System.out.println("  Pending:      " + balance.getPendingDays());
        System.out.println("  Remaining:    " + balance.getRemainingDays());
    }

    private void printRequests(List<VacationRequest> requests){
        if (requests.isEmpty()){
            System.out.println("No requests found.");
            return;
        }
        System.out.printf("%n%-4s %-24s %-11s %-11s %-5s %-10s %s%n", "ID", "Employee", "Start", "End", "Days", "Status", "Reviewed by");
        for (VacationRequest request : requests){
            User reviewer = request.getReviewedBy();
            System.out.printf("%-4d %-24s %-11s %-11s %-5d %-10s %s%n",
                request.getId(),
                request.getEmployee().getName(),
                request.getStartDate(),
                request.getEndDate(),
                request.getDaysRequested(),
                request.getStatus(),
                reviewer == null ? "-" : reviewer.getName());
        }
    }

    private void printUsers(List<User> users){
        System.out.printf("%n%-6s %-24s %-36s %-10s %-16s %s%n", "ID", "Name", "Email", "Rank", "Department", "Active");
        for (User user : users){
            System.out.printf("%-6s %-24s %-36s %-10s %-16s %s%n",
                user.getEmployeeId(),
                user.getName(),
                user.getEmail(),
                user.getRank().getName(),
                user.getDepartment().getDepName(),
                user.getIsActive() ? "yes" : "no");
        }
    }

    private void printAuditLogs(List<AuditLog> logs){
        System.out.printf("%n%-17s %-16s %-6s %s%n", "When", "Action", "By", "Description");
        for (AuditLog log : logs){
            System.out.printf("%-17s %-16s %-6s %s%n",
                log.getTimestamp().format(TIMESTAMP),
                log.getActionType(),
                log.getPerformedBy().getEmployeeId(),
                log.getDescription());
        }
    }

    private String chooseFromList(String label, List<String> options){
        for (int i = 0; i < options.size(); i++){
            System.out.println("  " + (i + 1) + ". " + options.get(i));
        }
        while (true){
            int choice = askInt(label + " number: ", null);
            if (choice >= 1 && choice <= options.size()){
                return options.get(choice - 1);
            }
            System.out.println("Please choose a number from 1 to " + options.size());
        }
    }

    private String ask(String prompt){
        System.out.print(prompt);
        return scanner.nextLine().strip();
    }

    private String askRequired(String prompt){
        while (true){
            String answer = ask(prompt);
            if (!answer.isEmpty()){
                return answer;
            }
            System.out.println("This field is required.");
        }
    }

    private String askOptional(String prompt){
        String answer = ask(prompt);
        return answer.isEmpty() ? null : answer;
    }

    private int askInt(String prompt, Integer defaultValue){
        while (true){
            String answer = ask(prompt);
            if (answer.isEmpty() && defaultValue != null){
                return defaultValue;
            }
            try {
                return Integer.parseInt(answer);
            } catch (NumberFormatException e){
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private LocalDate askDate(String prompt){
        while (true){
            String answer = ask(prompt);
            try {
                return LocalDate.parse(answer);
            } catch (DateTimeParseException e){
                System.out.println("Please use the format YYYY-MM-DD, for example 2026-12-21.");
            }
        }
    }
}
