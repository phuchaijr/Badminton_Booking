package com.example.badmintongo;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.badmintongo.databinding.ItemTimeSlotBinding;
import java.util.List;

public class TimeSlotAdapter extends RecyclerView.Adapter<TimeSlotAdapter.SlotViewHolder> {

    private final List<TimeSlot> slotList;
    private final OnSlotSelectionChangedListener listener;

    public interface OnSlotSelectionChangedListener {
        void onSelectionChanged(int totalSelected, int totalPrice);
    }

    public TimeSlotAdapter(List<TimeSlot> slotList, OnSlotSelectionChangedListener listener) {
        this.slotList = slotList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SlotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTimeSlotBinding binding = ItemTimeSlotBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new SlotViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SlotViewHolder holder, int position) {
        TimeSlot slot = slotList.get(position);
        holder.binding.tvTime.setText(slot.getTimeRange());

        if (slot.isPast()) {
            holder.binding.getRoot().setAlpha(0.28f);
            holder.binding.getRoot().setSelected(false);
            holder.binding.getRoot().setClickable(false);
            holder.binding.tvTime.setTextColor(Color.parseColor("#828A7F"));
            holder.binding.tvPrice.setText("Đã qua");
            holder.binding.tvPrice.setTextColor(Color.parseColor("#6A7266"));
            holder.binding.getRoot().setOnClickListener(null);
        } else if (slot.isBooked()) {
            holder.binding.getRoot().setAlpha(0.42f);
            holder.binding.getRoot().setSelected(false);
            holder.binding.getRoot().setClickable(false);
            holder.binding.tvTime.setTextColor(Color.parseColor("#828A7F"));
            holder.binding.tvPrice.setText("Đã đặt");
            holder.binding.tvPrice.setTextColor(Color.parseColor("#FF6E6E"));
            holder.binding.getRoot().setOnClickListener(null);
        } else {
            holder.binding.getRoot().setAlpha(1.0f);
            holder.binding.getRoot().setSelected(slot.isSelected());
            holder.binding.getRoot().setClickable(true);
            holder.binding.tvPrice.setText((slot.getPrice() / 1000) + "k");

            if (slot.isSelected()) {
                int darkText = Color.parseColor("#0B0E09");
                holder.binding.tvTime.setTextColor(darkText);
                holder.binding.tvPrice.setTextColor(darkText);
            } else {
                holder.binding.tvTime.setTextColor(Color.WHITE);
                holder.binding.tvPrice.setTextColor(Color.parseColor("#828A7F"));
            }

            holder.binding.getRoot().setOnClickListener(v -> {
                int adapterPos = holder.getAdapterPosition();
                if (adapterPos == RecyclerView.NO_POSITION) return;
                TimeSlot clicked = slotList.get(adapterPos);
                if (!clicked.isAvailable()) return;
                clicked.setSelected(!clicked.isSelected());
                notifyItemChanged(adapterPos);
                calculateTotal();
            });
        }
    }

    private void calculateTotal() {
        int count = 0;
        int total = 0;
        for (TimeSlot s : slotList) {
            if (s.isSelected()) {
                count++;
                total += s.getPrice();
            }
        }
        if (listener != null) {
            listener.onSelectionChanged(count, total);
        }
    }

    @Override
    public int getItemCount() {
        return slotList != null ? slotList.size() : 0;
    }

    static class SlotViewHolder extends RecyclerView.ViewHolder {
        ItemTimeSlotBinding binding;

        SlotViewHolder(ItemTimeSlotBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
