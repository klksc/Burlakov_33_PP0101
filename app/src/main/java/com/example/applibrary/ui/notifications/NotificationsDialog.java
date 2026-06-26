package com.example.applibrary.ui.notifications;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.applibrary.LibraryApplication;
import com.example.applibrary.R;
import com.example.applibrary.data.repository.ApiResult;
import com.example.applibrary.databinding.DialogNotificationsBinding;
import com.google.android.material.snackbar.Snackbar;

public class NotificationsDialog extends DialogFragment {

    private DialogNotificationsBinding binding;
    private NotificationListAdapter adapter;

    public static NotificationsDialog newInstance() {
        return new NotificationsDialog();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogNotificationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        if (dialog.getWindow() != null) {
            dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        }
        return dialog;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new NotificationListAdapter();
        binding.recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recycler.setAdapter(adapter);
        binding.btnClose.setOnClickListener(v -> dismiss());
        loadNotifications();
    }

    private void loadNotifications() {
        binding.progress.setVisibility(View.VISIBLE);
        binding.textEmpty.setVisibility(View.GONE);
        binding.recycler.setVisibility(View.GONE);
        new Thread(() -> {
            ApiResult<com.example.applibrary.data.remote.dto.DashboardDtos.DashboardResponse> result =
                    ((LibraryApplication) requireActivity().getApplication())
                            .getAppContainer()
                            .getDashboardRepository()
                            .loadDashboard();
            requireActivity().runOnUiThread(() -> {
                if (binding == null) {
                    return;
                }
                binding.progress.setVisibility(View.GONE);
                if (result instanceof ApiResult.Success) {
                    var dash = ((ApiResult.Success<com.example.applibrary.data.remote.dto.DashboardDtos.DashboardResponse>) result)
                            .getData();
                    if (dash.notifications != null && !dash.notifications.isEmpty()) {
                        adapter.submit(dash.notifications);
                        binding.recycler.setVisibility(View.VISIBLE);
                        return;
                    }
                } else if (result instanceof ApiResult.Error) {
                    Snackbar.make(binding.getRoot(),
                            ((ApiResult.Error<com.example.applibrary.data.remote.dto.DashboardDtos.DashboardResponse>) result)
                                    .getMessage(),
                            Snackbar.LENGTH_LONG).show();
                }
                binding.textEmpty.setVisibility(View.VISIBLE);
            });
        }).start();
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog == null || dialog.getWindow() == null) {
            return;
        }
        var metrics = getResources().getDisplayMetrics();
        int width = (int) (metrics.widthPixels * 0.94f);
        int height = (int) (metrics.heightPixels * 0.78f);
        dialog.getWindow().setLayout(width, height);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
