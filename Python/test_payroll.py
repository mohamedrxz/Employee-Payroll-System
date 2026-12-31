import unittest
from payroll import (SalariedEmployee, HourlyEmployee,
                     CommissionEmployee, Department, PayrollAccountant)

class PayrollTests(unittest.TestCase):
    def setUp(self):
        self.s = SalariedEmployee("E101", "Ahmed", 4500)
        self.h = HourlyEmployee("E102", "Sara", 25, 120)
        self.c = CommissionEmployee("E103", "Khaled", 2000, 15000, .10)
        self.dept = Department("IT")
        for e in (self.s, self.h, self.c):
            self.dept.add_employee(e)

    # 1: حساب الراتب الشهري.
    def test_01_salaried(self):
        self.assertEqual(self.s.calculate_salary(), 4500)

    # 2: حساب راتب الساعة ورفض الساعات السالبة.
    def test_02_hourly(self):
        with self.assertRaises(ValueError):
            self.h.set_hours_worked(-10)
        self.assertEqual(self.h.calculate_salary(), 3000)

    # 3: حساب العمولة وإضافة المكافأة.
    def test_03_commission(self):
        self.assertEqual(self.c.calculate_salary(), 3500)
        self.c.add_bonus(200)
        self.assertEqual(self.c.calculate_salary(), 3700)

    # 4: حساب الصافي وإصدار القسيمة عبر المحاسب.
    def test_04_payslip(self):
        self.s.set_base_tax_rate(.10)
        acc = PayrollAccountant("Accountant", self.dept)
        receipt = acc.issue_payslip("E101", "P1", "2026-12-26")
        self.assertIn("Net: 4050.00", receipt)
        self.assertEqual(len(self.s.list_payslips()), 1)

    # 5: إجمالي القسم ورفض الرقم الوظيفي المكرر.
    def test_05_department(self):
        self.assertEqual(self.dept.calculate_total_payroll(), 11000)
        with self.assertRaises(ValueError):
            self.dept.add_employee(self.s)
        self.dept.remove_employee("E102")
        self.assertEqual(self.dept.calculate_total_payroll(), 8000)
        self.assertEqual(self.h.calculate_salary(), 3000)

if __name__ == "__main__":
    unittest.main(verbosity=2)
