package com.mobileapp.studentnest;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface LoanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertLoan(LoanEntity loan);

    @Query("SELECT * FROM Loans WHERE userOwner_ID = :user_ID")
    List<LoanEntity> getUserLoans(int user_ID);

    @Query("SELECT * FROM Loans WHERE loan_ID = :loan_ID LIMIT 1")
    LoanEntity getLoanByID(int loan_ID);

    @Update
    void updateLoan(LoanEntity loan);

    @Delete
    void deleteLoan(LoanEntity loan);

}
