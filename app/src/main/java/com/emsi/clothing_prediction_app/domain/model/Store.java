package com.emsi.clothing_prediction_app.domain.model;

/**
 * Immutable domain model representing a nearby clothing store.
 *
 * <p>Carries only the data the UI needs; all API-specific fields are
 * stripped out in the repository mapping layer.
 */
public final class Store {

    private final String name;
    private final String address;
    /** Straight-line distance from the user's location in metres. */
    private final float distanceMeters;
    private final boolean isOpen;
    /** Google Places rating (1.0 – 5.0). Zero means unavailable. */
    private final double rating;
    private final double latitude;
    private final double longitude;

    /**
     * Creates a new {@code Store} value object.
     *
     * @param name            Display name of the store.
     * @param address         Human-readable vicinity / address string.
     * @param distanceMeters  Distance from the user in metres.
     * @param isOpen          Whether the store is currently open.
     * @param rating          Average user rating (0 if unknown).
     * @param latitude        Geographic latitude.
     * @param longitude       Geographic longitude.
     */
    public Store(String name, String address, float distanceMeters,
                 boolean isOpen, double rating, double latitude, double longitude) {
        this.name = name;
        this.address = address;
        this.distanceMeters = distanceMeters;
        this.isOpen = isOpen;
        this.rating = rating;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName()          { return name; }
    public String getAddress()       { return address; }
    public float  getDistanceMeters(){ return distanceMeters; }
    public boolean isOpen()          { return isOpen; }
    public double getRating()        { return rating; }
    public double getLatitude()      { return latitude; }
    public double getLongitude()     { return longitude; }

    /**
     * Returns a human-readable distance string, e.g. {@code "1.2 km"} or {@code "350 m"}.
     */
    public String getFormattedDistance() {
        if (distanceMeters >= 1000) {
            return String.format("%.1f km", distanceMeters / 1000f);
        } else {
            return String.format("%d m", (int) distanceMeters);
        }
    }
}
