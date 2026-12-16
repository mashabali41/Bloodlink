package com.bloodlink.app.ui.banks;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bloodlink.app.R;
import com.bloodlink.app.databinding.FragmentBanksBinding;
import com.bloodlink.app.model.BloodBank;
import com.bloodlink.app.utils.Resource;
import com.bloodlink.app.viewmodel.BanksViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Displays the searchable Blood Banks Directory and provides navigation to the Map screen.
 */
public class BanksFragment extends Fragment implements BloodBankAdapter.OnBankActionListener {

    private FragmentBanksBinding binding;
    private BanksViewModel viewModel;
    private BloodBankAdapter adapter;
    private List<BloodBank> allBanks = new ArrayList<>();
    private String selectedBloodGroup = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBanksBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(BanksViewModel.class);
        viewModel.loadBloodBanks(requireContext());

        adapter = new BloodBankAdapter(this);
        binding.rvBanks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvBanks.setAdapter(adapter);

        binding.btnOpenMap.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.action_banks_to_map));

        binding.etSearchBankCity.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterBanks(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.chipGroupBankStock.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedBloodGroup = "";
            } else {
                int id = checkedIds.get(0);
                if (id == R.id.chipBankAll) {
                    selectedBloodGroup = "";
                } else {
                    Chip chip = group.findViewById(id);
                    selectedBloodGroup = chip != null ? chip.getText().toString() : "";
                }
            }
            String q = binding.etSearchBankCity.getText() != null
                    ? binding.etSearchBankCity.getText().toString() : "";
            filterBanks(q);
        });

        observeData();
    }

    private void observeData() {
        viewModel.getBloodBanks().observe(getViewLifecycleOwner(), res -> {
            if (res == null) return;
            if (res.getStatus() == Resource.Status.LOADING) {
                binding.progressBanks.setVisibility(View.VISIBLE);
                binding.layoutEmptyBanks.setVisibility(View.GONE);
            } else if (res.getStatus() == Resource.Status.SUCCESS) {
                binding.progressBanks.setVisibility(View.GONE);
                allBanks = res.getData() != null ? res.getData() : new ArrayList<>();
                String query = binding.etSearchBankCity.getText() != null
                        ? binding.etSearchBankCity.getText().toString() : "";
                filterBanks(query);
            } else if (res.getStatus() == Resource.Status.ERROR) {
                binding.progressBanks.setVisibility(View.GONE);
                String err = res.getMessage() != null ? res.getMessage() : getString(R.string.err_generic);
                Snackbar.make(binding.getRoot(), err, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void filterBanks(String query) {
        String q = query.trim().toLowerCase();
        List<BloodBank> filtered = new ArrayList<>();
        for (BloodBank bank : allBanks) {
            if (bank == null) continue;
            if (!selectedBloodGroup.isEmpty()) {
                Map<String, Integer> stock = bank.getStock();
                Integer units = stock != null ? stock.get(selectedBloodGroup) : null;
                if (units == null || units <= 0) {
                    continue;
                }
            }
            if (q.isEmpty()) {
                filtered.add(bank);
            } else {
                String city = bank.getCity() != null ? bank.getCity().toLowerCase() : "";
                String name = bank.getName() != null ? bank.getName().toLowerCase() : "";
                if (city.contains(q) || name.contains(q)) {
                    filtered.add(bank);
                }
            }
        }
        adapter.submitList(filtered);
        binding.layoutEmptyBanks.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onCallBank(BloodBank bank) {
        if (bank.getPhone() == null || bank.getPhone().trim().isEmpty()) {
            Snackbar.make(binding.getRoot(), R.string.err_invalid_phone, Snackbar.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL,
                    Uri.parse("tel:" + bank.getPhone().trim()));
            startActivity(intent);
        } catch (Exception e) {
            Snackbar.make(binding.getRoot(), R.string.err_no_dialer, Snackbar.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDirectionsBank(BloodBank bank) {
        try {
            String uri = "geo:" + bank.getLat() + "," + bank.getLng()
                    + "?q=" + bank.getLat() + "," + bank.getLng()
                    + "(" + Uri.encode(bank.getName()) + ")";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            startActivity(intent);
        } catch (Exception e) {
            Snackbar.make(binding.getRoot(), R.string.err_no_maps, Snackbar.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
