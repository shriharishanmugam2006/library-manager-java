# Library manager

Console library manager that loads books from CSV, lends and returns them with due dates, and saves the changes.

## Requirements
Java 17 or newer. No libraries needed.

## Build and run
```
javac -d out src/edvyro/library/*.java
java -cp out edvyro.library.SelfCheck
java -cp out edvyro.library.Main data/library-records-sample.csv
```

## Sample output (part of a test run)
```
Not done: Member ID must look like M014.
Due back on 2027-01-12
```

## Design
- Book: one book record. Status: available or borrowed.
- CsvStore: loads and saves the CSV file.
- Library: borrow, return, search and overdue rules.
- LibraryApp: menu. Main: starts the program.
- Bad rows are skipped with a warning; broken rules show a message.

## What I would add next
- Add and remove books from the menu.
