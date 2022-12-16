package com.vanvov.common.utils.file;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.exception.file.FileNameLengthLimitExceededException;
import com.vanvov.common.exception.file.FileSizeLimitExceededException;
import com.vanvov.common.exception.file.InvalidExtensionException;
import com.vanvov.common.utils.DateUtils;
import org.apache.commons.io.FilenameUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Objects;

/**
 * 文件上传工具类
 *
 * @author vanv
 */
public class FileUploadUtils {
    /**
     * 默认大小 50M
     */
    public static final long DEFAULT_MAX_SIZE = 50 * 1024 * 1024;

    /**
     * 默认的文件名最大长度 100
     */
    public static final int DEFAULT_FILE_NAME_LENGTH = 100;

    /**
     * 默认上传的地址
     */
    private static final String defaultBaseDir = VanvConfig.getProfile();

    /**
     * 以默认配置进行文件上传
     *
     * @param file 上传的文件
     * @return 文件名称
     * @throws IOException
     */
    public static String upload(MultipartFile file) throws IOException {
        return upload(defaultBaseDir, file);
    }

    /**
     * 根据文件路径上传
     *
     * @param baseDir 相对应用的基目录
     * @param file    上传的文件
     * @return 文件名称
     * @throws IOException
     */
    public static String upload(String baseDir, MultipartFile file) throws IOException {
        try {
            return upload(baseDir, file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION, null, null);
        } catch (Exception e) {
            throw new IOException(e.getMessage(), e);
        }
    }

    public FileUploadUtils() {
        super();
    }

    /**
     * 文件上传
     *
     * @param baseDir          相对应用的基目录
     * @param file             上传的文件
     * @param allowedExtension 上传文件类型
     * @param subPath          子目录
     * @return 返回上传成功的文件名
     * @throws FileSizeLimitExceededException       如果超出最大大小
     * @throws FileNameLengthLimitExceededException 文件名太长
     * @throws IOException                          比如读写文件出错时
     * @throws InvalidExtensionException            文件校验异常
     */
    public static String upload(String baseDir, MultipartFile file, String[] allowedExtension, String subPath, String fileName) throws FileSizeLimitExceededException, IOException, FileNameLengthLimitExceededException, InvalidExtensionException {
        int fileNameLength = Objects.requireNonNull(file.getOriginalFilename()).length();
        if (fileNameLength > FileUploadUtils.DEFAULT_FILE_NAME_LENGTH) {
            throw new FileNameLengthLimitExceededException(FileUploadUtils.DEFAULT_FILE_NAME_LENGTH);
        }

        assertAllowed(file, allowedExtension);

        fileName = fileName == null ? extractFilename(file) : fileName;
        // 创建目录
        File mkdir = FileUtil.mkdir(String.format("%s/%s" , baseDir, subPath == null ? DateUtils.datePath() : subPath));
        try (FileOutputStream out = new FileOutputStream(new File(mkdir.getCanonicalPath(), fileName))) {
            out.write(file.getBytes());
            out.flush();
        }
        // 返回访问路径
        return String.format("%s/%s/%s" , Constants.RESOURCE_PREFIX, subPath, fileName);
    }

    /**
     * 编码文件名
     */
    public static String extractFilename(MultipartFile file) {
        String extension = getExtension(file);
        return IdUtil.fastUUID() + "." + extension;
    }

    public static File getAbsoluteFile(String uploadDir, String fileName) throws IOException {
        File desc = new File(uploadDir + File.separator + fileName);

        if (!desc.exists()) {
            if (!desc.getParentFile().exists()) {
                desc.getParentFile().mkdirs();
            }
        }
        return desc;
    }

    public static String getPathFileName(String uploadDir, String fileName) throws IOException {
        int dirLastIndex = VanvConfig.getProfile().length() + 1;
        String currentDir = StrUtil.subSuf(uploadDir, dirLastIndex);
        return Constants.RESOURCE_PREFIX + "/" + currentDir + "/" + fileName;
    }

    /**
     * 文件大小校验
     *
     * @param file 上传的文件
     * @return
     * @throws FileSizeLimitExceededException 如果超出最大大小
     * @throws InvalidExtensionException
     */
    public static void assertAllowed(MultipartFile file, String[] allowedExtension) throws FileSizeLimitExceededException, InvalidExtensionException {
        long size = file.getSize();
        if (size > DEFAULT_MAX_SIZE) {
            throw new FileSizeLimitExceededException(DEFAULT_MAX_SIZE / 1024 / 1024);
        }
        String fileName = file.getOriginalFilename();
        String extension = getExtension(file);
        if (allowedExtension != null && !isAllowedExtension(extension, allowedExtension)) {
            if (allowedExtension == MimeTypeUtils.IMAGE_EXTENSION) {
                throw new InvalidExtensionException.InvalidImageExtensionException(allowedExtension, extension,
                        fileName);
            } else if (allowedExtension == MimeTypeUtils.FLASH_EXTENSION) {
                throw new InvalidExtensionException.InvalidFlashExtensionException(allowedExtension, extension,
                        fileName);
            } else if (allowedExtension == MimeTypeUtils.MEDIA_EXTENSION) {
                throw new InvalidExtensionException.InvalidMediaExtensionException(allowedExtension, extension,
                        fileName);
            } else if (allowedExtension == MimeTypeUtils.VIDEO_EXTENSION) {
                throw new InvalidExtensionException.InvalidVideoExtensionException(allowedExtension, extension,
                        fileName);
            } else {
                throw new InvalidExtensionException(allowedExtension, extension, fileName);
            }
        }

    }

    /**
     * 判断MIME类型是否是允许的MIME类型
     *
     * @param extension
     * @param allowedExtension
     * @return
     */
    public static boolean isAllowedExtension(String extension, String[] allowedExtension) {
        for (String str : allowedExtension) {
            if (str.equalsIgnoreCase(extension)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取文件名的后缀
     *
     * @param file 表单文件
     * @return 后缀名
     */
    public static String getExtension(MultipartFile file) {
        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        if (Validator.isEmpty(extension)) {
            extension = MimeTypeUtils.getExtension(file.getContentType());
        }
        return extension;
    }

    /**
     * @param baseDir 文件路径
     * @param base64  图片内容
     * @return 文件名称
     * @throws IOException
     * @author mds
     * @DateTime 2022年3月15日 下午5:30:39
     * @serverComment
     */
    public static String uploadBase64(String baseDir, String base64, String prex) throws IOException {
        if (StrUtil.isBlank(base64) || !base64.startsWith("data:image")) {
            return "" ;
        }
        String[] arr = base64.split("#");
        StringBuffer urls = new StringBuffer();
        try {
            for (String str : arr) {
                str = str.substring(str.indexOf(",") + 1);
                BufferedImage image = ImgUtil.copyImage(ImgUtil.toImage(str), BufferedImage.TYPE_BYTE_BINARY);
                String fileName = DateUtils.datePath() + "/" + IdUtil.fastUUID() + ".bmp" ;
                ImageIO.write(image, "bmp" , getAbsoluteFile(baseDir, fileName));
                String url = prex + getPathFileName(baseDir, fileName);
                urls.append(url).append("#");
            }
        } catch (IOException e) {
            throw new IOException(e.getMessage(), e);
        }
        return urls.substring(0, urls.length() - 1);
    }

    /**
     * @param baseDir 文件路径
     * @param base64  图片内容
     * @return 文件名称
     * @throws IOException
     * @author zsj
     * @DateTime 2022年10月17日 下午16:03
     * @remark 新增需求（Oct 17, 2022 Mon）：价签图片文件名称改为使用价签id
     */
    public static String uploadBase64(String baseDir, String base64, String prex, Long tagId) throws IOException {
        if (StrUtil.isBlank(base64) || !base64.startsWith("data:image")) {
            return "" ;
        }

        String[] arr = base64.split("#");
        StringBuffer urls = new StringBuffer();

        try {
            int iCounter = 1;

            for (String str : arr) {
                str = str.substring(str.indexOf(",") + 1);
                BufferedImage image = ImgUtil.copyImage(ImgUtil.toImage(str), BufferedImage.TYPE_BYTE_BINARY); //图像所有数据会转成黑白色（即单色）
                String fileName = DateUtils.datePath() + "/" + tagId.toString() + "_" + iCounter + ".bmp" ;
                ImageIO.write(image, "bmp" , getAbsoluteFile(baseDir, fileName));
                String url = prex + getPathFileName(baseDir, fileName);
                urls.append(url).append("#");
                iCounter++;
            }
        } catch (IOException e) {
            throw new IOException(e.getMessage(), e);
        }

        return urls.substring(0, urls.length() - 1);
    }
}
