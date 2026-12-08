package com.dm.ColorPickerPreference;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Shader;
import android.graphics.Shader.TileMode;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class PickerSquare extends View {
	private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private Shader verticalShader;
	private final float[] colorHsv = { 1.f, 1.f, 1.f };

	public PickerSquare(Context context, @Nullable AttributeSet attrs) {
		super(context, attrs);
	}

	public PickerSquare(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);
	}

	@Override
	protected void onSizeChanged(int w, int h, int oldw, int oldh) {
		super.onSizeChanged(w, h, oldw, oldh);
		if (w > 0 && h > 0) {
			verticalShader = new LinearGradient(0.f, 0.f, 0.f, h, 0xffffffff, 0xff000000, TileMode.CLAMP);
			updateShader();
		}
	}

	private void updateShader() {
		int width = getWidth();
		if (width <= 0 || verticalShader == null) return;

		int rgb = Color.HSVToColor(colorHsv);
		Shader horizontalShader = new LinearGradient(0.f, 0.f, width, 0.f, 0xffffffff, rgb, TileMode.CLAMP);
		paint.setShader(new ComposeShader(verticalShader, horizontalShader, PorterDuff.Mode.MULTIPLY));
	}

	@Override
	protected void onDraw(@NonNull Canvas canvas) {
		super.onDraw(canvas);
		canvas.drawRect(0.f, 0.f, getWidth(), getHeight(), paint);
	}

	public void setHue(float hue) {
		colorHsv[0] = hue;
		updateShader();
		invalidate();
	}
}
