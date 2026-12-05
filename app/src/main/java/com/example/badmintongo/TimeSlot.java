package com.example.badmintongo;

import java.util.Locale;

public class TimeSlot {
    private final int startHour;
    private final int endHour;
    private final String timeRange;
    private final int price;
    private final boolean isBooked;
    private final boolean isPast;
    private boolean isSelected;

    public TimeSlot(String timeRange, int price, boolean isBooked) {
        this.startHour = parseStartHour(timeRange);
        this.endHour = this.startHour + 1;
        this.timeRange = timeRange;
        this.price = price;
        this.isBooked = isBooked;
        this.isPast = false;
        this.isSelected = false;
    }

    public TimeSlot(int startHour, int endHour, int price, boolean isBooked, boolean isPast) {
        this.startHour = startHour;
        this.endHour = endHour;
        this.timeRange = String.format(Locale.US, "%02d:00 - %02d:00", startHour, endHour);
        this.price = price;
        this.isBooked = isBooked;
        this.isPast = isPast;
        this.isSelected = false;
    }

    private static int parseStartHour(String range) {
        try {
            return Integer.parseInt(range.substring(0, 2));
        } catch (Exception e) {
            return 0;
        }
    }

    public int getStartHour() {
        return startHour;
    }

    public int getEndHour() {
        return endHour;
    }

    public String getTimeRange() {
        return timeRange;
    }

    public int getPrice() {
        return price;
    }

    public boolean isBooked() {
        return isBooked;
    }

    public boolean isPast() {
        return isPast;
    }

    public boolean isAvailable() {
        return !isBooked && !isPast;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}
