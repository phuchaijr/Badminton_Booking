package com.example.badmintongo.network.model;

public class VenueResponse {
    private Long id;
    private String name;
    private String address;
    private String district;
    private String city;
    private String phone;
    private String description;
    private String openTime;
    private String closeTime;
    private boolean active;
    private Long ownerId;
    private String ownerName;

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getDistrict() {
        return district;
    }

    public String getCity() {
        return city;
    }

    public String getPhone() {
        return phone;
    }

    public String getDescription() {
        return description;
    }

    public String getOpenTime() {
        return openTime;
    }

    public String getCloseTime() {
        return closeTime;
    }

    public boolean isActive() {
        return active;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getFormattedOpenHours() {
        return formatTime(openTime) + " - " + formatTime(closeTime);
    }

    public String getDisplayTitle() {
        if (district != null && !district.trim().isEmpty()) {
            return name + " • " + district.trim();
        }
        if (city != null && !city.trim().isEmpty()) {
            return name + " • " + city.trim();
        }
        return name != null ? name : "";
    }

    public String getFullAddress() {
        StringBuilder sb = new StringBuilder();
        if (address != null && !address.trim().isEmpty()) {
            sb.append(address.trim());
        }
        if (district != null && !district.trim().isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(district.trim());
        }
        if (city != null && !city.trim().isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(city.trim());
        }
        return sb.toString();
    }

    private static String formatTime(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "--:--";
        }
        String trimmed = raw.trim();
        return trimmed.length() >= 5 ? trimmed.substring(0, 5) : trimmed;
    }
}
