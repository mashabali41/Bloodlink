package com.bloodlink.app.ui.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bloodlink.app.R;
import com.bloodlink.app.databinding.DialogEditStockBinding;
import com.bloodlink.app.databinding.FragmentAdminBinding;
import com.bloodlink.app.model.BloodBank;
import com.bloodlink.app.model.BloodRequest;
import com.bloodlink.app.ui.requests.RequestAdapter;
import com.bloodlink.app.utils.Resource;
import com.bloodlink.app.viewmodel.AdminViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;

import java.util.HashMap;
import java.util.Map;

/**
 * Admin management console allowing verification of donors, deletion of invalid
 * blood requests, seeding sample blood banks, and editing blood bank inventory.
 */
public class AdminFragment extends Fragment {

    private FragmentAdminBinding binding;
    private AdminViewModel viewModel;

    private AdminDonorAdapter donorAdapter;
    private RequestAdapter requestAdapter;
    private AdminBankAdapter bankAdapter;
    private int currentTab = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AdminViewModel.class);
        viewModel.startObserving(requireContext());

        setupAdapters();
        setupTabs();
        observeData();

        binding.btnSeedBanks.setOnClickListener(v ->
                viewModel.seedSampleBanks(requireContext()).observe(getViewLifecycleOwner(), res -> {
                    if (res == null) return;
                    if (res.getStatus() == Resource.Status.SUCCESS && Boolean.TRUE.equals(res.getData())) {
                        Snackbar.make(binding.getRoot(), R.string.msg_banks_seeded, Snackbar.LENGTH_SHORT).show();
                    } else if (res.getStatus() == Resource.Status.ERROR) {
                        String err = res.getMessage() != null ? res.getMessage() : getString(R.string.err_generic);
                        Snackbar.make(binding.getRoot(), err, Snackbar.LENGTH_LONG).show();
                    }
                }));
    }

    private void setupAdapters() {
        donorAdapter = new AdminDonorAdapter((user, verified) ->
                viewModel.setDonorVerified(user.getUid(), verified).observe(getViewLifecycleOwner(), res -> {
                    if (res != null && res.getStatus() == Resource.Status.SUCCESS
                            && Boolean.TRUE.equals(res.getData())) {
                        Snackbar.make(binding.getRoot(), R.string.msg_donor_verify_updated, Snackbar.LENGTH_SHORT).show();
                    }
                }));

        requestAdapter = new RequestAdapter(null, true, new RequestAdapter.OnRequestActionListener() {
            @Override
            public void onCall(BloodRequest request) {
                if (request.getContact() == null) return;
                try {
                    startActivity(new Intent(Intent.ACTION_DIAL,
                            Uri.parse("tel:" + request.getContact().trim())));
                } catch (Exception ignored) {
                }
            }

            @Override
            public void onShare(BloodRequest request) {
            }

            @Override
            public void onAccept(BloodRequest request) {
            }

            @Override
            public void onFulfill(BloodRequest request) {
            }

            @Override
            public void onDelete(BloodRequest request) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.dialog_delete_request_title)
                        .setMessage(R.string.dialog_delete_request_msg)
                        .setPositiveButton(R.string.btn_delete, (d, w) ->
                                viewModel.deleteRequest(request.getId()).observe(getViewLifecycleOwner(), res -> {
                                    if (res != null && res.getStatus() == Resource.Status.SUCCESS
                                            && Boolean.TRUE.equals(res.getData())) {
                                        Snackbar.make(binding.getRoot(), R.string.msg_request_deleted, Snackbar.LENGTH_SHORT).show();
                                    }
                                }))
                        .setNegativeButton(R.string.btn_cancel, null)
                        .show();
            }
        });

        bankAdapter = new AdminBankAdapter(this::showEditStockDialog);

        binding.rvAdmin.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvAdmin.setAdapter(donorAdapter);
    }

    private void setupTabs() {
        binding.tabLayoutAdmin.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                switchAdapterForTab();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
    }

    private void switchAdapterForTab() {
        if (currentTab == 0) {
            binding.btnSeedBanks.setVisibility(View.GONE);
            binding.rvAdmin.setAdapter(donorAdapter);
        } else if (currentTab == 1) {
            binding.btnSeedBanks.setVisibility(View.GONE);
            binding.rvAdmin.setAdapter(requestAdapter);
        } else {
            binding.btnSeedBanks.setVisibility(View.VISIBLE);
            binding.rvAdmin.setAdapter(bankAdapter);
        }
    }

    private void observeData() {
        viewModel.getAllUsers().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.getStatus() == Resource.Status.SUCCESS) {
                donorAdapter.submitList(res.getData());
            }
        });

        viewModel.getAllRequests().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.getStatus() == Resource.Status.SUCCESS) {
                requestAdapter.submitList(res.getData());
            }
        });

        viewModel.getAllBanks().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.getStatus() == Resource.Status.SUCCESS) {
                bankAdapter.submitList(res.getData());
            }
        });
    }

    private void showEditStockDialog(BloodBank bank) {
        DialogEditStockBinding dialogBinding = DialogEditStockBinding.inflate(getLayoutInflater());
        Map<String, Integer> current = bank.getStock() != null ? bank.getStock() : new HashMap<>();

        dialogBinding.etStockAPos.setText(String.valueOf(getStockVal(current, "A+")));
        dialogBinding.etStockANeg.setText(String.valueOf(getStockVal(current, "A-")));
        dialogBinding.etStockBPos.setText(String.valueOf(getStockVal(current, "B+")));
        dialogBinding.etStockBNeg.setText(String.valueOf(getStockVal(current, "B-")));
        dialogBinding.etStockABPos.setText(String.valueOf(getStockVal(current, "AB+")));
        dialogBinding.etStockABNeg.setText(String.valueOf(getStockVal(current, "AB-")));
        dialogBinding.etStockOPos.setText(String.valueOf(getStockVal(current, "O+")));
        dialogBinding.etStockONeg.setText(String.valueOf(getStockVal(current, "O-")));

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.dialog_edit_stock_title, bank.getName()))
                .setView(dialogBinding.getRoot())
                .setPositiveButton(R.string.btn_save, (dialog, which) -> {
                    Map<String, Integer> updated = new HashMap<>();
                    updated.put("A+", parseIntSafe(dialogBinding.etStockAPos.getText()));
                    updated.put("A-", parseIntSafe(dialogBinding.etStockANeg.getText()));
                    updated.put("B+", parseIntSafe(dialogBinding.etStockBPos.getText()));
                    updated.put("B-", parseIntSafe(dialogBinding.etStockBNeg.getText()));
                    updated.put("AB+", parseIntSafe(dialogBinding.etStockABPos.getText()));
                    updated.put("AB-", parseIntSafe(dialogBinding.etStockABNeg.getText()));
                    updated.put("O+", parseIntSafe(dialogBinding.etStockOPos.getText()));
                    updated.put("O-", parseIntSafe(dialogBinding.etStockONeg.getText()));

                    viewModel.updateBankStock(bank.getId(), updated)
                            .observe(getViewLifecycleOwner(), res -> {
                                if (res == null) return;
                                if (res.getStatus() == Resource.Status.SUCCESS && Boolean.TRUE.equals(res.getData())) {
                                    Snackbar.make(binding.getRoot(), R.string.msg_stock_updated, Snackbar.LENGTH_SHORT).show();
                                } else if (res.getStatus() == Resource.Status.ERROR) {
                                    String err = res.getMessage() != null ? res.getMessage() : getString(R.string.err_generic);
                                    Snackbar.make(binding.getRoot(), err, Snackbar.LENGTH_LONG).show();
                                }
                            });
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private int getStockVal(Map<String, Integer> map, String key) {
        Integer val = map.get(key);
        return val != null ? val : 0;
    }

    private int parseIntSafe(CharSequence text) {
        if (text == null) return 0;
        try {
            return Math.max(0, Integer.parseInt(text.toString().trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
