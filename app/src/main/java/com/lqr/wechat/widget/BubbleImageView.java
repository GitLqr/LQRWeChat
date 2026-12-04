package com.lqr.wechat.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.widget.ImageView;

import com.lqr.wechat.R;

/**
 * @创建者 GitLqr
 * @描述 气泡型ImageView
 */
public class BubbleImageView extends ImageView {

    private static final int LOCATION_LEFT = 0;
    private static final Bitmap.Config BITMAP_CONFIG = Bitmap.Config.ARGB_8888;
    private static final int COLORDRAWABLE_DIMENSION = 1;

    private int mAngle = dp2px(10);
    private int mArrowTop = dp2px(40);
    private int mArrowWidth = dp2px(20);
    private int mArrowHeight = dp2px(20);
    private int mArrowOffset = 0;
    private int mArrowLocation = LOCATION_LEFT;

    private final RectF mDrawRect = new RectF();
    private final RectF mCornerRect = new RectF();
    private final RectF mShadowRect = new RectF();
    private final Path mBubblePath = new Path();
    private Rect mDrawableRect;
    private Bitmap mBitmap;
    private BitmapShader mBitmapShader;
    private Paint mBitmapPaint;
    private Matrix mShaderMatrix;
    private int mBitmapWidth;
    private int mBitmapHeight;

    private Paint mPaint;
    private int percent = 0;
    private boolean mShowText = true;//是否显示文字
    private boolean mShowShadow = true;//是否显示阴影

    public BubbleImageView(Context context) {
        this(context, null);
    }

    public BubbleImageView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BubbleImageView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        initView(attrs);
        mPaint = new Paint();
    }

    /**
     * 是否显示阴影
     */
    public void showShadow(boolean showShadow) {
        this.mShowShadow = showShadow;
        postInvalidate();
    }

    /**
     * 设置进度的百分比
     */
    public void setPercent(int percent) {
        this.percent = percent;
        postInvalidate();
    }


    /**
     * 设置进度文字是否显示
     */
    public void setProgressVisible(boolean show) {
        this.mShowText = show;
        postInvalidate();
    }

    private void initView(AttributeSet attrs) {
        if (attrs != null) {
            TypedArray a = getContext().obtainStyledAttributes(attrs,
                    R.styleable.BubbleImageView);
            mAngle = (int) a.getDimension(
                    R.styleable.BubbleImageView_bubble_angle, mAngle);
            mArrowHeight = (int) a.getDimension(
                    R.styleable.BubbleImageView_bubble_arrowHeight,
                    mArrowHeight);
            mArrowOffset = (int) a.getDimension(
                    R.styleable.BubbleImageView_bubble_arrowOffset,
                    mArrowOffset);
            mArrowTop = (int) a.getDimension(
                    R.styleable.BubbleImageView_bubble_arrowTop, mArrowTop);
            mArrowWidth = (int) a.getDimension(
                    R.styleable.BubbleImageView_bubble_arrowWidth, mArrowWidth);
            mArrowLocation = a.getInt(
                    R.styleable.BubbleImageView_bubble_arrowLocation,
                    mArrowLocation);
            mShowText = a.getBoolean(R.styleable.BubbleImageView_bubble_showText, mShowText);
            mShowShadow = a.getBoolean(R.styleable.BubbleImageView_bubble_showShadow, mShowShadow);
            a.recycle();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (getDrawable() == null || mBitmapPaint == null) {
            return;
        }
        mDrawRect.set(getPaddingLeft(), getPaddingTop(), getWidth() - getPaddingRight(),
                getHeight() - getPaddingBottom());
        mBubblePath.reset();
        if (mArrowLocation == LOCATION_LEFT) {
            leftPath(mDrawRect, mBubblePath);
        } else {
            rightPath(mDrawRect, mBubblePath);
        }

        canvas.drawPath(mBubblePath, mBitmapPaint);
        drawText(canvas, mAngle);
    }

    /**
     * 画进度文字和设置透明度
     *
     * @param canvas
     * @param radiusPx 圆角的半径
     */
    private void drawText(Canvas canvas, int radiusPx) {

        mPaint.setAntiAlias(true); // 消除锯齿
        mPaint.setStyle(Paint.Style.FILL);

        if (mShowShadow) {//根据是否要画阴影
            // 画阴影部分
            mPaint.setColor(Color.parseColor("#70000000"));// 半透明
            if (mArrowLocation == LOCATION_LEFT) {
                mShadowRect.set(mArrowWidth, 0, getWidth(), getHeight() - getHeight() * percent / 100);
            } else {
                mShadowRect.set(0, 0, getWidth() - mArrowWidth, getHeight() - getHeight() * percent / 100);
            }
            canvas.drawRoundRect(mShadowRect, radiusPx, radiusPx, mPaint);
        }


        if (mShowText) {//是否画文字
            //画文字
            mPaint.setTextSize(30);
            mPaint.setColor(Color.parseColor("#FFFFFF"));
            mPaint.setStrokeWidth(2);

            int marginLeft = mArrowLocation == LOCATION_LEFT
                    ? (getWidth() - mArrowWidth) / 2 : getWidth() / 2 - mArrowWidth;
            canvas.drawText(percent + "%", marginLeft,
                    getHeight() / 2, mPaint);
        }
    }

    public void rightPath(RectF rect, Path path) {
        float right = rect.right - mArrowWidth;
        path.moveTo(rect.left + mAngle, rect.top);
        path.lineTo(right - mAngle, rect.top);
        mCornerRect.set(right - mAngle * 2, rect.top, right, rect.top + mAngle * 2);
        path.arcTo(mCornerRect, 270, 90);
        path.lineTo(right, rect.top + mArrowTop);
        path.lineTo(rect.right, rect.top + mArrowTop - mArrowOffset);
        path.lineTo(right, rect.top + mArrowTop + mArrowHeight);
        path.lineTo(right, rect.bottom - mAngle);
        mCornerRect.set(right - mAngle * 2, rect.bottom - mAngle * 2, right, rect.bottom);
        path.arcTo(mCornerRect, 0, 90);
        path.lineTo(rect.left + mAngle, rect.bottom);
        mCornerRect.set(rect.left, rect.bottom - mAngle * 2, rect.left + mAngle * 2, rect.bottom);
        path.arcTo(mCornerRect, 90, 90);
        path.lineTo(rect.left, rect.top + mAngle);
        mCornerRect.set(rect.left, rect.top, rect.left + mAngle * 2, rect.top + mAngle * 2);
        path.arcTo(mCornerRect, 180, 90);
        path.close();
    }

    public void leftPath(RectF rect, Path path) {
        float left = rect.left + mArrowWidth;
        path.moveTo(left + mAngle, rect.top);
        path.lineTo(rect.right - mAngle, rect.top);
        mCornerRect.set(rect.right - mAngle * 2, rect.top, rect.right, rect.top + mAngle * 2);
        path.arcTo(mCornerRect, 270, 90);
        path.lineTo(rect.right, rect.bottom - mAngle);
        mCornerRect.set(rect.right - mAngle * 2, rect.bottom - mAngle * 2, rect.right, rect.bottom);
        path.arcTo(mCornerRect, 0, 90);
        path.lineTo(left + mAngle, rect.bottom);
        mCornerRect.set(left, rect.bottom - mAngle * 2, left + mAngle * 2, rect.bottom);
        path.arcTo(mCornerRect, 90, 90);
        path.lineTo(left, rect.top + mArrowTop + mArrowHeight);
        path.lineTo(rect.left, rect.top + mArrowTop - mArrowOffset);
        path.lineTo(left, rect.top + mArrowTop);
        path.lineTo(left, rect.top + mAngle);
        mCornerRect.set(left, rect.top, left + mAngle * 2, rect.top + mAngle * 2);
        path.arcTo(mCornerRect, 180, 90);
        path.close();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        Drawable drawable = getDrawable();
        if (drawable != null && !(drawable instanceof BitmapDrawable)
                && !(drawable instanceof ColorDrawable)
                && (drawable.getIntrinsicWidth() <= 0 || drawable.getIntrinsicHeight() <= 0)) {
            mBitmap = getBitmapFromDrawable(drawable);
        }
        setup();
    }

    @Override
    public void setImageBitmap(Bitmap bm) {
        super.setImageBitmap(bm);
        mBitmap = bm;
        setup();
    }

    @Override
    public void setImageDrawable(Drawable drawable) {
        super.setImageDrawable(drawable);
        mBitmap = getBitmapFromDrawable(drawable);
        setup();
    }

    @Override
    public void setImageResource(int resId) {
        super.setImageResource(resId);
        mBitmap = getBitmapFromDrawable(getDrawable());
        setup();
    }

    private Bitmap getBitmapFromDrawable(Drawable drawable) {
        if (drawable == null) {
            return null;
        }

        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }

        try {
            Bitmap bitmap;

            if (drawable instanceof ColorDrawable) {
                bitmap = Bitmap.createBitmap(COLORDRAWABLE_DIMENSION,
                        COLORDRAWABLE_DIMENSION, BITMAP_CONFIG);
            } else {
                int width = drawable.getIntrinsicWidth();
                int height = drawable.getIntrinsicHeight();
                if (width <= 0) {
                    width = Math.max(1, getWidth() - getPaddingLeft() - getPaddingRight());
                }
                if (height <= 0) {
                    height = Math.max(1, getHeight() - getPaddingTop() - getPaddingBottom());
                }
                bitmap = Bitmap.createBitmap(width, height, BITMAP_CONFIG);
            }

            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);
            return bitmap;
        } catch (OutOfMemoryError e) {
            return null;
        }
    }

    private void setup() {
        if (mBitmap == null) {
            return;
        }

        mBitmapShader = new BitmapShader(mBitmap, Shader.TileMode.CLAMP,
                Shader.TileMode.CLAMP);

        mBitmapPaint = new Paint();
        mBitmapPaint.setAntiAlias(true);
        mBitmapPaint.setShader(mBitmapShader);

        mBitmapHeight = mBitmap.getHeight();
        mBitmapWidth = mBitmap.getWidth();

        updateShaderMatrix();
        invalidate();
    }

    private void updateShaderMatrix() {
        float scale;
        float dx = 0;
        float dy = 0;

        mShaderMatrix = new Matrix();
        mShaderMatrix.set(null);

        mDrawableRect = new Rect(0, 0, getRight() - getLeft(), getBottom()
                - getTop());

        if (mBitmapWidth * mDrawableRect.height() > mDrawableRect.width()
                * mBitmapHeight) {
            scale = mDrawableRect.height() / (float) mBitmapHeight;
            dx = (mDrawableRect.width() - mBitmapWidth * scale) * 0.5f;
        } else {
            scale = mDrawableRect.width() / (float) mBitmapWidth;
            dy = (mDrawableRect.height() - mBitmapHeight * scale) * 0.5f;
        }

        mShaderMatrix.setScale(scale, scale);
        mShaderMatrix.postTranslate((int) (dx + 0.5f), (int) (dy + 0.5f));

        mBitmapShader.setLocalMatrix(mShaderMatrix);
    }

    private int dp2px(int dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
                getContext().getResources().getDisplayMetrics());
    }
}
