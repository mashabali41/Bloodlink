package com.bloodlink.app.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bloodlink.app.R;
import com.bloodlink.app.model.BloodBank;
import com.bloodlink.app.utils.Constants;
import com.bloodlink.app.utils.Resource;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.WriteBatch;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Loads blood banks from Cloud Firestore with a bundled JSON fallback/seeder
 * so the directory and map work seamlessly even on a fresh database.
 */
public class BankRepository {

    private final FirebaseFirestore firestore;

    public BankRepository() {
        this.firestore = FirebaseFirestore.getInstance();
    }

    public ListenerRegistration observeBloodBanks(Context context,
                                                    MutableLiveData<Resource<List<BloodBank>>> liveData) {
        liveData.setValue(Resource.loading(null));
        final Context appContext = context.getApplicationContext();
        try {
            return firestore.collection(Constants.COLLECTION_BLOOD_BANKS)
                    .addSnapshotListener((snapshots, error) -> {
                        if (error != null) {
                            List<BloodBank> fallback = loadSeedBanksFromJson(appContext);
                            if (!fallback.isEmpty()) {
                                liveData.setValue(Resource.success(fallback));
                            } else {
                                liveData.setValue(Resource.error(error.getLocalizedMessage(), null));
                            }
                            return;
                        }
                        List<BloodBank> banks = new ArrayList<>();
                        if (snapshots != null) {
                            for (DocumentSnapshot doc : snapshots.getDocuments()) {
                                BloodBank bank = doc.toObject(BloodBank.class);
                                if (bank != null) {
                                    banks.add(bank);
                                }
                            }
                        }
                        // Fallback to bundled sample entries if Firestore bloodBanks is not yet seeded
                        if (banks.isEmpty()) {
                            banks = loadSeedBanksFromJson(appContext);
                        }
                        liveData.setValue(Resource.success(banks));
                    });
        } catch (Exception e) {
            List<BloodBank> fallback = loadSeedBanksFromJson(appContext);
            if (!fallback.isEmpty()) {
                liveData.setValue(Resource.success(fallback));
            } else {
                liveData.setValue(Resource.error(e.getLocalizedMessage(), null));
            }
            return null;
        }
    }

    public LiveData<Resource<Boolean>> updateBankStock(String bankId, Map<String, Integer> stock) {
        MutableLiveData<Resource<Boolean>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(false));
        try {
            firestore.collection(Constants.COLLECTION_BLOOD_BANKS)
                    .document(bankId)
                    .update("stock", stock)
                    .addOnSuccessListener(unused -> result.setValue(Resource.success(true)))
                    .addOnFailureListener(e ->
                            result.setValue(Resource.error(e.getLocalizedMessage(), false)));
        } catch (Exception e) {
            result.setValue(Resource.error(e.getLocalizedMessage(), false));
        }
        return result;
    }

    public LiveData<Resource<Boolean>> seedSampleBanks(Context context) {
        MutableLiveData<Resource<Boolean>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(false));
        try {
            List<BloodBank> samples = loadSeedBanksFromJson(context.getApplicationContext());
            if (samples.isEmpty()) {
                result.setValue(Resource.error("Seed file is empty.", false));
                return result;
            }
            WriteBatch batch = firestore.batch();
            for (BloodBank bank : samples) {
                String docId = bank.getId() != null ? bank.getId()
                        : firestore.collection(Constants.COLLECTION_BLOOD_BANKS).document().getId();
                batch.set(firestore.collection(Constants.COLLECTION_BLOOD_BANKS).document(docId), bank);
            }
            batch.commit()
                    .addOnSuccessListener(unused -> result.setValue(Resource.success(true)))
                    .addOnFailureListener(e ->
                            result.setValue(Resource.error(e.getLocalizedMessage(), false)));
        } catch (Exception e) {
            result.setValue(Resource.error(e.getLocalizedMessage(), false));
        }
        return result;
    }

    public List<BloodBank> loadSeedBanksFromJson(Context context) {
        List<BloodBank> banks = new ArrayList<>();
        try (InputStream is = context.getResources().openRawResource(R.raw.blood_banks_seed);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            JSONArray array = new JSONArray(sb.toString());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                Map<String, Integer> stockMap = new HashMap<>();
                JSONObject stockJson = obj.optJSONObject("stock");
                if (stockJson != null) {
                    Iterator<String> keys = stockJson.keys();
                    while (keys.hasNext()) {
                        String key = keys.next();
                        stockMap.put(key, stockJson.optInt(key, 0));
                    }
                }
                banks.add(new BloodBank(
                        obj.optString("id"),
                        obj.optString("name"),
                        obj.optString("city"),
                        obj.optString("phone"),
                        obj.optDouble("lat", 0.0),
                        obj.optDouble("lng", 0.0),
                        stockMap
                ));
            }
        } catch (Exception ignored) {
        }
        return banks;
    }
}
