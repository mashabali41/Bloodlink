package com.bloodlink.app.viewmodel;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.bloodlink.app.model.BloodBank;
import com.bloodlink.app.repository.BankRepository;
import com.bloodlink.app.utils.Resource;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

/**
 * ViewModel for Blood Banks Directory and Map screens.
 */
public class BanksViewModel extends ViewModel {

    private final BankRepository bankRepository = new BankRepository();
    private final MutableLiveData<Resource<List<BloodBank>>> bloodBanks = new MutableLiveData<>();
    private ListenerRegistration banksReg;

    public void loadBloodBanks(Context context) {
        if (banksReg == null) {
            banksReg = bankRepository.observeBloodBanks(context, bloodBanks);
        }
    }

    public LiveData<Resource<List<BloodBank>>> getBloodBanks() {
        return bloodBanks;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (banksReg != null) {
            banksReg.remove();
        }
    }
}
