package com.dm.ColorPickerPreference.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Paint.Style;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class PickerPrefWidgetView extends View {
	private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final RectF rect = new RectF();
	private final float strokeWidth;
	private final float cornerRadius;

	public PickerPrefWidgetView(Context context) {
		this(context, null);
	}

	public PickerPrefWidgetView(Context context, @Nullable AttributeSet attrs) {
		this(context, attrs, 0);
	}

	public PickerPrefWidgetView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);

		float density = context.getResources().getDisplayMetrics().density;
		strokeWidth = 1.5f * density;
		cornerRadius = 4.f * density; // Небольшое скругление в стиле современного Android

		strokePaint.setColor(0x66808080); // Полупрозрачный серый: виден и на белом, и на черном фоне
		strokePaint.setStyle(Style.STROKE);
		strokePaint.setStrokeWidth(strokeWidth);
	}

	@Override
	protected void onSizeChanged(int w, int h, int oldw, int oldh) {
		super.onSizeChanged(w, h, oldw, oldh);
		float halfStroke = strokeWidth / 2.f;
		rect.set(
				getPaddingLeft() + halfStroke,
				getPaddingTop() + halfStroke,
				w - getPaddingRight() - halfStroke,
				h - getPaddingBottom() - halfStroke
		);
	}

	@Override
	protected void onDraw(@NonNull Canvas canvas) {
		super.onDraw(canvas);
		canvas.drawRoundRect(rect, cornerRadius, cornerRadius, strokePaint);
	}
}
