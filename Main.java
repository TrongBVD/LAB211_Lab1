package lab1;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 *
 * @author Trong_DEV;
 */
public class Main {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        RegisterManagement manage = new RegisterManagement();
        // Kiểm tra / tạo file Mountain (đưa vào đây thay vì static trước kia)
        manage.checkAndCreateMountainFile();

        boolean exit = false;
        while (!exit) {
            showMenu();
            int choice = 0;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
                continue;
            }
            switch (choice) {
                case 1:
                    manage.addRegister();
                    break;
                case 2:
                    manage.updateRegisterInfo();
                    break;
                case 3:
                    manage.printRegisterList();
                    break;
                case 4:
                    manage.deleteRegister();
                    break;
                case 5:
                    manage.searchRegisterByName();
                    break;
                case 6:
                    manage.searchRegisterByCampusId();
                    break;
                case 8:
                    manage.saveAllRegisters();
                case 9: {
                    if (manage.hasUnsavedChanges()) {
                        System.out.print("You have unsaved changes. Save before exit? (Y=Save / N=Discard / C=Cancel): ");
                        String ans = sc.nextLine().trim().toUpperCase();
                        if ("Y".equals(ans)) {
                            manage.saveAllRegisters();
                            System.out.println("Exiting program. Goodbye!");
                            exit = true;
                        } else if ("N".equals(ans)) {
                            System.out.println("Exiting without saving. Goodbye!");
                            exit = true;
                        } else {
                            System.out.println("Canceled exit.");
                        }
                    } else {
                        System.out.println("Exiting program. Goodbye!");
                        exit = true;
                    }
                }
                default: {
                    if (choice < 1 || choice > 9) {
                        System.out.println("Invalid option! Please choose again.");
                    }
                }
            }
        }
    }

    static void showMenu() {
        System.out.println("1. Add registration information");
        System.out.println("2. Update Student infomation");
        System.out.println("3. Display registered list");
        System.out.println("4. Delete registration information");
        System.out.println("5. Search participants by Name");
        System.out.println("6. Filter data by Campus");
        System.out.println("7. Statistics of registration number by Location");
        System.out.println("8. Save data to registration file");
        System.out.println("9. Exit the program");
        System.out.print("Enter your choice: ");
    }

}
