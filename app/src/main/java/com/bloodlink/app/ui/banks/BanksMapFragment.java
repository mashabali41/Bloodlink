package com.bloodlink.app.ui.banks;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bloodlink.app.R;
import com.bloodlink.app.databinding.FragmentBanksMapBinding;
import com.bloodlink.app.model.BloodBank;
import com.bloodlink.app.utils.Constants;
import com.bloodlink.app.utils.LocationHelper;
import com.bloodlink.app.utils.Resource;
import com.bloodlink.app.viewmodel.BanksViewModel;
import com.google.android.material.snackbar.Snackbar;

import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Marker;

import java.util.List;
import java.util.Map;

/**
 * Displays blood bank locations on an interactive OpenStreetMap (osmdroid) view
 * with marker selection, Call, and Google Maps Directions intents.
 */
public class BanksMapFragment extends Fragment {

    private FragmentBanksMapBinding binding;
    private BanksViewModel viewModel;
    private BloodBank selectedBank;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBanksMapBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(BanksViewModel.class);
        viewModel.loadBloodBanks(requireContext());

        setupMap();
        setupDetailButtons();
        observeBanks();
    }

    private void setupMap() {
        binding.mapView.setTileSource(TileSourceFactory.MAPNIK);
        binding.mapView.setMultiTouchControls(true);
        binding.mapView.getController().setZoom(4.5);
        binding.mapView.getController().setCenter(new GeoPoint(39.8283, -98.5795));
    }

    private void setupDetailButtons() {
        binding.fabMyLocation.setOnClickListener(v -> {
            if (!LocationHelper.hasLocationPermission(requireContext())) {
                Snackbar.make(binding.getRoot(), R.string.location_permission_rationale, Snackbar.LENGTH_SHORT).show();
                return;
            }
            LocationHelper.fetchLastLocation(requireContext(), (lat, lng) -> {
                if (binding == null) return;
                GeoPoint myPoint = new GeoPoint(lat, lng);
                binding.mapView.getController().animateTo(myPoint);
                binding.mapView.getController().setZoom(11.0);
            });
        });

        binding.btnMapCall.setOnClickListener(v -> {
            if (selectedBank == null) return;
            try {
                startActivity(new Intent(Intent.ACTION_DIAL,
                        Uri.parse("tel:" + selectedBank.getPhone())));
            } catch (Exception e) {
                Snackbar.make(binding.getRoot(), R.string.err_no_dialer, Snackbar.LENGTH_SHORT).show();
            }
        });

        binding.btnMapDirections.setOnClickListener(v -> {
            if (selectedBank == null) return;
            try {
                String uri = "geo:" + selectedBank.getLat() + "," + selectedBank.getLng()
                        + "?q=" + selectedBank.getLat() + "," + selectedBank.getLng()
                        + "(" + Uri.encode(selectedBank.getName()) + ")";
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri)));
            } catch (Exception e) {
                Snackbar.make(binding.getRoot(), R.string.err_no_maps, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private void observeBanks() {
        viewModel.getBloodBanks().observe(getViewLifecycleOwner(), res -> {
            if (res == null || res.getStatus() != Resource.Status.SUCCESS || res.getData() == null) {
                return;
            }
            plotMarkers(res.getData());
        });
    }

    private void plotMarkers(List<BloodBank> banks) {
        binding.mapView.getOverlays().clear();
        GeoPoint firstPoint = null;

        for (BloodBank bank : banks) {
            if (bank == null || (bank.getLat() == 0.0 && bank.getLng() == 0.0)) {
                continue;
            }
            GeoPoint point = new GeoPoint(bank.getLat(), bank.getLng());
            if (firstPoint == null) {
                firstPoint = point;
            }
            Marker marker = new Marker(binding.mapView);
            marker.setPosition(point);
            marker.setTitle(bank.getName());
            marker.setIcon(ContextCompat.getDrawable(requireContext(), R.drawable.ic_bank_marker));
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setOnMarkerClickListener((m, mapView) -> {
                showBankDetails(bank);
                mapView.getController().animateTo(point);
                return true;
            });
            binding.mapView.getOverlays().add(marker);
        }

        if (firstPoint != null) {
            binding.mapView.getController().setZoom(5.0);
            binding.mapView.getController().setCenter(firstPoint);
        }
        binding.mapView.invalidate();
    }

    private void showBankDetails(BloodBank bank) {
        selectedBank = bank;
        binding.cardSelectedBank.setVisibility(View.VISIBLE);
        binding.tvMapBankName.setText(bank.getName());
        binding.tvMapBankCity.setText(bank.getCity() + " • " + bank.getPhone());

        StringBuilder sb = new StringBuilder();
        Map<String, Integer> stock = bank.getStock();
        for (String group : Constants.BLOOD_GROUPS) {
            int qty = stock != null && stock.get(group) != null ? stock.get(group) : 0;
            if (sb.length() > 0) sb.append("  ");
            sb.append(group).append(":").append(qty);
        }
        binding.tvMapBankStock.setText(sb.toString());
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {
            binding.mapView.onResume();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (binding != null) {
            binding.mapView.onPause();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
