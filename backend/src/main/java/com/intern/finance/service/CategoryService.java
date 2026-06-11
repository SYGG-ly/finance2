package com.intern.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.intern.finance.common.BusinessException;
import com.intern.finance.dto.CategoryQueryRequest;
import com.intern.finance.dto.CategorySaveRequest;
import com.intern.finance.entity.FinanceCategory;
import com.intern.finance.entity.FinanceRecord;
import com.intern.finance.mapper.FinanceCategoryMapper;
import com.intern.finance.mapper.FinanceRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final FinanceCategoryMapper categoryMapper;
    private final FinanceRecordMapper recordMapper;

    public List<FinanceCategory> list(CategoryQueryRequest request) {
        LambdaQueryWrapper<FinanceCategory> wrapper = new LambdaQueryWrapper<FinanceCategory>()
            .eq(FinanceCategory::getDeleted, 0)
            .orderByAsc(FinanceCategory::getCategoryType)
            .orderByAsc(FinanceCategory::getSortNo)
            .orderByAsc(FinanceCategory::getId);
        if (request.getCategoryType() != null && !request.getCategoryType().isBlank()) {
            wrapper.eq(FinanceCategory::getCategoryType, request.getCategoryType());
        }
        if (request.getStatus() != null) {
            wrapper.eq(FinanceCategory::getStatus, request.getStatus());
        }
        return categoryMapper.selectList(wrapper);
    }

    public FinanceCategory create(CategorySaveRequest request) {
        validateName(request.getCategoryName(), request.getCategoryType(), null);
        FinanceCategory category = new FinanceCategory();
        fillCategory(category, request);
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        category.setDeleted(0);
        categoryMapper.insert(category);
        return category;
    }

    public FinanceCategory update(Long id, CategorySaveRequest request) {
        FinanceCategory category = requireCategory(id);
        validateName(request.getCategoryName(), request.getCategoryType(), id);
        fillCategory(category, request);
        category.setUpdatedAt(LocalDateTime.now());
        categoryMapper.updateById(category);
        return category;
    }

    public void delete(Long id) {
        FinanceCategory category = requireCategory(id);
        long recordCount = recordMapper.selectCount(new LambdaQueryWrapper<FinanceRecord>()
            .eq(FinanceRecord::getCategoryId, id)
            .eq(FinanceRecord::getDeleted, 0));
        if (recordCount > 0) {
            throw new BusinessException("当前分类已被收支记录使用，不能删除");
        }
        category.setDeleted(1);
        category.setUpdatedAt(LocalDateTime.now());
        categoryMapper.updateById(category);
    }

    public FinanceCategory requireCategory(Long id) {
        FinanceCategory category = categoryMapper.selectById(id);
        if (category == null || !Objects.equals(category.getDeleted(), 0)) {
            throw new BusinessException("分类不存在");
        }
        return category;
    }

    private void validateName(String name, String type, Long excludeId) {
        List<FinanceCategory> categories = categoryMapper.selectList(new LambdaQueryWrapper<FinanceCategory>()
            .eq(FinanceCategory::getCategoryName, name)
            .eq(FinanceCategory::getCategoryType, type)
            .eq(FinanceCategory::getDeleted, 0));
        boolean exists = categories.stream().anyMatch(item -> !Objects.equals(item.getId(), excludeId));
        if (exists) {
            throw new BusinessException("同类型下分类名称已存在");
        }
    }

    private void fillCategory(FinanceCategory category, CategorySaveRequest request) {
        category.setCategoryName(request.getCategoryName());
        category.setCategoryType(request.getCategoryType());
        category.setSortNo(request.getSortNo() == null ? 1 : request.getSortNo());
        category.setStatus(request.getStatus());
        category.setRemark(request.getRemark());
    }
}
