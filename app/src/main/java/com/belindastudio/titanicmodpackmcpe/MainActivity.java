package com.belindastudio.titanicmodpackmcpe;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextAge, editTextWeight;
    private Spinner spinnerActivity;
    private AppCompatButton btnCalc, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textCalTriResult;
    private String resultText = "";

    DecimalFormat format = new DecimalFormat("#,##0");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextAge = findViewById(R.id.editTextAge);
        editTextWeight = findViewById(R.id.editTextWeight);
        spinnerActivity = findViewById(R.id.spinnerActivity);
        btnCalc = findViewById(R.id.btnCalculateCalTri);
        btnCopy = findViewById(R.id.btnCopyCalTri);
        btnShare = findViewById(R.id.btnShareCalTri);
        btnReset = findViewById(R.id.btnResetCalTri);
        resultCard = findViewById(R.id.resultCardCalTri);
        textCalTriResult = findViewById(R.id.textCalTriResult);

        // Spinner set up
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new String[]{
                "Sedentary", "Lightly Active", "Moderately Active", "Very Active"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerActivity.setAdapter(adapter);

        resultCard.setVisibility(View.VISIBLE);
        textCalTriResult.setText("Suggested daily calories will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateCalTri();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateCalTri() {
        String ageStr = editTextAge.getText().toString().trim();
        String weightStr = editTextWeight.getText().toString().trim();
        String activity = spinnerActivity.getSelectedItem().toString();

        if (ageStr.isEmpty() || weightStr.isEmpty()) {
            Toast.makeText(this, "Enter age and weight.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            int age = Integer.parseInt(ageStr);
            double weight = Double.parseDouble(weightStr);

            if (age <= 0 || weight <= 0) {
                Toast.makeText(this, "Age and weight must be positive.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Harris-Benedict simplified (male, for simplicity)
            // Calories = (10 * weight) + (6 * age) + activity factor
            double bmr = (10.0 * weight) + (6.0 * age) + 500;
            double activityFactor = 1.2;
            switch (activity) {
                case "Sedentary":
                    activityFactor = 1.2; break;
                case "Lightly Active":
                    activityFactor = 1.375; break;
                case "Moderately Active":
                    activityFactor = 1.55; break;
                case "Very Active":
                    activityFactor = 1.725; break;
            }
            double totalCals = bmr * activityFactor;

            resultText = "Suggested daily calories: " + format.format(totalCals) + "\n\n"
                    + "Example: Age 23, Weight 68kg, Moderately Active\n"
                    + "Calories = (10×68)+(6×23)+500=1096\n"
                    + "1,096×1.55=1,699/day";
            textCalTriResult.setText(resultText);

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("CalTri Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextAge.setText("");
        editTextWeight.setText("");
        spinnerActivity.setSelection(0);
        resultText = "";
        textCalTriResult.setText("Suggested daily calories will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}