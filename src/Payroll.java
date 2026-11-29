
import java.util.ArrayList;  // ArrayList = resizable list. Used for payroll history because we don't know how many records there will be
import java.util.Scanner;  // Scanner = reads what the user types in the console


public class Payroll {
    // WHY "static"?
    // All variables and methods below are static because main() is static. A static method can only
    // directly use other static members, so we don't need to create an object (new Payroll()) to use them.
    // Static members belong to the class itself, and there is only ONE shared copy of them.
    // This works well here because the whole program only manages one set of payroll data.

    // ===================== CONSTANTS =====================
    // "final" means the value can never be changed once set (constant).
    static final int MAX_EMPLOYEES = 100; // Maximum number of employees that can be registered (size of our arrays)
    static final double OVERTIME_MULTIPLIER = 1.25;   // Overtime is paid at 125% of the regular hourly rate


    // ===================== EMPLOYEE DATA (PARALLEL ARRAYS) =====================
    // These arrays are "parallel": the same index in each array belongs to the SAME employee.
    // Example: employeeIds[0], employeeNames[0], and employeeRates[0] are all Employee #1.
    static int[] employeeIds = new int[MAX_EMPLOYEES];  // Employee IDs
    static String[] employeeNames = new String[MAX_EMPLOYEES];  // Employee names
    static double[] employeeRates = new double[MAX_EMPLOYEES];  // Hourly rates in PHP
    static int employeeCount = 0; // How many employees are registered so far (also the next free index in the arrays)
    static int nextEmployeeId = 1; // The ID given to the next registered employee. It only goes up, so an ID is never reused

    // ===================== PAYROLL HISTORY (PARALLEL ARRAYLISTS) =====================
    // Same idea as the arrays above: index i in every list belongs to the SAME payroll record.
    // ArrayList is used here (instead of arrays) because it grows automatically with every new record.
    // Note: ArrayList can't store primitives (int, double), so we use wrapper classes (Integer, Double).
    static ArrayList<Integer> histRecordNumber = new ArrayList<Integer>();  // Record number (1, 2, 3, ...)
    static ArrayList<Integer> histEmployeeId = new ArrayList<Integer>();    // Which employee the record is for
    static ArrayList<String> histEmployeeName = new ArrayList<String>();    // Employee name at the time of payroll
    static ArrayList<String> histPayrollMonth = new ArrayList<String>();    // Month covered, e.g. "September 2026"
    static ArrayList<Double> histRegularHours = new ArrayList<Double>();    // Regular hours worked
    static ArrayList<Double> histOvertimeHours = new ArrayList<Double>();   // Overtime hours worked
    static ArrayList<Double> histBasicPay = new ArrayList<Double>();        // Regular hours x hourly rate
    static ArrayList<Double> histOvertimePay = new ArrayList<Double>();     // Overtime hours x rate x 1.25
    static ArrayList<Double> histGrossPay = new ArrayList<Double>();        // Basic pay + overtime pay (before deductions)
    static ArrayList<Double> histSss = new ArrayList<Double>();             // SSS deduction
    static ArrayList<Double> histPhilHealth = new ArrayList<Double>();      // PhilHealth deduction
    static ArrayList<Double> histPagIbig = new ArrayList<Double>();         // Pag-IBIG deduction
    static ArrayList<Double> histTax = new ArrayList<Double>();             // Withholding tax
    static ArrayList<Double> histTotalDeductions = new ArrayList<Double>(); // SSS + PhilHealth + Pag-IBIG + Tax
    static ArrayList<Double> histNetSalary = new ArrayList<Double>();       // Gross pay - total deductions (take-home pay)

    
    static Scanner sc = new Scanner(System.in); // One shared Scanner for the whole program (System.in = keyboard input)


    // ===================== MAIN METHOD =====================
    // The program starts here. It shows the menu again and again until the user confirms exit.
    public static void main(String[] args) {

        boolean running = true; // Controls the main loop: when it becomes false, the program ends
        ConsoleUI.printLogo(); // Show the system logo once, when the program starts

        while (running) {
            ConsoleUI.printMainMenu(); // Show the menu
            int choice = readMenuChoice(); // Get a valid number from the user

            // switch = runs the code of the case that matches the user's choice
            // "break" stops the switch so it doesn't continue into the next case
            switch (choice) {
                case 1:
                    registerEmployee();  // Add a new employee
                    break;
                case 2:
                    calculatePayroll();  // Compute payroll for one employee
                    break;
                case 3:
                    showPayrollHistory();  // Show all saved payroll records
                    break;
                case 4:
                    showRegisteredEmployeesMenu();  // Registered Employees submenu (view or remove employees)
                    break;
                case 5:
                    // Exit selected: ask for confirmation first so the user doesn't quit by accident
                    boolean exitChoice = true;  // Controls the "Do you want to exit?" confirmation loop
                    while (exitChoice) {
                        int exitOption = readExitChoice(); // 1 = Yes, 2 = No
                        if (exitOption == 1) {
                            ConsoleUI.printGoodbye();
                            running = false;    // Stops the main loop
                            exitChoice = false; // Stops this confirmation loop
                        } else {
                            exitChoice = false; // User said No, leave this loop and go back to the menu
                        }
                    }
                     
                    break;
                default:
                    // default = runs when the choice doesn't match any case above (e.g. 0, 9, -1)
                    ConsoleUI.printError("Invalid Option. Please enter a number from 1 to 5.");
                    break;
            }
        }

        sc.close(); // Close the Scanner to free up resources (done after the program loop ends)
    }

    // ===================== MENU METHODS =====================
    
    // Prints the main menu options
    static void displayMainMenu() {
        System.out.println("\n==================================================");
        System.out.println("     EMPLOYEE PAYROLL MANAGEMENT SYSTEM");
        System.out.println("==================================================");
        System.out.println("1. Register Employee");
        System.out.println("2. Calculate Payroll");
        System.out.println("3. Payroll History");
        System.out.println("4. Registered Employees");
        System.out.println("5. Exit");
        System.out.println("==================================================");
    }

    // Reads the user's menu choice. It keeps asking until the user types a whole number.
    // (It only checks that the input is a number. Whether it's 1 to 5 is checked in the switch in main.)
    static int readMenuChoice() {
        while (true) {
            ConsoleUI.printPrompt("Enter your choice: ");
            // nextLine() reads the whole line typed by the user.
            // trim() removes extra spaces at the start and end (so " 3 " becomes "3").
            String input = sc.nextLine().trim();

            // try-catch: "try" runs code that might fail, "catch" handles the error so the program doesn't crash
            try {
                return Integer.parseInt(input); // Convert the text to an int. "3" becomes 3
            } catch (NumberFormatException e) { 
                // NumberFormatException is thrown when the text can't be converted to a number (e.g. "abc", "2.5", "")
                ConsoleUI.printError("Please enter a valid number.");
            }
        }
    }

    // Asks the user to confirm exit. Returns 1 if Yes, 2 if No.
    static int readExitChoice() {
        while (true) {
            ConsoleUI.printConfirmPrompt("Do you want to exit? (Yes/No): ");
            String input = sc.nextLine().trim(); // Read the answer and remove extra spaces

            // The catch below is just a safety net for unexpected errors
            try {
                // equalsIgnoreCase compares text without caring about uppercase/lowercase ("yes", "YES", "Yes" all work)
                if (input.equalsIgnoreCase("YES")) {
                    return 1; // 1 means the user confirmed exit
                } else if (input.equalsIgnoreCase("NO")) {
                    return 2; // 2 means the user wants to stay
                } else {
                    ConsoleUI.printError("Invalid input. Please enter 'YES' or 'NO'.");
                }
            } catch (Exception e) { // Exception is the general type that catches any unexpected error
                ConsoleUI.printError("An error occurred. Please try again.");
            }
            
        }
    }
    
    // ===================== REGISTER EMPLOYEE =====================

    // Registers a new employee: asks for the name and hourly rate, then saves them in the arrays
    static void registerEmployee() {
        ConsoleUI.printSectionHeader("REGISTER EMPLOYEE");

        // Stop if the arrays are already full, because we can't store more than MAX_EMPLOYEES
        if (employeeCount >= MAX_EMPLOYEES) {
            System.out.println("Employee list is full. Cannot register more employees.");
            return; // return here exits the method early (nothing below it runs)
        }

        String name = readEmployeeName(); // Get a valid name
        double hourlyRate = selectHourlyRate(); // Let the user choose a preset rate or enter a custom one

        
        // The ID comes from nextEmployeeId (not employeeCount), so an ID is never reused after an employee is removed
        int newId = nextEmployeeId;

        // employeeCount is the next free slot in the arrays, so we save the new employee there
        employeeIds[employeeCount] = newId; 
        employeeNames[employeeCount] = name; 
        employeeRates[employeeCount] = hourlyRate; 
        employeeCount++; // Move to the next free slot (and count the new employee)
        nextEmployeeId++; // The next employee will get the next ID

        ConsoleUI.printSuccess("Employee registered successfully! Employee ID: " + newId); 
    }

    
    // Asks for the employee's name until a valid and unique one is entered
    static String readEmployeeName() {
        while (true) {
            ConsoleUI.printPrompt("Enter Employee Name: ");
            String name = sc.nextLine().trim(); // Read the name and remove extra spaces

            // Validation 1: the name must not be empty
            if (name.isEmpty()) {
                ConsoleUI.printError("Employee name cannot be empty. Please try again.");
                continue; // continue = skip the rest of this loop round and ask again from the top
            }

            // Validation 2: the name must have at least one letter (so "123" or "!!!" is rejected)
            // containsLetter returns false if no letter is found, and ! flips it to true so the error is shown
            if (!containsLetter(name)) { 
                ConsoleUI.printError("Employee name must contain at least one letter. Please try again.");
                continue;
            }

            // Validation 3: the name must not belong to an employee who is already registered
            // (not case-sensitive, and leading/trailing spaces are ignored)
            if (isDuplicateEmployeeName(name)) {
                ConsoleUI.printError("An employee named \"" + name + "\" is already registered. Please enter a different name.");
                continue;
            }

            return name; // Valid and unique name: exit the method and send the name back to registerEmployee()
        }
    }

    // Checks if an employee with the same name is already registered.
    // Returns true if the name already exists (duplicate), false if it is unique.
    // The comparison ignores uppercase/lowercase and extra spaces at the start and end.
    static boolean isDuplicateEmployeeName(String name) {
        String newName = name.trim(); // Remove extra spaces at the start and end of the new name

        // Only check up to employeeCount because the rest of the array is still empty (null)
        for (int i = 0; i < employeeCount; i++) {
            // equalsIgnoreCase compares text without caring about uppercase/lowercase
            if (employeeNames[i].trim().equalsIgnoreCase(newName)) {
                return true; // Found a match, so this name is a duplicate
            }
        }
        return false; // No match found, so the name is unique
    }
    
    // Checks if a text has at least one letter. Returns true if it has, false if it doesn't.
    // It checks the text one character at a time, from the first to the last.
    static boolean containsLetter(String text) {
        for (int i = 0; i < text.length(); i++) {
            // charAt(i) gets the character at position i (the first character is position 0).
            // Character.isLetter() returns true if that character is a letter (A-Z, a-z).
            if (Character.isLetter(text.charAt(i))) { 
                return true; // Found a letter, so we can stop checking right away
            }
        }
        return false; // The loop finished and no letter was found
    }

    
    // Asks for the hourly rate until a valid number greater than zero is entered
    static double readHourlyRate() {
        while (true) {
            ConsoleUI.printPrompt("Enter Hourly Rate (PHP): ");
            String input = sc.nextLine().trim();

            try {
                double rate = parseValidDouble(input); // Convert the text to a decimal number (may throw NumberFormatException)

                // The rate must be above zero, because an hourly rate of 0 or less makes no sense
                if (rate > 0) {
                    return rate; 
                } else {
                    ConsoleUI.printError("Hourly rate must be greater than zero. Please try again.");
                }
            } catch (NumberFormatException e) {
                // The input was not a valid number (e.g. "abc")
                ConsoleUI.printError("Please enter a valid number.");
            }
        }
    }

    // Prints the hourly rate options
    static void displayHourlyRateMenu() {
        System.out.println("\nChoose Hourly Rate:");
        System.out.println();
        System.out.println("1. PHP 60.00 per hour");
        System.out.println("2. PHP 80.00 per hour");
        System.out.println("3. PHP 100.00 per hour");
        System.out.println("4. Enter Custom Hourly Rate");
    }

    // Lets the user choose the hourly rate: one of 3 preset rates, or a custom rate.
    // The menu is shown again after every invalid choice. Returns the chosen rate.
    static double selectHourlyRate() {
        while (true) {
            ConsoleUI.printHourlyRateMenu(); // Show the options (again, after an invalid choice)
            ConsoleUI.printPrompt("Enter your choice: ");
            String input = sc.nextLine().trim(); // Read the choice and remove extra spaces

            int choice;
            try {
                choice = Integer.parseInt(input); // Convert the text to an int. "2" becomes 2
            } catch (NumberFormatException e) {
                // The input was not a whole number (e.g. "abc", "2.5", "")
                ConsoleUI.printError("Please enter a valid number.");
                continue; // Go back to the top: show the menu again
            }

            switch (choice) {
                case 1:
                    return 60.00;   // Preset rate 1
                case 2:
                    return 80.00;   // Preset rate 2
                case 3:
                    return 100.00;  // Preset rate 3
                case 4:
                    return readHourlyRate();  // Custom rate: uses the existing validation (must be a number above zero)
                default:
                    // default = runs when the choice is not 1 to 4 (e.g. 0, 5, -1)
                    ConsoleUI.printError("Invalid Option. Please enter a number from 1 to 4.");
                    break; // After the switch, the loop runs again and the menu is shown again
            }
        }
    }
    // ===================== CALCULATE PAYROLL =====================

    // Computes the payroll of one employee and saves the result to the payroll history
    static void calculatePayroll() {
        ConsoleUI.printSectionHeader("CALCULATE PAYROLL");

        // Can't compute payroll if there are no employees yet
        if (employeeCount == 0) {
            ConsoleUI.printWarning("No employees registered yet. Please register an employee first.");
            return;
        }

        showRegisteredEmployees(); // Show the employees so the user can see which ID to pick

        int targetId = readPositiveInt("Enter Employee ID: "); // The ID of the employee to process
        int index = findEmployeeIndex(targetId); // Convert the ID into its position in the arrays (-1 if not found)

        // -1 means the ID doesn't exist, so we tell the user and stop
        if (index == -1) { 
            ConsoleUI.printError("No employee found with ID " + targetId + ".");
            return;
        }

        String payrollMonth = readPayrollMonth(); // Which month this payroll is for

        // Prevent double payroll: one employee can only have one record per month
        if (isDuplicatePayroll(targetId, payrollMonth)) {
            ConsoleUI.printError("A payroll record for Employee ID " + targetId
            + " for " + payrollMonth + " already exists. Check Payroll History (option 3).");
            return;
        }

        
        ConsoleUI.printInfo("Enter your Hours Worked for " + employeeNames[index] + " (Employee ID: " + targetId + ") for " + payrollMonth + ":");
        double regularHours = readNonNegativeAmount("Enter Total Regular Hours: ");
        double overtimeHours = readNonNegativeAmount("Enter Total Overtime Hours: ");

        double hourlyRate = employeeRates[index]; // Get this employee's rate from the array

        
        // ----- Pay computation -----
        double basicPay = regularHours * hourlyRate;                             // Regular hours x rate
        double overtimePay = overtimeHours * hourlyRate * OVERTIME_MULTIPLIER;   // Overtime hours x rate x 1.25
        double grossPay = basicPay + overtimePay;                                // Total pay BEFORE deductions

        
        // ----- Deductions -----
        // readDeductions returns the 4 amounts inside an array:
        // index 0 = SSS, 1 = PhilHealth, 2 = Pag-IBIG, 3 = Withholding Tax
        double[] deductions = readDeductions(grossPay); 
        double sss = deductions[0];
        double philHealth = deductions[1];
        double pagIbig = deductions[2];
        double tax = deductions[3];
        double totalDeductions = sss + philHealth + pagIbig + tax;

        double netSalary = grossPay - totalDeductions; // Take-home pay

        
        // ----- Save to history -----
        // The new record number is the current number of records + 1
        int recordNumber = histRecordNumber.size() + 1;

        // Add every value to its own list. They must all be added in the same round
        // so that the same index in every list belongs to the same record.
        histRecordNumber.add(recordNumber);
        histEmployeeId.add(employeeIds[index]);
        histEmployeeName.add(employeeNames[index]);
        histPayrollMonth.add(payrollMonth);
        histRegularHours.add(regularHours);
        histOvertimeHours.add(overtimeHours);
        histBasicPay.add(basicPay);
        histOvertimePay.add(overtimePay);
        histGrossPay.add(grossPay);
        histSss.add(sss);
        histPhilHealth.add(philHealth);
        histPagIbig.add(pagIbig);
        histTax.add(tax);
        histTotalDeductions.add(totalDeductions);
        histNetSalary.add(netSalary);

        // Show the payroll summary (payslip) of the record we just saved
        ConsoleUI.printSuccess("Payroll calculated and saved as Record #" + recordNumber + ".");

        ConsoleUI.printPayrollSummary(recordNumber, employeeIds[index], employeeNames[index], payrollMonth,
            regularHours, overtimeHours, basicPay, overtimePay, grossPay, sss, philHealth, pagIbig, tax,
            totalDeductions, netSalary);
    }


    // Searches for an employee ID in the array (linear search).
    // Returns the index where it was found, or -1 if the ID doesn't exist.
    static int findEmployeeIndex(int employeeId) {
        int index = 0;
        int foundIndex = -1; // -1 = "not found" (a real index can never be negative)

        // Only check up to employeeCount because the rest of the array is still empty
        while (index < employeeCount) {
            if (employeeIds[index] == employeeId) {
                foundIndex = index;
                break; // Found it, no need to keep searching
            }
            index++; // Move to the next employee
        }

        return foundIndex;
    }


    // Asks for the payroll month (free text, only checks that it's not empty)
    static String readPayrollMonth() {
        while (true) {
            ConsoleUI.printPrompt("Enter Payroll Month (e.g., September 2026): ");
            String month = sc.nextLine().trim();

            if (month.isEmpty()) {
                ConsoleUI.printError("Payroll month cannot be empty. Please try again.");
                continue;
            }

            return month;
        }
    }


    // Checks if the employee already has a payroll record for that month.
    // Returns true if there is (duplicate), false if none yet.
    static boolean isDuplicatePayroll(int employeeId, String payrollMonth) {
        // Go through every saved record in the history
        for (int i = 0; i < histEmployeeId.size(); i++) {
            
            // Duplicate = same employee ID AND same month (not case-sensitive, so "march 2026" = "March 2026")
            if (histEmployeeId.get(i) == employeeId
                    && histPayrollMonth.get(i).equalsIgnoreCase(payrollMonth)) {
                return true;
            }
        }
        return false; // No match found in any record
    }



    // Asks the user to enter the 4 deductions. Returns them in an array: {SSS, PhilHealth, Pag-IBIG, Tax}.
    // If the total deductions are higher than the gross pay, it asks the user to enter them again
    // (so the net salary can never become negative).
    static double[] readDeductions(double grossPay) {
        while (true) {
            // String.format("%.2f", value) shows the number with 2 decimal places
            ConsoleUI.printInfo("Enter deduction amounts (Gross Pay: PHP "
                    + String.format("%.2f", grossPay) + "):");

            double sss = readNonNegativeAmount("  SSS Deduction: ");
            double philHealth = readNonNegativeAmount("  PhilHealth Deduction: ");
            double pagIbig = readNonNegativeAmount("  Pag-IBIG Deduction: ");
            double tax = readNonNegativeAmount("  Withholding Tax: ");

            double total = sss + philHealth + pagIbig + tax;

            // Deductions can't be more than what the employee earned
            if (total > grossPay) {
                ConsoleUI.printError("Total deductions (PHP " + String.format("%.2f", total)
                        + ") cannot exceed Gross Pay (PHP " + String.format("%.2f", grossPay)
                        + "). Please re-enter the deductions.");
                continue; // Go back to the top and ask for all 4 deductions again
            }

            // Valid: package the 4 values into one array and send them back
            return new double[] { sss, philHealth, pagIbig, tax };
        }
    }

    // ===================== INPUT VALIDATION HELPERS =====================

    // Asks for a number that is zero or higher (used for hours and deductions). Keeps asking until valid.
    // "prompt" is the message shown to the user, so this one method can be reused for many inputs.
    static double readNonNegativeAmount(String prompt) {
        while (true) {
            ConsoleUI.printPrompt(prompt);
            String input = sc.nextLine().trim();

            try {
                double value = parseValidDouble(input);

                // 0 is allowed (e.g. no overtime), but negative numbers are not
                if (value >= 0) {
                    return value;
                } else {
                    ConsoleUI.printError("Value cannot be negative. Please try again.");
                }
            } catch (NumberFormatException e) {
                ConsoleUI.printError("Please enter a valid number.");
            }
        }
    }

    
    // Converts text to a double, but rejects NaN ("Not a Number") and Infinity.
    // Double.parseDouble() actually accepts the text "NaN" and "Infinity", which would break the
    // computations, so we throw an error ourselves for those.
    static double parseValidDouble(String text) {
        double value = Double.parseDouble(text); // Throws NumberFormatException if the text isn't a number

        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new NumberFormatException("Value is not a valid finite number.");
        }

        return value;
    }

    // Asks for a whole number greater than zero (used for the Employee ID). Keeps asking until valid.
    static int readPositiveInt(String prompt) {
        while (true) {
            ConsoleUI.printPrompt(prompt);
            String input = sc.nextLine().trim();

            try {
                int value = Integer.parseInt(input); // Only whole numbers work here (no decimals)
                if (value > 0) {
                    return value;
                } else {
                    ConsoleUI.printError("Value must be greater than zero. Please try again.");
                }
            } catch (NumberFormatException e) {
                ConsoleUI.printError("Please enter a valid whole number.");
            }
        }
    }

    // ===================== DISPLAY METHODS =====================

    // Prints one payroll record (payslip). Used right after computing payroll and also in the history.
    // Formatting guide for printf:
    //   %.2f = decimal number with 2 decimal places
    //   %n   = new line
    static void printPayrollSummary(int recordNumber, int employeeId, String employeeName, String payrollMonth,
                                     double regularHours, double overtimeHours,
                                     double basicPay, double overtimePay, double grossPay,
                                     double sss, double philHealth, double pagIbig, double tax,
                                     double totalDeductions, double netSalary) {
        System.out.println("\n--- Payroll Summary (Record #" + recordNumber + ") ---");
        System.out.println("Employee ID     : " + employeeId);
        System.out.println("Employee Name   : " + employeeName);
        System.out.println("Payroll Month   : " + payrollMonth);
        System.out.printf("Regular Hours   : %.2f%n", regularHours);
        System.out.printf("Overtime Hours  : %.2f%n", overtimeHours);
        System.out.println("--------------------------------------------");
        System.out.printf("Basic Pay           : PHP %.2f%n", basicPay);
        System.out.printf("Overtime Pay        : PHP %.2f%n", overtimePay);
        System.out.printf("GROSS PAY           : PHP %.2f%n", grossPay);
        System.out.println("--------------------------------------------");
        System.out.printf("SSS Deduction       : PHP %.2f%n", sss);
        System.out.printf("PhilHealth Deduction: PHP %.2f%n", philHealth);
        System.out.printf("Pag-IBIG Deduction  : PHP %.2f%n", pagIbig);
        System.out.printf("Withholding Tax     : PHP %.2f%n", tax);
        System.out.printf("TOTAL DEDUCTIONS    : PHP %.2f%n", totalDeductions);
        System.out.println("--------------------------------------------");
        System.out.printf("NET SALARY          : PHP %.2f%n", netSalary);
    }

    
    
        // Payroll History submenu. It shows the submenu again and again until the user chooses
    // "Return to Main Menu". When this method ends, the main loop in main() shows the Main Menu again.
    static void showPayrollHistory() {
        boolean viewing = true; // Controls the submenu loop: when it becomes false, we go back to the Main Menu

        while (viewing) {
            ConsoleUI.printPayrollHistoryMenu(); // Show the submenu
            int choice = readMenuChoice(); // Get a valid number from the user (same method the main menu uses)

            // The switch checks the range 1 to 3, just like the main menu does for 1 to 5
            switch (choice) {
                case 1:
                    viewAllPayrollRecords();  // Show every saved payroll record
                    break;
                case 2:
                    searchEmployeeRecords();  // Show the records of one employee
                    break;
                case 3:
                    viewing = false;  // Stops the submenu loop, so we go back to the Main Menu
                    break;
                default:
                    // default = runs when the choice is not 1, 2, or 3 (e.g. 0, 4, -1)
                    ConsoleUI.printError("Invalid Option. Please enter a number from 1 to 3.");
                    break;
            }
        }
    }

    // Prints the Payroll History submenu options
    static void displayPayrollHistoryMenu() {
        System.out.println("\n==================================================");
        System.out.println("                 PAYROLL HISTORY");
        System.out.println("==================================================");
        System.out.println("Choose an option:");
        System.out.println();
        System.out.println("1. View All Payroll Records");
        System.out.println("2. Search Employee Records");
        System.out.println("3. Return to Main Menu");
        System.out.println("==================================================");
    }

    // Shows every saved payroll record, then the total net pay of all records
    static void viewAllPayrollRecords() {
        ConsoleUI.printSectionHeader("PAYROLL HISTORY - ALL RECORDS");

        // No records yet, so there is nothing to show
        if (histRecordNumber.size() == 0) {
            ConsoleUI.printInfo("No payroll records yet.");
            return;
        }

        double totalNetPayDisbursed = 0; // Running total of all net salaries

        // Go through every record using its index i
        for (int i = 0; i < histRecordNumber.size(); i++) {

            // Safety check: skip a record if its net salary is missing (null)
            if (histNetSalary.get(i) == null) {
                continue; // Skip this record and move to the next one
            }

            // get(i) takes the value at position i from each list, so together they form one full record
            ConsoleUI.printPayrollSummary(
                    histRecordNumber.get(i), histEmployeeId.get(i), histEmployeeName.get(i), histPayrollMonth.get(i),
                    histRegularHours.get(i), histOvertimeHours.get(i),
                    histBasicPay.get(i), histOvertimePay.get(i), histGrossPay.get(i),
                    histSss.get(i), histPhilHealth.get(i), histPagIbig.get(i), histTax.get(i),
                    histTotalDeductions.get(i), histNetSalary.get(i)
            );

            totalNetPayDisbursed += histNetSalary.get(i); // Add this record's net salary to the total
        }

        ConsoleUI.printTotalNetPay(totalNetPayDisbursed);
    }

    // Asks for an Employee ID and shows ALL payroll records saved for that ID (every month).
    // It searches the payroll history lists, not the employee arrays, so old records are included.
    static void searchEmployeeRecords() {
        ConsoleUI.printSectionHeader("SEARCH EMPLOYEE RECORDS");

        // No payroll records at all, so there is nothing to search (no need to ask for an ID)
        if (histRecordNumber.size() == 0) {
            ConsoleUI.printInfo("No payroll records yet.");
            return;
        }

        int targetId = readPositiveInt("Enter Employee ID: "); // The Employee ID to look for
        int matchCount = 0; // How many records were found for this ID

        // Check every saved record. Index i in every list belongs to the same record.
        for (int i = 0; i < histEmployeeId.size(); i++) {

            // histEmployeeId.get(i) is an Integer, but comparing it with an int (targetId) compares the values
            if (histEmployeeId.get(i) == targetId) {
                ConsoleUI.printPayrollSummary(
                        histRecordNumber.get(i), histEmployeeId.get(i), histEmployeeName.get(i), histPayrollMonth.get(i),
                        histRegularHours.get(i), histOvertimeHours.get(i),
                        histBasicPay.get(i), histOvertimePay.get(i), histGrossPay.get(i),
                        histSss.get(i), histPhilHealth.get(i), histPagIbig.get(i), histTax.get(i),
                        histTotalDeductions.get(i), histNetSalary.get(i)
                );
                matchCount++; // Count this match
            }
        }

        // No record had this Employee ID
        if (matchCount == 0) {
            ConsoleUI.printInfo("No payroll records found for Employee ID " + targetId + ".");
        }
    }
    
    // Shows the list of registered employees (ID, name, hourly rate)
    static void showRegisteredEmployees() {
        ConsoleUI.printSectionHeader("REGISTERED EMPLOYEES");

        if (employeeCount == 0) {
            ConsoleUI.printInfo("No employees registered yet.");
            return;
        }

        ConsoleUI.printEmployeeTableHeader();

        // Only loop up to employeeCount (the filled part of the arrays)
        for (int i = 0; i < employeeCount; i++) {
            ConsoleUI.printEmployeeRow(employeeIds[i], employeeNames[i], employeeRates[i]);
        }

        ConsoleUI.printEmployeeTableFooter(employeeCount);
    }

        // ===================== REGISTERED EMPLOYEES MENU AND REMOVAL =====================

    // Registered Employees submenu. It shows the submenu again and again until the user chooses
    // "Return to Main Menu". When this method ends, the main loop in main() shows the Main Menu again.
    static void showRegisteredEmployeesMenu() {
        boolean viewing = true; // Controls the submenu loop: when it becomes false, we go back to the Main Menu

        while (viewing) {
            ConsoleUI.printRegisteredEmployeesMenu(); // Show the submenu
            int choice = readMenuChoice(); // Get a valid number from the user (same method the main menu uses)

            switch (choice) {
                case 1:
                    showRegisteredEmployees();  // Show the list of employees
                    break;
                case 2:
                    removeEmployee();  // Remove one employee
                    break;
                case 3:
                    viewing = false;  // Stops the submenu loop, so we go back to the Main Menu
                    break;
                default:
                    // default = runs when the choice is not 1, 2, or 3 (e.g. 0, 4, -1)
                    ConsoleUI.printError("Invalid Option. Please enter a number from 1 to 3.");
                    break;
            }
        }
    }

    // Prints the Registered Employees submenu options
    static void displayRegisteredEmployeesMenu() {
        System.out.println("\n==================================================");
        System.out.println("               REGISTERED EMPLOYEES");
        System.out.println("==================================================");
        System.out.println("Choose an option:");
        System.out.println();
        System.out.println("1. View Registered Employees");
        System.out.println("2. Remove Employee");
        System.out.println("3. Return to Main Menu");
        System.out.println("==================================================");
    }

    // Removes one registered employee after the user confirms.
    // Only the employee arrays are changed. The payroll history lists are NOT touched,
    // so the employee's previous payroll records stay in Payroll History.
    static void removeEmployee() {
        ConsoleUI.printSectionHeader("REMOVE EMPLOYEE");

        // Nothing to remove if no employee is registered
        if (employeeCount == 0) {
            ConsoleUI.printWarning("No employees registered yet. There is nothing to remove.");
            return;
        }

        showRegisteredEmployees(); // Show the employees so the user can see which ID to pick

        int targetId = readPositiveInt("Enter Employee ID to remove: "); // The ID of the employee to remove
        int index = findEmployeeIndex(targetId); // Position of that employee in the arrays (-1 if not found)

        // -1 means the ID doesn't exist, so we tell the user and stop
        if (index == -1) {
            ConsoleUI.printError("No employee found with ID " + targetId + ".");
            return;
        }

        // Show the employee's information so the user can check it before confirming
        ConsoleUI.printEmployeeDetails("EMPLOYEE TO REMOVE", employeeIds[index], employeeNames[index], employeeRates[index]);

        int confirmOption = readRemoveConfirmation(); // 1 = Yes, 2 = No

        if (confirmOption == 1) {
            String removedName = employeeNames[index]; // Save the name first, because the arrays are changed below
            removeEmployeeAt(index);
            ConsoleUI.printSuccess("Employee " + removedName + " (ID: " + targetId + ") was removed successfully.");
            ConsoleUI.printInfo("Previous payroll records of this employee are still in Payroll History.");
        } else {
            ConsoleUI.printInfo("Removal cancelled. No employee was removed.");
        }
    }

    // Asks the user to confirm the removal. Returns 1 if Yes, 2 if No.
    // It keeps asking until the user types YES or NO (not case-sensitive).
    static int readRemoveConfirmation() {
        while (true) {
            ConsoleUI.printConfirmPrompt("Are you sure you want to remove this employee? (YES/NO): ");
            String input = sc.nextLine().trim(); // Read the answer and remove extra spaces

            if (input.equalsIgnoreCase("YES")) {
                return 1; // 1 means remove the employee
            } else if (input.equalsIgnoreCase("NO")) {
                return 2; // 2 means keep the employee
            } else {
                ConsoleUI.printError("Invalid input. Please enter 'YES' or 'NO'.");
            }
        }
    }

    // Removes the employee at the given array index.
    // Every employee after it is moved one slot to the left, in all 3 parallel arrays at the same time,
    // so the same index still belongs to the same employee. Then the last used slot is cleared.
    static void removeEmployeeAt(int index) {
        // Move each employee after "index" one slot to the left (id, name, and rate together)
        for (int i = index; i < employeeCount - 1; i++) {
            employeeIds[i] = employeeIds[i + 1];
            employeeNames[i] = employeeNames[i + 1];
            employeeRates[i] = employeeRates[i + 1];
        }

        // The last used slot now holds a leftover copy, so we clear it (null / 0 = empty slot)
        employeeIds[employeeCount - 1] = 0;
        employeeNames[employeeCount - 1] = null;
        employeeRates[employeeCount - 1] = 0;

        employeeCount--; // One less registered employee. nextEmployeeId is NOT changed, so IDs are never reused.
    }
}

// =====================================================================================
// ConsoleUI: presentation only (colors, borders, menus, messages, tables, payslip layout).
// It never reads input and never touches Payroll's arrays, lists, or Scanner.
// Payroll passes the values to show through method parameters.
// Every colored text is printed together with its own background, so it is readable
// in both dark and light terminal themes.
// =====================================================================================
class ConsoleUI {

    // ===================== SETTINGS =====================
    private static final boolean USE_COLORS = true; // Set to false if your terminal shows strange characters (like [38;2;...) instead of colors
    private static final int WIDTH = 140;            // Width of every printed panel, in characters
    private static final int LABEL_WIDTH = 16;      // Width of the label column in the information rows
    private static final String INDENT = "  ";      // Left margin of every panel

    // ===================== COLOR PALETTE (ANSI RGB) =====================
    // ESC[48;2;R;G;Bm = background color, ESC[38;2;R;G;Bm = text color, ESC[0m = reset everything
    private static final String RESET = USE_COLORS ? "\u001B[0m" : "";
    private static final String BOLD  = USE_COLORS ? "\u001B[1m" : "";

    private static final String NAVY_BG  = bg(30, 58, 95);     // Primary - Navy Blue     #1E3A5F
    private static final String STEEL_BG = bg(65, 106, 138);   // Secondary - Steel Blue  #416A8A
    private static final String GOLD_BG  = bg(214, 168, 75);   // Accent - Muted Gold     #D6A84B
    private static final String SOFT_BG  = bg(241, 244, 248);  // Background - Soft Gray  #F1F4F8
    private static final String WHITE_BG = bg(255, 255, 255);  // Surface - White         #FFFFFF
    private static final String GREEN_BG = bg(33, 122, 75);    // Success - Green         #217A4B
    private static final String RED_BG   = bg(180, 35, 24);    // Error - Red             #B42318
    private static final String AMBER_BG = bg(138, 90, 0);     // Warning - Dark Amber    #8A5A00
    private static final String BLUE_BG  = bg(36, 91, 154);    // Information - Blue      #245B9A

    private static final String NAVY_FG  = fg(30, 58, 95);     // Used on Soft Gray (menu numbers)
    private static final String GOLD_FG  = fg(214, 168, 75);   // Used ONLY on Navy
    private static final String WHITE_FG = fg(255, 255, 255);
    private static final String SLATE_FG = fg(23, 43, 58);     // Text - Dark Slate      #172B3A

    // ===================== STYLES (text color + background together) =====================
    private static final String HEADER_STYLE    = NAVY_BG + WHITE_FG + BOLD;   // Main application header
    private static final String SECTION_STYLE   = STEEL_BG + WHITE_FG + BOLD;  // Section headings, table header, closing bars
    private static final String PANEL_WHITE     = WHITE_BG + SLATE_FG;         // Information panels
    private static final String PANEL_GRAY      = SOFT_BG + SLATE_FG;          // Printed background sections
    private static final String HIGHLIGHT_STYLE = GOLD_BG + SLATE_FG + BOLD;   // GROSS PAY, TOTAL DEDUCTIONS
    private static final String TOTAL_STYLE     = NAVY_BG + GOLD_FG + BOLD;    // NET SALARY and grand totals

    // ASCII logo: the word PAYROLL, one letter per piece. Backslashes are doubled because Java needs "\\" for one "\".
    private static final String[] LOGO = {
        " ____  " + "    _    " + "__   __" + " ____  " + "  ___  " + " _     " + " _     ",
        "|  _ \\ " + "   / \\   " + "\\ \\ / /" + "|  _ \\ " + " / _ \\ " + "| |    " + "| |    ",
        "| |_) |" + "  / _ \\  " + " \\ V / " + "| |_) |" + "| | | |" + "| |    " + "| |    ",
        "|  __/ " + " / ___ \\ " + "  | |  " + "|  _ < " + "| |_| |" + "| |___ " + "| |___ ",
        "|_|    " + "/_/   \\_\\" + "  |_|  " + "|_| \\_\\" + " \\___/ " + "|_____|" + "|_____|"
    };

    private static int tableRow = 0; // Counts printed table rows, so the rows can alternate between white and gray

    // ===================== MENUS =====================

    // Logo and title, shown once when the program starts
    static void printLogo() {
        System.out.println();
        bar(NAVY_BG);
        for (int i = 0; i < LOGO.length; i++) {
            rowCentered(TOTAL_STYLE, LOGO[i]);
        }
        bar(NAVY_BG);
        rowCentered(HEADER_STYLE, "EMPLOYEE PAYROLL MANAGEMENT SYSTEM");
        bar(NAVY_BG);
        bar(GOLD_BG);
    }

    static void printMainMenu() {
        String[] options = { "Register Employee", "Calculate Payroll", "Payroll History", "Registered Employees", "Exit" };
        printMenu("EMPLOYEE PAYROLL MANAGEMENT SYSTEM", HEADER_STYLE, "Choose an option:", options);
    }

    static void printPayrollHistoryMenu() {
        String[] options = { "View All Payroll Records", "Search Employee Records", "Return to Main Menu" };
        printMenu("PAYROLL HISTORY", SECTION_STYLE, "Choose an option:", options);
    }

    static void printRegisteredEmployeesMenu() {
        String[] options = { "View Registered Employees", "Remove Employee", "Return to Main Menu" };
        printMenu("REGISTERED EMPLOYEES", SECTION_STYLE, "Choose an option:", options);
    }

    static void printHourlyRateMenu() {
        String[] options = { "PHP 60.00 per hour", "PHP 80.00 per hour", "PHP 100.00 per hour", "Enter Custom Hourly Rate" };
        printMenu("HOURLY RATE SELECTION", SECTION_STYLE, "Choose Hourly Rate:", options);
    }

    // Goodbye message shown when the user confirms exit
    static void printGoodbye() {
        System.out.println();
        rowCentered(HEADER_STYLE, "Thank you for using the Payroll System");
        bar(GOLD_BG);
        System.out.println();
    }

    // ===================== HEADINGS, MESSAGES, AND PROMPTS =====================

    // Heading of a screen, with a small gold accent on the left
    static void printSectionHeader(String title) {
        System.out.println();
        System.out.println(INDENT + GOLD_BG + "  " + SECTION_STYLE + " " + fit(title, WIDTH - 4) + " " + RESET);
    }

    static void printSuccess(String text) {
        printMessage("✓ SUCCESS", GREEN_BG, text);
    }

    static void printError(String text) {
        printMessage("✗ ERROR", RED_BG, text);
    }

    static void printWarning(String text) {
        printMessage("⚠ WARNING", AMBER_BG, text);
    }

    static void printInfo(String text) {
        printMessage("ℹ INFO", BLUE_BG, text);
    }

    // Input prompt (no new line, so the user types right after it). Colors are reset before the user types.
    static void printPrompt(String text) {
        System.out.print(INDENT + NAVY_BG + GOLD_FG + BOLD + " > " + RESET
                + PANEL_GRAY + " " + text.trim() + " " + RESET + " ");
    }

    // Confirmation prompt (amber), used for YES/NO questions
    static void printConfirmPrompt(String text) {
        System.out.println();
        System.out.print(INDENT + AMBER_BG + WHITE_FG + BOLD + " [CONFIRM] " + RESET
                + PANEL_GRAY + " " + text.trim() + " " + RESET + " ");
    }

    // ===================== EMPLOYEE DISPLAYS =====================

    // Table header. Call printEmployeeRow() for each employee, then printEmployeeTableFooter().
    static void printEmployeeTableHeader() {
        tableRow = 0;
        System.out.println();
        row(SECTION_STYLE, tableLine("ID", "EMPLOYEE NAME", "HOURLY RATE"));
    }

    // One employee row. Long names are cut with "..." so the columns stay aligned.
    static void printEmployeeRow(int id, String name, double hourlyRate) {
        String style = (tableRow % 2 == 0) ? PANEL_WHITE : PANEL_GRAY;
        row(style, tableLine(String.valueOf(id), name, amount(hourlyRate)));
        tableRow++;
    }

    static void printEmployeeTableFooter(int count) {
        closeBar("Total registered employees: " + count);
    }

    // Full details of one employee (the full name is wrapped, not cut)
    static void printEmployeeDetails(String title, int id, String name, double hourlyRate) {
        printSectionHeader(title);
        rowText(PANEL_WHITE, "Employee ID", String.valueOf(id));
        rowText(PANEL_WHITE, "Employee Name", name);
        rowText(PANEL_WHITE, "Hourly Rate", amount(hourlyRate));
        closeBar("");
    }

    // ===================== PAYROLL DISPLAYS =====================

    // Prints one payroll record (payslip) in five sections
    static void printPayrollSummary(int recordNumber, int employeeId, String employeeName, String payrollMonth,
                                    double regularHours, double overtimeHours,
                                    double basicPay, double overtimePay, double grossPay,
                                    double sss, double philHealth, double pagIbig, double tax,
                                    double totalDeductions, double netSalary) {
        System.out.println();
        rowCentered(HEADER_STYLE, "PAYROLL SUMMARY - RECORD #" + recordNumber);
        bar(GOLD_BG);

        row(SECTION_STYLE, "1. EMPLOYEE INFORMATION");
        rowText(PANEL_WHITE, "Employee ID", String.valueOf(employeeId));
        rowText(PANEL_WHITE, "Employee Name", employeeName);
        rowText(PANEL_WHITE, "Payroll Month", payrollMonth);

        row(SECTION_STYLE, "2. WORKING HOURS");
        rowPair(PANEL_GRAY, "Regular Hours", hours(regularHours));
        rowPair(PANEL_GRAY, "Overtime Hours", hours(overtimeHours));

        row(SECTION_STYLE, "3. EARNINGS");
        rowPair(PANEL_WHITE, "Basic Pay", amount(basicPay));
        rowPair(PANEL_WHITE, "Overtime Pay", amount(overtimePay));
        rowPair(HIGHLIGHT_STYLE, "GROSS PAY", amount(grossPay));

        row(SECTION_STYLE, "4. DEDUCTIONS");
        rowPair(PANEL_GRAY, "SSS Deduction", amount(sss));
        rowPair(PANEL_GRAY, "PhilHealth Deduction", amount(philHealth));
        rowPair(PANEL_GRAY, "Pag-IBIG Deduction", amount(pagIbig));
        rowPair(PANEL_GRAY, "Withholding Tax", amount(tax));
        rowPair(HIGHLIGHT_STYLE, "TOTAL DEDUCTIONS", amount(totalDeductions));

        row(SECTION_STYLE, "5. NET SALARY");
        rowPair(TOTAL_STYLE, "NET SALARY", amount(netSalary));
        closeBar("");
    }

    // Total net pay of all records (shown at the end of "View All Payroll Records")
    static void printTotalNetPay(double total) {
        System.out.println();
        bar(GOLD_BG);
        rowPair(TOTAL_STYLE, "TOTAL NET PAY DISBURSED (ALL RECORDS)", amount(total));
        bar(GOLD_BG);
    }

    // ===================== PRIVATE LAYOUT HELPERS =====================

    // Menu: header, gold bar, the options, and a closing bar
    private static void printMenu(String title, String headerStyle, String subtitle, String[] options) {
        System.out.println();
        rowCentered(headerStyle, title);
        bar(GOLD_BG);
        row(PANEL_GRAY, subtitle);
        row(PANEL_GRAY, "");
        for (int i = 0; i < options.length; i++) {
            menuRow(i + 1, options[i]);
        }
        row(PANEL_GRAY, "");
        closeBar("");
    }

    // One menu option: bold navy number, then the text
    private static void menuRow(int number, String text) {
        String num = number + ".";
        System.out.println(INDENT + PANEL_GRAY + "  " + NAVY_FG + BOLD + num + RESET
                + PANEL_GRAY + " " + fit(text, WIDTH - 3 - num.length()) + RESET);
    }

    // Badge ([SUCCESS], [ERROR], ...) followed by the message. Long messages are wrapped.
    private static void printMessage(String label, String badgeBg, String text) {
        ArrayList<String> lines = wrap(text, WIDTH - 13);
        System.out.println();
        for (int i = 0; i < lines.size(); i++) {
            String badge;
            if (i == 0) {
                badge = badgeBg + WHITE_FG + BOLD + " " + fit(label, 9) + " " + RESET;
            } else {
                badge = PANEL_GRAY + spaces(11) + RESET; // Continuation lines: empty space under the badge
            }
            System.out.println(INDENT + badge + PANEL_GRAY + " " + fit(lines.get(i), WIDTH - 13) + " " + RESET);
        }
    }

    // Full-width row. The style covers only these WIDTH characters and is reset before the new line.
    private static void row(String style, String text) {
        System.out.println(INDENT + style + " " + pad(text, WIDTH - 2) + " " + RESET);
    }

    private static void rowCentered(String style, String text) {
        int space = WIDTH - 2 - text.length();
        int left = Math.max(0, space / 2);
        int right = Math.max(0, space - left);
        System.out.println(INDENT + style + " " + spaces(left) + text + spaces(right) + " " + RESET);
    }

    // Label on the left, value aligned to the right edge. The value is never cut.
    private static void rowPair(String style, String label, String value) {
        int labelWidth = Math.max(4, WIDTH - 3 - value.length());
        System.out.println(INDENT + style + " " + fit(label, labelWidth) + " " + value + " " + RESET);
    }

    // Label column + value column. A long value continues on the next rows (nothing is cut).
    private static void rowText(String style, String label, String value) {
        int valueWidth = WIDTH - 2 - LABEL_WIDTH;
        ArrayList<String> lines = wrap(value, valueWidth);
        for (int i = 0; i < lines.size(); i++) {
            String shownLabel = (i == 0) ? label : "";
            System.out.println(INDENT + style + " " + fit(shownLabel, LABEL_WIDTH) + pad(lines.get(i), valueWidth) + " " + RESET);
        }
    }

    // Solid colored bar (used as borders and accents)
    private static void bar(String style) {
        System.out.println(INDENT + style + spaces(WIDTH) + RESET);
    }

    // Steel blue closing bar, with optional text
    private static void closeBar(String text) {
        System.out.println(INDENT + SECTION_STYLE + " " + pad(text, WIDTH - 2) + " " + RESET);
    }

    // Employee table line: ID (6) + Name (30) + Rate (22, right aligned) = WIDTH - 2 characters
    private static String tableLine(String id, String name, String rate) {
        return fit(id, 6) + fit(name, 30) + spaces(22 - rate.length()) + rate;
    }

    // ---------- text helpers ----------

    private static String amount(double value) {
        return "PHP " + String.format("%.2f", value);
    }

    private static String hours(double value) {
        return String.format("%.2f", value);
    }

    private static String spaces(int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(' ');
        }
        return sb.toString();
    }

    // Adds spaces at the end until the text is "width" characters long (never cuts)
    private static String pad(String text, int width) {
        return text + spaces(width - text.length());
    }

    // Cuts a long text and ends it with "..."
    private static String cut(String text, int max) {
        if (text.length() <= max) {
            return text;
        }
        if (max <= 3) {
            return text.substring(0, max);
        }
        return text.substring(0, max - 3) + "...";
    }

    // Cut if too long, pad if too short: always exactly "width" characters
    private static String fit(String text, int width) {
        return pad(cut(text, width), width);
    }

    // Splits a text into lines of at most "width" characters, breaking at spaces when possible
    private static ArrayList<String> wrap(String text, int width) {
        ArrayList<String> lines = new ArrayList<String>();
        String rest = text.trim();
        while (rest.length() > width) {
            int cutAt = rest.lastIndexOf(' ', width); // Last space at or before the limit
            if (cutAt <= 0) {
                cutAt = width; // No space found: break inside the word
            }
            lines.add(rest.substring(0, cutAt));
            rest = rest.substring(cutAt).trim();
        }
        lines.add(rest); // The last (or only) line
        return lines;
    }

    // ---------- color helpers ----------

    private static String bg(int r, int g, int b) {
        return USE_COLORS ? "\u001B[48;2;" + r + ";" + g + ";" + b + "m" : "";
    }

    private static String fg(int r, int g, int b) {
        return USE_COLORS ? "\u001B[38;2;" + r + ";" + g + ";" + b + "m" : "";
    }
}