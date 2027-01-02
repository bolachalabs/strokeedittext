package pt.bolachalabs.strokeedittext;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Debug;
import android.os.Looper;
import android.text.InputType;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;

import androidx.annotation.NonNull;

public class StrokeEditText extends androidx.appcompat.widget.AppCompatEditText {

    private static final String TAG = "StrokeEditText";

    private TextPaint mTextPainter;
    private TextPaint mStrokePainter;
    private TextPaint mHintPainter;

    private float mStrokeWidth = 1;
    private int mStrokeColor = Color.BLACK;

    private boolean mDebugEnabled = false;

    public StrokeEditText(@NonNull Context context) {
        super(context);

        this.mDebugEnabled = Debug.isDebuggerConnected();

        setUp();
    }

    public StrokeEditText(@NonNull Context context, AttributeSet attrs) {
        super(context, attrs);

        this.mDebugEnabled = Debug.isDebuggerConnected();

        setUp();
        loadAttributes(attrs);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final String textValue = String.valueOf(getText());
        final String hintValue = String.valueOf(getHint());

        if (textValue.isEmpty()) {
            drawTextPaint(canvas, mHintPainter, hintValue);
            return;
        }

        // Draw stroke first.
        drawTextPaint(canvas, mStrokePainter, textValue);

        // Draw text on top after.
        drawTextPaint(canvas, mTextPainter, textValue);
    }

    ////
    // Getters
    ////

    /**
     * Get the previously set stroke color.
     */
    public int getStrokeColor() {
        return mStrokeColor;
    }

    /**
     * Get the stroke width.
     */
    public float getStrokeWidth() {
        return mStrokeWidth;
    }

    ////
    // Setters
    ////

    /**
     * Set the stroke color.
     */
    public void setStrokeColor(int color) {
        this.mStrokeColor = color;

        markAsInvalid();
    }

    /**
     * Set the stroke width.
     */
    public void setStrokeWidth(float width) {
        this.mStrokeWidth = width;

        markAsInvalid();
    }

    ////
    // Functions

    /// /

    private void setUp() {
        final int color = getCurrentTextColor();
        final float textSize = getTextSize();
        final Typeface typeface = getTypeface();

        setInputType(InputType.TYPE_CLASS_TEXT);
        setImeOptions(EditorInfo.IME_ACTION_DONE);

        ////
        // Text
        ////

        mTextPainter = new TextPaint();

        mTextPainter.setStyle(Paint.Style.FILL);
        mTextPainter.setAntiAlias(true);

        mTextPainter.setTextSize(textSize);
        mTextPainter.setTypeface(typeface);

        mTextPainter.setColor(color);

        ////
        // Stroke
        ////

        mStrokePainter = new TextPaint();

        mStrokePainter.setStyle(Paint.Style.STROKE);
        mStrokePainter.setAntiAlias(true);

        mStrokePainter.setTypeface(typeface);
        mStrokePainter.setTextSize(textSize);

        mStrokePainter.setStrokeWidth(mStrokeWidth);
        mStrokePainter.setColor(mStrokeColor);

        ////
        // Hint
        ////

        mHintPainter = new TextPaint();

        mHintPainter.setStyle(Paint.Style.FILL);
        mHintPainter.setAntiAlias(true);

        mHintPainter.setTypeface(typeface);
        mHintPainter.setTextSize(getTextSize());

        mHintPainter.setColor(getCurrentHintTextColor());
    }

    /**
     * Load any defined attributes.
     */
    private void loadAttributes(AttributeSet attrs) {
        final Context context = getContext();

        try (TypedArray attrArray = context.obtainStyledAttributes(
                attrs,
                R.styleable.StrokeEditText,
                0,
                0
        )) {
            final int attrColor = attrArray.getColor(
                    R.styleable.StrokeEditText_strokeColor,
                    mStrokeColor
            );

            final float attrWidth = attrArray.getDimension(
                    R.styleable.StrokeEditText_strokeWidth,
                    mStrokeWidth
            );

            setStrokeColor(attrColor);
            setStrokeWidth(attrWidth);
        }
    }

    private boolean isInUiThread() {
        final Looper looper = Looper.getMainLooper();

        return looper.isCurrentThread();
    }

    private Layout.Alignment getTextLayoutAlignment() {
        final int gravity = getGravity();

        if ((gravity & Gravity.CENTER_HORIZONTAL) == Gravity.CENTER_HORIZONTAL) {
            return Layout.Alignment.ALIGN_CENTER;
        }

        if ((gravity & Gravity.RIGHT) == Gravity.RIGHT) {
            return Layout.Alignment.ALIGN_OPPOSITE;
        }

        return Layout.Alignment.ALIGN_NORMAL;
    }

    private StaticLayout getTextLayout(String value, TextPaint paint) {
        final int textWidth = getWidth() - getPaddingLeft() - getPaddingRight();

        final StaticLayout.Builder builder = StaticLayout.Builder.obtain(
                value,
                0,
                value.length(),
                paint,
                textWidth
        );

        builder.setAlignment(getTextLayoutAlignment());
        builder.setLineSpacing(0, 1);
        builder.setIncludePad(false);

        return builder.build();
    }

    private void drawTextPaint(Canvas canvas, TextPaint paint, String value) {
        final StaticLayout layout = getTextLayout(value, paint);

        canvas.save();
        canvas.translate(getPaddingLeft(), getPaddingTop());

        layout.draw(canvas);

        canvas.restore();
    }

    private void markAsInvalid() {
        checkThreadAndInvalidate();

        requestLayout();
    }

    private void checkThreadAndInvalidate() {
        if (isInUiThread()) {
            if (mDebugEnabled) {
                Log.d(TAG, "Invalidating view immediately.");
            }

            invalidate();

            return;
        }

        if (mDebugEnabled) {
            Log.d(TAG, "Invalidating view on the next cycle.");
        }

        postInvalidate();
    }
}
