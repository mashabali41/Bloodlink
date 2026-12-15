package com.bloodlink.app.viewmodel;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.bloodlink.app.model.BloodBank;
import com.bloodlink.app.model.BloodRequest;
import com.bloodlink.app.model.User;
import com.bloodlink.app.repository.BankRepository;
import com.bloodlink.app.repository.RequestRepository;
import com.bloodlink.app.repository.UserRepository;
import com.bloodlink.app.utils.Resource;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;
import java.util.Map;

/**
 * ViewModel for Admin Panel: manages donor verification toggles,
 * invalid request deletion, and blood bank stock updates.
 */
public class AdminViewModel extends ViewModel {

    private final UserRepository userRepository = new UserRepository();
    private final RequestRepository requestRepository = new RequestRepository();
    private final BankRepository bankRepository = new BankRepository();

    private final MutableLiveData<Resource<List<User>>> allUsers = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<BloodRequest>>> allRequests = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<BloodBank>>> allBanks = new MutableLiveData<>();

    private ListenerRegistration usersReg;
    private ListenerRegistration requestsReg;
    private ListenerRegistration banksReg;

    public void startObserving(Context context) {
        if (usersReg == null) {
            usersReg = userRepository.observeAllUsers(allUsers);
        }
        if (requestsReg == null) {
            requestsReg = requestRepository.observeRequests(allRequests);
        }
        if (banksReg == null) {
            banksReg = bankRepository.observeBloodBanks(context, allBanks);
        }
    }

    public LiveData<Resource<List<User>>> getAllUsers() {
        return allUsers;
    }

    public LiveData<Resource<List<BloodRequest>>> getAllRequests() {
        return allRequests;
    }

    public LiveData<Resource<List<BloodBank>>> getAllBanks() {
        return allBanks;
    }

    public LiveData<Resource<Boolean>> setDonorVerified(String uid, boolean verified) {
        return userRepository.setDonorVerified(uid, verified);
    }

    public LiveData<Resource<Boolean>> deleteRequest(String requestId) {
        return requestRepository.deleteRequest(requestId);
    }

    public LiveData<Resource<Boolean>> updateBankStock(String bankId, Map<String, Integer> stock) {
        return bankRepository.updateBankStock(bankId, stock);
    }

    public LiveData<Resource<Boolean>> seedSampleBanks(Context context) {
        return bankRepository.seedSampleBanks(context);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (usersReg != null) usersReg.remove();
        if (requestsReg != null) requestsReg.remove();
        if (banksReg != null) banksReg.remove();
    }
}
