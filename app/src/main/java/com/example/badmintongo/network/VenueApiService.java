package com.example.badmintongo.network;

import com.example.badmintongo.network.model.ApiResponse;
import com.example.badmintongo.network.model.PageResponse;
import com.example.badmintongo.network.model.VenueDetailResponse;
import com.example.badmintongo.network.model.VenueResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface VenueApiService {
    @GET("api/venues")
    Call<ApiResponse<PageResponse<VenueResponse>>> searchVenues(
            @Query("city") String city,
            @Query("keyword") String keyword,
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("api/venues/{id}")
    Call<ApiResponse<VenueDetailResponse>> getVenueDetail(@Path("id") long id);

    @GET("api/venues/mine")
    Call<ApiResponse<List<VenueResponse>>> getMyVenues();
}
