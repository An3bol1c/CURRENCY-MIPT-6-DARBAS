package com.example.myapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";

    private EditText edtCurrencyCode;
    private TextView txtStatus;
    private ListView lvRates;

    private final List<CurrencyRate> allRates = new ArrayList<>();
    private final List<CurrencyRate> shownRates = new ArrayList<>();
    private RateAdapter adapter;

    private final DataLoader dataLoader = new DataLoader();
    private final Parser parser = new Parser();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate");

        edtCurrencyCode = findViewById(R.id.edtCurrencyCode);
        txtStatus = findViewById(R.id.txtStatus);
        lvRates = findViewById(R.id.lvRates);
        Button btnRefresh = findViewById(R.id.btnRefresh);

        adapter = new RateAdapter(shownRates);
        lvRates.setAdapter(adapter);

        btnRefresh.setOnClickListener(v -> loadRates());

        edtCurrencyCode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterRates(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        loadRates();
    }

    private void loadRates() {
        txtStatus.setText("Kraunama...");
        dataLoader.loadData(new DataLoader.LoadListener() {
            @Override
            public void onLoaded(String data) {
                allRates.clear();
                allRates.addAll(parser.parseXml(data));
                filterRates(edtCurrencyCode.getText().toString());
                txtStatus.setText("Rasta valiutų: " + allRates.size());
                Log.d(TAG, "Data displayed, count: " + allRates.size());
            }

            @Override
            public void onError(String message) {
                Log.e(TAG, "Loading error: " + message);
                allRates.clear();
                allRates.addAll(parser.parseXml(readLocalXml()));
                filterRates(edtCurrencyCode.getText().toString());
                txtStatus.setText("Nėra ryšio, rodomi vietiniai duomenys");
            }
        });
    }

    private void filterRates(String query) {
        String code = query.trim().toUpperCase(Locale.ROOT);
        shownRates.clear();
        for (CurrencyRate rate : allRates) {
            if (code.isEmpty() || rate.getCode().contains(code)) {
                shownRates.add(rate);
            }
        }
        adapter.notifyDataSetChanged();
        Log.d(TAG, "Filter applied: '" + code + "', shown: " + shownRates.size());
    }

    private class RateAdapter extends ArrayAdapter<CurrencyRate> {
        RateAdapter(List<CurrencyRate> items) {
            super(MainActivity.this, 0, items);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext())
                        .inflate(R.layout.list_view_item, parent, false);
            }
            CurrencyRate rate = getItem(position);
            TextView txtItemCode = convertView.findViewById(R.id.txtItemCode);
            TextView txtItemRate = convertView.findViewById(R.id.txtItemRate);
            if (rate != null) {
                txtItemCode.setText(rate.getCode());
                txtItemRate.setText(String.format(Locale.US, "%.4f", rate.getRate()));
            }
            return convertView;
        }
    }

    private String readLocalXml() {
        try (InputStream in = getResources().openRawResource(R.raw.ecb);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append("\n");
            }
            return builder.toString();
        } catch (Exception e) {
            Log.e(TAG, "Local file reading failed: " + e.getMessage());
            return "";
        }
    }
}