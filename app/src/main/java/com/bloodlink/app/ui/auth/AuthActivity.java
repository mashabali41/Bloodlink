package com.bloodlink.app.ui.auth;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.bloodlink.app.R;
import com.bloodlink.app.databinding.ActivityAuthBinding;

/**
 * Hosts LoginFragment and RegisterFragment for unauthenticated users.
 */
public class AuthActivity extends AppCompatActivity {

    private ActivityAuthBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (savedInstanceState == null) {
            showFragment(new LoginFragment(), false);
        }
    }

    public void showFragment(Fragment fragment, boolean addToBackStack) {
        var tx = getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.authFragmentContainer, fragment);
        if (addToBackStack) {
            tx.addToBackStack(null);
        }
        tx.commit();
    }
}
