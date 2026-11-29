package com.ips2026.pl11.controller.employee;

import com.ips2026.pl11.controller.log.SystemLog;
import com.ips2026.pl11.model.log.LogAction;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.ips2026.pl11.data.employee.EmployeeDAO;
import com.ips2026.pl11.model.employee.Employee;
import com.ips2026.pl11.service.login.PasswordEncrypting;

public class EmployeeController {

    private final EmployeeDAO employeeDAO;

    public EmployeeController(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
    }

    public void registerEmployee(String firstName, String lastName, String nationalId, LocalDate birthDate,
        String phoneNumber, String category, String position, double salary, String gender, String username,
        String password) throws Exception {

        if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank() || nationalId == null
            || nationalId.isBlank() || phoneNumber == null || phoneNumber.isBlank() || username == null
            || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("All personal information fields are required.");
        }

        if (salary < 0) {
            throw new IllegalArgumentException("Gross annual salary must be greater than or equal to 0.");
        }

        checkGender(gender);

        Employee employee = new Employee(null, firstName.trim(), lastName.trim(), nationalId.trim(), birthDate,
            phoneNumber.trim(), category, position, salary, gender, username,
            PasswordEncrypting.encryptPassword(password));

        // Business rule: Underage employees are only permitted for the 'Player'
        // position
        if (employee.isUnderage() && !position.equalsIgnoreCase("Player")) {
            throw new IllegalArgumentException("Only players can be under 18 years of age.");
        }

        employeeDAO.insert(employee);
        SystemLog.record(LogAction.INSERT, "Created employee " + employee.getFirstName() + " "
            + employee.getLastName() + " (" + employee.getNationalId() + "), " + position);
    }

    public List<Employee> getEmployees() throws SQLException {
        return employeeDAO.getAll();
    }

    public void updateEmployee(int id, String firstName, String lastName, String nationalId, LocalDate birthDate,
        String phoneNumber, String category, String currentPosition, double salary, String gender, String username,
        String password) throws Exception {

        if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank() || nationalId == null
            || nationalId.isBlank() || phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("All personal information fields are required.");
        }

        if (salary < 0) {
            throw new IllegalArgumentException("Gross annual salary must be greater than or equal to 0.");
        }

        checkGender(gender);

        Employee employee = new Employee(id, firstName.trim(), lastName.trim(), nationalId.trim(), birthDate,
            phoneNumber.trim(), category, currentPosition, salary, gender, username,
            PasswordEncrypting.encryptPassword(password));

        if (employee.isUnderage() && !currentPosition.equalsIgnoreCase("Player")) {
            throw new IllegalArgumentException("Only players can be under 18 years of age.");
        }

        employeeDAO.update(employee);
        SystemLog.record(LogAction.UPDATE, "Modified employee " + employee.getFirstName() + " "
            + employee.getLastName() + " (" + employee.getNationalId() + "), " + currentPosition);
    }

    // Gender is required: players can only join teams of their gender
    private void checkGender(String gender) {
        if (!"MALE".equals(gender) && !"FEMALE".equals(gender)) {
            throw new IllegalArgumentException("Choose the gender of the employee.");
        }
    }

    public void deleteEmployee(int employeeId) throws SQLException {
        employeeDAO.delete(employeeId);
        SystemLog.record(LogAction.DELETE, "Deleted employee #" + employeeId);
    }

    public List<Employee> getEmployeesByRole(String string) throws SQLException {
        return employeeDAO.getEmployeesByRole(string);

    }
    
    public Optional<Employee> getEmployeeByUsername(String username) throws SQLException {
        return employeeDAO.findByUsername(username);
    }
    
    public Optional<Employee> getEmployeeById(int employeeId) throws SQLException {
        return employeeDAO.findById(employeeId);
    }
    
    
}
