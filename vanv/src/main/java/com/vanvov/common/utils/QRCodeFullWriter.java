package com.vanvov.common.utils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.Writer;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.google.zxing.qrcode.encoder.ByteMatrix;
import com.google.zxing.qrcode.encoder.Encoder;
import com.google.zxing.qrcode.encoder.QRCode;

import java.util.Map;

public class QRCodeFullWriter implements Writer {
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
            ErrorCorrectionLevel errorCorrectionLevel = ErrorCorrectionLevel.L;
            int quietZone = 4;
            if (hints != null) {
                if (hints.containsKey(EncodeHintType.ERROR_CORRECTION)) {
                    errorCorrectionLevel = ErrorCorrectionLevel.valueOf(hints.get(EncodeHintType.ERROR_CORRECTION).toString());
                }
                // 边距
                if (hints.containsKey(EncodeHintType.MARGIN)) {
                    quietZone = Integer.parseInt(hints.get(EncodeHintType.MARGIN).toString());
                }
            }
            // 生成二维码
            QRCode code = Encoder.encode(contents, errorCorrectionLevel, hints);
            // 读取二维码矩阵数据
            ByteMatrix input = code.getMatrix();
            if (input == null) {
                throw new IllegalStateException("can't not read byteMatrix of qrcode!");
            }
            // 矩阵大小
            int inputWidth = input.getWidth();
            int inputHeight = input.getHeight();
            // 矩阵+边距
            int outputWidth = width - quietZone * 2;
            int outputHeight = height - quietZone * 2;

            // 计算二维码与提供尺寸的倍率关系
            int multiple = Math.min(outputWidth / inputWidth, outputHeight / inputHeight);

            BitMatrix output = new BitMatrix(width, height);
            int inputY = 0;
            for (int outputY = quietZone; inputY < inputHeight; outputY += multiple) {
                int inputX = 0;
                for (int outputX = quietZone; inputX < inputWidth; outputX += multiple) {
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
}