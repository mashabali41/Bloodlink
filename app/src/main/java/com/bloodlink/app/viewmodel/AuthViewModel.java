package com.bloodlink.app.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.bloodlink.app.model.User;
import com.bloodlink.app.repository.AuthRepository;
import com.bloodlink.app.utils.Resource;
import com.google.firebase.auth.FirebaseUser;

/**
 * ViewModel for Login, Registration, and Password Reset flows.
 */
public class AuthViewModel extends ViewModel {

    private final AuthRepository authRepository = new AuthRepository();

    public FirebaseUser getCurrentUser() {
        return authRepository.getCurrentUser();
    }

    public LiveData<Resource<FirebaseUser>> login(String email, String password) {
        return authRepository.login(email, password);
    }

    public LiveData<Resource<User>> register(String name, String email, String password,
                                             String phone, String bloodGroup, String city,
                                             boolean isDonor) {
        return authRepository.register(name, email, password, phone, bloodGroup, city, isDonor);
    }

    public LiveData<Resource<Boolean>> sendPasswordReset(String email) {
        return authRepository.sendPasswordReset(email);
    }
}
