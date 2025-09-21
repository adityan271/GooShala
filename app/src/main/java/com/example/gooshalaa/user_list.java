package com.example.gooshalaa;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class user_list extends AppCompatActivity {

    ListView userListView;
    List<Map<String,String>> userList = new ArrayList<>();
    DatabaseReference userRef;
    SimpleAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_list);

        userListView = findViewById(R.id.userListView);
        userRef = FirebaseDatabase.getInstance().getReference("users");
        adapter = new SimpleAdapter(
                this,
                userList,
                R.layout.item_list,
                new String[]{"name","mobile","email"},
                new int[]{R.id.nameText,R.id.emailText,R.id.emailText}
        );
        userListView.setAdapter(adapter);
        fetchUsers();
    }
    private void fetchUsers(){
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userList.clear();
                for (DataSnapshot userSnapshot:snapshot.getChildren()){
                    String name=userSnapshot.child("name").getValue(String.class);
                    String mobile=userSnapshot.child("mobile").getValue(String.class);
                    String email=userSnapshot.child("email").getValue(String.class);


                    if(name!=null && mobile!=null & email!=null){
                        Map<String, String> userMap = new HashMap<>();
                        userMap.put("name","Name :"+name);
                        userMap.put("mobile","mobile :"+mobile);
                        userMap.put("email","Email :"+email);
                        userList.add(userMap);
                    }
                }
                adapter.notifyDataSetChanged();
            }


            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getApplicationContext(),"Failed to load users",Toast.LENGTH_LONG).show();
            }
        });
    }

}