package com.liuyuqi.cloudlibrary.manager.upload;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RandomUtil;
import com.liuyuqi.cloudlibrary.exception.BusinessException;
import com.liuyuqi.cloudlibrary.exception.ErrorCode;
import com.liuyuqi.cloudlibrary.manager.MinioManager;
import com.liuyuqi.cloudlibrary.model.dto.file.UploadPictureResult;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Date;

@Slf4j
public abstract class PictureUploadTemplate {

    @Resource
    private MinioManager minioManager;

    public UploadPictureResult uploadPicture(Object inputSource, String uploadPathPrefix) {
        validPicture(inputSource);
        String uuid = RandomUtil.randomString(16);
        String originalFilename = getOriginFilename(inputSource);
        String suffix = FileUtil.getSuffix(originalFilename);
        String uploadFilename = String.format("%s_%s.%s", DateUtil.formatDate(new Date()), uuid, suffix);
        String uploadPath = String.format("%s/%s", uploadPathPrefix, uploadFilename);
        File file = null;
        try {
            file = File.createTempFile("cloud-library-upload-", "." + suffix);
            processFile(inputSource, file);
            BufferedImage image = ImageIO.read(file);
            if (image == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "图片格式错误");
            }
            minioManager.putObject(uploadPath, file);
            return buildResult(originalFilename, file, uploadPath, image);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("picture upload to MinIO failed", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "上传失败");
        } finally {
            deleteTempFile(file);
        }
    }

    protected abstract void validPicture(Object inputSource);

    protected abstract String getOriginFilename(Object inputSource);

    protected abstract void processFile(Object inputSource, File file) throws Exception;

    private UploadPictureResult buildResult(String originalFilename, File file, String uploadPath, BufferedImage image) {
        int picWidth = image.getWidth();
        int picHeight = image.getHeight();
        double picScale = NumberUtil.round(picWidth * 1.0 / picHeight, 2).doubleValue();
        UploadPictureResult uploadPictureResult = new UploadPictureResult();
        uploadPictureResult.setUrl(minioManager.buildObjectUrl(uploadPath));
        uploadPictureResult.setThumbnailUrl(uploadPictureResult.getUrl());
        uploadPictureResult.setPicName(FileUtil.mainName(originalFilename));
        uploadPictureResult.setPicSize(FileUtil.size(file));
        uploadPictureResult.setPicWidth(picWidth);
        uploadPictureResult.setPicHeight(picHeight);
        uploadPictureResult.setPicScale(picScale);
        uploadPictureResult.setPicFormat(FileUtil.getSuffix(originalFilename));
        uploadPictureResult.setPicColor(toHexColor(image.getRGB(picWidth / 2, picHeight / 2)));
        return uploadPictureResult;
    }

    private String toHexColor(int rgb) {
        return String.format("0x%06X", (0xFFFFFF & rgb));
    }

    public void deleteTempFile(File file) {
        if (file == null) {
            return;
        }
        boolean deleteResult = file.delete();
        if (!deleteResult) {
            log.error("file delete error, filepath = {}", file.getAbsolutePath());
        }
    }
}
