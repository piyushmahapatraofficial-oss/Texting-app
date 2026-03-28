package com.example.textingapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Login extends AppCompatActivity {
    Button button;
    EditText email, password;
    FirebaseAuth auth;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        }
        );
        auth = FirebaseAuth.getInstance();
        button=findViewById(R.id.button);
        email=findViewById(R.id.editTextTextEmailAddress);
        password=findViewById(R.id.editTextTextPassword);


        button.setOnClickListener(view -> {
            String mail=email.getText().toString();
            String pass=password.getText().toString();

            if (TextUtils.isEmpty(mail) || TextUtils.isEmpty(pass)) {
                Toast.makeText(Login.this, "Please fill all the fields", Toast.LENGTH_SHORT).show();
            }
            else {

            auth.signInWithEmailAndPassword(mail,pass).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    try {
                        Intent intent = new Intent(Login.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } catch (Exception e) {
                        Toast.makeText(Login.this, e.getMessage(), Toast.LENGTH_SHORT).show();

                    }
                }
                    else {
                        Toast.makeText(Login.this,task.getException().getMessage(), Toast.LENGTH_SHORT).show();


                }
            });
            }
        });

    }
}