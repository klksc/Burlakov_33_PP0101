package com.example.applibrary.ui.loans;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.applibrary.R;
import com.example.applibrary.data.remote.dto.LoanDtos;
import com.example.applibrary.databinding.ItemLoanBinding;

import java.util.ArrayList;
import java.util.List;

public class LoanListAdapter extends RecyclerView.Adapter<LoanListAdapter.Holder> {

    private static final int MAX_RENEWALS = 2;

    public interface OnRenewListener {
        void onRenew(LoanDtos.LoanItem loan);
    }

    private final List<LoanDtos.LoanItem> items = new ArrayList<>();
    private boolean showRenew;
    private final OnRenewListener renewListener;

    public LoanListAdapter(boolean showRenew, OnRenewListener renewListener) {
        this.showRenew = showRenew;
        this.renewListener = renewListener;
    }

    public void setShowRenew(boolean showRenew) {
        this.showRenew = showRenew;
    }

    public void submit(List<LoanDtos.LoanItem> loans) {
        items.clear();
        if (loans != null) items.addAll(loans);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemLoanBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class Holder extends RecyclerView.ViewHolder {
        private final ItemLoanBinding binding;

        Holder(ItemLoanBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(LoanDtos.LoanItem loan) {
            var context = binding.getRoot().getContext();
            binding.textTitle.setText(loan.bookTitle != null ? loan.bookTitle : "");
            if (loan.authorName != null && !loan.authorName.isEmpty()) {
                binding.textAuthor.setVisibility(View.VISIBLE);
                binding.textAuthor.setText(context.getString(R.string.loan_author, loan.authorName));
            } else {
                binding.textAuthor.setVisibility(View.GONE);
            }

            String bookMeta = buildBookMeta(loan);
            if (bookMeta.isEmpty()) {
                binding.textBookMeta.setVisibility(View.GONE);
            } else {
                binding.textBookMeta.setVisibility(View.VISIBLE);
                binding.textBookMeta.setText(bookMeta);
            }

            if ("RETURNED".equals(loan.status)) {
                binding.textDates.setText(context.getString(
                        R.string.loan_dates_returned, loan.loanDate, loan.returnedAt));
            } else {
                binding.textDates.setText(context.getString(
                        R.string.loan_dates_active, loan.loanDate, loan.dueDate));
            }

            if ("ACTIVE".equals(loan.status)) {
                binding.textRenewals.setVisibility(View.VISIBLE);
                binding.textRenewals.setText(context.getString(
                        R.string.loan_renewals_used, loan.renewalCount, MAX_RENEWALS));
            } else {
                binding.textRenewals.setVisibility(View.GONE);
            }

            String status;
            if (loan.overdue) {
                status = context.getString(R.string.loan_overdue);
            } else if ("RETURNED".equals(loan.status)) {
                status = context.getString(R.string.loan_returned);
            } else {
                status = context.getString(R.string.loan_active);
            }
            binding.textStatus.setText(status);

            boolean showBtn = showRenew && loan.canRenew;
            binding.btnRenew.setVisibility(showBtn ? View.VISIBLE : View.GONE);
            binding.btnRenew.setOnClickListener(v -> {
                if (renewListener != null) renewListener.onRenew(loan);
            });
        }

        private String buildBookMeta(LoanDtos.LoanItem loan) {
            var context = binding.getRoot().getContext();
            StringBuilder meta = new StringBuilder();
            if (loan.publicationYear != null && loan.publicationYear > 0) {
                meta.append(context.getString(R.string.book_detail_year, loan.publicationYear));
            }
            if (loan.isbn != null && !loan.isbn.isBlank()) {
                if (meta.length() > 0) {
                    meta.append(" · ");
                }
                meta.append(context.getString(R.string.book_detail_isbn, loan.isbn));
            }
            if (loan.inventoryNumber != null && !loan.inventoryNumber.isBlank()) {
                if (meta.length() > 0) {
                    meta.append(" · ");
                }
                meta.append(context.getString(R.string.loan_inventory, loan.inventoryNumber));
            }
            return meta.toString();
        }
    }
}
