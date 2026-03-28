package com.example.textingapp;

import android.app.ComponentCaller;

import com.google.android.gms.tasks.Task;

public interface FirebaseAuth {
    static FirebaseAuth getInstance() {
        return null;
    }

    Task<Object> signInWithEmailAndPassword(String mail, String pass);

    Task<Object> createUserWithEmailAndPassword(String mail, String pass);

    ComponentCaller getCurrentUser();
}
