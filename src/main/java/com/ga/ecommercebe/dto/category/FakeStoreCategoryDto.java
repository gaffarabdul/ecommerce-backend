package com.ga.ecommercebe.dto.category;

import com.ga.ecommercebe.model.Category;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class FakeStoreCategoryDto {
    private Long id;
    private String title;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Category getCategory() {
        Category category = new Category();
        category.setId(id);
        category.setTitle(title);

        return category;
    }

    public List<Category> getListOfCategories(FakeStoreCategoryDto[] fakeStoreCategoryDTO) {
        List<Category> categories = new ArrayList<>();
        for (FakeStoreCategoryDto categoryDTO : fakeStoreCategoryDTO) {
            categories.add(categoryDTO.getCategory());
        }

        return categories;
    }
}
