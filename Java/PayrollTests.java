public class PayrollTests {
    // التحقق من صحة النتيجة.
    static void check(boolean condition) {
        if (!condition) throw new AssertionError("Test failed");
    }
    static void rejects(Runnable action) {
        try { action.run(); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Expected rejection");
    }
    public static void main(String[] args) {
        SalariedEmployee s = new SalariedEmployee("E101", "Ahmed", 4500, 0);
        HourlyEmployee h = new HourlyEmployee("E102", "Sara", 25, 120);
        CommissionEmployee c = new CommissionEmployee("E103", "Khaled",
                                                       2000, 15000, .10);
        // 1: حساب الراتب الشهري.
        check(s.calculateSalary() == 4500);
        System.out.println("TC-01 PASS");

        // 2: حساب راتب الساعة ورفض الساعات السالبة.
        rejects(() -> h.setHoursWorked(-10));
        check(h.calculateSalary() == 3000);
        System.out.println("TC-02 PASS");

        // 3: حساب العمولة وإضافة المكافأة.
        check(c.calculateSalary() == 3500);
        c.addBonus(200); check(c.calculateSalary() == 3700);
        System.out.println("TC-03 PASS");
        c = new CommissionEmployee("E103", "Khaled", 2000, 15000, .10);
        Department dept = new Department("IT");
        for (Employee e : new Employee[]{s, h, c}) dept.addEmployee(e);

        // 4: حساب الصافي وإصدار القسيمة عبر المحاسب.
        s.setBaseTaxRate(.10);
        PayrollAccountant acc = new PayrollAccountant("Accountant", dept);
        String receipt = acc.issuePayslip("E101", "P1", "2026-12-26");
        check(receipt.contains("Net: 4050.00"));
        check(s.listPayslips().size() == 1);
        System.out.println("TC-04 PASS");

        // 5: إجمالي القسم ورفض التكرار وفصل الموظف.
        check(dept.calculateTotalPayroll() == 11000);
        rejects(() -> dept.addEmployee(s));
        dept.removeEmployee("E102");
        check(dept.calculateTotalPayroll() == 8000);
        check(h.calculateSalary() == 3000);
        System.out.println("TC-05 PASS");
        System.out.println("5 tests passed");
    }
}
