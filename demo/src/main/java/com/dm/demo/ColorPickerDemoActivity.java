package com.dm.demo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.dm.ColorPickerPreference.PickerDialog;

public class ColorPickerDemoActivity extends AppCompatActivity {
	TextView text1;
	int color = 0xffffff00;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.main);

		final View button1 = findViewById(R.id.button1);
		final View button2 = findViewById(R.id.button2);
		final View button3 = findViewById(R.id.button3);
		text1 = findViewById(R.id.text1);
		displayColor();

		button1.setOnClickListener(v -> openDialog(false));

		button2.setOnClickListener(v -> openDialog(true));

		button3.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), ColorPickerDemoPreferenceActivity.class)));
	}

	void openDialog(boolean supportsAlpha) {
		PickerDialog dialog = new PickerDialog(ColorPickerDemoActivity.this, color, supportsAlpha, new PickerDialog.OnColorPickerListener() {
			@Override
			public void onOk(PickerDialog dialog, int color) {
				Toast.makeText(getApplicationContext(), "ok", Toast.LENGTH_SHORT).show();
				ColorPickerDemoActivity.this.color = color;
				displayColor();
			}

			@Override
			public void onCancel(PickerDialog dialog) {
				Toast.makeText(getApplicationContext(), "cancel", Toast.LENGTH_SHORT).show();
			}
		});
		dialog.show();
	}

	void displayColor() {
		text1.setText(String.format("Current color: 0x%08x", color));
	}
}