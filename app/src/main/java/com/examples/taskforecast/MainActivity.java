package com.examples.taskforecast;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.text.DecimalFormat;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTasksDone, editTextSpeed;
    private AppCompatButton btnCalc, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textTaskForecastResult;
    private String resultText = "";

    DecimalFormat hourFormat = new DecimalFormat("0");
    DecimalFormat minuteFormat = new DecimalFormat("00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTasksDone = findViewById(R.id.editTextTasksDone);
        editTextSpeed = findViewById(R.id.editTextSpeed);
        btnCalc = findViewById(R.id.btnCalculateTaskForecast);
        btnCopy = findViewById(R.id.btnCopyTaskForecast);
        btnShare = findViewById(R.id.btnShareTaskForecast);
        btnReset = findViewById(R.id.btnResetTaskForecast);
        resultCard = findViewById(R.id.resultCardTaskForecast);
        textTaskForecastResult = findViewById(R.id.textTaskForecastResult);

        resultCard.setVisibility(View.VISIBLE);
        textTaskForecastResult.setText("Finish time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateTaskForecast();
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

    private void calculateTaskForecast() {
        String tasksStr = editTextTasksDone.getText().toString().trim();
        String speedStr = editTextSpeed.getText().toString().trim();

        if (tasksStr.isEmpty() || speedStr.isEmpty()) {
            Toast.makeText(this, "Enter tasks remaining and speed.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double tasksRemaining = Double.parseDouble(tasksStr);
            double speed = Double.parseDouble(speedStr);

            if (tasksRemaining < 0 || speed <= 0) {
                Toast.makeText(this, "Tasks must be non-negative, speed positive.", Toast.LENGTH_SHORT).show();
                return;
            }

            double totalHours = tasksRemaining / speed;
            long hours = (long) totalHours;
            long mins = Math.round((totalHours - hours) * 60);

            // Get current time and add
            Calendar finish = Calendar.getInstance();
            finish.add(Calendar.HOUR_OF_DAY, (int) hours);
            finish.add(Calendar.MINUTE, (int) mins);

            String finishTime = String.format("%02d:%02d",
                    finish.get(Calendar.HOUR_OF_DAY),
                    finish.get(Calendar.MINUTE));

            resultText = "Finish time: " + finishTime;
            textTaskForecastResult.setText(resultText);

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TaskForecast Result", resultText);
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
        editTextTasksDone.setText("");
        editTextSpeed.setText("");
        resultText = "";
        textTaskForecastResult.setText("Finish time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}