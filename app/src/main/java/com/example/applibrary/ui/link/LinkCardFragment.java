package com.example.applibrary.ui.link;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.applibrary.LibraryApplication;
import com.example.applibrary.R;
import com.example.applibrary.data.remote.dto.AuthDtos;
import com.example.applibrary.data.repository.ApiResult;
import com.example.applibrary.databinding.FragmentLinkCardBinding;
import com.example.applibrary.util.InputMasks;
import com.example.applibrary.util.ServerUrlStorage;
import com.google.android.material.snackbar.Snackbar;

public class LinkCardFragment extends Fragment {

    private FragmentLinkCardBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLinkCardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        var repo = ((LibraryApplication) requireActivity().getApplication())
                .getAppContainer().getRegistrationRepository();
        var auth = ((LibraryApplication) requireActivity().getApplication())
                .getAppContainer().getAuthRepository();

        InputMasks.attachBirthDateMask(this, binding.inputBirth);
        binding.layoutBirth.setEndIconOnClickListener(v -> binding.inputBirth.performClick());

        binding.btnSubmit.setOnClickListener(v -> {
            String card = text(binding.inputCard).replaceAll("\\D", "");
            String birthApi = InputMasks.toApiDate(text(binding.inputBirth));
            String pass = text(binding.inputPassword);
            String confirm = text(binding.inputPasswordConfirm);

            if (birthApi.isEmpty()) {
                Snackbar.make(binding.getRoot(), R.string.birth_date_invalid, Snackbar.LENGTH_SHORT).show();
                return;
            }
            if (pass.length() < 8) {
                Snackbar.make(binding.getRoot(), R.string.password_too_short, Snackbar.LENGTH_SHORT).show();
                return;
            }
            if (!pass.equals(confirm)) {
                Snackbar.make(binding.getRoot(), R.string.password_mismatch, Snackbar.LENGTH_SHORT).show();
                return;
            }
            if (!pass.matches(".*[A-Za-zА-Яа-я].*") || !pass.matches(".*\\d.*")) {
                Snackbar.make(binding.getRoot(), R.string.password_weak, Snackbar.LENGTH_LONG).show();
                return;
            }

            binding.btnSubmit.setEnabled(false);

            var app = (LibraryApplication) requireActivity().getApplication();
            new Thread(() -> {
                if (ServerUrlStorage.isCloudUrl(
                        app.getAppContainer().getServerUrlStorage().getEffectiveBaseUrl())) {
                    app.getAppContainer().getHealthRepository().warmUpBlocking();
                }
                ApiResult<?> verify = repo.verifyCard(card);
                if (verify instanceof ApiResult.Error) {
                    showError(((ApiResult.Error<?>) verify).getMessage());
                    return;
                }
                ApiResult<AuthDtos.LoginResponse> link = repo.linkCard(card, birthApi, pass, confirm);
                if (link instanceof ApiResult.Success) {
                    auth.persistSession(((ApiResult.Success<AuthDtos.LoginResponse>) link).getData());
                    requireActivity().runOnUiThread(() ->
                            Navigation.findNavController(binding.getRoot())
                                    .navigate(R.id.action_link_to_main));
                } else if (link instanceof ApiResult.Error) {
                    showError(((ApiResult.Error<AuthDtos.LoginResponse>) link).getMessage());
                }
            }).start();
        });
    }

    private void showError(String msg) {
        requireActivity().runOnUiThread(() -> {
            binding.btnSubmit.setEnabled(true);
            Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
        });
    }

    private static String text(com.google.android.material.textfield.TextInputEditText edit) {
        return edit.getText() != null ? edit.getText().toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
