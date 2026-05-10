package com.product_service.dto;

import java.util.LinkedHashSet;
import java.util.Set;

public class SubCategoryDto {

    private Integer id;
    private String name;

    private CategoryDto categoryDto;

    private Set<ProductDto> productDtos = new LinkedHashSet<>();

    public CategoryDto getCategoryDto() {
        return categoryDto;
    }

    public void setCategoryDto(CategoryDto categoryDto) {
        this.categoryDto = categoryDto;
    }

    public Set<ProductDto> getProductDtos() {
        return productDtos;
    }

    public void setProductDtos(Set<ProductDto> productDtos) {
        this.productDtos = productDtos;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}