package com.example.earthquakealerts;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.earthquakealerts.adapter.EarthquakeAdapter;
import com.example.earthquakealerts.api.EarthquakeApiService;
import com.example.earthquakealerts.databinding.ActivityPastEarthquakesBinding;
import com.example.earthquakealerts.model.EarthquakeResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class HistoryActivity extends AppCompatActivity {

    private ActivityPastEarthquakesBinding binding;
    private EarthquakeAdapter adapter;
    private EarthquakeApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPastEarthquakesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupRecyclerView();
        setupRetrofit();
        setupSearch();
        
        binding.btnBack.setOnClickListener(v -> finish());
        
        binding.swipeRefresh.setOnRefreshListener(this::fetchHistory);
        fetchHistory();
    }

    private void setupSearch() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.getFilter().filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                return false;
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new EarthquakeAdapter();
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(feature -> {
            Intent intent = new Intent(HistoryActivity.this, MapsActivity.class);
            double lng = feature.getGeometry().getCoordinates().get(0);
            double lat = feature.getGeometry().getCoordinates().get(1);
            intent.putExtra("lat", lat);
            intent.putExtra("lng", lng);
            intent.putExtra("title", feature.getProperties().getTitle());
            startActivity(intent);
        });
    }

    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://earthquake.usgs.gov/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(EarthquakeApiService.class);
    }

    private void fetchHistory() {
        binding.swipeRefresh.setRefreshing(true);
        apiService.getRecentEarthquakes().enqueue(new Callback<EarthquakeResponse>() {
            @Override
            public void onResponse(Call<EarthquakeResponse> call, Response<EarthquakeResponse> response) {
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setEarthquakes(response.body().getFeatures());
                }
            }

            @Override
            public void onFailure(Call<EarthquakeResponse> call, Throwable t) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(HistoryActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
