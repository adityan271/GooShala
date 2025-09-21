package com.example.gooshalaa;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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

import java.util.HashMap;

public class contact_page extends AppCompatActivity {

    EditText name,mobile,message;

    Button submit1;
    TextView welcome;
    FirebaseAuth mauth;
    DatabaseReference databaseReference1,databaseReference2;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contact_page);

        welcome = findViewById(R.id.welcome);

        name = findViewById(R.id.name1);
        mobile = findViewById(R.id.moile1);
        message = findViewById(R.id.message1);
        submit1 = findViewById(R.id.submit1);

        mauth = FirebaseAuth.getInstance();
        databaseReference1 = FirebaseDatabase.getInstance().getReference("users");
        databaseReference2 = FirebaseDatabase.getInstance().getReference("contact");

        submit1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                contactData();
            }
        });
        fetchUserName();
    }
    private void fetchUserName(){
        FirebaseUser currentUser = mauth.getCurrentUser();
        if (currentUser!=null){
            String userId = currentUser.getUid();
            databaseReference1.child(userId).child("name").addListenerForSingleValueEvent(new ValueEventListener() {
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


    private void contactData(){
        String etName = name.getText().toString().trim();
        String etMobile = mobile.getText().toString().trim();
        String etMessage = message.getText().toString().trim();

        if (TextUtils.isEmpty(etName)) {
            name.setError("Name is required!");
            return;
        }
        if (TextUtils.isEmpty(etMobile)) {
            mobile.setError("mobile number is required!");
            return;
        }
        if (TextUtils.isEmpty(etMessage)){
            message.setError("Message should not be empty");
            return;
        }

        String id = databaseReference2.push().getKey();
        HashMap<String, String> contactMap = new HashMap<>();
        contactMap.put("name",etName);
        contactMap.put("mobile",etMobile);
        contactMap.put("message",etMessage);
        assert id !=null;
        databaseReference2.child(id).setValue(contactMap).addOnSuccessListener(avoid->{
            Toast.makeText(getApplicationContext(),"Submitted",Toast.LENGTH_LONG).show();
           name.setText("");
           mobile.setText("");
           message.setText("");
        });
    }

}