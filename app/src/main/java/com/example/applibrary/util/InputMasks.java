package com.example.applibrary.util;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.fragment.app.Fragment;

import com.example.applibrary.R;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public final class InputMasks {

    private static final Locale RU = new Locale("ru");
    private static final DateTimeFormatter API_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", RU);

    private InputMasks() {}

    public static void attachPhoneMask(EditText field) {
        field.addTextChangedListener(new PhoneMaskWatcher(field));
    }

    public static void attachBirthDateMask(Fragment fragment, EditText field) {
        field.addTextChangedListener(new DateMaskWatcher());
        field.setFocusable(false);
        field.setClickable(true);
        Runnable showPicker = () -> showRussianDatePicker(fragment, field);
        field.setOnClickListener(v -> showPicker.run());
    }

    public static String normalizePhone(String raw) {
        if (raw == null) return "";
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() == 11 && digits.startsWith("8")) {
            digits = "7" + digits.substring(1);
        }
        if (digits.length() == 10 && digits.startsWith("9")) {
            digits = "7" + digits;
        }
        if (digits.isEmpty()) return "";
        return "+" + digits;
    }

    public static String toApiDate(String displayDdMmYyyy) {
        if (displayDdMmYyyy == null || displayDdMmYyyy.isBlank()) return "";
        String trimmed = displayDdMmYyyy.trim();
        if (trimmed.matches("\\d{4}-\\d{2}-\\d{2}")) {
            try {
                LocalDate.parse(trimmed, API_DATE);
                return trimmed;
            } catch (DateTimeParseException ignored) {
            }
        }
        String digits = trimmed.replaceAll("\\D", "");
        if (digits.length() != 8) return "";
        String iso = digits.substring(4) + "-" + digits.substring(2, 4) + "-" + digits.substring(0, 2);
        try {
            LocalDate.parse(iso, API_DATE);
            return iso;
        } catch (DateTimeParseException e) {
            return "";
        }
    }

    public static String formatBirthDateDisplay(String iso) {
        if (iso == null || iso.isBlank()) return "—";
        try {
            return DISPLAY_DATE.format(LocalDate.parse(iso, API_DATE));
        } catch (DateTimeParseException e) {
            return iso;
        }
    }

    public static String formatQrValidUntil(long expEpochSeconds) {
        if (expEpochSeconds <= 0) return "—";
        return DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", RU)
                .format(Instant.ofEpochSecond(expEpochSeconds).atZone(ZoneId.systemDefault()));
    }

    private static void showRussianDatePicker(Fragment fragment, EditText field) {
        LocalDate initial = parseInitialDate(field.getText() != null ? field.getText().toString() : "");
        long selection = initial.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();

        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setEnd(System.currentTimeMillis())
                .setStart(LocalDate.of(1920, 1, 1)
                        .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli())
                .build();

        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(fragment.getString(R.string.birth_date_picker_title))
                .setSelection(selection)
                .setCalendarConstraints(constraints)
                .build();

        picker.addOnPositiveButtonClickListener(millis -> {
            LocalDate date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate();
            field.setText(String.format(RU, "%02d.%02d.%04d",
                    date.getDayOfMonth(), date.getMonthValue(), date.getYear()));
        });
        picker.show(fragment.getParentFragmentManager(), "birth_date_picker");
    }

    private static LocalDate parseInitialDate(String display) {
        String api = toApiDate(display);
        if (api.isEmpty()) {
            return LocalDate.of(1995, 1, 1);
        }
        return LocalDate.parse(api, API_DATE);
    }

    private static final class PhoneMaskWatcher implements TextWatcher {
        private final EditText field;
        private boolean updating;

        PhoneMaskWatcher(EditText field) {
            this.field = field;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void afterTextChanged(Editable s) {
            if (updating) return;
            updating = true;
            String digits = s.toString().replaceAll("\\D", "");
            if (digits.startsWith("8")) digits = "7" + digits.substring(1);
            if (digits.length() > 11) digits = digits.substring(0, 11);
            StringBuilder formatted = new StringBuilder("+7");
            if (digits.length() > 1) {
                String rest = digits.startsWith("7") ? digits.substring(1) : digits;
                if (!rest.isEmpty()) formatted.append(" (").append(rest.substring(0, Math.min(3, rest.length())));
                if (rest.length() > 3) formatted.append(") ").append(rest.substring(3, Math.min(6, rest.length())));
                if (rest.length() > 6) formatted.append("-").append(rest.substring(6, Math.min(8, rest.length())));
                if (rest.length() > 8) formatted.append("-").append(rest.substring(8, Math.min(10, rest.length())));
            }
            field.setText(formatted.toString());
            field.setSelection(field.getText().length());
            updating = false;
        }
    }

    private static final class DateMaskWatcher implements TextWatcher {
        private boolean updating;

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void afterTextChanged(Editable s) {
            if (updating) return;
            updating = true;
            String digits = s.toString().replaceAll("\\D", "");
            if (digits.length() > 8) digits = digits.substring(0, 8);
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < digits.length(); i++) {
                out.append(digits.charAt(i));
                if (i == 1 || i == 3) out.append('.');
            }
            s.replace(0, s.length(), out.toString());
            updating = false;
        }
    }
}
