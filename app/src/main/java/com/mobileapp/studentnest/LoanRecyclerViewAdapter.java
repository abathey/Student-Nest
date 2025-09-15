package com.mobileapp.studentnest;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
// listens to changes made to the recyclerview and is responsible for making views too
public class LoanRecyclerViewAdapter extends RecyclerView.Adapter<LoanRecyclerViewAdapter.MyViewHolder>{
    private final RecyclerViewInterface recyclerViewInterface;
    private static GameViewModel gameViewModel;
    Context context;
    String loanName;
    int numOfLoans =  0;
    static HashMap<Object, Object> specificLoan;
    static ArrayList<HashMap<Object, Object>> loanNames = new ArrayList<>();


    public LoanRecyclerViewAdapter(Context context, ArrayList<HashMap<Object, Object>> loans, GameViewModel gvm
    , RecyclerViewInterface recyclerViewInterface) {
        this.context = context;
        loanNames = loans;
        gameViewModel = gvm;
        this.recyclerViewInterface = recyclerViewInterface;
    }

    public void iterateLoan() {
        numOfLoans++;
    }

    @NonNull
    @Override
    public LoanRecyclerViewAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Where we inflate the layout (giving a look to our rows)
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.recycler_view_row, parent, false);
        return new LoanRecyclerViewAdapter.MyViewHolder(view, recyclerViewInterface);
    }

    @Override
    public void onBindViewHolder(@NonNull LoanRecyclerViewAdapter.MyViewHolder holder, int position) {
        // assigning values to the views we created in the recycler_view_row layout file
        // based on the position of the recycler view
        loanName = (String)loanNames.get(position).get("name");
//        specificLoan = loanNames.get(position);
//        specificLoan.put("position", position);
        holder.loanName.setText(this.loanName);
    }

    @Override
    public int getItemCount() {
        // the recycler view wants to know the number of items you want displayed
        return loanNames.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder{
        // grabbing the views from our recycler_view_row layout file
        // similar to onCreate method

        ImageButton trashButton, infoButton;
        TextView loanName;
        public MyViewHolder(@NonNull View itemView, RecyclerViewInterface recyclerViewInterface) {
            super(itemView);

            trashButton = itemView.findViewById(R.id.trashButton);
            infoButton = itemView.findViewById(R.id.infoButton);
            loanName = itemView.findViewById(R.id.loanName);

            // This navigates to the loan info fragment where the user can edit the loan
            infoButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (recyclerViewInterface != null) {
                        int position = getAdapterPosition();
                        specificLoan = loanNames.get(position);

                        if (position != RecyclerView.NO_POSITION) {
                            recyclerViewInterface.onItemClick(position, specificLoan, view);
                        }
                    }
                }
            });

            // This deletes the loan and removes it from the loans hash map
            trashButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (recyclerViewInterface != null) {
                        ArrayList<HashMap<Object, Object>> loansList = gameViewModel.getLoans();

                        int loanViewingIndex = 0;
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
                            // Refresh screen
                            ((FragmentActivity) view.getContext()).recreate();
                        }
                    }
            });
        }
    }
}
