package com.product_service.dto;

import java.util.LinkedHashSet;
import java.util.Set;

public class CategoryDto {
    private long id;
    private String name;

    private Set<SubCategoryDto> subCategoriesDto = new LinkedHashSet<>();

    public Set<SubCategoryDto> getSubCategoriesDto() {
        return subCategoriesDto;
    }

    public void setSubCategoriesDto(Set<SubCategoryDto> subCategoriesDto) {
        this.subCategoriesDto = subCategoriesDto;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
