package com.pikcn.defendroid.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pikcn.defendroid.databinding.FragmentAdvisoryEmptyBinding;

public final class AdvisoryEmptyStateRecyclerViewAdapter
        extends RecyclerView.Adapter<AdvisoryEmptyStateRecyclerViewAdapter.ViewHolder> {
    private final boolean visible;
    @NonNull
    private final CharSequence title;
    @NonNull
    private final CharSequence description;

    public AdvisoryEmptyStateRecyclerViewAdapter(final boolean visible,
                                                 @NonNull final CharSequence title,
                                                 @NonNull final CharSequence description) {
        this.visible = visible;
        this.title = title;
        this.description = description;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull final ViewGroup parent, final int viewType) {
        return new ViewHolder(FragmentAdvisoryEmptyBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, final int position) {
        holder.binding.emptyTitle.setText(title);
        holder.binding.emptyDescription.setText(description);
    }

    @Override
    public int getItemCount() {
        return visible ? 1 : 0;
    }

    static final class ViewHolder extends RecyclerView.ViewHolder {
        @NonNull
        final FragmentAdvisoryEmptyBinding binding;

        ViewHolder(@NonNull final FragmentAdvisoryEmptyBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
