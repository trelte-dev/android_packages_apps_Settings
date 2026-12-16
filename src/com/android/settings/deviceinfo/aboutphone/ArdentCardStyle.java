package com.android.settings.deviceinfo.aboutphone;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;

import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceGroup;
import androidx.preference.PreferenceGroupAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.android.settings.R;
import com.android.settingslib.widget.LayoutPreference;

/** ArdentOS: draws rounded ember cards behind groups of rows and styles category titles. */
public final class ArdentCardStyle extends RecyclerView.ItemDecoration {

    public static void styleCategories(PreferenceGroup group) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference p = group.getPreference(i);
            if (p instanceof PreferenceCategory) {
                p.setLayoutResource(R.layout.ardent_preference_category);
            }
            if (p instanceof PreferenceGroup) styleCategories((PreferenceGroup) p);
        }
    }

    public static void attach(RecyclerView list) {
        if (list == null) return;
        for (int i = 0; i < list.getItemDecorationCount(); i++) {
            if (list.getItemDecorationAt(i) instanceof ArdentCardStyle) return;
        }
        list.addItemDecoration(new ArdentCardStyle(list.getContext()));
    }

    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path mPath = new Path();
    private final RectF mRect = new RectF();
    private final float[] mRadii = new float[8];
    private final float mOuter, mInner;
    private final int mSide, mGap;

    private ArdentCardStyle(Context context) {
        float d = context.getResources().getDisplayMetrics().density;
        mPaint.setColor(context.getColor(R.color.ardent_card));
        mOuter = 22 * d;
        mInner = 6 * d;
        mSide = Math.round(16 * d);
        mGap = Math.round(2 * d);
    }

    private static boolean isCard(RecyclerView parent, int pos) {
        RecyclerView.Adapter<?> a = parent.getAdapter();
        if (!(a instanceof PreferenceGroupAdapter) || pos < 0 || pos >= a.getItemCount()) return false;
        Preference p = ((PreferenceGroupAdapter) a).getItem(pos);
        return p != null && !(p instanceof PreferenceCategory) && !(p instanceof LayoutPreference)
                && !(p instanceof ArdentAboutHeaderPreference)
                && !(p instanceof ArdentDeviceCardsPreference);
    }

    @Override
    public void getItemOffsets(Rect out, View view, RecyclerView parent, RecyclerView.State state) {
        int pos = parent.getChildAdapterPosition(view);
        if (!isCard(parent, pos)) return;
        out.left = mSide;
        out.right = mSide;
        if (isCard(parent, pos + 1)) out.bottom = mGap;
    }

    @Override
    public void onDraw(Canvas c, RecyclerView parent, RecyclerView.State state) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View v = parent.getChildAt(i);
            int pos = parent.getChildAdapterPosition(v);
            if (!isCard(parent, pos)) continue;
            float top = isCard(parent, pos - 1) ? mInner : mOuter;
            float bottom = isCard(parent, pos + 1) ? mInner : mOuter;
            mRadii[0] = mRadii[1] = mRadii[2] = mRadii[3] = top;
            mRadii[4] = mRadii[5] = mRadii[6] = mRadii[7] = bottom;
            mRect.set(v.getLeft(), v.getTop() + v.getTranslationY(),
                    v.getRight(), v.getBottom() + v.getTranslationY());
            mPath.reset();
            mPath.addRoundRect(mRect, mRadii, Path.Direction.CW);
            c.drawPath(mPath, mPaint);
        }
    }
}
