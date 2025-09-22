package lab1;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Scanner;

/**
 *
 * @author Trong_DEV;
 */
public class RegisterManagement {

    private final Scanner sc = new Scanner(System.in);

// File paths
    private final String REGISTER_FILE = "src/Students.txt";          // giữ nguyên tên file nếu không muốn đổi
    private final String REGISTER_ID_FILE = "src/StudentIDs.txt";     // giữ nguyên nếu đã dùng
    private final String MOUNTAIN_ID_FILE = "src/Mountain.txt";

// Danh sách chính + vùng tạm
    private final List<Register> registerList;
    private final List<Register> pendingAdditions = new ArrayList<>();
    private final Map<String, Register> pendingUpdates = new HashMap<>();
    private final Set<String> pendingDeletions = new HashSet<>();
    private final Set<String> idSet = new HashSet<>();

// Tìm kiếm / thống kê
    private final List<Register> searchRegister = new LinkedList<>();
    private final Map<Integer, List<Register>> mountainStatistic = new HashMap<>();

    public RegisterManagement() {
        registerList = loadRegisters(REGISTER_FILE);
        for (Register r : registerList) {
            idSet.add(r.getRegisterID().toUpperCase());
        }
    }

    public boolean hasUnsavedChanges() {
        return !pendingAdditions.isEmpty()
                || !pendingUpdates.isEmpty()
                || !pendingDeletions.isEmpty();
    }

// 1. Thêm mới
    void addRegister() {
        boolean haveDiscountPrice = false;

        String id;
        while (true) {
            String id1 = enterRegisterID();
            if (checkRegisterId(id1)) {
                id = id1;
                break;
            }
        }

        String name;
        while (true) {
            String name1 = enterRegisterName();
            if (checkRegisterName(name1)) {
                name = name1;
                break;
            }
        }

        String phoneNumber;
        while (true) {
            String phoneNumber1 = enterPhoneNumber();
            if (checkIsPhoneValid(phoneNumber1)) {
                if (checkIsVinaOrViettelPhoneNumber(phoneNumber1)) {
                    haveDiscountPrice = true;
                }
                phoneNumber = phoneNumber1;
                break;
            }
        }

        String email;
        while (true) {
            String email1 = enterEmail();
            if (checkIsEmailValid(email1)) {
                email = email1;
                break;
            }
        }

        double tuitionFee = 6000000;
        if (haveDiscountPrice) {
            tuitionFee = tuitionFee * 65 / 100;
        }

        String mountainCode;
        while (true) {
            String mc = enterMountainCode();
            if (checkMountainCodeIsValid(mc)) {
                mountainCode = mc;
                break;
            }
        }

        Register reg = new Register(id, name, phoneNumber, email, tuitionFee, mountainCode);

        pendingAdditions.add(reg);
        idSet.add(id.toUpperCase());

        System.out.println("Register added (pending, not saved to file).");
    }

// 2. Cập nhật
    public void updateRegisterInfo() {
        String id = enterRegisterID().toUpperCase();

        Register current = findEffectiveRegister(id);
        if (current == null) {
            System.out.println("Register with ID " + id + " not found (or deleted).");
            return;
        }

        boolean isNew = isPendingAddition(id);
        Register workingCopy = isNew ? current : cloneRegister(current);

        while (true) {
            System.out.print("Enter new name (current: " + workingCopy.getName() + "): ");
            String newName = sc.nextLine();
            if (checkRegisterName(newName)) {
                workingCopy.setName(newName);
                break;
            }
        }

        while (true) {
            System.out.print("Enter new phone number (current: " + workingCopy.getPhoneNumber() + "): ");
            String newPhone = sc.nextLine();
            if (checkIsPhoneValid(newPhone)) {
                workingCopy.setPhoneNumber(newPhone);
                break;
            }
        }

        while (true) {
            System.out.print("Enter new email (current: " + workingCopy.getEmail() + "): ");
            String newEmail = sc.nextLine();
            if (checkIsEmailValid(newEmail)) {
                workingCopy.setEmail(newEmail);
                break;
            }
        }

        while (true) {
            System.out.print("Enter new mountain code (current: " + workingCopy.getMountainCode() + "): ");
            String newMountainCode = enterMountainCode();
            if (checkMountainCodeIsValid(newMountainCode)) {
                workingCopy.setMountainCode(newMountainCode);
                break;
            }
        }

        if (!isNew) {
            pendingUpdates.put(id, workingCopy);
        }
        System.out.println("Register updated (pending, not saved).");
    }

// 3. In danh sách
    public void printRegisterList() {
        List<Register> effective = getEffectiveRegisters();
        if (effective.isEmpty()) {
            System.out.println("No registers.");
            return;
        }
        System.out.println("---- CURRENT LIST (INCLUDING UNSAVED) ----");
        for (Register r : effective) {
            String id = r.getRegisterID().toUpperCase();
            if (pendingDeletions.contains(id)) {
                continue;
            }
            String flag = "";
            if (isPendingAddition(id)) {
                flag = " [NEW]";
            } else if (pendingUpdates.containsKey(id)) {
                flag = " [UPDATED]";
            }
            System.out.println(r + flag);
        }
    }

// 4. Xóa
    public void deleteRegister() {
        System.out.print("Enter Register id to delete: ");
        String id = sc.nextLine().toUpperCase();

        Register current = findEffectiveRegister(id);
        if (current == null) {
            System.out.println("Register with ID " + id + " not found.");
            return;
        }

        if (isPendingAddition(id)) {
            pendingAdditions.removeIf(r -> r.getRegisterID().equalsIgnoreCase(id));
        } else {
            pendingUpdates.remove(id);
            pendingDeletions.add(id);
        }
        idSet.remove(id);
        System.out.println("Register deleted (pending, not saved).");
    }

// 5. Tìm theo tên
    public void searchRegisterByName() {
        clearSearchRegisterList();
        String name = enterRegisterName();
        boolean found = false;

        if (checkSearchNameInFile(name)) {
            System.out.println("Register in file:");
            for (Register r : searchRegister) {
                System.out.println(r);
            }
            clearSearchRegisterList();
            found = true;
        }

        if (checkSearchNameInPendingAdditionList(name)) {
            System.out.println("Register pending add:");
            for (Register r : searchRegister) {
                System.out.println(r);
            }
            clearSearchRegisterList();
            found = true;
        }

        if (checkSearchNameInPendingUpdateList(name)) {
            System.out.println("Register pending update:");
            for (Register r : searchRegister) {
                System.out.println(r);
            }
            clearSearchRegisterList();
            found = true;
        }

        if (!found) {
            System.out.println("No register in the list has name " + name);
        }
    }

// 6. Tìm theo Campus ID
    public void searchRegisterByCampusId() {
        clearSearchRegisterList();
        String campusID;
        while (true) {
            String s = enterCampusId();
            if (checkCampusId(s)) {
                campusID = s;
                break;
            }
        }
        boolean found = false;

        if (checkSearchCampusIdInFile(campusID)) {
            System.out.println("Register in file:");
            for (Register r : searchRegister) {
                System.out.println(r);
            }
            clearSearchRegisterList();
            found = true;
        }

        if (checkSearchCampusInPendingAdditionList(campusID)) {
            System.out.println("Register pending add:");
            for (Register r : searchRegister) {
                System.out.println(r);
            }
            clearSearchRegisterList();
            found = true;
        }

        if (checkSearchCampusInPendingUpdateList(campusID)) {
            System.out.println("Register pending update:");
            for (Register r : searchRegister) {
                System.out.println(r);
            }
            clearSearchRegisterList();
            found = true;
        }

        if (!found) {
            System.out.println("No register found in Campus id: " + campusID);
        }
    }

// 7. Thống kê theo mã núi
    public void statisticsRegisterByMtCode() {
        mountainStatistic.clear();
        if (hasUnsavedChanges()) {
            System.out.print("Program can not statistic if you do not save. Do you want to save now? (Y=Save / N=Discard / C=Cancel): ");
            String ans = sc.nextLine().trim().toUpperCase();
            if ("Y".equals(ans)) {
                saveAllRegisters();
                printGroups();
            } else if ("N".equals(ans)) {
                System.out.println("Can not statistic because you have not save yet!");
            } else {
                System.out.println("Canceled.");
            }
        } else {
            if (checkSearchMountainIdInFile()) {
                printGroups();
            } else {
                System.out.println("No register match Mountain id so can't statistic");
            }
        }
    }

// 8. Lưu
    public void saveAllRegisters() {
        if (!pendingDeletions.isEmpty()) {
            registerList.removeIf(r -> pendingDeletions.contains(r.getRegisterID().toUpperCase()));
        }

        if (!pendingUpdates.isEmpty()) {
            for (Map.Entry<String, Register> e : pendingUpdates.entrySet()) {
                String id = e.getKey();
                Register updated = e.getValue();
                for (int i = 0; i < registerList.size(); i++) {
                    if (registerList.get(i).getRegisterID().equalsIgnoreCase(id)) {
                        registerList.set(i, updated);
                        break;
                    }
                }
            }
        }

        if (!pendingAdditions.isEmpty()) {
            registerList.addAll(pendingAdditions);
        }

        saveRegisters(REGISTER_FILE, registerList);

        try ( PrintWriter writer = new PrintWriter(REGISTER_ID_FILE, "UTF-8")) {
            for (Register r : registerList) {
                writer.println(r.getRegisterID());
            }
        } catch (Exception e) {
            System.out.println("Error saving register IDs: " + e.getMessage());
        }

        pendingAdditions.clear();
        pendingUpdates.clear();
        pendingDeletions.clear();

        idSet.clear();
        for (Register r : registerList) {
            idSet.add(r.getRegisterID().toUpperCase());
        }

        System.out.println("All pending changes saved.");
    }

// ================== TÌM KIẾM ==================
    private boolean checkSearchNameInFile(String name) {
        for (Register r : registerList) {
            if (r.getName().toLowerCase().contains(name.toLowerCase())) {
                searchRegister.add(r);
            }
        }
        return !searchRegister.isEmpty();
    }

    private void clearSearchRegisterList() {
        searchRegister.clear();
    }

    private boolean checkSearchNameInPendingAdditionList(String name) {
        for (Register r : pendingAdditions) {
            if (r.getName().toLowerCase().contains(name.toLowerCase())) {
                searchRegister.add(r);
            }
        }
        return !searchRegister.isEmpty();
    }

    private boolean checkSearchNameInPendingUpdateList(String name) {
        for (String id : pendingUpdates.keySet()) {
            if (pendingUpdates.get(id).getName().toLowerCase().contains(name.toLowerCase())) {
                searchRegister.add(pendingUpdates.get(id));
            }
        }
        return !searchRegister.isEmpty();
    }

    private boolean checkSearchCampusIdInFile(String campusId) {
        for (Register r : registerList) {
            if (r.getRegisterID().toLowerCase().contains(campusId.toLowerCase())) {
                searchRegister.add(r);
            }
        }
        return !searchRegister.isEmpty();
    }

    private boolean checkSearchCampusInPendingAdditionList(String campusId) {
        for (Register r : pendingAdditions) {
            if (r.getRegisterID().toLowerCase().contains(campusId.toLowerCase())) {
                searchRegister.add(r);
            }
        }
        return !searchRegister.isEmpty();
    }

    private boolean checkSearchCampusInPendingUpdateList(String campusId) {
        for (String id : pendingUpdates.keySet()) {
            if (pendingUpdates.get(id).getRegisterID().toLowerCase().contains(campusId.toLowerCase())) {
                searchRegister.add(pendingUpdates.get(id));
            }
        }
        return !searchRegister.isEmpty();
    }

    private boolean checkSearchMountainIdInFile() {
        for (Register r : registerList) {
            int code;
            try {
                // Mountain code hiện đang lưu nguyên dòng "Mountain xx: ..." nên
                // nếu muốn nhóm theo số có thể cần tách. Ở đây cố gắng parse số đầu tiên tìm thấy.
                String raw = r.getMountainCode();
                String digits = raw.replaceAll("\\D+", " ").trim().split("\\s+")[0];
                code = Integer.parseInt(digits);
            } catch (Exception e) {
                continue;
            }
            mountainStatistic.computeIfAbsent(code, k -> new ArrayList<>()).add(r);
        }
        return !mountainStatistic.isEmpty();
    }

    private void printGroups() {
        for (int i = 1; i <= 13; i++) {
            List<Register> group = mountainStatistic.get(i);
            if (group != null) {
                System.out.println("Group " + i + ":");
                for (Register r : group) {
                    System.out.println(r);
                }
            }
        }
    }

// ================== DANH SÁCH HIỆU LỰC ==================
    private List<Register> getEffectiveRegisters() {
        List<Register> result = new ArrayList<>();
        for (Register r : registerList) {
            String id = r.getRegisterID().toUpperCase();
            if (pendingDeletions.contains(id)) {
                continue;
            }
            if (pendingUpdates.containsKey(id)) {
                result.add(pendingUpdates.get(id));
            } else {
                result.add(r);
            }
        }
        result.addAll(pendingAdditions);
        return result;
    }

    private Register findEffectiveRegister(String id) {
        if (pendingDeletions.contains(id)) {
            return null;
        }
        for (Register r : pendingAdditions) {
            if (r.getRegisterID().equalsIgnoreCase(id)) {
                return r;
            }
        }
        for (Register r : registerList) {
            if (r.getRegisterID().equalsIgnoreCase(id)) {
                if (pendingUpdates.containsKey(id)) {
                    return pendingUpdates.get(id);
                }
                return r;
            }
        }
        return null;
    }

    private boolean isPendingAddition(String id) {
        for (Register r : pendingAdditions) {
            if (r.getRegisterID().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    private Register cloneRegister(Register r) {
        return new Register(
                r.getRegisterID(),
                r.getName(),
                r.getPhoneNumber(),
                r.getEmail(),
                r.getTuitionFee(),
                r.getMountainCode()
        );
    }

// ================== NHẬP LIỆU ==================
    private String enterRegisterID() {
        System.out.print("Enter Register id:");
        return sc.nextLine().toUpperCase();
    }

    private String enterCampusId() {
        System.out.print("Enter Campus id: ");
        return sc.nextLine().toUpperCase();
    }

    private String enterRegisterName() {
        System.out.print("Enter name: ");
        return sc.nextLine();
    }

    private String enterPhoneNumber() {
        System.out.print("Enter phone number: ");
        return sc.nextLine();
    }

    private String enterEmail() {
        System.out.print("Enter email: ");
        return sc.nextLine();
    }

    private String enterMountainCode() {
        getMountainInfo();
        System.out.print("Enter your choice (1-13): ");
        int choice;
        try {
            choice = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number between 1 and 13.");
            return null;
        }
        return checkMountainInfo(choice);
    }

// ================== VALIDATION ==================
    private boolean checkRegisterId(String id) {
        if (!Acceptable.isValid(id, Acceptable.STUDENT_ID)) {
            System.out.println("Invalid ID format. Please enter again.");
            return false;
        }
        if (idSet.contains(id.toUpperCase())) {
            System.out.println("This Register ID already exists (including unsaved ones).");
            return false;
        }
        return true;
    }

    private boolean checkCampusId(String id) {
        if (!Acceptable.isValid(id, Acceptable.CAMPUS_ID)) {
            System.out.println("Invalid ID format. Please enter again.");
            return false;
        }
        return true;
    }

    private boolean checkRegisterName(String name) {
        if (!Acceptable.isValid(name, Acceptable.NAME_VALID)) {
            System.out.println("Invalid name format. Name must be 2-20 characters. Please enter again.");
            return false;
        }
        return true;
    }

    private boolean checkIsPhoneValid(String phoneNumber) {
        if (!Acceptable.isValid(phoneNumber, Acceptable.PHONE_VALID)) {
            System.out.println("Invalid phone number. Please enter 10 digits only.");
            return false;
        } else if (!Acceptable.isValid(phoneNumber, Acceptable.VIETTEL_VALID)
                && !Acceptable.isValid(phoneNumber, Acceptable.VINAPHONE_VALID)
                && !Acceptable.isValid(phoneNumber, Acceptable.MOBIFONE_VALID)
                && !Acceptable.isValid(phoneNumber, Acceptable.VIETNAMOBILE_VALID)
                && !Acceptable.isValid(phoneNumber, Acceptable.GMOBILE_VALID)
                && !Acceptable.isValid(phoneNumber, Acceptable.ITELECOM_VALID)) {
            System.out.println("Invalid phone number. Must belong to a VN carrier.");
            return false;
        }
        return true;
    }

    private boolean checkIsVinaOrViettelPhoneNumber(String phoneNumber) {
        return Acceptable.isValid(phoneNumber, Acceptable.VINAPHONE_VALID)
                || Acceptable.isValid(phoneNumber, Acceptable.VIETTEL_VALID);
    }

    private boolean checkIsEmailValid(String email) {
        if (!Acceptable.isValid(email, Acceptable.EMAIL_VALID)) {
            System.out.println("Invalid email format.");
            return false;
        }
        return true;
    }

    private boolean checkMountainCodeIsValid(String mountainCode) {
        return mountainCode != null && !mountainCode.isEmpty();
    }

// ================== FILE / MOUNTAIN ==================
    private List<Register> loadRegisters(String filename) {
        List<Register> list = new ArrayList<>();
        File file = new File(filename);
        if (!file.exists()) {
            return list;
        }
        try ( BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                Register r = Register.fromString(line.trim());
                if (r != null) {
                    list.add(r);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
        return list;
    }

    private void saveRegisters(String filename, List<Register> list) {
        try ( PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(filename, false), StandardCharsets.UTF_8))) {
            for (Register r : list) {
                writer.println(r.toString());
            }
            System.out.println("Registers saved successfully.");
        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
        }
    }

    public void checkAndCreateMountainFile() {
        File file = new File(MOUNTAIN_ID_FILE);
        if (!file.exists()) {
            try ( BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                bw.write("Mountain 01: Ham Rong, Lao Cai.\n");
                bw.write("Mountain 02: Doi Bo, Lao Cai.\n");
                bw.write("Mountain 03: Pha Luong, Son La.\n");
                bw.write("Mountain 04: Hon Vuon, Hue.\n");
                bw.write("Mountain 05: Da Do, Ninh Thuan.\n");
                bw.write("Mountain 06: Da Bia, Phu Yen.\n");
                bw.write("Mountain 07: Chu Hreng, Kon Tum.\n");
                bw.write("Mountain 08: Lang Biang, Lam Dong.\n");
                bw.write("Mountain 09: Ta Nang, Lam Dong.\n");
                bw.write("Mountain 10: Cam, An Giang.\n");
                bw.write("Mountain 11: Thi Vai, Vung Tau.\n");
                bw.write("Mountain 12: Dinh, Vung Tau.\n");
                bw.write("Mountain 13: Co Tien, Khanh Hoa.\n");
                System.out.println("Mountain file created successfully.");
            } catch (IOException e) {
                System.out.println("Error creating mountain file: " + e.getMessage());
            }
        }
    }

    private void getMountainInfo() {
        try {
            List<String> lines = Files.readAllLines(Paths.get(MOUNTAIN_ID_FILE));
            for (String line : lines) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private String checkMountainInfo(int choice) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(MOUNTAIN_ID_FILE));
            if (choice > 0 && choice <= lines.size()) {
                return lines.get(choice - 1);
            } else {
                return null;
            }
        } catch (IOException e) {
            return "Error reading mountain file: " + e.getMessage();
        }
    }

}
