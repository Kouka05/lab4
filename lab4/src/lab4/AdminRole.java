package lab4;

public class AdminRole {
    private EmployeeUserDatabase database;

    // Constructor - initializes employee database
    public AdminRole() {
        this.database = new EmployeeUserDatabase("Employees.txt");
    }

    // Adds new employee if ID doesn't exist
    public void addEmployee(String employeeId, String name, String email, String address, String phoneNumber) {
        if (!database.contains(employeeId)) {
            EmployeeUser newEmployee = new EmployeeUser(employeeId, name, email, address, phoneNumber);
            database.insertRecord(newEmployee);
            database.saveToFile();
        }
    }

    // Returns all employee records
    public EmployeeUser[] getListOfEmployees() {
        return database.returnAllRecords();
    }

    // Removes employee by ID if exists
    public void removeEmployee(String key) {
        if (database.contains(key)) {
            database.deleteRecord(key);
            database.saveToFile();
        }
    }

    // Saves all changes to file
    public void logout() {
        database.saveToFile();
    }
}