package com.example.applibrary.ui.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.applibrary.LibraryApplication;
import com.example.applibrary.MainActivity;
import com.example.applibrary.R;
import com.example.applibrary.data.remote.dto.DashboardDtos;
import com.example.applibrary.data.repository.ApiResult;
import com.example.applibrary.databinding.FragmentMainBinding;
import com.example.applibrary.ui.notifications.NotificationsDialog;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.badge.BadgeUtils;

public class MainFragment extends Fragment {

    private FragmentMainBinding binding;
    private BadgeDrawable notificationBadge;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMainBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        NavHostFragment navHost = (NavHostFragment) getChildFragmentManager()
                .findFragmentById(R.id.main_nav_host);
        if (navHost == null) return;
        NavController navController = navHost.getNavController();
        NavigationUI.setupWithNavController(binding.bottomNav, navController);
        NavigationUI.setupWithNavController(binding.toolbar, navController);

        binding.bottomNav.setOnItemReselectedListener(item -> {});

        binding.toolbar.inflateMenu(R.menu.menu_toolbar);
        notificationBadge = BadgeDrawable.create(requireContext());
        notificationBadge.setVisible(false);
        BadgeUtils.attachBadgeDrawable(notificationBadge, binding.toolbar, R.id.action_notifications);
        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_notifications) {
                NotificationsDialog.newInstance().show(getChildFragmentManager(), "notifications");
                return true;
            }
            return false;
        });

        view.postDelayed(() -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).requestNotificationPermissionIfNeeded();
            }
        }, 600);
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshNotificationBadge();
    }

    private void refreshNotificationBadge() {
        if (binding == null || notificationBadge == null) {
            return;
        }
        var app = (LibraryApplication) requireActivity().getApplication();
        if (!app.getAppContainer().getAuthRepository().isLoggedIn()) {
            return;
        }
        new Thread(() -> {
            ApiResult<DashboardDtos.DashboardResponse> result =
                    app.getAppContainer().getDashboardRepository().loadDashboard();
            int count = 0;
            if (result instanceof ApiResult.Success) {
                DashboardDtos.DashboardResponse dash =
                        ((ApiResult.Success<DashboardDtos.DashboardResponse>) result).getData();
                if (dash.notifications != null) {
                    count = dash.notifications.size();
                }
            }
            int finalCount = count;
            requireActivity().runOnUiThread(() -> {
                if (notificationBadge == null) {
                    return;
                }
                if (finalCount > 0) {
                    notificationBadge.setNumber(finalCount);
                    notificationBadge.setVisible(true);
                } else {
                    notificationBadge.clearNumber();
                    notificationBadge.setVisible(false);
                }
            });
        }).start();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        notificationBadge = null;
        binding = null;
    }
}
