package com.example.agenfree;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agenfree.databinding.ItemSearchServiceBinding;

import java.util.ArrayList;
import java.util.List;

public class SearchServiceAdapter extends RecyclerView.Adapter<SearchServiceAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(SearchServiceItem item);
    }

    private final List<SearchServiceItem> itemList = new ArrayList<>();
    private final OnItemClickListener listener;

    public SearchServiceAdapter(List<SearchServiceItem> items, OnItemClickListener listener) {
        if (items != null) {
            this.itemList.addAll(items);
        }
        this.listener = listener;
    }

    public void updateList(List<SearchServiceItem> newList) {
        this.itemList.clear();
        if (newList != null) {
            this.itemList.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSearchServiceBinding binding = ItemSearchServiceBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SearchServiceItem item = itemList.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemSearchServiceBinding binding;

        public ViewHolder(@NonNull ItemSearchServiceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(SearchServiceItem item, OnItemClickListener listener) {
            binding.txtServiceName.setText(item.getName());
            binding.txtServiceLocation.setText(item.getLocation());
            binding.txtServicePrice.setText(item.getPrice());
            binding.imgService.setImageResource(item.getImageRes());

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            });
        }
    }
}
