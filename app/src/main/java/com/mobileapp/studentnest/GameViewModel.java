package com.mobileapp.studentnest;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.lifecycle.AndroidViewModel;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Executors;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class GameViewModel extends AndroidViewModel {
    private int userID;
    private String email;
    private String password;
    private String salt;
    private String studentName;
    private String school;
    private String mailingAddress;
    private String phoneNumber;
    private UserDao userDao;
    private int loanViewing = 0; // For displaying info for a loan

    private LoanDao loanDao;
    private int loanID;
    private String loanName;
    private double interestRate;
    private int timeInput;
    private double loanAmount;
    private int paymentDate;
    private boolean isPaymentDateConfirmed;
    private double percentagePaid;

    // Hash map for the loans data
    ArrayList<HashMap<Object, Object>> loansList = new ArrayList<>();

    // Getter and setter functions

    public int getUserID() {
        return userID;
    }

    public void setLoanID(int loanID) {
        this.loanID = loanID;
    }

    public int getLoanID() {
        return loanID;
    }

    public void setLoanName(String loanName) {
        this.loanName = loanName;
    }

    public String getLoanName() {
        return loanName;
    }

    public void setInterestRate(double interestRate) {
        this.interestRate = interestRate;
    }

    public double getInterestRate() {
        return interestRate;
    }

    public void setTimeInput(int timeInput) {
        this.timeInput = timeInput;
    }

    public int getTimeInput() {
        return timeInput;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String em) {
        email = em;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String pw) {
        password = pw;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String slt) {
        salt = slt;
    }

    public String getStudentName() {return studentName;}

    public void setStudentName(String name) {
        studentName = name;
    }

    public String getSchool() {return school;}

    public void setSchool(String name) {
        school = name;
    }

    public String getMailingAddress() {return mailingAddress;}

    public void setMailingAddress(String address) {
        mailingAddress = address;
    }

    public String getPhoneNumber() {return phoneNumber;}

    public void setPhoneNumber(String phoneNum) {phoneNumber = phoneNum;}

    // Database functions

    public GameViewModel(Application application) {
        super(application);
        UserDatabase db = UserDatabase.getInstance(application);
        userDao = db.userDao();
        loanDao = db.loanDao();
    }

    public void insertUser(UserEntity user) {
        Executors.newSingleThreadExecutor().execute(() -> {
            userDao.insertUser(user);
        });
    }

    public void getUser(String email, GetUserCallback callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            UserEntity user = userDao.getUserByEmail(email);
            callback.onUser(user);
        });
    }

    public void updateStudentName(String email, String newStudent) {
        Executors.newSingleThreadExecutor().execute(() -> {
            int updatedStudentName;
            updatedStudentName = userDao.updateStudentName(email, newStudent);
            if (updatedStudentName > 0) {
                Log.d("Update", "Student name updated!");
            }
            else {
                Log.d("Update", "Failed, User not found!");
            }
        });
    }

    public void updateSchoolName(String email, String newSchool) {
        Executors.newSingleThreadExecutor().execute(() -> {
            int updatedSchoolName;
            updatedSchoolName = userDao.updateSchoolName(email, newSchool);
            if (updatedSchoolName > 0) {
                Log.d("Update", "School name updated!");
            }
            else {
                Log.d("Update", "Failed, User not found!");
            }
        });
    }

    public void updatePhoneNumber(String email, String newPhoneNumber) {
        Executors.newSingleThreadExecutor().execute(() -> {
            int updatedPhoneNum;
            updatedPhoneNum = userDao.updatePhoneNumber(email, newPhoneNumber);
            if (updatedPhoneNum > 0) {
                Log.d("Update", "Phone number updated!");
            }
            else {
                Log.d("Update", "Failed, User not found!");
            }
        });
    }

    public void updateMailingAddress(String email, String newAddress) {
        Executors.newSingleThreadExecutor().execute(() -> {
            int updatedMailingAddress;
            updatedMailingAddress = userDao.updateMailingAddress(email, newAddress);
            if (updatedMailingAddress > 0) {
                Log.d("Update", "Mailing address updated!");
            }
            else {
                Log.d("Update", "Failed, User not found!");
            }
        });
    }

    public int getLoanViewing() {
        return loanViewing;
    }

    public void setLoanViewing(int loanNum) {
        loanViewing = loanNum;
    }

    public void setLoanAmount(double loanAmount) {
        this.loanAmount = loanAmount;
    }

    public double getLoanAmount() {
        return loanAmount;
    }

    public void insertLoan(LoanEntity loan) {
        Executors.newSingleThreadExecutor().execute(() -> {
            loanDao.insertLoan(loan);
        });
    }

    public void setPaymentDate(int paymentDate) {
        this.paymentDate = paymentDate;
    }

    public int getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDateConfirmed(boolean paymentDateConfirmed) {
        isPaymentDateConfirmed = paymentDateConfirmed;
    }

    public boolean isPaymentDateConfirmed() {
        return isPaymentDateConfirmed;
    }

    public void setPercentagePaid(double percentagePaid) {
        this.percentagePaid = percentagePaid;
    }

    public double getPercentagePaid() {
        return percentagePaid;
    }

    public void updateLoan(LoanEntity loan){
        Executors.newSingleThreadExecutor().execute(() -> {
            loanDao.updateLoan(loan);
        });
    }

    public void deleteLoan(LoanEntity loan) {
        Executors.newSingleThreadExecutor().execute(() -> {
          loanDao.deleteLoan(loan);
        });
    }

    public void getLoanByID(int loan_ID, onLoanLoadedCallback callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            LoanEntity loan = loanDao.getLoanByID(loan_ID);
            new Handler(Looper.getMainLooper()).post(() -> callback.onLoanLoaded(loan));
        });
    }

    public void getUser_ID(String email, GetUserIDCallback callback ) {
        Executors.newSingleThreadExecutor().execute(() -> {
            getUser(email, user -> {
                if (user != null) {
                    userID = user.getUser_ID();
                    new Handler(Looper.getMainLooper()).post(() -> callback.onUserIDLoaded(userID));
                } else{
                    new Handler(Looper.getMainLooper()).post(() -> callback.onUserIDLoaded(-1));
                }
            });
        });
    }

    public void getUserLoans(int user_ID, Runnable onLoaded) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<LoanEntity> loans = loanDao.getUserLoans(user_ID);
            loansList.clear();
            for (LoanEntity loan : loans) {
                HashMap<Object, Object> newLoan = new HashMap<>();
                newLoan.put("loanID", loan.getLoan_ID());
                newLoan.put("userOwner_ID", loan.getUserOwner_ID());
                newLoan.put("name", loan.getLoanName());
                newLoan.put("interestRate", loan.getTotalInterestAmount());
                newLoan.put("loanTime", loan.getTotalLoanTime());
                newLoan.put("amount", loan.getTotalLoanAmount());
                newLoan.put("monthly", loan.getMonthlyLoanPayment());
                newLoan.put("timeRemaining", loan.getTimeRemaining());
                loansList.add(newLoan);
            }
            new Handler(Looper.getMainLooper()).post(onLoaded);
        });
    }

    // Returns the loans data
    ArrayList<HashMap<Object, Object>> getLoans() {
        return loansList;
    }

    // Adds a user inputted loan to the loans hash map
    public void addLoan(LoanEntity loan) {
        HashMap<Object, Object> newLoan = new HashMap<>();
        newLoan.put("loanID", loan.getLoan_ID());
        newLoan.put("name", loan.getLoanName());
        newLoan.put("interestRate", loan.getTotalInterestAmount());
        newLoan.put("loanTime", loan.getTotalLoanTime());
        newLoan.put("amount", loan.getTotalLoanAmount());
        loansList.add(newLoan);
    }

    // Returns the sum of all the loans the user added
    public double getTotalLoanAmount() {
        double totalAmount = 0;
        for (HashMap<Object, Object> loan : loansList) {
            Double amount = (Double) loan.get("amount");

            if (amount != null) {
                totalAmount += amount;
            }
        }
        return totalAmount;
    }

    // Gets total monthly payment of all the loans the user added
    public double getMonthlyLoanAmount() {
        double monthlyAmount = 0;

        for (HashMap<Object, Object> loan : loansList) {
            Double principal = (Double) loan.get("amount");
            Double annualRate = (Double) loan.get("interestRate");
            Integer months = (Integer) loan.get("loanTime");

            if (principal != null && annualRate != null && months != null) {
                double monthlyRate = annualRate / 1200; // Converts a number like 4.5% to 0.045, then divides by 12
                double calculation = (principal * monthlyRate * Math.pow(1 + monthlyRate, months)) / (Math.pow(1 + monthlyRate, months) - 1);
                monthlyAmount += calculation;
            }
        }

        return monthlyAmount;
    }

    // Gets monthly payment for a single loan
    public double getMonthlyPayment(double principal, double annualRate, int months) {
        double monthlyRate = annualRate / 1200; // Converts a number like 4.5% to 0.045, then divides by 12
        return (principal * monthlyRate * Math.pow(1 + monthlyRate, months)) / (Math.pow(1 + monthlyRate, months) - 1);
    }

    // Hashes the password for security
    public String hashPassword(String pw, String salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(pw.toCharArray(), salt.getBytes(), 100000, 256);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException err) {
            throw new RuntimeException("Error hashing password", err);
        }
    }

    // Generates a random string of characters, used to hash the password
    public String generateSalt() {
        byte[] slt = new byte[16];
        new SecureRandom().nextBytes(slt);
        return Base64.getEncoder().encodeToString(slt);
    }
}