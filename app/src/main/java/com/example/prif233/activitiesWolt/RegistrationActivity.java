package com.example.prif233.activitiesWolt;

import static com.example.prif233.Utils.Constants.CREATE_CLIENT_URL;
import static com.example.prif233.Utils.Constants.CREATE_DRIVER_URL;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.prif233.R;
import com.example.prif233.Utils.RestOperations;
import com.example.prif233.model.BasicUser;
import com.example.prif233.model.Driver;
import com.example.prif233.model.VehicleType;
import com.google.gson.Gson;

import java.io.IOException;
import java.time.LocalDate;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class RegistrationActivity extends AppCompatActivity {

    private EditText loginField, passwordField, nameField, surnameField, phoneField, addressField;
    private EditText licenceField, birthDateField;
    private CheckBox isDriverCheckbox;
    private Spinner vehicleTypeSpinner;
    private LinearLayout driverFieldsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registration);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();
        setupDriverCheckbox();
        setupVehicleTypeSpinner();
    }

    private void initializeViews() {
        loginField = findViewById(R.id.regLoginField);
        passwordField = findViewById(R.id.regPasswordField);
        nameField = findViewById(R.id.regNameField);
        surnameField = findViewById(R.id.regSurnameField);
        phoneField = findViewById(R.id.regPhoneField);
        addressField = findViewById(R.id.regAddressField);
        isDriverCheckbox = findViewById(R.id.regIsDriver);
        
        // Driver-specific fields (may be null if not in layout)
        driverFieldsLayout = findViewById(R.id.driverFieldsLayout);
        licenceField = findViewById(R.id.regLicenceField);
        birthDateField = findViewById(R.id.regBirthDateField);
        vehicleTypeSpinner = findViewById(R.id.regVehicleTypeSpinner);
    }

    private void setupDriverCheckbox() {
        if (isDriverCheckbox != null && driverFieldsLayout != null) {
            isDriverCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                driverFieldsLayout.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            });
        }
    }

    private void setupVehicleTypeSpinner() {
        if (vehicleTypeSpinner != null) {
            ArrayAdapter<VehicleType> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_item,
                    VehicleType.values()
            );
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            vehicleTypeSpinner.setAdapter(adapter);
        }
    }

    public void createAccount(View view) {
        // Validate required fields
        String login = getTextFromField(loginField);
        String password = getTextFromField(passwordField);
        String name = getTextFromField(nameField);
        String surname = getTextFromField(surnameField);
        String phone = getTextFromField(phoneField);
        String address = getTextFromField(addressField);

        // Basic validation
        if (login.isEmpty() || password.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "Please fill in login, password, and name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 4) {
            Toast.makeText(this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        Gson gson = new Gson();
        String userJson;
        String url;

        boolean isDriver = isDriverCheckbox != null && isDriverCheckbox.isChecked();

        if (isDriver) {
            // Create Driver
            String licence = getTextFromField(licenceField);
            String birthDateStr = getTextFromField(birthDateField);
            VehicleType vehicleType = vehicleTypeSpinner != null ? 
                    (VehicleType) vehicleTypeSpinner.getSelectedItem() : VehicleType.CAR;

            if (licence.isEmpty()) {
                Toast.makeText(this, "Please enter driver's licence number", Toast.LENGTH_SHORT).show();
                return;
            }

            // Parse birth date (format: YYYY-MM-DD)
            LocalDate birthDate = null;
            if (!birthDateStr.isEmpty()) {
                try {
                    birthDate = LocalDate.parse(birthDateStr);
                } catch (Exception e) {
                    Toast.makeText(this, "Invalid date format. Use YYYY-MM-DD", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            Driver driver = new Driver(login, password, name, surname, phone, address, licence, birthDate, vehicleType);
            userJson = gson.toJson(driver);
            url = CREATE_DRIVER_URL;
            
        } else {
            // Create Client (BasicUser)
            BasicUser client = new BasicUser(login, password, name, surname, phone, address);
            userJson = gson.toJson(client);
            url = CREATE_CLIENT_URL;
        }

        System.out.println("Sending registration: " + userJson);

        // Send request
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        String finalUrl = url;
        String finalUserJson = userJson;
        boolean finalIsDriver = isDriver;

        executor.execute(() -> {
            try {
                String response = RestOperations.sendPost(finalUrl, finalUserJson);
                System.out.println("Registration response: " + response);
                
                handler.post(() -> {
                    if (!response.equals("Error") && !response.isEmpty()) {
                        String userType = finalIsDriver ? "Driver" : "Client";
                        Toast.makeText(this, userType + " account created successfully!", Toast.LENGTH_SHORT).show();
                        
                        // Go back to login screen
                        Intent intent = new Intent(RegistrationActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, "Registration failed. Username may already exist.", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (IOException e) {
                e.printStackTrace();
                handler.post(() -> {
                    Toast.makeText(this, "Network error. Check your connection.", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private String getTextFromField(EditText field) {
        if (field == null) return "";
        return field.getText().toString().trim();
    }
}
