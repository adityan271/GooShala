package com.example.gooshalaa;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    ImageView welcomelogo;
    FirebaseAuth mauth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        welcomelogo = findViewById(R.id.welcomelogo);
        Animation animation = AnimationUtils.loadAnimation(this,R.anim.fadein_animation);
        welcomelogo.startAnimation(animation);

        mauth = FirebaseAuth.getInstance();

    }

    //session Management...!!
    protected void onStart(){
        super.onStart();

        FirebaseUser currentUser = mauth.getCurrentUser();
        if (currentUser!=null){
            new Handler().postDelayed(() -> {
                Intent intent = new Intent(MainActivity.this, home_page.class);
                startActivity(intent);
                finish();
            },3000);
        }
        else {
            new Handler().postDelayed(() -> {
                Intent intent = new Intent(MainActivity.this, login_page.class);
                startActivity(intent);
                finish();
            },3000);
        }
    }
}