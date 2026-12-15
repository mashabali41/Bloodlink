package com.bloodlink.app.ui.banks;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bloodlink.app.R;
import com.bloodlink.app.databinding.ItemBloodBankBinding;
import com.bloodlink.app.model.BloodBank;
import com.bloodlink.app.utils.Constants;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * RecyclerView adapter for Blood Bank cards displaying city, phone,
 * per-blood-group unit stock chips, Call, and Directions actions.
 */
public class BloodBankAdapter extends RecyclerView.Adapter<BloodBankAdapter.BankViewHolder> {

    public interface OnBankActionListener {
        void onCallBank(BloodBank bank);
        void onDirectionsBank(BloodBank bank);
    }

    private final List<BloodBank> items = new ArrayList<>();
    private final OnBankActionListener listener;

    public BloodBankAdapter(OnBankActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<BloodBank> banks) {
        items.clear();
        if (banks != null) {
            items.addAll(banks);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BankViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBloodBankBinding binding = ItemBloodBankBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new BankViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BankViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class BankViewHolder extends RecyclerView.ViewHolder {
        private final ItemBloodBankBinding binding;

        BankViewHolder(ItemBloodBankBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(BloodBank bank) {
            Context ctx = binding.getRoot().getContext();
            binding.tvBankName.setText(bank.getName());
            String cityPhone = (bank.getCity() != null ? bank.getCity() : "")
                    + " • " + (bank.getPhone() != null ? bank.getPhone() : "");
            binding.tvBankCityPhone.setText(cityPhone);

            binding.chipGroupStock.removeAllViews();
            Map<String, Integer> stock = bank.getStock();
            for (String group : Constants.BLOOD_GROUPS) {
                int qty = stock != null && stock.containsKey(group) && stock.get(group) != null
                        ? stock.get(group) : 0;
                Chip chip = new Chip(ctx);
                chip.setText(ctx.getString(R.string.bank_stock_chip, group, qty));
                chip.setClickable(false);
                chip.setCheckable(false);
                chip.setChipBackgroundColor(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, qty > 0 ? R.color.blood_red_container : R.color.app_surface_variant)));
                chip.setTextColor(ContextCompat.getColor(
                        ctx, qty > 0 ? R.color.blood_red_primary : R.color.text_secondary));
                binding.chipGroupStock.addView(chip);
            }

            binding.btnBankCall.setOnClickListener(v -> {
                if (listener != null) listener.onCallBank(bank);
            });
            binding.btnBankDirections.setOnClickListener(v -> {
                if (listener != null) listener.onDirectionsBank(bank);
            });
        }
    }
}
