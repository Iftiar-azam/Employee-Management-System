package model;

public class Employee extends Person {

    private String employeeId;
    private double baseSalary;
    private double performanceRating;   // 0 to 5

    // Bonus = baseSalary x (rating x 5%)
    // Rating 0 -> 0%  (no bonus), 1 -> 5%, 2 -> 10%, 3 -> 15%, 4 -> 20%, 5 -> 25%
    private static final double BONUS_PERCENT_PER_RATING_POINT = 5.0;

    public Employee(String employeeId, String name,
                    String email, double baseSalary,
                    double performanceRating) {

        super(name, email);
        this.employeeId = employeeId;
        this.baseSalary = baseSalary;
        this.performanceRating = performanceRating;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public double getBaseSalary() {
        return baseSalary;
    }

    public double getPerformanceRating() {
        return performanceRating;
    }

    public void setBaseSalary(double baseSalary) {
        this.baseSalary = baseSalary;
    }

    public void setPerformanceRating(double performanceRating) {
        this.performanceRating = performanceRating;
    }

    // Bonus percentage based on the rating (0 rating = 0%)
    public double getBonusPercentage() {
        if (performanceRating <= 0) {
            return 0;
        }
        return performanceRating * BONUS_PERCENT_PER_RATING_POINT;
    }

    // Bonus amount based on the base salary
    public double calculateBonus() {
        return baseSalary * getBonusPercentage() / 100.0;
    }

    // Total salary = base salary + bonus
    public double getTotalSalary() {
        return baseSalary + calculateBonus();
    }

    @Override
    public void displayDetails() {
        System.out.println("Employee ID: " + employeeId);
        System.out.println("Name: " + getName());
        System.out.println("Email: " + getEmail());
        System.out.println("Base Salary: " + baseSalary);
        System.out.println("Performance Rating: " + performanceRating);
        System.out.println("Bonus: " + calculateBonus());
        System.out.println("Total Salary: " + getTotalSalary());
    }

}