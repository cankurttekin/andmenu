package com.cankurttekin.andmenu.applicationMain.lib;

import android.content.Context;
import android.os.Build;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Checkable;
import android.widget.CompoundButton;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceViewHolder;
import androidx.preference.SwitchPreference;

public class CommandSwitchPreference extends SwitchPreference {

    public interface OnMainRowClickListener {
        void onMainRowClick(CommandSwitchPreference preference);
    }

    private OnMainRowClickListener onMainRowClickListener;

    public CommandSwitchPreference(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public CommandSwitchPreference(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public CommandSwitchPreference(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public CommandSwitchPreference(@NonNull Context context) {
        super(context);
    }

    public void setOnMainRowClickListener(OnMainRowClickListener listener) {
        this.onMainRowClickListener = listener;
    }

    @Override
    public void onBindViewHolder(@NonNull PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);

        View switchView = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            switchView = holder.findViewById(android.R.id.switch_widget);
        }
        if (switchView == null) {
            switchView = holder.findViewById(androidx.preference.R.id.switchWidget);
        }

        View widgetFrame = (switchView != null && switchView.getParent() instanceof View) ? (View) switchView.getParent() : null;

        if (widgetFrame != null && widgetFrame.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) widgetFrame.getParent();
            if (parent.findViewWithTag("command_pref_divider") == null) {
                View divider = new View(getContext());
                divider.setTag("command_pref_divider");
                int dividerWidth = (int) (1 * getContext().getResources().getDisplayMetrics().density + 0.5);
                ViewGroup.MarginLayoutParams params;
                if (parent instanceof LinearLayout) {
                    params = new LinearLayout.LayoutParams(dividerWidth, ViewGroup.LayoutParams.MATCH_PARENT);
                    int verticalMargin = (int) (8 * getContext().getResources().getDisplayMetrics().density + 0.5);
                    params.setMargins(0, verticalMargin, 0, verticalMargin);
                } else {
                    params = new ViewGroup.MarginLayoutParams(dividerWidth, ViewGroup.LayoutParams.MATCH_PARENT);
                }
                divider.setLayoutParams(params);

                TypedValue tv = new TypedValue();
                if (getContext().getTheme().resolveAttribute(android.R.attr.listDivider, tv, true)) {
                    if (tv.resourceId != 0) {
                        divider.setBackground(ContextCompat.getDrawable(getContext(), tv.resourceId));
                    } else {
                        divider.setBackgroundColor(tv.data);
                    }
                } else {
                    divider.setBackgroundColor(0x44888888);
                }

                int index = parent.indexOfChild(widgetFrame);
                if (index >= 0) {
                    parent.addView(divider, index);
                }
            }
        }

        if (switchView != null) {
            switchView.setOnClickListener(v -> {
                boolean checked;
                if (v instanceof CompoundButton) {
                    checked = ((CompoundButton) v).isChecked();
                } else if (v instanceof Checkable) {
                    checked = ((Checkable) v).isChecked();
                } else {
                    checked = !isChecked();
                }
                if (callChangeListener(checked)) {
                    setChecked(checked);
                } else {
                    if (v instanceof CompoundButton) {
                        ((CompoundButton) v).setChecked(!checked);
                    }
                }
            });
        }

        TypedValue outValue = new TypedValue();
        if (getContext().getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)) {
            holder.itemView.setBackgroundResource(outValue.resourceId);
        }
        holder.itemView.setClickable(true);
        holder.itemView.setFocusable(true);

        holder.itemView.setOnClickListener(v -> {
            if (onMainRowClickListener != null) {
                onMainRowClickListener.onMainRowClick(CommandSwitchPreference.this);
            }
        });
    }
}
