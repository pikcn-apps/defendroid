package com.pikcn.defendroid.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pikcn.defendroid.databinding.FragmentAdvisorySummaryBinding;

public final class AdvisorySummaryRecyclerViewAdapter
        extends RecyclerView.Adapter<AdvisorySummaryRecyclerViewAdapter.ViewHolder> {
    @DrawableRes
    private final int iconResource;
    @NonNull
    private final CharSequence title;
    @NonNull
    private final CharSequence count;
    @NonNull
    private final CharSequence description;

    public AdvisorySummaryRecyclerViewAdapter(@DrawableRes final int iconResource,
                                              @NonNull final CharSequence title,
                                              @NonNull final CharSequence count,
                                              @NonNull final CharSequence description) {
        this.iconResource = iconResource;
        this.title = title;
        this.count = count;
        this.description = description;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull final ViewGroup parent, final int viewType) {
        return new ViewHolder(FragmentAdvisorySummaryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, final int position) {
        holder.binding.summaryIcon.setImageResource(iconResource);
        holder.binding.summaryTitle.setText(title);
        holder.binding.summaryCount.setText(count);
        holder.binding.summaryDescription.setText(description);
    }

    @Override
    public int getItemCount() {
        return 1;
    }

    static final class ViewHolder extends RecyclerView.ViewHolder {
        @NonNull
        final FragmentAdvisorySummaryBinding binding;

        ViewHolder(@NonNull final FragmentAdvisorySummaryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
