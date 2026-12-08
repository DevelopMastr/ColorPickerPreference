package com.dm.ColorPickerPreference.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.dm.ColorPickerPreference.PickerDialog;
import com.dm.colorPickerPreference.R;


public class PickerPreference extends Preference {
	private final boolean supportsAlpha;
	private int value = Color.BLACK;

	public PickerPreference(@NonNull Context context, @Nullable AttributeSet attrs) {
		this(context, attrs, androidx.preference.R.attr.preferenceStyle);
	}

	public PickerPreference(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
		this(context, attrs, defStyleAttr, 0);
	}

	public PickerPreference(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
		super(context, attrs, defStyleAttr, defStyleRes);

		TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.ColorPickerPreference, defStyleAttr, defStyleRes);
		try {
			supportsAlpha = ta.getBoolean(R.styleable.ColorPickerPreference_supportsAlpha, false);
		} finally {
			ta.recycle(); // Обязательно освобождаем TypedArray
		}

		setWidgetLayoutResource(R.layout.colorpicker_pref_widget);
	}

	@Override
	public void onBindViewHolder(@NonNull PreferenceViewHolder holder) {
		super.onBindViewHolder(holder);
		final View box = holder.findViewById(R.id.colorpicker_pref_widget_box);
		if (box != null) {
			box.setBackgroundColor(value);
		}
	}

	@Override
	protected void onClick() {
		new PickerDialog(getContext(), value, supportsAlpha, new PickerDialog.OnColorPickerListener() {
			@Override
			public void onOk(PickerDialog dialog, int color) {
				if (!callChangeListener(color)) return;
				setValue(color);
			}

			@Override
			public void onCancel(PickerDialog dialog) {
				// Ничего не делаем
			}
		}).show();
	}

	public void setValue(@ColorInt int value) {
		if (this.value != value) {
			this.value = value;
			persistInt(value);
			notifyChanged();
		}
	}

	/**
	 * Оставлено для обратной совместимости со старой версией библиотеки
	 */
	public void forceSetValue(@ColorInt int value) {
		this.value = value;
		persistInt(value);
		notifyChanged();
	}

	@ColorInt
	public int getValue() {
		return value;
	}

	@Override
	@Nullable
	protected Object onGetDefaultValue(@NonNull TypedArray a, int index) {
		TypedValue tv = a.peekValue(index);
		if (tv == null) {
			return Color.BLACK;
		}
		// Если цвет задан через #RRGGBB, #AARRGGBB или @color/...
		if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
			return tv.data;
		}
		// Если цвет задан как целое число
		if (tv.type >= TypedValue.TYPE_FIRST_INT && tv.type <= TypedValue.TYPE_LAST_INT) {
			return tv.data;
		}
		// Если цвет задан строкой (например, "0xff6699cc" или "#6699cc")
		if (tv.type == TypedValue.TYPE_STRING && tv.string != null) {
			String str = tv.string.toString().trim();
			try {
				if (str.startsWith("0x") || str.startsWith("0X")) {
					return (int) Long.parseLong(str.substring(2), 16);
				}
				return Color.parseColor(str);
			} catch (IllegalArgumentException ignored) {
				return Color.BLACK;
			}
		}
		return Color.BLACK;
	}

	@Override
	protected void onSetInitialValue(@Nullable Object defaultValue) {
		int def = (defaultValue instanceof Integer) ? (Integer) defaultValue : Color.BLACK;
		value = getPersistedInt(def);
	}

	@Override
	@Nullable
	protected Parcelable onSaveInstanceState() {
		final Parcelable superState = super.onSaveInstanceState();
		if (isPersistent()) return superState;

		final SavedState myState = new SavedState(superState);
		myState.value = value;
		return myState;
	}

	@Override
	protected void onRestoreInstanceState(@Nullable Parcelable state) {
		if (state == null || !state.getClass().equals(SavedState.class)) {
			super.onRestoreInstanceState(state);
			return;
		}

		SavedState myState = (SavedState) state;
		super.onRestoreInstanceState(myState.getSuperState());
		this.value = myState.value;
		notifyChanged();
	}

	private static class SavedState extends BaseSavedState {
		int value;

		SavedState(Parcel source) {
			super(source);
			value = source.readInt();
		}

		SavedState(Parcelable superState) {
			super(superState);
		}

		@Override
		public void writeToParcel(@NonNull Parcel dest, int flags) {
			super.writeToParcel(dest, flags);
			dest.writeInt(value);
		}

		public static final Creator<SavedState> CREATOR = new Creator<SavedState>() {
			@Override
			public SavedState createFromParcel(Parcel in) {
				return new SavedState(in);
			}

			@Override
			public SavedState[] newArray(int size) {
				return new SavedState[size];
			}
		};
	}
}
