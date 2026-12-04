package com.lqr.wechat.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.support.v4.content.FileProvider;
import android.text.TextUtils;

import java.io.File;

/**
 * @创建者 GitLqr
 * @描述 文件打开工具类
 */
public class FileOpenUtils {

    private static final String FILE_PROVIDER_SUFFIX = ".fileprovider";

    /**
     * 调用手机上能打开对应类型文件的程序
     *
     * @param context
     * @param path
     * @return true表示成功找到程序，false表示找不到能成功打开的程序
     */
    public static boolean openFile(Context context, String path) {
        if (context == null || TextUtils.isEmpty(path)) {
            return false;
        }
        File file = new File(path);
        if (!file.isFile()) {
            return false;
        }
        Uri uri = getShareUri(context, file);
        if (uri == null) {
            //The file lives outside the roots declared in res/xml/file_paths.xml
            return false;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setDataAndType(uri, MimeTypeUtils.getMimeType(path));
        try {
            context.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException e) {
            return false;
        }
    }

    /**
     * 7.0 起禁止把 file:// uri 交给别的应用，改用 FileProvider 的 content:// uri
     *
     * @return null 表示该文件不在 file_paths.xml 声明的目录内
     */
    private static Uri getShareUri(Context context, File file) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            return Uri.fromFile(file);
        }
        try {
            return FileProvider.getUriForFile(context,
                    context.getPackageName() + FILE_PROVIDER_SUFFIX, file);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
