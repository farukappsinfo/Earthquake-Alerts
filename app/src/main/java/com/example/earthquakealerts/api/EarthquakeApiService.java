package com.example.earthquakealerts.api;

import com.example.earthquakealerts.model.EarthquakeResponse;

import retrofit2.Call;
import retrofit2.http.GET;

public interface EarthquakeApiService {
    /**
     * Fetches recent earthquakes with a minimum magnitude of 3.0.
     * This filter helps in showing significant global events and their respective flags.
     */
    @GET("fdsnws/event/1/query?format=geojson&orderby=time&minmagnitude=3.0&limit=50")
    Call<EarthquakeResponse> getRecentEarthquakes();
}
