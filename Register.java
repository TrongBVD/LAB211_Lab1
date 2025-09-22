package lab1;

/**
 *
 * @author Trong_DEV;
 */
public class Register {

    String registerID;
    String name;
    String phoneNumber;
    String email;
    double tuitionFee;
    String mountainCode;

    public Register(String registerID, String name, String phoneNumber, String email, double tuitionFee, String mountainCode) {
        this.registerID = registerID;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.tuitionFee = tuitionFee;
        this.mountainCode = mountainCode;
    }

    public String getRegisterID() {
        return registerID;
    }

    public void setRegisterID(String registerID) {
        this.registerID = registerID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getTuitionFee() {
        return tuitionFee;
    }

    public void setTuitionFee(double tuitionFee) {
        this.tuitionFee = tuitionFee;
    }

    public String getMountainCode() {
        return mountainCode;
    }

    public void setMountainCode(String mountainCode) {
        this.mountainCode = mountainCode;
    }

    @Override
    public String toString() {
        return registerID + "|" + name + "|" + phoneNumber + "|" + email + "|" + tuitionFee + "|" + mountainCode;
    }

// Parse từ dòng trong file
    public static Register fromString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 6) {
            return null;
        }
        try {
            String id = parts[0];
            String name = parts[1];
            String phone = parts[2];
            String email = parts[3];
            double fee = Double.parseDouble(parts[4]);
            String mountain = parts[5];
            return new Register(id, name, phone, email, fee, mountain);
        } catch (NumberFormatException e) {
            System.out.println("Error parsing register data: " + e.getMessage());
            return null;
        }
    }

}
