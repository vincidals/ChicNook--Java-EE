package model;

public class Validations {

    public static boolean isEmailValid(String email) {
        return email.matches("^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$");
    }

public static boolean isPasswordValid(String password) {
    return password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=]).{8,}$");
}
    
    public static boolean isDouble(String value){
        return value.matches("^\\d+(\\.\\d{2})?$");
    }
    
    public static boolean isInteger(String value){
        return value.matches("^\\d+$");
    }
    
    public static boolean isPositivenoZero(String value) {
        return value.matches("^[1-9][0-9]*$");
    }
    
    public static boolean isMobileNumberValid(String mobile) {
    return mobile.matches("^07[01245678][0-9]{7}$") && mobile.length() == 10;
    }
    
    public static boolean isVerificationCodeValid(String code) {
        return code.matches("^[0-9]{6}$");
    }
}
