package com.example.earthquakealerts.adapter;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.earthquakealerts.databinding.ItemEarthquakeBinding;
import com.example.earthquakealerts.model.EarthquakeResponse;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EarthquakeAdapter extends RecyclerView.Adapter<EarthquakeAdapter.ViewHolder> implements Filterable {

    private List<EarthquakeResponse.Feature> earthquakes;
    private List<EarthquakeResponse.Feature> earthquakesFull;
    private OnItemClickListener listener;
    private static final Map<String, String> stateMap = new HashMap<>();
    private static final Map<String, String> countryFlagMap = new HashMap<>();

    static {
        // US States Abbreviations
        stateMap.put("AL", "Alabama"); stateMap.put("AK", "Alaska"); stateMap.put("AZ", "Arizona");
        stateMap.put("AR", "Arkansas"); stateMap.put("CA", "California"); stateMap.put("CO", "Colorado");
        stateMap.put("CT", "Connecticut"); stateMap.put("DE", "Delaware"); stateMap.put("FL", "Florida");
        stateMap.put("GA", "Georgia"); stateMap.put("HI", "Hawaii"); stateMap.put("ID", "Idaho");
        stateMap.put("IL", "Illinois"); stateMap.put("IN", "Indiana"); stateMap.put("IA", "Iowa");
        stateMap.put("KS", "Kansas"); stateMap.put("KY", "Kentucky"); stateMap.put("LA", "Louisiana");
        stateMap.put("ME", "Maine"); stateMap.put("MD", "Maryland"); stateMap.put("MA", "Massachusetts");
        stateMap.put("MI", "Michigan"); stateMap.put("MN", "Minnesota"); stateMap.put("MS", "Mississippi");
        stateMap.put("MO", "Missouri"); stateMap.put("MT", "Montana"); stateMap.put("NE", "Nebraska");
        stateMap.put("NV", "Nevada"); stateMap.put("NH", "New Hampshire"); stateMap.put("NJ", "New Jersey");
        stateMap.put("NM", "New Mexico"); stateMap.put("NY", "New York"); stateMap.put("NC", "North Carolina");
        stateMap.put("ND", "North Dakota"); stateMap.put("OH", "Ohio"); stateMap.put("OK", "Oklahoma");
        stateMap.put("OR", "Oregon"); stateMap.put("PA", "Pennsylvania"); stateMap.put("RI", "Rhode Island");
        stateMap.put("SC", "South Carolina"); stateMap.put("SD", "South Dakota"); stateMap.put("TN", "Tennessee");
        stateMap.put("TX", "Texas"); stateMap.put("UT", "Utah"); stateMap.put("VT", "Vermont");
        stateMap.put("VA", "Virginia"); stateMap.put("WA", "Washington"); stateMap.put("WV", "West Virginia");
        stateMap.put("WI", "Wisconsin"); stateMap.put("WY", "Wyoming");

        // Comprehensive Countries Flags Mapping
        countryFlagMap.put("AFGHANISTAN", "🇦🇫"); countryFlagMap.put("BANGLADESH", "🇧🇩"); countryFlagMap.put("INDIA", "🇮🇳");
        countryFlagMap.put("INDONESIA", "🇮🇩"); countryFlagMap.put("JAPAN", "🇯🇵"); countryFlagMap.put("MEXICO", "🇲🇽");
        countryFlagMap.put("PHILIPPINES", "🇵🇭"); countryFlagMap.put("TURKEY", "🇹🇷"); countryFlagMap.put("TURKIYE", "🇹🇷");
        countryFlagMap.put("PANAMA", "🇵🇦"); countryFlagMap.put("PALESTINE", "🇵🇸"); countryFlagMap.put("ISRAEL", "🇮🇱");
        countryFlagMap.put("CHINA", "🇨🇳"); countryFlagMap.put("NEPAL", "🇳🇵"); countryFlagMap.put("PAKISTAN", "🇵🇰");
        countryFlagMap.put("CHILE", "🇨🇱"); countryFlagMap.put("TAIWAN", "🇹🇼"); countryFlagMap.put("CANADA", "🇨🇦");
        countryFlagMap.put("RUSSIA", "🇷🇺"); countryFlagMap.put("ITALY", "🇮🇹"); countryFlagMap.put("GREECE", "🇬🇷");
        countryFlagMap.put("PERU", "🇵🇪"); countryFlagMap.put("ECUADOR", "🇪🇨"); countryFlagMap.put("COLOMBIA", "🇨🇴");
        countryFlagMap.put("ARGENTINA", "🇦🇷"); countryFlagMap.put("NEW ZEALAND", "🇳🇿"); countryFlagMap.put("PAPUA NEW GUINEA", "🇵🇬");
        countryFlagMap.put("FIJI", "🇫🇯"); countryFlagMap.put("TONGA", "🇹🇴"); countryFlagMap.put("VANUATU", "🇻🇺");
        countryFlagMap.put("SOLOMON ISLANDS", "🇸🇧"); countryFlagMap.put("ICELAND", "🇮🇸"); countryFlagMap.put("NORWAY", "🇳🇴");
        countryFlagMap.put("IRAN", "🇮🇷"); countryFlagMap.put("IRAQ", "🇮🇶"); countryFlagMap.put("SYRIA", "🇸🇾");
        countryFlagMap.put("MYANMAR", "🇲🇲"); countryFlagMap.put("THAILAND", "🇹🇭"); countryFlagMap.put("MALAYSIA", "🇲🇾");
        countryFlagMap.put("SOUTH KOREA", "🇰🇷"); countryFlagMap.put("NORTH KOREA", "🇰🇵"); countryFlagMap.put("GREECE", "🇬🇷");
        countryFlagMap.put("GUATEMALA", "🇬🇹"); countryFlagMap.put("NICARAGUA", "🇳🇮"); countryFlagMap.put("EL SALVADOR", "🇸🇻");
        countryFlagMap.put("COSTA RICA", "🇨🇷"); countryFlagMap.put("DOMINICAN REPUBLIC", "🇩🇴"); countryFlagMap.put("HAITI", "🇭🇹");
        countryFlagMap.put("SOUTH GEORGIA", "🇬🇸"); countryFlagMap.put("SANDWICH ISLANDS", "🇬🇸");
        countryFlagMap.put("MAURITIUS", "🇲🇺"); countryFlagMap.put("KERMADEC ISLANDS", "🇳🇿"); countryFlagMap.put("IZU ISLANDS", "🇯🇵");
        countryFlagMap.put("BONIN ISLANDS", "🇯🇵"); countryFlagMap.put("MARIANA ISLANDS", "🇲🇵");
    }

    public interface OnItemClickListener {
        void onItemClick(EarthquakeResponse.Feature feature);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setEarthquakes(List<EarthquakeResponse.Feature> earthquakes) {
        this.earthquakes = earthquakes;
        this.earthquakesFull = new ArrayList<>(earthquakes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEarthquakeBinding binding = ItemEarthquakeBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EarthquakeResponse.Feature feature = earthquakes.get(position);
        EarthquakeResponse.Properties props = feature.getProperties();

        holder.binding.tvMagnitude.setText(String.format(Locale.getDefault(), "%.1f", props.getMag()));
        
        String fullPlace = props.getPlace();
        String flag = "🌍"; 

        if (fullPlace != null && fullPlace.contains(",")) {
            int commaIndex = fullPlace.lastIndexOf(",");
            String cityPart = fullPlace.substring(0, commaIndex + 1);
            String countryPart = fullPlace.substring(commaIndex + 1).trim();
            String upperCountry = countryPart.toUpperCase();
            
            boolean isUS = false;
            if (stateMap.containsKey(upperCountry) || upperCountry.contains("USA") || 
                upperCountry.contains("ALASKA") || upperCountry.contains("CALIFORNIA") || 
                upperCountry.contains("HAWAII") || upperCountry.contains("TEXAS") ||
                upperCountry.contains("WASHINGTON") || upperCountry.contains("OREGON") ||
                upperCountry.contains("NEVADA")) {
                flag = "🇺🇸";
                isUS = true;
                if (stateMap.containsKey(upperCountry)) {
                    fullPlace = cityPart + " " + stateMap.get(upperCountry);
                }
            } 
            
            if (!isUS) {
                String emoji = countryFlagMap.get(upperCountry);
                if (emoji != null) {
                    flag = emoji;
                } else {
                    for (Map.Entry<String, String> entry : countryFlagMap.entrySet()) {
                        if (upperCountry.contains(entry.getKey())) {
                            flag = entry.getValue();
                            break;
                        }
                    }
                }
            }

            SpannableString spannable = new SpannableString(fullPlace);
            int lastSpace = fullPlace.lastIndexOf(" ");
            if (lastSpace != -1) {
                spannable.setSpan(new StyleSpan(Typeface.BOLD), lastSpace + 1, fullPlace.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                spannable.setSpan(new ForegroundColorSpan(Color.parseColor("#1A73E8")), lastSpace + 1, fullPlace.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            holder.binding.tvPlace.setText(spannable);
        } else {
            holder.binding.tvPlace.setText(fullPlace);
        }

        holder.binding.tvFlag.setText(flag);
        
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        holder.binding.tvTime.setText(sdf.format(new Date(props.getTime())));

        int color = getMagnitudeColor(props.getMag());
        ((GradientDrawable) holder.binding.magnitudeBackground.getBackground()).setColor(color);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(feature);
            }
        });
    }

    @Override
    public int getItemCount() {
        return earthquakes != null ? earthquakes.size() : 0;
    }

    @Override
    public Filter getFilter() {
        return earthquakeFilter;
    }

    private Filter earthquakeFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<EarthquakeResponse.Feature> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(earthquakesFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (EarthquakeResponse.Feature feature : earthquakesFull) {
                    if (feature.getProperties().getPlace().toLowerCase().contains(filterPattern)) {
                        filteredList.add(feature);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            earthquakes.clear();
            earthquakes.addAll((List) results.values);
            notifyDataSetChanged();
        }
    };

    private int getMagnitudeColor(double magnitude) {
        if (magnitude < 2) return Color.parseColor("#4CAF50");
        if (magnitude < 4) return Color.parseColor("#FFC107");
        if (magnitude < 6) return Color.parseColor("#FF9800");
        return Color.parseColor("#F44336");
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ItemEarthquakeBinding binding;
        ViewHolder(ItemEarthquakeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
