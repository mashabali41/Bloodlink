package com.bloodlink.app.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bloodlink.app.model.User;
import com.bloodlink.app.utils.Constants;
import com.bloodlink.app.utils.Resource;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Handles Firebase Authentication (login, registration, password reset, logout)
 * and initial user profile creation in Cloud Firestore.
 */
public class AuthRepository {

    private final FirebaseAuth auth;
    private final FirebaseFirestore firestore;

    public AuthRepository() {
        this.auth = FirebaseAuth.getInstance();
        this.firestore = FirebaseFirestore.getInstance();
    }

    public FirebaseUser getCurrentUser() {
        try {
            return auth.getCurrentUser();
        } catch (Exception e) {
            return null;
        }
    }

    public String getCurrentUid() {
        FirebaseUser user = getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    public LiveData<Resource<FirebaseUser>> login(String email, String password) {
        MutableLiveData<Resource<FirebaseUser>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));
        try {
            auth.signInWithEmailAndPassword(email.trim(), password)
                    .addOnSuccessListener(authResult ->
                            result.setValue(Resource.success(authResult.getUser())))
                    .addOnFailureListener(e ->
                            result.setValue(Resource.error(mapAuthError(e), null)));
        } catch (Exception e) {
            result.setValue(Resource.error(e.getLocalizedMessage(), null));
        }
        return result;
    }

    public LiveData<Resource<User>> register(String name, String email, String password,
                                             String phone, String bloodGroup, String city,
                                             boolean isDonor) {
        MutableLiveData<Resource<User>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));
        try {
            auth.createUserWithEmailAndPassword(email.trim(), password)
                    .addOnSuccessListener(authResult -> {
                        FirebaseUser firebaseUser = authResult.getUser();
                        if (firebaseUser == null) {
                            result.setValue(Resource.error("Registration failed. Please try again.", null));
                            return;
                        }
                        String uid = firebaseUser.getUid();
                        User user = new User(
                                uid,
                                name.trim(),
                                email.trim(),
                                phone.trim(),
                                bloodGroup,
                                city.trim(),
                                isDonor,
                                isDonor,
                                null,
                                0.0,
                                0.0,
                                Constants.ROLE_USER,
                                false,
                                Timestamp.now()
                        );
                        firestore.collection(Constants.COLLECTION_USERS)
                                .document(uid)
                                .set(user)
                                .addOnSuccessListener(unused -> result.setValue(Resource.success(user)))
                                .addOnFailureListener(e -> result.setValue(Resource.error(
                                        "Account created, but failed to save profile: " + e.getLocalizedMessage(),
                                        null)));
                    })
                    .addOnFailureListener(e ->
                            result.setValue(Resource.error(mapAuthError(e), null)));
        } catch (Exception e) {
            result.setValue(Resource.error(e.getLocalizedMessage(), null));
        }
        return result;
    }

    public LiveData<Resource<Boolean>> sendPasswordReset(String email) {
        MutableLiveData<Resource<Boolean>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(false));
        try {
            auth.sendPasswordResetEmail(email.trim())
                    .addOnSuccessListener(unused -> result.setValue(Resource.success(true)))
                    .addOnFailureListener(e ->
                            result.setValue(Resource.error(mapAuthError(e), false)));
        } catch (Exception e) {
            result.setValue(Resource.error(e.getLocalizedMessage(), false));
        }
        return result;
    }

    public void logout() {
        try {
            auth.signOut();
        } catch (Exception ignored) {
        }
    }

    private String mapAuthError(Exception e) {
        if (e == null || e.getMessage() == null) {
            return "Authentication error occurred.";
        }
        String msg = e.getMessage();
        if (msg.contains("no user record") || msg.contains("INVALID_LOGIN_CREDENTIALS")) {
            return "Invalid email or password.";
        }
        if (msg.contains("email address is already in use")) {
            return "An account with this email already exists.";
        }
        if (msg.contains("network error")) {
            return "Network error. Please check your internet connection.";
        }
        return e.getLocalizedMessage();
    }
}
