package com.product_service.service;


import com.product_service.entity.Brand;
import com.product_service.entity.Image;
import com.product_service.repository.BrandRepository;
import com.product_service.repository.ImageRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class S3ServiceImpl implements S3Service{


    private ImageRepository imageRepository;
    private BrandRepository brandRepository;
    private final S3Client s3Client;

    @Value("${aws.bucketName}")
    private String bucketName;

    @Value("${aws.region}")
    private String region;

    public S3ServiceImpl(ImageRepository imageRepository, BrandRepository brandRepository, S3Client s3Client) {
        this.imageRepository = imageRepository;
        this.brandRepository = brandRepository;
        this.s3Client = s3Client;
    }
    //For single File upload use below code
//    @Override
//    public String uploadFile(MultipartFile file) {
//        try {
//            String fileName = System.currentTimeMillis()+"_"+file.getOriginalFilename();
//
//            PutObjectRequest request = PutObjectRequest.builder()
//                    .bucket(bucketName)
//                    .key(fileName)
//                    .contentType(file.getContentType())
//                    .build();
//
//            s3Client.putObject(
//                    request,
//                    RequestBody.fromInputStream(file.getInputStream(), file.getSize())
//            );
//
//            return "https://" + bucketName + ".s3." + region + ".amazonaws.com/" + fileName;
//
//        } catch (Exception e) {
//            throw new RuntimeException("Upload failed", e);
//        }
//    }

    //For Multiple File uploads
    @Override
    public String uploadFile(MultipartFile file, Integer brandId) {
        try {
            String fileName = System.currentTimeMillis()+"_"+file.getOriginalFilename();

            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileName)
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(
                    request,
                    RequestBody.fromInputStream(file.getInputStream(), file.getSize())
            );

            String url="https://" + bucketName + ".s3." + region + ".amazonaws.com/" + fileName;;

            //save data inside image
            Brand brand=brandRepository.findById(brandId).get();
            Image image=new Image();
            image.setBrand(brand);
            image.setUrl(url);

            imageRepository.save(image);

            return url;

        } catch (Exception e) {
            throw new RuntimeException("Upload failed", e);
        }
    }

}
