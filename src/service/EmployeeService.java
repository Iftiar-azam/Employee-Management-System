package service;

import java.util.ArrayList;

import model.Employee;

public class EmployeeService {

    private ArrayList<Employee> employees = new ArrayList<>();

    public boolean addEmployee(Employee employee) {

        if (searchEmployee(employee.getEmployeeId()) != null) {
            return false;
        }

        employees.add(employee);
        return true;
    }

    public ArrayList<Employee> getAllEmployees() {
        return employees;
    }

    public Employee searchEmployee(String id) {

        for (Employee e : employees) {
            if (e.getEmployeeId().equalsIgnoreCase(id)) {
                return e;
            }
        }

        return null;
    }

    public boolean updateEmployee(String id, String name,
                                  String email, double baseSalary,
                                  double rating) {

        Employee e = searchEmployee(id);

        if (e != null) {
            e.setName(name);
            e.setEmail(email);
            e.setBaseSalary(baseSalary);
            e.setPerformanceRating(rating);
            return true;
        }

        return false;
    }

    public boolean deleteEmployee(String id) {

        Employee e = searchEmployee(id);

        if (e != null) {
            employees.remove(e);
            return true;
        }

        return false;
    }

}