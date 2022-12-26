package com.vanvov.modules.v2.common.utils;

import cn.hutool.core.io.FileUtil;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * @author: HuangYongLang
 * @Date: 2022/2/19
 * @Time: 下午4:46
 * @Description:
 * @Version: 1.0
 */
public final class FileUtils extends FileUtil {
    /**
     * @return 文件扩展名
     */
    public static String suffixName(String fullName) {

        if (fullName == null || fullName.length() == 0) return null;

        Matcher matcher = Pattern.compile("(.*\\.)([a-zA-Z0-9]+)$").matcher(fullName);

        if (!matcher.find()) return null;

        if (matcher.groupCount() > 1) return matcher.group(2);

        return null;
    }

    /**
     * @return 文件后缀名
     */
    public static String suffixName(File file) {

        if (file == null || file.getName().length() == 0) return null;

        return suffixName(file.getName());
    }


    /**
     * 文件压缩
     *
     * @param out        输出流
     * @param sourceFile 源目录
     * @param base       路径
     */
    public static void compress(ZipOutputStream out, File sourceFile, String base) throws IOException {
        if (sourceFile.exists()) {
            if (sourceFile.isDirectory()) {
                File[] listFiles = sourceFile.listFiles();
                if (listFiles != null) {
                    for (File listFile : listFiles) {
                        compress(out, listFile, base + "/" + listFile.getName());
                    }
                }
            } else {
                out.putNextEntry(new ZipEntry(base));
                try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(sourceFile))) {
                    int tag;
                    while ((tag = bis.read()) != -1) {
                        out.write(tag);
                    }
                }
            }
        }
    }

}
