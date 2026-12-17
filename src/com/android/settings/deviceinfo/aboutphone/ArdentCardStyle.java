package com.android.settings.deviceinfo.aboutphone;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;
import android.view.ViewOutlineProvider;

import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceGroup;
import androidx.preference.PreferenceGroupAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.android.settings.R;

/**
 * ArdentOS: draws rounded cards behind groups of rows and styles category titles.
 * Brand mode (About phone pages) uses fixed ember colors; themed mode (every other
 * page) follows the Monet accent and light/dark surfaces.
 */
public final class ArdentCardStyle extends RecyclerView.ItemDecoration {

    // Rows with their own design that must not be drawn as cards (matched by class name).
    private static final String[] SKIP = {"MainSwitch", "Footer", "TopIntro", "Illustration",
            "Banner", "LayoutPreference", "ActionButtons", "Spacer", "EntityHeader",
            "ArdentAboutHeader", "ArdentDeviceCards", "UsageProgressBar", "BatteryHeader",
            "SettingsSpinner", ".CardPreference", "TipCard", "ArdentHome"};

    /** Brand (ember) category titles for every category. */
    public static void styleCategories(PreferenceGroup group) {
        style(group, R.layout.ardent_preference_category, -1);
    }

    /** Themed category titles, only for categories still using the default layout. */
    public static void styleCategoriesThemed(PreferenceGroup group) {
        int defaultLayout = new PreferenceCategory(group.getContext()).getLayoutResource();
        style(group, R.layout.ardent_preference_category_themed, defaultLayout);
    }

    private static void style(PreferenceGroup group, int layout, int onlyIfLayout) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference p = group.getPreference(i);
            if (p instanceof PreferenceCategory
                    && (onlyIfLayout == -1 || p.getLayoutResource() == onlyIfLayout)) {
                p.setLayoutResource(layout);
            }
            if (p instanceof PreferenceGroup) style((PreferenceGroup) p, layout, onlyIfLayout);
        }
    }

    /** Brand (ember) cards. Replaces any card style already attached. */
    public static void attach(RecyclerView list) {
        attach(list, R.color.ardent_card);
    }

    /** Themed cards that follow light/dark mode. Replaces any card style already attached. */
    public static void attachThemed(RecyclerView list) {
        attach(list, R.color.ardent_card_themed);
    }

    private static void attach(RecyclerView list, int colorRes) {
        if (list == null) return;
        for (int i = list.getItemDecorationCount() - 1; i >= 0; i--) {
            if (list.getItemDecorationAt(i) instanceof ArdentCardStyle) {
                list.removeItemDecorationAt(i);
            }
        }
        list.addItemDecoration(new ArdentCardStyle(list.getContext(), colorRes));
    }

    /** Clips a card row (and its press ripple) to the same rounded shape the card is drawn with. */
    private static final class CardOutline extends ViewOutlineProvider {
        final float[] radii = new float[8];
        private final Path mOutlinePath = new Path();

        @Override
        public void getOutline(View view, Outline outline) {
            mOutlinePath.reset();
            mOutlinePath.addRoundRect(0, 0, view.getWidth(), view.getHeight(), radii, Path.Direction.CW);
            outline.setPath(mOutlinePath);
        }
    }

    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path mPath = new Path();
    private final RectF mRect = new RectF();
    private final float[] mRadii = new float[8];
    private final float mOuter, mInner;
    private final int mSide, mGap, mGroupGap;

    private ArdentCardStyle(Context context, int colorRes) {
        float d = context.getResources().getDisplayMetrics().density;
        mPaint.setColor(context.getColor(colorRes));
        mOuter = 22 * d;
        mInner = 6 * d;
        mSide = Math.round(16 * d);
        mGap = Math.round(2 * d);
        mGroupGap = Math.round(12 * d);
    }

    private static Preference item(RecyclerView parent, int pos) {
        RecyclerView.Adapter<?> a = parent.getAdapter();
        if (!(a instanceof PreferenceGroupAdapter) || pos < 0 || pos >= a.getItemCount()) return null;
        return ((PreferenceGroupAdapter) a).getItem(pos);
    }

    private static boolean isCard(RecyclerView parent, int pos) {
        RecyclerView.Adapter<?> a = parent.getAdapter();
        if (!(a instanceof PreferenceGroupAdapter) || pos < 0 || pos >= a.getItemCount()) return false;
        Preference p = ((PreferenceGroupAdapter) a).getItem(pos);
        if (p == null || p instanceof PreferenceCategory) return false;
        String name = p.getClass().getName();
        for (String s : SKIP) {
            if (name.contains(s)) return false;
        }
        return true;
    }

    @Override
    public void getItemOffsets(Rect out, View view, RecyclerView parent, RecyclerView.State state) {
        int pos = parent.getChildAdapterPosition(view);
        if (!isCard(parent, pos)) return;
        out.left = mSide;
        out.right = mSide;
        if (isCard(parent, pos + 1)) out.bottom = mGap;
        if (pos > 0 && !isCard(parent, pos - 1)) {
            Preference prev = item(parent, pos - 1);
            boolean titledCategory = prev instanceof PreferenceCategory
                    && !android.text.TextUtils.isEmpty(prev.getTitle());
            if (!titledCategory) out.top = mGroupGap;
        }
    }

    @Override
    public void onDraw(Canvas c, RecyclerView parent, RecyclerView.State state) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View v = parent.getChildAt(i);
            int pos = parent.getChildAdapterPosition(v);
            if (!isCard(parent, pos)) {
                // recycled view that is no longer a card: drop our clipping
                if (v.getOutlineProvider() instanceof CardOutline) {
                    v.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
                    v.setClipToOutline(false);
                }
                continue;
            }
            float top = isCard(parent, pos - 1) ? mInner : mOuter;
            float bottom = isCard(parent, pos + 1) ? mInner : mOuter;
            mRadii[0] = mRadii[1] = mRadii[2] = mRadii[3] = top;
            mRadii[4] = mRadii[5] = mRadii[6] = mRadii[7] = bottom;
            CardOutline outline = v.getOutlineProvider() instanceof CardOutline
                    ? (CardOutline) v.getOutlineProvider() : null;
            if (outline == null || outline.radii[0] != top || outline.radii[4] != bottom) {
                if (outline == null) outline = new CardOutline();
                System.arraycopy(mRadii, 0, outline.radii, 0, 8);
                v.setOutlineProvider(outline);
                v.setClipToOutline(true);
                v.invalidateOutline();
            }
            mRect.set(v.getLeft(), v.getTop() + v.getTranslationY(),
                    v.getRight(), v.getBottom() + v.getTranslationY());
            mPath.reset();
            mPath.addRoundRect(mRect, mRadii, Path.Direction.CW);
            c.drawPath(mPath, mPaint);
        }
    }
}
