package com.example.gooshalaa;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;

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

public class home_page extends AppCompatActivity {

    TextView welcome;

    ImageView home,event,donation,profile,logout;

    LinearLayout contact,donation1,galleryImg;

    FirebaseAuth mauth;

    DatabaseReference databaseReference;

    private ViewFlipper viewFlipper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_page);

        welcome = findViewById(R.id.welcome);

        home = findViewById(R.id.home_icon);
        event = findViewById(R.id.event_icon);
        donation = findViewById(R.id.donation_icon);
        profile = findViewById(R.id.profile_icon);

        contact = findViewById(R.id.contact_us);
        donation1 = findViewById(R.id.donation);
        galleryImg = findViewById(R.id.gallery_img);

        mauth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("users");

        viewFlipper = findViewById(R.id.home_slider);
        viewFlipper.startFlipping();

        fetchUserName();

        profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(home_page.this, user_profile.class));
            }
        });
        donation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(home_page.this,  donation_page.class));
            }
        });
        event.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(home_page.this, event_page.class));
            }
        });

        galleryImg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(home_page.this, gallery.class));
            }
        });
        contact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(home_page.this, contact_page.class));
            }
        });
        donation1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(home_page.this, donation_page.class));
            }
        });

        //Animation...!!!
        Animation animation = AnimationUtils.loadAnimation(this,R.anim.bounce_anim);
        contact.startAnimation(animation);
        donation1.startAnimation(animation);

        // logout method...!!!
        logout = findViewById(R.id.logout_icon);
        logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                startActivity(new Intent(home_page.this, login_page.class));
                finish();
                Toast.makeText(getApplicationContext(),"Successfully logout",Toast.LENGTH_SHORT).show();
            }
        });

    }

    //Nav bar Name fetch...!!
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
