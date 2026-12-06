# Employee Payroll Management System

We refactored a Java Swing app that stores employee and payroll records in MySQL. You can add employees, edit their profiles, change their salaries, and manage allowances and deductions. We also added the option to save an employee's payslip as a PDF.

## Setup

These instructions match [`develop` at `e6b76ab`](https://github.com/Yass-hal/Employee-Payroll-Management-System/tree/e6b76ab6c28c9645083f38f02378ffae98277be4). You need JDK 17, Apache Ant, and a MySQL database. GitHub Actions starts its own MySQL container for integration tests.

For a fresh copy, open a terminal and run:

```sh
git clone --branch develop https://github.com/Yass-hal/Employee-Payroll-Management-System.git
cd Employee-Payroll-Management-System
```

Run the build commands from this folder.

1. For a fresh database, import the [sample SQL file](https://github.com/Yass-hal/Employee-Payroll-Management-System/blob/e6b76ab6c28c9645083f38f02378ffae98277be4/employee_payroll%2020180430%201603.sql) with a MySQL account that can create databases and tables. The dump creates `employee_payroll` and recreates the sample tables. Skip the import if you already have payroll records.
2. Select `employee_payroll` and run the scripts you haven’t applied yet in [`db/`](https://github.com/Yass-hal/Employee-Payroll-Management-System/tree/e6b76ab6c28c9645083f38f02378ffae98277be4/db) in filename order. The migrations add decimal payroll columns and prevent deletion of employees with saved allowances or deductions.
3. Create `payroll-db.properties` beside `build.xml`. Use a MySQL account that can read, add, update, and delete records in `employee_payroll`. The example uses the default local MySQL port.

    ```properties
    url=jdbc:mysql://127.0.0.1:3306/employee_payroll
    user=your_mysql_user
    password=your_mysql_password
    ```

## Build and run

Run the following commands from the project folder. The first command runs the tests and builds the app. The second opens the login screen.

```sh
ant -Dbuild.dir=out test jar
java -jar dist/Employee_Payroll_Management_System.jar
```

## How to use the app

- **Log in.** Select **Admin** and enter the admin username and password. For the sample database, find the demo accounts in the `users` data near the end of the sample SQL file.
- **Add or edit an employee.** Open **Add Employee** and fill in the fields, then click **Add Record**. To edit a profile, search by employee ID, change the details, and click **Update**.
- **Change a salary.** Open **Update Salary** and search for the employee. Choose a percentage or a fixed amount. Enter the increase and click **Update**.
- **Manage allowances and deductions.** Search by employee ID on the allowance or deduction screen. Enter the amounts and click **Save**. For a deduction, also enter a reason. Saving again updates the employee’s current record. A deduction records the signed-in user’s ID.
- **Save a payslip.** On the salary search screen, enter the employee ID and click **Save payslip**. Choose where to save the PDF. It shows the base salary, allowances, deductions, and net pay.

## Tests

To run the default tests, use `ant -Dbuild.dir=out test`.

To test employee search in MySQL and the Swing screens, start the sample database. Run this command on a computer with a desktop display.

```sh
ant -Dbuild.dir=out -Dtest-sys-prop.payroll.test.mysql=true -Dtest-sys-prop.payroll.test.swing=true test
```

GitHub Actions runs Java 17 unit tests with JaCoCo coverage. A separate job starts its own MySQL database, applies the migrations, and loads test records to check the totals in the exported PDF. [Test workflow on develop](https://github.com/Yass-hal/Employee-Payroll-Management-System/blob/develop/.github/workflows/payroll-tests.yml)

## Screenshots

<details>
<summary>View the original application screens</summary>

These screenshots show the original interface. The payslip button is now called **Save payslip**.

![Login](https://user-images.githubusercontent.com/33680160/49326900-44e24300-f583-11e8-9431-4275c823d46b.png)

![Main menu](https://user-images.githubusercontent.com/33680160/49326901-44e24300-f583-11e8-940f-a5f0b3187f90.png)

![Add an employee](https://user-images.githubusercontent.com/33680160/49327315-5d099080-f58a-11e8-932f-c2cd60ad3f6e.png)

![Update an employee](https://user-images.githubusercontent.com/33680160/49327316-5da22700-f58a-11e8-9067-4f9742b02b52.png)

![Delete an employee](https://user-images.githubusercontent.com/33680160/49327317-5da22700-f58a-11e8-9785-fe4e33baa146.png)

![Employee records](https://user-images.githubusercontent.com/33680160/49326905-46137000-f583-11e8-9e32-f69853329931.png)

![Allowances](https://user-images.githubusercontent.com/33680160/49327318-5e3abd80-f58a-11e8-98a4-a15db21b2dea.png)

![Employee search](https://user-images.githubusercontent.com/33680160/49327319-5e3abd80-f58a-11e8-9ea1-eb9a15224d23.png)

![Percentage salary adjustment](https://user-images.githubusercontent.com/33680160/49327320-5e3abd80-f58a-11e8-8ea0-e964a2a30c73.png)

![Fixed salary adjustment](https://user-images.githubusercontent.com/33680160/49327497-e7eb8a80-f58c-11e8-9b93-5015a98a56b4.png)

![Deductions](https://user-images.githubusercontent.com/33680160/49327498-e8842100-f58c-11e8-9c7a-c7410e98e909.png)

</details>
