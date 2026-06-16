package com.yongxing.tea.service;

import com.yongxing.tea.entity.TeaCategory;
import com.yongxing.tea.entity.TeaVariety;
import com.yongxing.tea.mapper.TeaCategoryMapper;
import com.yongxing.tea.mapper.TeaVarietyMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeaCategoryService {

    private final TeaCategoryMapper categoryMapper;
    private final TeaVarietyMapper varietyMapper;

    public List<TeaCategory> findAll() {
        return categoryMapper.findAll();
    }

    public TeaCategory findById(Integer id) {
        TeaCategory category = categoryMapper.findById(id);
        if (category != null) {
            category.setVarieties(varietyMapper.findByCategoryId(id));
        }
        return category;
    }

    public List<TeaVariety> findVarietiesByCategoryId(Integer categoryId) {
        return varietyMapper.findByCategoryId(categoryId);
    }

    @Transactional
    public void saveCategory(TeaCategory category) {
        if (category.getId() == null) {
            categoryMapper.insert(category);
        } else {
            categoryMapper.update(category);
        }
    }

    @Transactional
    public void deleteCategory(Integer id) {
        varietyMapper.deleteByCategoryId(id);
        categoryMapper.deleteById(id);
    }

    @Transactional
    public void saveVariety(TeaVariety variety) {
        if (variety.getId() == null) {
            varietyMapper.insert(variety);
        } else {
            varietyMapper.update(variety);
        }
    }

    @Transactional
    public void deleteVariety(Integer id) {
        varietyMapper.deleteById(id);
    }

    public List<TeaVariety> findAllVarieties() {
        return varietyMapper.findAll();
    }
}
