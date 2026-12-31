from abc import ABC, abstractmethod
from math import isfinite

# التحقق من القيم والنسب المدخلة.
def non_negative(value):
    if not isfinite(value) or value < 0:
        raise ValueError("Invalid amount")
    return value

def rate(value):
    if non_negative(value) > 1:
        raise ValueError("Invalid rate")
    return value

# قسيمة الراتب: تخزن بيانات ومبالغ الموظف وقت الإصدار.
class Payslip:
    def __init__(self, slip_id, issue_date, emp_id, name, gross, net):
        self.__slip_id = slip_id
        self.__issue_date = issue_date
        self.__emp_id = emp_id
        self.__name = name
        self.__gross = gross
        self.__net = net

    def get_slip_id(self): return self.__slip_id

    def generate_receipt(self):
        return (f"{self.__slip_id} | {self.__issue_date} | "
                f"{self.__emp_id} - {self.__name} | "
                f"Gross: {self.__gross:.2f} | "
                f"Tax: {self.__gross - self.__net:.2f} | "
                f"Net: {self.__net:.2f}")

# التجريد والتغليف: فئة مجردة ببيانات خاصة ودوال عامة.
class Employee(ABC):
    def __init__(self, emp_id, name):
        self.__emp_id = emp_id
        self.__name = name
        self.__base_tax_rate = 0
        # التركيب: الموظف ينشئ قسائمه ويحتفظ بها.
        self.__payslips = []

    def get_emp_id(self): return self.__emp_id
    def get_name(self): return self.__name
    def display_info(self): return f"{self.__emp_id} - {self.__name}"

    def set_base_tax_rate(self, value):
        self.__base_tax_rate = rate(value)

    @abstractmethod
    def calculate_salary(self): pass

    def calculate_net_salary(self):
        return self.calculate_salary() * (1 - self.__base_tax_rate)

    # إنشاء قسيمة جديدة مع منع تكرار رقمها.
    def add_payslip(self, slip_id, issue_date):
        for slip in self.__payslips:
            if slip.get_slip_id() == slip_id:
                raise ValueError("Duplicate payslip ID")
        slip = Payslip(slip_id, issue_date, self.__emp_id, self.__name,
                       self.calculate_salary(), self.calculate_net_salary())
        self.__payslips.append(slip)
        return slip.generate_receipt()

    def list_payslips(self):
        receipts = []
        for slip in self.__payslips:
            receipts.append(slip.generate_receipt())
        return receipts

# الوراثة: الموظف الشهري يرث من الموظف العام.
class SalariedEmployee(Employee):
    def __init__(self, emp_id, name, monthly_salary, housing_allowance=0):
        super().__init__(emp_id, name)
        self.set_monthly_salary(monthly_salary)
        self.__housing_allowance = non_negative(housing_allowance)

    def set_monthly_salary(self, salary):
        self.__monthly_salary = non_negative(salary)

    def calculate_salary(self):
        return self.__monthly_salary + self.__housing_allowance

# الموظف بالساعة: الأجر مضروبا في عدد الساعات.
class HourlyEmployee(Employee):
    def __init__(self, emp_id, name, hourly_rate, hours_worked):
        super().__init__(emp_id, name)
        self.__hourly_rate = non_negative(hourly_rate)
        self.set_hours_worked(hours_worked)

    def set_hours_worked(self, hours):
        self.__hours_worked = non_negative(hours)

    def calculate_salary(self):
        return self.__hourly_rate * self.__hours_worked

# الموظف بالعمولة والمكافأة.
class CommissionEmployee(Employee):
    def __init__(self, emp_id, name, base_salary, sales, bonus_rate):
        super().__init__(emp_id, name)
        self.__base_salary = non_negative(base_salary)
        self.__bonus_rate = rate(bonus_rate)
        self.__bonus = 0
        self.set_sales(sales)

    def set_sales(self, sales): self.__sales = non_negative(sales)
    def add_bonus(self, amount): self.__bonus += non_negative(amount)

    def calculate_salary(self):
        return self.__base_salary + self.__sales * self.__bonus_rate + self.__bonus

# التجميع: القسم يضم موظفين مستقلين عنه.
class Department:
    def __init__(self, dept_name):
        self.__dept_name = dept_name
        self.__employees = []

    def add_employee(self, emp):
        for e in self.__employees:
            if e.get_emp_id() == emp.get_emp_id():
                raise ValueError("Duplicate employee ID")
        self.__employees.append(emp)

    def get_employee_by_id(self, emp_id):
        for emp in self.__employees:
            if emp.get_emp_id() == emp_id:
                return emp
        raise ValueError("Employee not found")

    def remove_employee(self, emp_id):
        self.__employees.remove(self.get_employee_by_id(emp_id))

    # تعدد الأشكال: كل موظف يحسب راتبه حسب نوعه.
    def calculate_total_payroll(self):
        total = 0
        for emp in self.__employees:
            total += emp.calculate_salary()
        return total

# الارتباط: المحاسب يتعامل مع القسم لإصدار القسائم.
class PayrollAccountant:
    def __init__(self, name, department):
        self.__name = name
        self.__department = department

    def issue_payslip(self, emp_id, slip_id, issue_date):
        emp = self.__department.get_employee_by_id(emp_id)
        return emp.add_payslip(slip_id, issue_date)

# التشغيل: ثلاثة موظفين ونسبة خصم تعليمية 10%.
def demo():
    staff = [SalariedEmployee("E101", "Ahmed Ali", 4500),
             HourlyEmployee("E102", "Sara Mahmoud", 25, 120),
             CommissionEmployee("E103", "Khaled Omar", 2000, 15000, 0.10)]
    dept = Department("IT")
    accountant = PayrollAccountant("Accountant", dept)
    for emp in staff:
        dept.add_employee(emp)
        emp.set_base_tax_rate(0.10)
        print(accountant.issue_payslip(emp.get_emp_id(),
            "P-" + emp.get_emp_id(), "2026-12-26"))
    print(f"Total gross payroll: {dept.calculate_total_payroll():.2f}")

if __name__ == "__main__":
    demo()
