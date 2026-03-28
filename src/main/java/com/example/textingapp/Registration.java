package com.example.textingapp;

import android.annotation.SuppressLint;
import android.content.Intent;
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

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;


public class Registration extends AppCompatActivity {
    FirebaseAuth auth;
    TextView loginbut;
    EditText Name, password, repassword, email;
    Button signupbut;
    View profileimg;
    FirebaseDatabase database;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registration);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        auth = FirebaseAuth.getInstance();
        Name = findViewById(R.id.editTextText);
        password = findViewById(R.id.editTextTextPassword);
        email = findViewById(R.id.editTextTextEmailAddress);
        signupbut = findViewById(R.id.button);
        loginbut = findViewById(R.id.textView8);
        repassword = findViewById(R.id.Repass);
        profileimg = findViewById(R.id.profilerg);


        loginbut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Registration.this, Login.class));
                finish();
            }
        });
        signupbut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String mail = email.getText().toString();
                String pass = password.getText().toString();
                String repass = repassword.getText().toString();
                String name = Name.getText().toString();
                if (TextUtils.isEmpty(mail) || TextUtils.isEmpty(pass) || TextUtils.isEmpty(repass) || TextUtils.isEmpty(name)) {
                    Toast.makeText(Registration.this, "Please fill all the fields", Toast.LENGTH_SHORT).show();
                } else if (!pass.equals(repass)) {
                    Toast.makeText(Registration.this, "Password does not match", Toast.LENGTH_SHORT).show();
                } else {
                    auth.createUserWithEmailAndPassword(mail, pass).addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            // Success! Now we can safely get the user ID and save data.
                            String id = task.getResult().getUser().getUid();
                            database = FirebaseDatabase.getInstance();
                            DatabaseReference reference = database.getReference("Users").child(id);
                            Users users = new Users(name, mail, id);

                            // 3. Save the user's data to the database
                            reference.setValue(users).addOnCompleteListener(databaseTask -> {
                                if (databaseTask.isSuccessful()) {
                                    // Data saved! Now navigate to the Login screen.
                                    Toast.makeText(Registration.this, "Registration Successful!", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(Registration.this, Login.class));
                                    finish();
                                } else {
                                    // Handle the case where the database write fails
                                    Toast.makeText(Registration.this, "Failed to save user data. Please try again.", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else {
                            // 4. Handle Authentication Failure
                            // Show a specific error message to the user for better debugging
                            String errorMessage = task.getException() != null ? task.getException().getMessage() : "Registration failed.";
                            Toast.makeText(Registration.this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
                        }
                    });
                    // --- END: CORRECTED REGISTRATION LOGIC ---
                }
            }
        });
    }
}










