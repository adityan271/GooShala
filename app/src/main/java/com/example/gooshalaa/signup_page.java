package com.example.gooshalaa;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.Firebase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class signup_page extends AppCompatActivity {
    EditText name, mobile, email, password;

    Button registerBtn;

    private FirebaseAuth mauth;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup_page);

        name = findViewById(R.id.username);
        mobile = findViewById(R.id.userphone);
        email = findViewById(R.id.registeremail);
        password = findViewById(R.id.registerpassword);
        registerBtn = findViewById(R.id.RegisterBtn);

        mauth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("users");

        registerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });
    }

    private void registerUser() {
        String rName = name.getText().toString().trim();
        String rEmail = email.getText().toString().trim();
        String rMobile = mobile.getText().toString().trim();
        String rPassword = password.getText().toString().trim();


        if (TextUtils.isEmpty(rName)) {
            name.setError("Name is required!");
            return;
        }


        if (TextUtils.isEmpty(rMobile)) {
            mobile.setError("Mobile is required!");
            return;
        }
        if (TextUtils.isEmpty(rEmail)) {
            email.setError("Email is required!");
            return;
        }
        if (TextUtils.isEmpty(rPassword)) {
            password.setError("Password is required!");
            return;
        }
        if (password.length() < 6) {
            password.setError("Password length should be equal to 6 or above!");
            return;
        }

        mauth.createUserWithEmailAndPassword(rEmail,rPassword).addOnCompleteListener(task->{
            if(task.isSuccessful()){
                FirebaseUser user = mauth.getCurrentUser();
                if (user != null){
                    String userId = user.getUid();
                    HashMap<String,String> userData = new HashMap<>();
                    userData.put("name",rName);
                    userData.put("email",rEmail);
                    userData.put("mobile",rMobile);


                    databaseReference.child(userId).setValue(userData).
                            addOnCompleteListener(task1 -> {
                                if (task1.isSuccessful()){
                                    Toast.makeText(getApplicationContext(),"successful",Toast.LENGTH_LONG).show();
                                    Intent intent = new Intent(signup_page.this, home_page.class);
                                    startActivity(intent);
                                    finish();
                                }
                                else {
                                    Toast.makeText(getApplicationContext(),"fail",Toast.LENGTH_LONG).show();
                                }
                            });
                }
            }
        });

    }
}