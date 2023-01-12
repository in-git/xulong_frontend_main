package com.vanvov.modules.v2.common.utils;

import cn.hutool.core.io.FileUtil;
import com.vanvov.common.exception.CustomException;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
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
     * @return 获取文件名
     */
    public static String prefixName(String fullName) {
        if (fullName == null || fullName.length() == 0) return "";
        Matcher matcher = Pattern.compile("(.*\\.)([a-zA-Z0-9]+)$").matcher(fullName);

        if (!matcher.find()) return null;

        if (matcher.groupCount() > 1) return matcher.group(1);

        return fullName;

    }

    /**
     * @return 文件扩展名
     */
    public static String suffixName(String fullName) {

        if (fullName == null || fullName.length() == 0) return "";

        Matcher matcher = Pattern.compile("(.*\\.)([a-zA-Z0-9]+)$").matcher(fullName);

        if (!matcher.find()) return null;

        if (matcher.groupCount() > 1) return matcher.group(2);

        return "";
    }

    /**
     * @return 文件后缀名
     */
    public static String suffixName(MultipartFile file) {
        return file == null ? "" : suffixName(file.getOriginalFilename());
    }

    /**
     * @return 文件后缀名
     */
    public static String suffixName(File file) {
        return file == null ? "" : suffixName(file.getName());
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
                try (BufferedInputStream bis = new BufferedInputStream(Files.newInputStream(sourceFile.toPath()))) {
                    int tag;
                    while ((tag = bis.read()) != -1) {
                        out.write(tag);
                    }
                }
            }
        }
    }

    /**
     * 拼接路径
     *
     * @param path 路径
     */
    public static String correctPath(String path) {
        if (path == null) return "";
        path = path.endsWith("/") ? path : (path + "/");
        return path;
    }

    /**
     * 拼接后缀
     *
     * @param format 格式
     */
    public static String correctFormat(String format) {
        if (format == null) return "";
        format = format.startsWith(".") ? format : ("." + format);
        return format;
    }


    /**
     * 截断路径
     *
     * @param path     全路径
     * @param cropPath 去除路径
     * @return 相对路径
     */
    public static String relativePath(String path, String cropPath) {
        if (path == null) return "";
        return path.replace("\\", "/").substring(cropPath == null ? 0 : cropPath.length());
    }

    /**
     * 读取文件
     *
     * @param path   文件路径
     * @param name   文件名
     * @param format 文件格式
     */
    public static StringBuilder readFile(String path, Object name, String format) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (BufferedInputStream in = new BufferedInputStream(Files.newInputStream(Paths.get(correctPath(path) + name + correctFormat(format))))) {
            int length = 2048;
            int offset = 0;
            byte[] bytes = new byte[length];
            while ((length = in.read(bytes, offset, length)) != -1) {
                builder.append(new String(bytes, StandardCharsets.UTF_8));
                offset = length;
            }
            if (builder.length() == 0) {
                throw new CustomException("can't read the file,it's size is zero");
            }
            return builder;
        }
    }

    /**
     * 写入文件
     *
     * @param path   文件路径
     * @param name   文件名
     * @param format 文件格式
     * @param bytes  数据
     */
    public static void writeFile(String path, Object name, String format, byte[] bytes) {
        try (BufferedOutputStream out = new BufferedOutputStream(Files.newOutputStream(Paths.get(correctPath(path) + name + correctFormat(format))))) {
            out.write(bytes);
        } catch (IOException e) {
            throw new CustomException("can't write zero bytes to file", e);
        }
    }

    /**
     * 创建文件
     *
     * @param path   文件路径
     * @param name   文件名
     * @param format 文件格式
     */
    public static File touchFile(String path, Object name, String format) {
        return new File(correctPath(path) + name + correctFormat(format));
    }

    /**
     * 删除文件
     *
     * @param path   文件路径
     * @param name   文件名
     * @param format 文件格式
     */
    public static void removeFile(String path, Object name, String format) {
        File file = new File(correctPath(path) + name + correctFormat(format));
        if (file.exists() && file.isFile()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }


    /**
     * @param path   文件路径
     * @param name   文件名
     * @param format 文件格式
     */
    public static String bufferImageToFile(String path, Object name, String format, BufferedImage image, String cropPath) {
        File file = touchFile(path, name, format);
        try {
            ImageIO.write(image, format, file);
        } catch (IOException e) {
            throw new CustomException("image bytes to  file error", e);
        }
        return relativePath(file.getPath(), cropPath);
    }

}
