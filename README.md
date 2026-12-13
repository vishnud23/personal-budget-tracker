# Personal Budget Tracker Pro

A desktop app for tracking personal income and expenses, built with **Java Swing**. Add transactions, see your balance update instantly, and export your records to CSV.

## Features

- **Add income and expenses** by category: Salary, Food, Bills, Travel, Shopping, Health, Others
- **Live total balance** shown in ₹
- **Transaction table** with delete support
- **Saved automatically**: transactions are stored in `transactions.txt` and reloaded at the next start
- **Export to CSV**: creates `BudgetReport.csv`
- **Category-wise spending** summary
- **Dark mode** toggle
- **Input validation** with clear error messages

## Tech stack

Java · Swing (GUI) · File I/O

## How to run

You need the Java JDK (version 8 or later).

```bash
javac BudgetTrackerPro.java
java BudgetTrackerPro
```

`transactions.txt` contains sample data. Delete its contents to start with an empty tracker.

## Author

**Vishnu Vardhan Darapaneni**: [GitHub](https://github.com/vishnud23) · [LinkedIn](https://www.linkedin.com/in/vishnu-darapaneni)
