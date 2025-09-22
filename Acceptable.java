package lab1;

/**
 *
 * @author Trong_DEV;
 */
public interface Acceptable {

    // Các biểu thức chính quy (regex) để kiểm tra dữ liệu
    String STUDENT_ID = "^(SE|HE|DE|QE|CE)\\d{6}$";
    String CAMPUS_ID = "^(SE|HE|DE|QE|CE)";
    String NAME_VALID = "^[a-zA-Z\\s]{2,20}$";
    String DOUBLE_VALID = "^[+-]?\\d*\\.?\\d+$";
    String INTEGER_VALID = "^\\d+$";
    String PHONE_VALID = "^\\d{10}$";
    String VIETTEL_VALID = "^(086|096|097|098|032|033|034|035|036|037|038|039)\\d{7}$";
    String VINAPHONE_VALID = "^(088|091|094|083|084|085|081|082)\\d{7}$";
    String MOBIFONE_VALID = "^(089|090|093|070|079|077|076|078)\\d{7}$";
    String VIETNAMOBILE_VALID = "^(092|056|058)\\d{7}$";
    String GMOBILE_VALID = "^(099|059)\\d{7}$";
    String ITELECOM_VALID = "^087\\d{7}$";
    String EMAIL_VALID = "^[\\w.-]+@gmail\\.[a-zA-Z]{2,6}$";

    static boolean isValid(String data, String pattern) {
        if (data == null) {
            return false;
        }
        return data.matches(pattern);
    }
}
