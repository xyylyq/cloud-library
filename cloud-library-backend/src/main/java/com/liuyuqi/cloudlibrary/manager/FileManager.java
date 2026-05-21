package com.liuyuqi.cloudlibrary.manager;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RandomUtil;
import com.liuyuqi.cloudlibrary.exception.BusinessException;
import com.liuyuqi.cloudlibrary.exception.ErrorCode;
import com.liuyuqi.cloudlibrary.exception.ThrowUtils;
import com.liuyuqi.cloudlibrary.model.dto.file.UploadPictureResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
@Deprecated
public class FileManager {

    @Resource
    private MinioManager minioManager;

    public UploadPictureResult uploadPicture(MultipartFile multipartFile, String uploadPathPrefix) {
        validPicture(multipartFile);
        String originalFilename = multipartFile.getOriginalFilename();
        String suffix = FileUtil.getSuffix(originalFilename);
        String uploadPath = String.format("%s/%s_%s.%s", uploadPathPrefix, FileUtil.mainName(originalFilename),
                RandomUtil.randomString(12), suffix);
        File file = null;
        try {
            file = File.createTempFile("cloud-library-upload-", "." + suffix);
            multipartFile.transferTo(file);
            BufferedImage image = ImageIO.read(file);
            if (image == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "图片格式错误");
            }
            minioManager.putObject(uploadPath, file);
            UploadPictureResult result = new UploadPictureResult();
            result.setUrl(minioManager.buildObjectUrl(uploadPath));
            result.setThumbnailUrl(result.getUrl());
            result.setPicName(FileUtil.mainName(originalFilename));
            result.setPicSize(FileUtil.size(file));
            result.setPicWidth(image.getWidth());
            result.setPicHeight(image.getHeight());
            result.setPicScale(NumberUtil.round(image.getWidth() * 1.0 / image.getHeight(), 2).doubleValue());
            result.setPicFormat(suffix);
            return result;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("picture upload to MinIO failed", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "上传失败");
        } finally {
            deleteTempFile(file);
        }
    }

    private void validPicture(MultipartFile multipartFile) {
        ThrowUtils.throwIf(multipartFile == null, ErrorCode.PARAMS_ERROR, "文件不能为空");
        long fileSize = multipartFile.getSize();
        final long TWO_MB = 2 * 1024 * 1024;
        ThrowUtils.throwIf(fileSize > TWO_MB, ErrorCode.PARAMS_ERROR, "文件大小不能超过 2MB");
        String fileSuffix = FileUtil.getSuffix(multipartFile.getOriginalFilename());
        final List<String> allowFormatList = Arrays.asList("jpeg", "png", "jpg", "webp");
        ThrowUtils.throwIf(!allowFormatList.contains(fileSuffix), ErrorCode.PARAMS_ERROR, "文件类型错误");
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
