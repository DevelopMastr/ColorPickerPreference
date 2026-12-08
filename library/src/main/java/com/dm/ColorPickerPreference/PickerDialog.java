package com.dm.ColorPickerPreference;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnCancelListener;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.dm.colorPickerPreference.R;

public class PickerDialog {
	public interface OnColorPickerListener {
		void onCancel(@NonNull PickerDialog dialog);
		void onOk(@NonNull PickerDialog dialog, @ColorInt int color);
	}

	private final AlertDialog dialog;
	private final boolean supportsAlpha;
	@Nullable
	private final OnColorPickerListener listener;
	private final View viewHue;
	private final PickerSquare viewSatVal;
	private final ImageView viewCursor;
	private final ImageView viewAlphaCursor;
	private final View viewOldColor;
	private final View viewNewColor;
	private final View viewAlphaOverlay;
	private final ImageView viewTarget;
	private final ImageView viewAlphaCheckered;
	private final ViewGroup viewContainer;
	private final float[] currentColorHsv = new float[3];
	private int alpha;

	/**
	 * Создает диалог выбора цвета без поддержки прозрачности.
	 *
	 * @param context  контекст Activity
	 * @param color    начальный цвет
	 * @param listener слушатель выбора цвета
	 */
	public PickerDialog(@NonNull Context context, @ColorInt int color, @Nullable OnColorPickerListener listener) {
		this(context, color, false, listener);
	}

	/**
	 * Создает диалог выбора цвета.
	 *
	 * @param context       контекст Activity
	 * @param color         начальный цвет
	 * @param supportsAlpha включить ли ползунок прозрачности (альфа-канал)
	 * @param listener      слушатель выбора цвета
	 */
	@SuppressLint("ClickableViewAccessibility")
	public PickerDialog(@NonNull Context context, @ColorInt int color, boolean supportsAlpha, @Nullable OnColorPickerListener listener) {
		this.supportsAlpha = supportsAlpha;
		this.listener = listener;

		if (!supportsAlpha) {
			color = color | 0xff000000;
		}

		Color.colorToHSV(color, currentColorHsv);
		alpha = Color.alpha(color);

		final View view = LayoutInflater.from(context).inflate(R.layout.colorpicker_dialog, null);
		viewHue = view.findViewById(R.id.colorpicker_viewHue);
		viewSatVal = view.findViewById(R.id.colorpicker_viewSatBri);
		viewCursor = view.findViewById(R.id.colorpicker_cursor);
		viewOldColor = view.findViewById(R.id.colorpicker_oldColor);
		viewNewColor = view.findViewById(R.id.colorpicker_newColor);
		viewTarget = view.findViewById(R.id.colorpicker_target);
		viewContainer = view.findViewById(R.id.colorpicker_viewContainer);
		viewAlphaOverlay = view.findViewById(R.id.colorpicker_overlay);
		viewAlphaCursor = view.findViewById(R.id.colorpicker_alphaCursor);
		viewAlphaCheckered = view.findViewById(R.id.colorpicker_alphaCheckered);

		int alphaVisibility = supportsAlpha ? View.VISIBLE : View.GONE;
		viewAlphaOverlay.setVisibility(alphaVisibility);
		viewAlphaCursor.setVisibility(alphaVisibility);
		viewAlphaCheckered.setVisibility(alphaVisibility);

		viewSatVal.setHue(getHue());
		viewOldColor.setBackgroundColor(color);
		viewNewColor.setBackgroundColor(color);

		viewHue.setOnTouchListener((v, event) -> {
			int action = event.getAction();
			if (action == MotionEvent.ACTION_MOVE || action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_UP) {
				float y = event.getY();
				int height = viewHue.getMeasuredHeight();
				if (height <= 0) return false;

				if (y < 0.f) y = 0.f;
				if (y > height) y = height - 0.001f;

				float hue = 360.f - (360.f / height * y);
				if (hue == 360.f) hue = 0.f;
				setHue(hue);

				viewSatVal.setHue(getHue());
				moveCursor();
				viewNewColor.setBackgroundColor(getColor());
				if (supportsAlpha) {
					updateAlphaView();
				}
				return true;
			}
			return false;
		});

		if (supportsAlpha) {
			viewAlphaCheckered.setOnTouchListener((v, event) -> {
				int action = event.getAction();
				if (action == MotionEvent.ACTION_MOVE || action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_UP) {
					float y = event.getY();
					int height = viewAlphaCheckered.getMeasuredHeight();
					if (height <= 0) return false;

					if (y < 0.f) y = 0.f;
					if (y > height) y = height - 0.001f;

					final int a = Math.round(255.f - ((255.f / height) * y));
					setAlpha(a);

					moveAlphaCursor();
					viewNewColor.setBackgroundColor(getColor());
					return true;
				}
				return false;
			});
		}

		viewSatVal.setOnTouchListener((v, event) -> {
			int action = event.getAction();
			if (action == MotionEvent.ACTION_MOVE || action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_UP) {
				float x = event.getX();
				float y = event.getY();
				int width = viewSatVal.getMeasuredWidth();
				int height = viewSatVal.getMeasuredHeight();
				if (width <= 0 || height <= 0) return false;

				if (x < 0.f) x = 0.f;
				if (x > width) x = width;
				if (y < 0.f) y = 0.f;
				if (y > height) y = height;

				setSat(1.f / width * x);
				setVal(1.f - (1.f / height * y));

				moveTarget();
				viewNewColor.setBackgroundColor(getColor());
				return true;
			}
			return false;
		});

		dialog = new AlertDialog.Builder(context)
				.setView(view)
				.setPositiveButton(android.R.string.ok, (d, which) -> {
					if (this.listener != null) {
						this.listener.onOk(this, getColor());
					}
				})
				.setNegativeButton(android.R.string.cancel, (d, which) -> {
					if (this.listener != null) {
						this.listener.onCancel(this);
					}
				})
				.setOnCancelListener(d -> {
					if (this.listener != null) {
						this.listener.onCancel(this);
					}
				})
				.create();

		ViewTreeObserver vto = view.getViewTreeObserver();
		vto.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
			@Override
			public void onGlobalLayout() {
				moveCursor();
				if (PickerDialog.this.supportsAlpha) {
					moveAlphaCursor();
					updateAlphaView();
				}
				moveTarget();
				view.getViewTreeObserver().removeOnGlobalLayoutListener(this);
			}
		});
	}

	protected void moveCursor() {
		float y = viewHue.getMeasuredHeight() - (getHue() * viewHue.getMeasuredHeight() / 360.f);
		if (y == viewHue.getMeasuredHeight()) y = 0.f;
		RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) viewCursor.getLayoutParams();
		layoutParams.leftMargin = (int) (viewHue.getLeft() - (viewCursor.getMeasuredWidth() / 2.0) - viewContainer.getPaddingLeft());
		layoutParams.topMargin = (int) (viewHue.getTop() + y - (viewCursor.getMeasuredHeight() / 2.0) - viewContainer.getPaddingTop());
		viewCursor.setLayoutParams(layoutParams);
	}

	protected void moveTarget() {
		float x = getSat() * viewSatVal.getMeasuredWidth();
		float y = (1.f - getVal()) * viewSatVal.getMeasuredHeight();
		RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) viewTarget.getLayoutParams();
		layoutParams.leftMargin = (int) (viewSatVal.getLeft() + x - (viewTarget.getMeasuredWidth() / 2.0) - viewContainer.getPaddingLeft());
		layoutParams.topMargin = (int) (viewSatVal.getTop() + y - (viewTarget.getMeasuredHeight() / 2.0) - viewContainer.getPaddingTop());
		viewTarget.setLayoutParams(layoutParams);
	}

	protected void moveAlphaCursor() {
		final int measuredHeight = viewAlphaCheckered.getMeasuredHeight();
		float y = measuredHeight - ((getAlpha() * measuredHeight) / 255.f);
		final RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) viewAlphaCursor.getLayoutParams();
		layoutParams.leftMargin = (int) (viewAlphaCheckered.getLeft() - (viewAlphaCursor.getMeasuredWidth() / 2.0) - viewContainer.getPaddingLeft());
		layoutParams.topMargin = (int) ((viewAlphaCheckered.getTop() + y) - (viewAlphaCursor.getMeasuredHeight() / 2.0) - viewContainer.getPaddingTop());
		viewAlphaCursor.setLayoutParams(layoutParams);
	}
	@ColorInt
	public int getColor() {
		final int argb = Color.HSVToColor(currentColorHsv);
		return (alpha << 24) | (argb & 0x00ffffff);
	}

	private float getHue() {
		return currentColorHsv[0];
	}

	private float getAlpha() {
		return this.alpha;
	}

	private float getSat() {

		return currentColorHsv[1];
	}
	private float getVal() {
		return currentColorHsv[2];
	}
	private void setHue(float hue) {
		currentColorHsv[0] = hue;
	}
	private void setSat(float sat) {
		currentColorHsv[1] = sat;
	}
	private void setAlpha(int alpha) {
		this.alpha = alpha;
	}
	private void setVal(float val) {
		currentColorHsv[2] = val;
	}
	public void show() {
		dialog.show();
	}
	@NonNull
	public AlertDialog getDialog() {
		return dialog;
	}
	private void updateAlphaView() {
		final GradientDrawable gd = new GradientDrawable(
				GradientDrawable.Orientation.TOP_BOTTOM,
				new int[]{Color.HSVToColor(currentColorHsv), 0x00000000}
		);
		viewAlphaOverlay.setBackground(gd);
	}
}
