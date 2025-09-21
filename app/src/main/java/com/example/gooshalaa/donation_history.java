package com.example.gooshalaa;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class donation_history extends AppCompatActivity {

    private LinearLayout historyContainer;
    private TextView totalAmountText;
    private DatabaseReference donationref;
    private int totalDonated = 0;
    TextView welcome;
    FirebaseAuth mauth;
    DatabaseReference databaseReference;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_donation_history);

        welcome = findViewById(R.id.welcome);
        mauth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("users");

        historyContainer = findViewById(R.id.historyContainer);
        totalAmountText = findViewById(R.id.totalAmountText);
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        donationref = FirebaseDatabase.getInstance().getReference("Donations").child(userId);

        fetchUserName();
    }
    private void fetchDonationHistory(){
        donationref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                totalDonated = 0;
                historyContainer.removeAllViews();
                if (!snapshot.exists()){
                    Toast.makeText(getApplicationContext(),"No Donation History",Toast.LENGTH_LONG).show();
                    return;
                }
                for (DataSnapshot donationSnap:snapshot.getChildren()){
                    Object amountObj = donationSnap.child("Amount").getValue();
                    String date = donationSnap.child("date").getValue(String.class);


                    if(amountObj !=null && date !=null){
                        int amount = 0;
                        if(amountObj instanceof Long){
                            amount = ((Long)amountObj).intValue();
                        }
                        else if(amountObj instanceof Integer){
                            amount = (Integer)amountObj;
                        }
                        else if(amountObj instanceof Double){
                            amount = (int) Math.round((Double) amountObj);
                        }
                        else{
                            Toast.makeText(getApplicationContext(),"Error : Unknown data type",Toast.LENGTH_LONG).show();
                        }
                        totalDonated += amount;
                        TextView entry = new TextView(donation_history.this);
                        entry.setText("Date : "+date+"    |      Amount : "+amount);
                        entry.setTextSize(18f);
                        historyContainer.addView(entry);
                    }
                    else{
                        Toast.makeText(getApplicationContext(),"Missing Amount or date ",Toast.LENGTH_LONG).show();
                    }
                }
                totalAmountText.setText("Total Donated :₹ "+totalDonated);
            }


            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
    private void fetchUserName(){
        FirebaseUser currentUser = mauth.getCurrentUser();
        if (currentUser!=null){
            String userId = currentUser.getUid();
            databaseReference.child(userId).child("name").addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    String name = snapshot.getValue(String.class);
                    if (name!=null){
                        welcome.setText("Welcome, "+name+" !");
                    }
                    else {
                        welcome.setText("welcome, Guest !");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(getApplicationContext(),"Failed",Toast.LENGTH_SHORT).show();
                }
            });
        } else{
            welcome.setText("Welcome, Guest!");
        }
    }


}