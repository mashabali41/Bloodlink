package com.bloodlink.app.ui.admin;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bloodlink.app.databinding.ItemAdminBankBinding;
import com.bloodlink.app.model.BloodBank;

import java.util.ArrayList;
import java.util.List;

/**
 * Admin RecyclerView adapter listing blood banks with an Edit Stock button.
 */
public class AdminBankAdapter extends RecyclerView.Adapter<AdminBankAdapter.AdminBankViewHolder> {

    public interface OnEditStockListener {
        void onEditStock(BloodBank bank);
    }

    private final List<BloodBank> banks = new ArrayList<>();
    private final OnEditStockListener listener;

    public AdminBankAdapter(OnEditStockListener listener) {
        this.listener = listener;
    }

    public void submitList(List<BloodBank> list) {
        banks.clear();
        if (list != null) {
            banks.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AdminBankViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminBankBinding binding = ItemAdminBankBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new AdminBankViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminBankViewHolder holder, int position) {
        holder.bind(banks.get(position));
    }

    @Override
    public int getItemCount() {
        return banks.size();
    }

    class AdminBankViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminBankBinding binding;

        AdminBankViewHolder(ItemAdminBankBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(BloodBank bank) {
            binding.tvAdminBankName.setText(bank.getName());
            binding.tvAdminBankCity.setText(bank.getCity() + " • " + bank.getPhone());
            binding.btnEditStock.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditStock(bank);
                }
            });
        }
    }
}
