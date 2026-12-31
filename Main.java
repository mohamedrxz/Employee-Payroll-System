import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// منع القيم السالبة وغير المحدودة والنسب غير الصحيحة.
class Check {
    static double nonNegative(double value) {
        if (!Double.isFinite(value) || value < 0)
            throw new IllegalArgumentException("Invalid amount");
        return value;
    }
    static double rate(double value) {
        if (nonNegative(value) > 1)
            throw new IllegalArgumentException("Invalid rate");
        return value;
    }
}

// قسيمة الراتب: تحفظ البيانات والمبالغ وقت الإصدار.
final class Payslip {
    private final String slipId, issueDate, empId, name;
    private final double gross, net;
    Payslip(String id, String date, String empId, String name,
            double gross, double net) {
        slipId = id; issueDate = date;
        this.empId = empId; this.name = name;
        this.gross = gross; this.net = net;
    }
    public String getSlipId() { return slipId; }
    public String generateReceipt() {
        return String.format(Locale.ROOT,
            "%s | %s | %s - %s | Gross: %.2f | Tax: %.2f | Net: %.2f",
            slipId, issueDate, empId, name, gross, gross - net, net);
    }
}

// التجريد والتغليف: فئة مجردة وخصائص خاصة.
abstract class Employee {
    private final String empId, name;
    private double baseTaxRate = 0;
    // التركيب: الموظف ينشئ القسائم ويحتفظ بها.
    private final List<Payslip> payslips = new ArrayList<>();
    Employee(String id, String name) { empId = id; this.name = name; }
    public String getEmpId() { return empId; }
    public String getName() { return name; }
    public String displayInfo() { return empId + " - " + name; }
    public void setBaseTaxRate(double v) { baseTaxRate = Check.rate(v); }
    public abstract double calculateSalary();
    public double calculateNetSalary() {
        return calculateSalary() * (1 - baseTaxRate);
    }
    // إصدار القسيمة ومنع تكرار رقمها.
    public String addPayslip(String id, String date) {
        for (Payslip s : payslips)
            if (s.getSlipId().equals(id))
                throw new IllegalArgumentException("Duplicate payslip ID");
        Payslip s = new Payslip(id, date, empId, name,
                               calculateSalary(), calculateNetSalary());
        payslips.add(s);
        return s.generateReceipt();
    }
    public List<String> listPayslips() {
        List<String> receipts = new ArrayList<>();
        for (Payslip s : payslips) receipts.add(s.generateReceipt());
        return receipts;
    }
}

// الوراثة: الموظف الشهري يحسب الراتب مع بدل السكن.
class SalariedEmployee extends Employee {
    private double monthlySalary;
    private final double housingAllowance;
    SalariedEmployee(String id, String name, double salary, double allow) {
        super(id, name);
        setMonthlySalary(salary);
        housingAllowance = Check.nonNegative(allow);
    }
    public void setMonthlySalary(double v) { monthlySalary = Check.nonNegative(v); }
    @Override public double calculateSalary() {
        return monthlySalary + housingAllowance;
    }
}

// الموظف بالساعة: الأجر مضروبا في عدد الساعات.
class HourlyEmployee extends Employee {
    private final double hourlyRate;
    private double hoursWorked;
    HourlyEmployee(String id, String name, double rate, double hours) {
        super(id, name);
        hourlyRate = Check.nonNegative(rate);
        setHoursWorked(hours);
    }
    public void setHoursWorked(double h) { hoursWorked = Check.nonNegative(h); }
    @Override public double calculateSalary() {
        return hourlyRate * hoursWorked;
    }
}

// الموظف بالعمولة والمكافأة.
class CommissionEmployee extends Employee {
    private final double baseSalary, bonusRate;
    private double sales, bonus = 0;
    CommissionEmployee(String id, String name, double salary,
                       double sales, double rate) {
        super(id, name);
        baseSalary = Check.nonNegative(salary);
        bonusRate = Check.rate(rate);
        setSales(sales);
    }
    public void setSales(double v) { sales = Check.nonNegative(v); }
    public void addBonus(double v) { bonus += Check.nonNegative(v); }
    @Override public double calculateSalary() {
        return baseSalary + sales * bonusRate + bonus;
    }
}

// التجميع: الموظفون مستقلون عن القسم.
class Department {
    private final String deptName;
    private final List<Employee> employees = new ArrayList<>();
    Department(String name) { deptName = name; }
    public void addEmployee(Employee emp) {
        for (Employee e : employees)
            if (e.getEmpId().equals(emp.getEmpId()))
                throw new IllegalArgumentException("Duplicate employee ID");
        employees.add(emp);
    }
    public Employee getEmployeeById(String id) {
        for (Employee e : employees)
            if (e.getEmpId().equals(id)) return e;
        throw new IllegalArgumentException("Employee not found");
    }
    public void removeEmployee(String id) {
        employees.remove(getEmployeeById(id));
    }
    // تعدد الأشكال: نفس الدالة تعطي راتبا حسب نوع الموظف.
    public double calculateTotalPayroll() {
        double total = 0;
        for (Employee e : employees) total += e.calculateSalary();
        return total;
    }
}

// الارتباط: المحاسب يتعامل مع القسم لإصدار القسائم.
class PayrollAccountant {
    private final String name;
    private final Department department;
    PayrollAccountant(String name, Department d) {
        this.name = name; department = d;
    }
    public String issuePayslip(String id, String slipId, String date) {
        return department.getEmployeeById(id).addPayslip(slipId, date);
    }
}

// التشغيل: ثلاثة موظفين ونسبة خصم تعليمية 10%.
public class Main {
    public static void main(String[] args) {
        Employee[] staff = {
            new SalariedEmployee("E101", "Ahmed Ali", 4500, 0),
            new HourlyEmployee("E102", "Sara Mahmoud", 25, 120),
            new CommissionEmployee("E103", "Khaled Omar", 2000, 15000, 0.10)
        };
        Department dept = new Department("IT");
        PayrollAccountant accountant = new PayrollAccountant("Accountant", dept);
        for (Employee e : staff) {
            dept.addEmployee(e);
            e.setBaseTaxRate(0.10);
            System.out.println(accountant.issuePayslip(e.getEmpId(),
                "P-" + e.getEmpId(), "2026-12-26"));
        }
        System.out.printf(Locale.ROOT, "Total gross payroll: %.2f%n",
                          dept.calculateTotalPayroll());
    }
}
