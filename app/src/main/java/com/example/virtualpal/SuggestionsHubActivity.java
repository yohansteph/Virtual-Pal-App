package com.example.virtualpal;

import androidx.activity.result.ActivityResultCallback; // <-- Import corrected/added
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

public class SuggestionsHubActivity extends AppCompatActivity {

    private Button buttonFindPark;
    private FusedLocationProviderClient fusedLocationClient;

    // This is the new, modern way to handle permission results
    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_suggestions_hub);

        buttonFindPark = findViewById(R.id.buttonFindPark);

        // Initialize the location client
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // --- Initialize the Permission Launcher ---
        // We register a callback for when the user "Allows" or "Denies" permission
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                // --- FIX 1: Changed from OnSuccessListener to ActivityResultCallback ---
                new ActivityResultCallback<Boolean>() {
                    // --- FIX 2: Renamed method from onSuccess to onActivityResult ---
                    @Override
                    public void onActivityResult(Boolean isGranted) {
                        if (isGranted) {
                            // Permission is GRANTED. Now we can get the location.
                            getLocationAndOpenMaps();
                        } else {
                            // Permission is DENIED. Show a message.
                            Toast.makeText(SuggestionsHubActivity.this,
                                    "Permission denied. Cannot find nearby parks without location.",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });

        // --- Set OnClick Listener for the button ---
        buttonFindPark.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkPermissionAndGetLocation();
            }
        });
    }

    private void checkPermissionAndGetLocation() {
        // Check if we ALREADY have permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {

            // We have permission, so get the location
            getLocationAndOpenMaps();

        } else {
            // We DON'T have permission, so ASK the user
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void getLocationAndOpenMaps() {
        // We must check permission one more time, even though we just did.
        // This is required by Android for security.
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Permission check failed.", Toast.LENGTH_SHORT).show();
            return; // Exit if permission is not granted
        }

        // Get the last known location (this is very fast)
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        if (location != null) {
                            // Location was found!
                            double lat = location.getLatitude();
                            double lon = location.getLongitude();
                            openMapsWithSearch(lat, lon);
                        } else {
                            // Location is null. This can happen if GPS was just turned on.
                            Toast.makeText(SuggestionsHubActivity.this,
                                    "Could not get your location. Please make sure location is enabled.",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void openMapsWithSearch(double lat, double lon) {
        // This creates a "geo" intent to open Google Maps
        // The query "q=park" will search for parks near the lat/lon
        Uri gmmIntentUri = Uri.parse("geo:" + lat + "," + lon + "?q=park");

        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);

        // This makes sure it opens in the Google Maps app
        mapIntent.setPackage("com.google.android.apps.maps");

        // Check if the Google Maps app is actually installed
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            // If not, try a more generic geo intent that lets the user choose a map app
            Uri genericGeoUri = Uri.parse("geo:" + lat + "," + lon + "?q=park");
            Intent genericMapIntent = new Intent(Intent.ACTION_VIEW, genericGeoUri);
            if(genericMapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(genericMapIntent);
            } else {
                // If no map app is found at all
                Toast.makeText(this, "No map app found to show parks.", Toast.LENGTH_LONG).show();
            }
        }
    }
}