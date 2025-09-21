package com.example.gooshalaa;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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

public class user_profile extends AppCompatActivity {

    Button logout,changePass;

    TextView profileName,profileEmail,profilePhone;
    EditText newPassword;

    FirebaseAuth mauth;
    FirebaseUser currentUser;
    DatabaseReference userRef;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_profile);


        profileName = findViewById(R.id.profileName);
        profileEmail = findViewById(R.id.profileEmail);
        profilePhone = findViewById(R.id.profilePhone);
        newPassword = findViewById(R.id.newPassword);
        changePass = findViewById(R.id.ChangePass);

        mauth = FirebaseAuth.getInstance();
        currentUser = mauth.getCurrentUser();
        if (currentUser !=null){
            profileEmail.setText("Email :"+currentUser.getUid());
            userRef = FirebaseDatabase.getInstance().getReference("users").child(currentUser.getUid());
            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {

                    String name = snapshot.child("name").getValue(String.class);
                    String mobile = snapshot.child("mobile").getValue(String.class);
                    String email = snapshot.child("email").getValue(String.class);
                    profileName.setText("Name : "+name);
                    profilePhone.setText("Phone : "+mobile);
                    profileEmail.setText("email : "+email);
                }


                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                    Toast.makeText(getApplicationContext(),"Failed to Load Data",Toast.LENGTH_LONG).show();
                }
            });
        }
        else {
            Toast.makeText(getApplicationContext(),"Please Login",Toast.LENGTH_LONG).show();
        }



        changePass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newpass = newPassword.getText().toString().trim();
                if(TextUtils.isEmpty(newpass)||newpass.length()<6){
                    newPassword.setError("Password must be at least 6 characters");
                    return;
                }
                currentUser.updatePassword(newpass).addOnCompleteListener(task->{
                    if(task.isSuccessful()){
                        Toast.makeText(getApplicationContext(),"Password Updated !",Toast.LENGTH_LONG).show();
                        newPassword.setText("");
                    }
                    else{
                        Toast.makeText(getApplicationContext(),"Failed !",Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
        logout = findViewById(R.id.profileLogout);
        logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mauth.signOut();
                Intent intent = new Intent(user_profile.this, login_page.class);
                startActivity(intent);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);
                finish();
            }
        });

    }
}