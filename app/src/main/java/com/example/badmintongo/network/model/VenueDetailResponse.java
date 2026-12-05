package com.example.badmintongo.network.model;

import java.util.Collections;
import java.util.List;

public class VenueDetailResponse {
    private VenueResponse venue;
    private List<CourtResponse> courts;

    public VenueResponse getVenue() {
        return venue;
    }

    public List<CourtResponse> getCourts() {
        return courts != null ? courts : Collections.emptyList();
    }
}
