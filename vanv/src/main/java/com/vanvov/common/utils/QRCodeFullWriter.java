package com.vanvov.common.utils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.Writer;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.google.zxing.qrcode.decoder.Version;
import com.google.zxing.qrcode.encoder.ByteMatrix;
import com.google.zxing.qrcode.encoder.Encoder;
import com.google.zxing.qrcode.encoder.QRCode;
import javassist.*;
import lombok.SneakyThrows;

import java.util.Map;

public class QRCodeFullWriter implements Writer {
    /**
     * 替换点阵版本
     */
    private static volatile boolean dynamic = true;

    /**
     * 重写点阵版本逻辑
     *
     * @see com.google.zxing.qrcode.encoder.Encoder
     */
    public static Version chooseVersion(int numInputBits, ErrorCorrectionLevel ecLevel) throws WriterException {
        // In the following comments, we use numbers of Version 7-H.
        for (int versionNum = 1; versionNum <= 40; versionNum++) {
            Version version = Version.getVersionForNumber(versionNum);
            int numBytes = version.getTotalCodewords();
            Version.ECBlocks ecBlocks = version.getECBlocksForLevel(ecLevel);
            int numEcBytes = ecBlocks.getTotalECCodewords();
            int numDataBytes = numBytes - numEcBytes;
            int totalInputBytes = (numInputBits + 7) / 8;
            if (numDataBytes >= totalInputBytes) {
                for (int i = 2; i <= 40; i += 5) {
                    // 矩阵生成大小 i*4+21
                    if (versionNum <= i) return Version.getVersionForNumber(i);
                }
                // 177*177
                return version;
            }
        }
        throw new WriterException("Data too big");
    }

    /**
     * 动态修改zxing源码
     */
    @SneakyThrows(value = {NotFoundException.class, CannotCompileException.class})
    private void qrcodeVersionChose() {
        if (dynamic) {
            synchronized (QRCodeFullWriter.class) {
                if (dynamic) {
                    ClassPool pool = ClassPool.getDefault();
                    CtClass ctClass = pool.get("com.google.zxing.qrcode.encoder.Encoder");

                    CtMethod cm = ctClass.getDeclaredMethod("chooseVersion");
                    ctClass.removeMethod(cm);
                    String method = "private static com.google.zxing.qrcode.decoder.Version chooseVersion(int numInputBits, com.google.zxing.qrcode.decoder.ErrorCorrectionLevel ecLevel) throws com.google.zxing.WriterException { return com.vanvov.common.utils.QRCodeFullWriter.chooseVersion(numInputBits,ecLevel); }";
                    CtMethod make = CtMethod.make(method, ctClass);
                    ctClass.addMethod(make);

                    ctClass.toClass();
                    dynamic = false;
                }
            }
        }
    }

    @Override
    public BitMatrix encode(String contents, BarcodeFormat format, int width, int height) throws WriterException {
        return this.encode(contents, format, width, height, null);
    }

    @Override
    public BitMatrix encode(String contents, BarcodeFormat format, int width, int height, Map<EncodeHintType, ?> hints) throws WriterException {
        if (contents.isEmpty()) {
            throw new IllegalArgumentException("Found empty contents");
        } else if (format != BarcodeFormat.QR_CODE) {
            throw new IllegalArgumentException("Can only encode QR_CODE, but got " + format);
        } else if (width >= 0 && height >= 0) {

            ErrorCorrectionLevel errorLevel = null;
            if (hints != null) {
                if (hints.containsKey(EncodeHintType.ERROR_CORRECTION)) {
                    errorLevel = ErrorCorrectionLevel.valueOf(hints.get(EncodeHintType.ERROR_CORRECTION).toString());
                }
            }
            // 生成二维码
            QRCode code = Encoder.encode(contents, errorLevel == null ? ErrorCorrectionLevel.H : errorLevel, hints);
            // 读取二维码矩阵数据
            ByteMatrix input = code.getMatrix();
            if (input == null) {
                throw new IllegalStateException("can't not read byteMatrix of qrcode!");
            }
            // 矩阵大小
            int size = input.getWidth();

            // 计算二维码与提供尺寸的倍率关系
            int multiple = 1/*Math.min(width / size, height / size)*/;
            BitMatrix output = new BitMatrix(size, size);
            int inputY = 0;
            for (int outputY = 0; inputY < size; outputY += multiple) {
                int inputX = 0;
                for (int outputX = 0; inputX < size; outputX += multiple) {
                    if (input.get(inputX, inputY) == 1) {
                        output.setRegion(outputX, outputY, multiple, multiple);
                    }
                    ++inputX;
                }
                ++inputY;
            }
            return output;
        } else {
            throw new IllegalArgumentException("Requested dimensions are too small: " + width + 'x' + height);
        }
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> 543453b40097b76d31985e82d3c493912f036b24
