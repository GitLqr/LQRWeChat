package com.lqr.wechat.util;

import android.text.Editable;
import android.text.TextWatcher;

/**
 * TextWatcher with empty before/after callbacks; override onTextChanged.
 */
public abstract class SimpleTextWatcher implements TextWatcher {

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override
    public void afterTextChanged(Editable s) {
    }
}
