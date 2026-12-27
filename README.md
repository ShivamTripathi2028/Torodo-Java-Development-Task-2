# Task 2: Milk Slip Pricing Engine

## Certificate submission (START-HERE requirements)

This small Java program reads `data/golden_cases.csv` line by line. It processes only rows whose `expected_status` is `ACCEPTED`, rounds litres to one decimal place, multiplies by `expected_rate`, and rounds the result to two decimal places using `HALF_UP`. It compares each calculated amount with `expected_amount` and prints `OK` or `WRONG`. It also prints every non-accepted row with its status and `why` text, followed by the total amount.

## Requirements
- JDK 17 or newer
- No external libraries required

## How to start the program

From the repository root:

```bash
javac -d out src/main/java/MilkSlipCertificateTask.java
java -cp out MilkSlipCertificateTask data/golden_cases.csv
```

## Why BigDecimal, not double?

`BigDecimal` represents decimal values precisely for financial calculations. `double` stores binary floating-point values and can introduce small rounding errors. The program therefore uses `BigDecimal` and `RoundingMode.HALF_UP` for the specified calculations.

## Expected check

The supplied file contains 20 accepted rows. Every comparison should show `OK`. The total should be **Rs. 4448.85**.
