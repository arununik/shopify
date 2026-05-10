package com.product_service.controller;

import com.product_service.dto.ApiResponse;
import com.product_service.dto.CategoryDto;
import com.product_service.dto.ProductDto;
import com.product_service.service.CategoryService;
import com.product_service.service.ProductService;
import com.product_service.service.S3Service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/product")
public class ProductController {

    private CategoryService categoryService;
    private ProductService productService;
    private final S3Service s3Service;

    public ProductController(CategoryService categoryService, ProductService productService, S3Service s3Service) {
        this.categoryService = categoryService;
        this.productService = productService;
        this.s3Service = s3Service;
    }


    @PostMapping("/add")
    public ResponseEntity<ApiResponse<String>> addProduct(){
        ApiResponse<String> response=new ApiResponse<>();
        response.setMessage("Added");
        response.setStatus(201);
        response.setData("Product is Successfully Added");
        return new ResponseEntity<>(response,HttpStatus.CREATED);
    }

//http://localhost:8082/api/v1/product/list/categories
    @GetMapping("/list/categories")
    public ResponseEntity<ApiResponse<List<CategoryDto>>> getCategories(){
        List<CategoryDto> categoriesDto = categoryService.findAll();
        ApiResponse<List<CategoryDto>> response = new ApiResponse<>();
        if(categoriesDto!=null){
            response.setMessage("All categories data fetched");
            response.setStatus(200);
            response.setData(categoriesDto);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }

        response.setMessage("No categories data found");
        response.setStatus(500);
        response.setData(null);
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    //http://localhost:8082/api/v1/product/list/search?keyword=
    @GetMapping("/list/search")
    public ResponseEntity<ApiResponse<List<ProductDto>>> searchProducts(
            @RequestParam String keyword
    ){
        List<ProductDto> productDtos=productService.searchProducts(keyword);
        ApiResponse<List<ProductDto>> response = new ApiResponse<>();
        if(productDtos!=null){
            response.setMessage("All products data fetched");
            response.setStatus(200);
            response.setData(productDtos);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }

        response.setMessage("No products data found");
        response.setStatus(500);
        response.setData(null);
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }


    //http://localhost:8082/api/v1/product/upload

    //For Single file upload use this
//    @PostMapping("/upload")
//    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) {
//        try {
//            String filename = s3Service.uploadFile(file);
//            return ResponseEntity.ok("Uploaded : " + filename);
//        } catch (Exception e){
//            return ResponseEntity.internalServerError().body("Upload failed");
//        }
//    }


    //For Multiple File Uploads use this
    @PostMapping("/upload")
    public ResponseEntity<String> upload(
            @RequestParam("file") MultipartFile[] files,//while uploading this files i want to supply a token , from that token username is fetched amd thus we get the userId (it will done later so using a dummy userid as of now for it)
            @RequestParam("brandId") Integer brandId
    ) {
        ArrayList<String> imagePaths=new ArrayList<>();

        try {
            for (MultipartFile file:files) {
                String url = s3Service.uploadFile(file,brandId);
                if (url != null) {
                    imagePaths.add(url);
                }
            }
            return ResponseEntity.ok("Uploaded : " + imagePaths);

        } catch (Exception e){
            return ResponseEntity.internalServerError().body("Upload failed");
        }

    }





}

