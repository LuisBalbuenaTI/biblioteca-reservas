package com.mitocode.service;

import com.mitocode.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IBookService extends ICRUD<Book, Integer> {

    Page<Book> listPage(Pageable pageable);

}
