package com.liuyuqi.cloudlibrary.controller;

import cn.hutool.core.io.IoUtil;
import com.liuyuqi.cloudlibrary.annotation.AuthCheck;
import com.liuyuqi.cloudlibrary.common.BaseResponse;
import com.liuyuqi.cloudlibrary.common.ResultUtils;
import com.liuyuqi.cloudlibrary.constant.UserConstant;
import com.liuyuqi.cloudlibrary.exception.BusinessException;
import com.liuyuqi.cloudlibrary.exception.ErrorCode;
import com.liuyuqi.cloudlibrary.manager.MinioManager;
import io.minio.GetObjectResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/file")
public class FileController {

    @Resource
    private MinioManager minioManager;

    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @PostMapping("/test/upload")
    public BaseResponse<String> testUploadFile(@RequestPart("file") MultipartFile multipartFile) {
        String filename = multipartFile.getOriginalFilename();
        String filepath = String.format("test/%s", filename);
        File file = null;
        try {
            file = File.createTempFile("cloud-library-file-", null);
            multipartFile.transferTo(file);
            minioManager.putObject(filepath, file);
            return ResultUtils.success(minioManager.buildObjectUrl(filepath));
        } catch (Exception e) {
            log.error("file upload error, filepath = " + filepath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "上传失败");
        } finally {
            if (file != null) {
                boolean delete = file.delete();
                if (!delete) {
                    log.error("file delete error, filepath = {}", filepath);
                }
            }
        }
    }

    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @GetMapping("/test/download/")
    public void testDownloadFile(String filepath, HttpServletResponse response) throws IOException {
        try (GetObjectResponse objectResponse = minioManager.getObject(filepath)) {
            byte[] bytes = IoUtil.readBytes(objectResponse);
            response.setContentType("application/octet-stream;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + filepath);
            response.getOutputStream().write(bytes);
            response.getOutputStream().flush();
        } catch (Exception e) {
            log.error("file download error, filepath = " + filepath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "下载失败");
        }
    }
}
