package com.mobileapp.studentnest;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.TimePicker;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

public class loanInfoFragment extends Fragment {
    private GameViewModel gameViewModel;
    int loanViewingIndex = 0;
    private LoanEntity loan;
    // values that the user enters for notification
    private int userMonth, userDay, userYear = 0;
    private int userHour, userMinute = 0;
    private int loanIDVar;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_loan_info, container, false);
        gameViewModel = new ViewModelProvider(requireActivity()).get(GameViewModel.class);
        ArrayList<HashMap<Object, Object>> loansList = gameViewModel.getLoans();
        int loanViewing = gameViewModel.getLoanViewing();
        int count = -1;

        EditText loanName = view.findViewById(R.id.LoanTitleTextView);
        EditText originalAmount = view.findViewById(R.id.OriginalLoanTextView);
        EditText interestRate = view.findViewById(R.id.InterestRateTextView);
        TextView loanTime = view.findViewById(R.id.LoanTimeTextView);
        TextView monthlyPaymentAmount = view.findViewById(R.id.MonthlyPaymentTextView);
        TextView timeRemainingLabel = view.findViewById(R.id.TimeRemainingTextView);


        ImageButton saveLoanButton = view.findViewById(R.id.SaveLoanChangesButton);
        ImageButton cancelLoanButton = view.findViewById(R.id.CancelLoanChangesButton);
        ImageButton deleteButton = view.findViewById(R.id.DeleteLoanButton);
        ImageButton notificationButton = view.findViewById(R.id.notificationButton);

        // Opens the notifications dialog
        notificationButton.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                openDialog();
            }
        });

        // Navigates back to the dashboard
        cancelLoanButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(view).navigate(R.id.action_loanInfoFragment_to_mainPageFragment);
            }
        });

        // Saves changes to the loan and updates the loans hash map
        saveLoanButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HashMap<Object, Object> loanIndexInfo = loansList.get(loanViewingIndex);

                if (loanIndexInfo != null) {
                    boolean invalid = false;

                    // Validate inputs
                    if (loanName.getText().toString().isEmpty()) {
                        loanName.setError("Please enter a loan name");
                        invalid = true;
                    }

                    if (originalAmount.getText().toString().isEmpty()) {
                        originalAmount.setError("Please enter the loan amount");
                        invalid = true;
                    }

                    if (interestRate.getText().toString().isEmpty()) {
                        interestRate.setError("Please enter the interest rate");
                        invalid = true;
                    }

                    if (loanTime.getText().toString().isEmpty()) {
                        loanTime.setError("Please enter the loan duration");
                        invalid = true;
                    }

                    // Return if at least one field is invalid
                    if (invalid) {
                        return;
                    }

                    LoanEntity updateLoan = new LoanEntity();

                    Object loanIdObj = loanIndexInfo.get("loanID");
                    if (loanIdObj instanceof Integer) {
                        updateLoan.setLoan_ID((Integer) loanIdObj);
                    }
                    loanIdObj = loanIndexInfo.get("userOwner_ID");
                    if (loanIdObj instanceof Integer) {
                        updateLoan.setUserOwner_ID((Integer) loanIdObj);
                    }
                    loanIdObj = loanIndexInfo.get("timeRemaining");
                    if (loanIdObj instanceof Integer) {
                        updateLoan.setTimeRemaining((Integer) loanIdObj);
                    }

                    updateLoan.setLoanName(loanName.getText().toString());
                    updateLoan.setTotalLoanAmount(Double.parseDouble(originalAmount.getText().toString()));
                    updateLoan.setTotalInterestAmount(Double.parseDouble(interestRate.getText().toString()));
                    updateLoan.setTotalLoanTime(Integer.parseInt(loanTime.getText().toString()));

                    double monthlyPayment = gameViewModel.getMonthlyPayment(Double.parseDouble(originalAmount.getText().toString()),
                            Double.parseDouble(interestRate.getText().toString()), Integer.parseInt(loanTime.getText().toString()));
                    double truncatedMonthlyPayment = Math.floor(monthlyPayment * 100) / 100.0;
                    updateLoan.setMonthlyLoanPayment(truncatedMonthlyPayment);
                    gameViewModel.updateLoan(updateLoan);
                    Navigation.findNavController(view).navigate(R.id.action_loanInfoFragment_to_mainPageFragment);

                }
            }
        });

        // Deletes the loan and removes it from the loans hash map
        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HashMap<Object, Object> loanIndexInfo = loansList.get(loanViewingIndex);

                LoanEntity deleteLoan = new LoanEntity();

                Object loanIdObj = loanIndexInfo.get("loanID");
                if (loanIdObj instanceof Integer) {
                    deleteLoan.setLoan_ID((Integer) loanIdObj);
                }
                loanIdObj = loanIndexInfo.get("userOwner_ID");
                if (loanIdObj instanceof Integer) {
                    deleteLoan.setUserOwner_ID((Integer) loanIdObj);
                }
                loanIdObj = loanIndexInfo.get("loanName");
                if (loanIdObj instanceof String) {
                    deleteLoan.setLoanName((String) loanIdObj);
                }
                loanIdObj = loanIndexInfo.get("totalLoanAmount");
                if (loanIdObj instanceof Double) {
                    deleteLoan.setTotalLoanAmount((Double) loanIdObj);
                }
                loanIdObj = loanIndexInfo.get("totalInterestAmount");
                if (loanIdObj instanceof Double) {
                    deleteLoan.setTotalInterestAmount((Double) loanIdObj);
                }
                loanIdObj = loanIndexInfo.get("totalLoanTime");
                if (loanIdObj instanceof Integer) {
                    deleteLoan.setTotalLoanTime((Integer) loanIdObj);
                }
                loanIdObj = loanIndexInfo.get("monthlyLoanPayment");
                if (loanIdObj instanceof Double) {
                    deleteLoan.setMonthlyLoanPayment((Double) loanIdObj);
                }
                loanIdObj = loanIndexInfo.get("timeRemaining");
                if (loanIdObj instanceof Integer) {
                    deleteLoan.setTimeRemaining((Integer) loanIdObj);
                }
                gameViewModel.deleteLoan(deleteLoan);
                Navigation.findNavController(view).navigate(R.id.action_loanInfoFragment_to_mainPageFragment);
            }
        });

        if (this.getArguments() != null) {
            loanViewingIndex = this.getArguments().getInt("index");
            Log.d("DEBUG", String.valueOf(loanViewingIndex));
            int loanID = this.getArguments().getInt("loanID");
            String nameValue = this.getArguments().getString("name");
            double interestRateValue = this.getArguments().getDouble("interestRate");
            int monthsValue = this.getArguments().getInt("loanTime");
            double loanAmountValue = this.getArguments().getDouble("amount");
            double monthlyPayment = gameViewModel.getMonthlyPayment(loanAmountValue, interestRateValue, monthsValue);
            double truncatedMonthlyPayment = Math.floor(monthlyPayment * 100) / 100.0;
           // int PaymentDate = this.getArguments().getInt("paymentDate");
           // double paidOff = this.getArguments().getDouble("paymentPercentage");

            loanIDVar = loanID;
            loanName.setText(nameValue);
            interestRate.setText(String.valueOf(interestRateValue));
            loanTime.setText(String.valueOf(monthsValue));
            originalAmount.setText(String.format("%.2f", loanAmountValue));
            monthlyPaymentAmount.setText(String.valueOf(truncatedMonthlyPayment));
            timeRemainingLabel.setText(String.valueOf(monthsValue));
          //  loanPaymentDate.setText(String.valueOf(PaymentDate));
        }

        return view;
    }

    // Prompts a date to set the notification
    private void openDialog() {
        DatePickerDialog dialog = new DatePickerDialog(requireContext(), new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                userMonth = month;
                userDay = dayOfMonth;
                userYear = year;
                openTimeDialog();
            }
        }, 2025, 0, 15);

        dialog.show();
    }

    // Prompts a time to set the notification
    private void openTimeDialog() {
        TimePickerDialog dialog = new TimePickerDialog(requireContext(), new TimePickerDialog.OnTimeSetListener() {
            @Override
            public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                userHour = hourOfDay;
                userMinute = minute;
                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.YEAR, userYear);
                calendar.set(Calendar.MONTH, userMonth);
                calendar.set(Calendar.DAY_OF_MONTH, userDay);

                calendar.set(Calendar.HOUR_OF_DAY, userHour);
                calendar.set(Calendar.MINUTE, userMinute);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);


                long endDateMillis = calendar.getTimeInMillis();

                startDailyNotifications("Daily Reminder","'" + gameViewModel.getLoanName() + "'" + " loan is due in " +
                                String.valueOf(gameViewModel.getTimeInput()) + " months, with a total of $"
                                + String.valueOf(gameViewModel.getLoanAmount()), endDateMillis,
                        userHour, userMinute);
            }
        }, 15, 58, false);
        dialog.show();
    }

    // Sets the notification alarm event
    private void startDailyNotifications(String title, String message, long endDateMillis, int userHour, int userMinute) {
        Calendar calendar = Calendar.getInstance();

        // Set today at 8:30 PM
        calendar.set(Calendar.HOUR_OF_DAY, userHour);
        calendar.set(Calendar.MINUTE, userMinute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        long firstTriggerAtMillis = calendar.getTimeInMillis();

        // If today's 8:30PM has already passed, schedule for tomorrow
        if (firstTriggerAtMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DATE, 1);
            firstTriggerAtMillis = calendar.getTimeInMillis();
        }

        // Now schedule the first notification
        Intent intent = new Intent(requireContext(), AlarmReceiver.class);
        intent.putExtra("title", title);
        intent.putExtra("message", message);
        intent.putExtra("endDateMillis", endDateMillis);
        intent.putExtra("userHour", userHour);
        intent.putExtra("userMinute", userMinute);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                requireContext(),
                100, // just a unique number for the PendingIntent
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) requireContext().getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, firstTriggerAtMillis, pendingIntent);
                }
                else {
                    // Ask user to grant permission
                    Intent intent2 = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    startActivity(intent2);
                }
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, firstTriggerAtMillis, pendingIntent);
            }
        }
    }
}