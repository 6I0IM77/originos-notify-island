package com.joelau.notifyisland.charging;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.view.View;
import android.view.ViewTreeObserver;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/** Shifts the status icon row clear of the pinned charging capsule on the island. */
final class ChargingStatusBar {
    private static final float ISLAND_CLEARANCE_DP = 1.0f;
    private static final float SPACING_REDUCTION_DP = 2.0f;

    private static boolean enabled;
    // SharedPreferences may hold listeners weakly.
    private static SharedPreferences.OnSharedPreferenceChangeListener settingListener;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WeakReference<View> activeIcons = new WeakReference<>(null);
    private static final WeakHashMap<View, WeakReference<IconPosition>> STATES = new WeakHashMap<>();
    private static final Runnable REFRESH = () -> {
        View view = activeIcons.get();
        if (view != null) view.requestLayout();
    };

    private ChargingStatusBar() {}

    static void onChargeModeChanged() {
        MAIN.removeCallbacks(REFRESH);
        MAIN.post(REFRESH);
        MAIN.postDelayed(REFRESH, 450L);
        MAIN.postDelayed(REFRESH, 4200L);
    }

    static void install(ClassLoader cl, com.joelau.notifyisland.ModuleMain module, SharedPreferences prefs) throws Exception {
        Class<?> container = Refl.cls(cl, "com.android.systemui.statusbar.phone.StatusIconContainer");
        Field fTop = Refl.field(container, "mIsTopStatusBar");
        Field fPolicy = Refl.field(container, "mStatusIslandPolicy");
        Field fTrigger = Refl.field(container, "mTriggerId");
        Field fCurState = Refl.field(container, "mIslandCurState");
        Field fAtomWidth = Refl.field(container, "mAtomIslandWidth");
        Field fBatteryWidth = Refl.field(container, "mBatteryWidth");
        Field fAvoid = Refl.field(container, "mAvoidTranslationX");
        Field fMargin = Refl.field(container, "mIslandSafetyMargin");
        Field fSpacing = Refl.field(container, "mIconSpacing");
        // On OriginOS these belong to StatusIslandPolicy, not StatusIconContainer.
        Class<?> policyType = fPolicy.getType();
        Field fEndSide = Refl.field(policyType, "mEndSideContent");
        Field fBatteryMeter = Refl.field(policyType, "mBatteryMeterView");
        Field fCutout = Refl.field(policyType, "mCenterCutoutWidth");

        Method onLayout = Refl.declared(container, "onLayout",
                boolean.class, int.class, int.class, int.class, int.class);
        Method calculate = Refl.method(container, "calculateIconTranslations");
        for (Method m : new Method[]{onLayout, calculate}) {
            module.hook(m).intercept(chain -> {
                View view = (View) chain.getThisObject();
                if (!Refl.getBool(view, fTop)) {
                    WeakReference<IconPosition> ref = STATES.get(view);
                    IconPosition previous = ref == null ? null : ref.get();
                    if (previous != null) previous.release();
                    return chain.proceed();
                }
                IconPosition position = stateOf(view);
                // onLayout calls calculateIconTranslations. Only the outer hook owns the overrides.
                if (position.adjusting) return chain.proceed();
                observeSetting(view.getContext(), prefs);
                if (activeIcons.get() != view) activeIcons = new WeakReference<>(view);
                Object policy = Refl.get(view, fPolicy);
                int state = Refl.getInt(view, fCurState);
                float width = Refl.getFloat(view, fAtomWidth);
                View root = view.getRootView();
                if (!enabled || policy == null || !(view.getParent() instanceof View parent)
                        || !"battery_charging".equals(Refl.get(view, fTrigger))
                        || (state != 2 && state != 3) || !Float.isFinite(width) || width <= 0f
                        || view.getResources().getConfiguration().orientation != Configuration.ORIENTATION_PORTRAIT
                        || view.getWidth() <= 0 || root.getWidth() <= 0
                        || !(Refl.get(policy, fBatteryMeter) instanceof View battery)) {
                    position.release();
                    return chain.proceed();
                }
                View edge = (View) Refl.get(policy, fEndSide);
                if (edge == null || edge.getWidth() <= 0) edge = parent;
                if (edge.getWidth() <= 0) {
                    position.release();
                    return chain.proceed();
                }
                position.edge = edge;
                position.battery = battery;

                // SystemUI hides icons below (island - cutout)/2 - batteryWidth + margin + avoid.
                // Convert the centered island edge to the final icon row's local coordinates.
                float start = position.anchoredStart(root);
                float effectiveWidth = start - (root.getWidth() + Refl.getInt(policy, fCutout)) / 2f;
                float density = view.getResources().getDisplayMetrics().density;
                float oldBatteryWidth = Refl.getFloat(view, fBatteryWidth);
                float oldAvoid = Refl.getFloat(view, fAvoid);
                int oldSpacing = Refl.getInt(view, fSpacing);
                position.adjusting = true;
                try {
                    Refl.setFloat(view, fBatteryWidth, effectiveWidth);
                    // Account for the vendor's final margin without writing to a final field.
                    Refl.setFloat(view, fAvoid, ISLAND_CLEARANCE_DP * density - Refl.getFloat(view, fMargin));
                    Refl.setInt(view, fSpacing, Math.max(0, oldSpacing - Math.round(density * SPACING_REDUCTION_DP)));
                    return chain.proceed();
                } finally {
                    position.adjusting = false;
                    Refl.setFloat(view, fBatteryWidth, oldBatteryWidth);
                    Refl.setFloat(view, fAvoid, oldAvoid);
                    Refl.setInt(view, fSpacing, oldSpacing);
                }
            });
        }
    }

    private static IconPosition stateOf(View view) {
        WeakReference<IconPosition> ref = STATES.get(view);
        IconPosition state = ref == null ? null : ref.get();
        if (state == null) {
            state = new IconPosition(view);
            STATES.put(view, new WeakReference<>(state));
        }
        return state;
    }

    private static void observeSetting(Context context, SharedPreferences prefs) {
        if (settingListener != null) return;
        Context appContext = context.getApplicationContext();
        HandlerThread thread = new HandlerThread("NyaBlurStatusBarSettings");
        thread.start();
        Handler handler = new Handler(thread.getLooper());
        Runnable runnable = () -> {
            if (((android.os.UserManager) appContext.getSystemService(Context.USER_SERVICE)).isUserUnlocked()) {
                try {
                    boolean on = prefs.getBoolean(ChargingPrefs.KEY_CHARGING_PINNED, false);
                    MAIN.post(() -> {
                        enabled = on;
                        View view = activeIcons.get();
                        if (view != null) view.requestLayout();
                    });
                } catch (Throwable t) {
                    com.joelau.notifyisland.ModuleMain.logCharging("read charging island setting failed: " + t);
                }
            }
        };
        appContext.registerReceiver(new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent i) { runnable.run(); }
        }, new IntentFilter(android.content.Intent.ACTION_USER_UNLOCKED), null, handler);
        settingListener = (changed, key) -> {
            if (ChargingPrefs.KEY_CHARGING_PINNED.equals(key)) handler.post(runnable);
        };
        prefs.registerOnSharedPreferenceChangeListener(settingListener);
        handler.post(runnable);
    }

    private static final class IconPosition implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        private final View icons;
        private final int[] location = new int[2];
        private ViewTreeObserver observer;
        private View edge, battery;
        private boolean adjusting;
        private float stockTranslation;
        private float appliedTranslation = Float.NaN;

        IconPosition(View view) {
            icons = view;
            view.addOnAttachStateChangeListener(this);
            if (view.isAttachedToWindow()) onViewAttachedToWindow(view);
        }

        @Override public void onViewAttachedToWindow(View view) {
            observer = view.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            observer = null;
            release();
        }

        void release() {
            edge = battery = null;
            restore();
        }

        private void restore() {
            if (icons.getTranslationX() == appliedTranslation) icons.setTranslationX(stockTranslation);
            appliedTranslation = Float.NaN;
        }

        private int contentEnd(View v, boolean rtl) {
            v.getLocationOnScreen(location);
            return location[0] + (rtl ? v.getPaddingEnd() : v.getWidth() - v.getPaddingEnd());
        }

        int anchoredStart(View root) {
            boolean rtl = icons.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            root.getLocationOnScreen(location);
            int locationRootX = location[0];
            int relativeEnd = contentEnd(edge, rtl) - locationRootX;
            return (rtl ? root.getWidth() - relativeEnd : relativeEnd) + icons.getPaddingEnd() - icons.getWidth();
        }

        @Override public boolean onPreDraw() {
            if (edge == null) return true;
            // Leave the native fade alone. INVISIBLE still takes up layout space, and a
            // charging-mode change can remeasure it without replaying the hide animation.
            if (!enabled || icons.getWidth() <= 0 || edge.getWidth() <= 0
                    || (battery.getVisibility() == View.VISIBLE && battery.getAlpha() > 0f)) {
                restore();
                return true;
            }
            boolean rtl = icons.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            int delta = contentEnd(edge, rtl) - contentEnd(icons, rtl);
            float current = icons.getTranslationX();
            if (current != appliedTranslation) stockTranslation = current;
            appliedTranslation = current + delta;
            if (delta != 0) icons.setTranslationX(appliedTranslation);
            return true;
        }
    }
}
