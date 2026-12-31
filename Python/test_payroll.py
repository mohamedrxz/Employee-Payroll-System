import unittest
from payroll import (Employee, SalariedEmployee, HourlyEmployee,
                     CommissionEmployee, Department, PayrollAccountant)

# تهيئة بيانات الموظفين والقسم قبل كل اختبار.
class PayrollTests(unittest.TestCase):
    def setUp(self):
        self.s = SalariedEmployee("E101", "Ahmed", 4500)
        self.h = HourlyEmployee("E102", "Sara", 25, 120)
        self.c = CommissionEmployee("E103", "Khaled", 2000, 15000, .10)
        self.dept = Department("IT")
        for e in (self.s, self.h, self.c): self.dept.add_employee(e)

    # اختبارات الرواتب الشهرية وبالساعة والعمولة.
    def test_tc01_salaried(self): self.assertEqual(self.s.calculate_salary(), 4500)
    def test_tc02_hourly(self): self.assertEqual(self.h.calculate_salary(), 3000)
    def test_tc03_commission(self): self.assertEqual(self.c.calculate_salary(), 3500)

    # رفض الساعات السالبة وإجمالي الرواتب.
    def test_tc04_negative_hours(self):
        with self.assertRaises(ValueError): self.h.set_hours_worked(-10)
        self.assertEqual(self.h.calculate_salary(), 3000)

    def test_tc05_department_total(self):
        self.assertEqual(self.dept.calculate_total_payroll(), 11000)

    # القسيمة والخصم غير الصحيح.
    def test_tc06_net_and_association(self):
        self.s.set_base_tax_rate(.10)
        acc = PayrollAccountant("Accountant", self.dept)
        receipt = acc.issue_payslip("E101", "P1", "2026-12-26")
        self.assertIn("Gross: 4500.00 | Tax: 450.00 | Net: 4050.00", receipt)
        self.assertEqual(len(self.s.list_payslips()), 1)

    def test_tc07_invalid_rate(self):
        with self.assertRaises(ValueError): self.s.set_base_tax_rate(1.1)

    # التجميع ومنع التكرار والتجريد.
    def test_tc08_aggregation(self):
        self.dept.remove_employee("E102")
        self.assertEqual(self.dept.calculate_total_payroll(), 8000)
        self.assertEqual(self.h.calculate_salary(), 3000)

    def test_tc09_duplicate_ids(self):
        with self.assertRaises(ValueError): self.dept.add_employee(self.s)
        self.s.add_payslip("P1", "2026-12-26")
        with self.assertRaises(ValueError): self.s.add_payslip("P1", "2026-12-26")
        self.assertEqual(len(self.s.list_payslips()), 1)

    def test_tc10_bonus_and_abstraction(self):
        self.c.add_bonus(200)
        self.assertEqual(self.c.calculate_salary(), 3700)
        with self.assertRaises(TypeError): Employee("E104", "General")

if __name__ == "__main__":
    unittest.main(verbosity=2)
