package com.bloodlink.app.ui.admin;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bloodlink.app.databinding.ItemAdminDonorBinding;
import com.bloodlink.app.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Admin RecyclerView adapter listing users/donors with a Verify/Unverify toggle switch.
 */
public class AdminDonorAdapter extends RecyclerView.Adapter<AdminDonorAdapter.AdminDonorViewHolder> {

    public interface OnVerifyToggleListener {
        void onToggleVerify(User user, boolean verified);
    }

    private final List<User> users = new ArrayList<>();
    private final OnVerifyToggleListener listener;

    public AdminDonorAdapter(OnVerifyToggleListener listener) {
        this.listener = listener;
    }

    public void submitList(List<User> list) {
        users.clear();
        if (list != null) {
            users.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AdminDonorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminDonorBinding binding = ItemAdminDonorBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new AdminDonorViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminDonorViewHolder holder, int position) {
        holder.bind(users.get(position));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    class AdminDonorViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminDonorBinding binding;

        AdminDonorViewHolder(ItemAdminDonorBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(User user) {
            binding.tvAdminDonorGroup.setText(
                    user.getBloodGroup() != null ? user.getBloodGroup() : "--");
            binding.tvAdminDonorName.setText(user.getName());
            String info = (user.getCity() != null ? user.getCity() : "")
                    + " • " + (user.getPhone() != null ? user.getPhone() : "");
            binding.tvAdminDonorInfo.setText(info);

            binding.switchVerifyDonor.setOnCheckedChangeListener(null);
            binding.switchVerifyDonor.setChecked(user.isVerified());
            binding.switchVerifyDonor.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onToggleVerify(user, isChecked);
                }
            });
        }
    }
}
