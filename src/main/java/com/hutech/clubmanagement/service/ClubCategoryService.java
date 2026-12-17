package com.hutech.clubmanagement.service;

import com.hutech.clubmanagement.dto.CategoryForm;
import com.hutech.clubmanagement.entity.ClubCategory;
import com.hutech.clubmanagement.repository.ClubCategoryRepository;
import com.hutech.clubmanagement.repository.ClubRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ClubCategoryService {

    private final ClubCategoryRepository categoryRepository;
    private final ClubRepository clubRepository;

    public ClubCategoryService(ClubCategoryRepository categoryRepository, ClubRepository clubRepository) {
        this.categoryRepository = categoryRepository;
        this.clubRepository = clubRepository;
    }

    @Transactional(readOnly = true)
    public List<ClubCategory> findAll() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public ClubCategory getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy danh mục CLB."));
    }

    public ClubCategory save(CategoryForm form) {
        String name = form.getName().trim();
        ClubCategory category;
        if (form.getId() != null) {
            category = getById(form.getId());
            if (!category.getName().equalsIgnoreCase(name) && categoryRepository.existsByNameIgnoreCase(name)) {
                throw new BusinessException("Tên danh mục đã tồn tại.");
            }
        } else {
            if (categoryRepository.existsByNameIgnoreCase(name)) {
                throw new BusinessException("Tên danh mục đã tồn tại.");
            }
            category = new ClubCategory();
        }
        category.setName(name);
        category.setDescription(form.getDescription() != null ? form.getDescription().trim() : null);
        category.setIconClass(form.getIconClass() != null && !form.getIconClass().isBlank()
                ? form.getIconClass().trim() : "bi-people-fill");
        return categoryRepository.save(category);
    }

    public void delete(Long id) {
        if (clubRepository.countByCategoryId(id) > 0) {
            throw new BusinessException("Không thể xóa danh mục đang có CLB trực thuộc.");
        }
        categoryRepository.deleteById(id);
    }
}
