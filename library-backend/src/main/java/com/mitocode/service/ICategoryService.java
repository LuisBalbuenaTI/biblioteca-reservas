package com.mitocode.service;

import com.mitocode.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ICategoryService extends ICRUD<Category, Integer> {

    Page<Category> listPage(Pageable pageable);

}
