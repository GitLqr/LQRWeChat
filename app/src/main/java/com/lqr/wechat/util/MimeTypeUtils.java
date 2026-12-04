package com.lqr.wechat.util;

import android.webkit.MimeTypeMap;

import java.util.Locale;

/**
 * Author: wyouflf
 * Date: 13-7-26
 * Time: 下午2:31
 */
public class MimeTypeUtils {

    private static final String DEFAULT_MIME_TYPE = "application/octet-stream";

    private MimeTypeUtils() {
    }

    public static String getMimeType(final String fileName) {
        if (fileName == null) {
            return DEFAULT_MIME_TYPE;
        }
        int extPos = fileName.lastIndexOf(".");
        if (extPos == -1 || extPos == fileName.length() - 1) {
            return DEFAULT_MIME_TYPE;
        }
        //MimeTypeMap only knows lower case extensions and returns null for the ones it does not know
        String ext = fileName.substring(extPos + 1).toLowerCase(Locale.US);
        String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
        return mimeType == null ? DEFAULT_MIME_TYPE : mimeType;
    }
}
