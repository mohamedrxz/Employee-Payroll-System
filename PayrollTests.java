public class PayrollTests {
    // دوال بسيطة للتحقق من القيم والأخطاء المتوقعة.
    static void check(boolean condition) {
        if (!condition) throw new AssertionError("Test failed");
    }
    static void equal(double actual, double expected) {
        check(Math.abs(actual - expected) < 0.000001);
    }
    static void rejects(Runnable action) {
        try { action.run(); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Expected rejection");
    }
    static void pass(String id) { System.out.println(id + " PASS"); }

    public static void main(String[] args) {
        SalariedEmployee s = new SalariedEmployee("E101", "Ahmed", 4500, 0);
        HourlyEmployee h = new HourlyEmployee("E102", "Sara", 25, 120);
        CommissionEmployee c = new CommissionEmployee("E103", "Khaled",
                                                       2000, 15000, .10);
        Department dept = new Department("IT");
        for (Employee e : new Employee[]{s, h, c}) dept.addEmployee(e);
        // الرواتب الثلاثة وإجمالي القسم ورفض الساعات السالبة.
        equal(s.calculateSalary(), 4500); pass("TC-01");
        equal(h.calculateSalary(), 3000); pass("TC-02");
        equal(c.calculateSalary(), 3500); pass("TC-03");
        rejects(() -> h.setHoursWorked(-10));
        equal(h.calculateSalary(), 3000); pass("TC-04");
        equal(dept.calculateTotalPayroll(), 11000); pass("TC-05");
        // القسيمة وصافي المرتب ورفض نسبة الخصم غير الصحيحة.
        s.setBaseTaxRate(.10);
        PayrollAccountant acc = new PayrollAccountant("Accountant", dept);
        String receipt = acc.issuePayslip("E101", "P1", "2026-12-26");
        check(receipt.contains("Gross: 4500.00 | Tax: 450.00 | Net: 4050.00"));
        equal(s.listPayslips().size(), 1); pass("TC-06");
        rejects(() -> s.setBaseTaxRate(1.1)); pass("TC-07");
        // التجميع ومنع التكرار والمكافأة والتجريد.
        dept.removeEmployee("E102");
        equal(dept.calculateTotalPayroll(), 8000);
        equal(h.calculateSalary(), 3000); pass("TC-08");
        rejects(() -> dept.addEmployee(s));
        rejects(() -> s.addPayslip("P1", "2026-12-26"));
        equal(s.listPayslips().size(), 1); pass("TC-09");
        c.addBonus(200);
        equal(c.calculateSalary(), 3700);
        check(java.lang.reflect.Modifier.isAbstract(Employee.class.getModifiers()));
        pass("TC-10");
        System.out.println("10 tests passed");
    }
}
