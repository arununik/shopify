package com.product_service.service;

import org.springframework.web.multipart.MultipartFile;

public interface S3Service {

    public String uploadFile(MultipartFile file, Integer brandId);
}
