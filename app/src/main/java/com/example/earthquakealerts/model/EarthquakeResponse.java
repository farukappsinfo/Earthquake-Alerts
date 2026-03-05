package com.example.earthquakealerts.model;

import java.util.List;

public class EarthquakeResponse {
    private List<Feature> features;

    public List<Feature> getFeatures() {
        return features;
    }

    public static class Feature {
        private Properties properties;
        private Geometry geometry;

        public Properties getProperties() {
            return properties;
        }

        public Geometry getGeometry() {
            return geometry;
        }
    }

    public static class Properties {
        private double mag;
        private String place;
        private long time;
        private String title;

        public double getMag() {
            return mag;
        }

        public String getPlace() {
            return place;
        }

        public long getTime() {
            return time;
        }

        public String getTitle() {
            return title;
        }
    }

    public static class Geometry {
        private List<Double> coordinates;

        public List<Double> getCoordinates() {
            return coordinates;
        }
    }
}
