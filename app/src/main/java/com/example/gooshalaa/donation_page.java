package com.example.gooshalaa;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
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
import com.razorpay.Checkout;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class donation_page extends AppCompatActivity {

    SeekBar amountSeekBar;
    TextView welcome, selectedAmount;
    EditText messageInput;
    Button donateButton, donationHistory;
    int selectedValue = 0;

    String userName = "";

    FirebaseAuth mauth;
    DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_donation_page);


        amountSeekBar = findViewById(R.id.amount_seekbar);
        selectedAmount = findViewById(R.id.selected_amount);
        messageInput = findViewById(R.id.messageInput);
        donateButton = findViewById(R.id.donateButton);
        welcome = findViewById(R.id.welcome);
        donationHistory = findViewById(R.id.donationHistoryBtn);

        mauth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("users");

        amountSeekBar.setMax(100);
        amountSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedValue = progress;
                selectedAmount.setText("₹ "+selectedValue);

            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        donationHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(donation_page.this, donation_history.class));
            }
        });

        donateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedValue==0){
                    Toast.makeText(getApplicationContext(),"Please select an amount",Toast.LENGTH_LONG).show();
                    return;
                }
                String message = messageInput.getText().toString().trim();
                startPayment(userName,selectedValue,message);
            }
        });


        fetchUserName();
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
    private void startPayment(String name, int amount, String message) {
        Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_test_3ddEL02CgJrghi"); // Replace with your Razorpay API Key
        checkout.setImage(R.drawable.logo); // Replace with your logo drawable


        final Activity activity = this;


        try {
            JSONObject options = new JSONObject();
            options.put("name", "Adi's Donation Box");
            options.put("description", "Donation Payment");
            options.put("image", ""); // Optional: Use your logo URL
            options.put("theme.color", "#00796B");
            options.put("currency", "INR");
            options.put("amount", amount * 100); // Razorpay amount in paise
            options.put("prefill.email", "@gmail.com"); // Optional
            options.put("prefill.contact", "+91"); // Optional


            checkout.open(activity, options);
        } catch (Exception e) {
            Toast.makeText(activity, "Error in payment: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    public void onPaymentSuccess(String razorpayPaymentID) {
        String message = messageInput.getText().toString().trim();
        int amount = selectedValue;
        String currentDate = new SimpleDateFormat("yyyy-MM-dd",Locale.getDefault()).format(new Date());
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference dbref = FirebaseDatabase.getInstance().getReference("Donations").child(userId);
        String donationId = dbref.push().getKey();


        if(donationId!=null){
            HashMap<String,Object> donationData = new HashMap<>();
            donationData.put("Amount:",amount);
            donationData.put("Message:",message);
            donationData.put("date:",currentDate);
            donationData.put("name",welcome);


            dbref.child(donationId).setValue(donationData).addOnSuccessListener(unused -> {
                Toast.makeText(getApplicationContext(),"Data Saved",Toast.LENGTH_LONG).show();
            }).addOnFailureListener(e->{
                Toast.makeText(getApplicationContext(),"Failed to save data",Toast.LENGTH_LONG).show();
            });
        }
    }


    public void onPaymentError(int code, String response) {
        Toast.makeText(getApplicationContext(),"Payment Failed",Toast.LENGTH_LONG).show();
    }

}