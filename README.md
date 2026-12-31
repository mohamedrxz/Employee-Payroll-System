# Employee Payroll System | نظام إدارة مرتبات الموظفين

مشروع فصلي لمقرر لغة برمجة متقدمة، يطبق مبادئ البرمجة الكائنية (OOP) على نظام مبسط لإدارة مرتبات الموظفين باستخدام Python وJava.

## وظائف النظام

- حساب مرتب الموظف الشهري، والموظف بالساعة، والموظف بالعمولة والمكافأة.
- حساب صافي المرتب بعد الخصم وإصدار قسائم المرتبات.
- إدارة موظفي القسم وحساب إجمالي المرتبات.
- التحقق من المدخلات ومنع تكرار أرقام الموظفين والقسائم.

## مفاهيم البرمجة الكائنية (OOP)

- Encapsulation — التغليف.
- Inheritance — الوراثة.
- Polymorphism — تعدد الأشكال.
- Abstraction — التجريد.
- Association, Aggregation, Composition — الارتباط والتجميع والتركيب.

## مخطط الفئات (Class Diagram)

![UML Class Diagram](UML_Class_Diagram.png)

## ملفات المشروع

- [Python](Python/) — كود النظام والاختبارات ونتائجها.
- [Java](Java/) — كود النظام والاختبارات ونتائجها.
- [التقرير PDF](Payroll_System_Revised.pdf) — شرح المشروع كاملًا.

## التشغيل (Run)

نفّذ الأوامر التالية ابتداءً من المجلد الرئيسي للمشروع.

**Python 3**

```bash
cd Python
python payroll.py
python -m unittest -v test_payroll.py
```

**Java (JDK 21)**

```bash
cd Java
javac -encoding UTF-8 Main.java PayrollTests.java
java Main
java PayrollTests
```

## الاختبارات (Testing)

توجد عشر حالات اختبار لكل لغة. تشمل حساب المرتبات، رفض القيم غير الصالحة، إصدار القسائم، ومنع التكرار. نجحت الحالات العشر في كل تنفيذ.

- [نتائج Python](Python/python_test_results.txt)
- [نتائج Java](Java/java_test_results.txt)
- [مثال المخرجات](demo_output.txt)

## التقرير

[تقرير المشروع الكامل (PDF)](Payroll_System_Revised.pdf)

النظام نموذج تعليمي يعمل داخل الذاكرة، دون قاعدة بيانات أو تسجيل دخول أو عمليات دفع فعلية. نسبة الخصم في المثال تعليمية وليست قاعدة ضريبية رسمية.
