package com.lqr.wechat.util;

import android.view.View;
import android.widget.EditText;

import com.lqr.wechat.R;

/**
 * Highlights the underline of an EditText while it has focus.
 */
public final class InputFocusHelper {

    private InputFocusHelper() {
    }

    public static void bindUnderline(EditText editText, View underline) {
        editText.setOnFocusChangeListener((v, hasFocus) ->
                underline.setBackgroundColor(UIUtils.getColor(hasFocus ? R.color.green0 : R.color.line)));
    }
}
