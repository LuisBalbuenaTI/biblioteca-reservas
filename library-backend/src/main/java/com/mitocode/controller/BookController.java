package com.mitocode.controller;

import com.mitocode.dto.BookDTO;
import com.mitocode.model.Book;
import com.mitocode.service.IBookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/v1/books")
@RequiredArgsConstructor
public class BookController {

    private final IBookService service;
    // @Qualifier se copia al constructor de Lombok gracias a lombok.config (lombok.copyableAnnotations)
    @Qualifier("bookMapper")
    private final ModelMapper bookMapper;

    @GetMapping
    public ResponseEntity<List<BookDTO>> findAll() throws Exception {
        List<BookDTO> list = service.findAll().stream().map(this::convertToDto).toList();

        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDTO> findById(@PathVariable Integer id) throws Exception {
        Book book = service.findById(id);

        return ResponseEntity.ok(this.convertToDto(book));
    }

    @PostMapping
    public ResponseEntity<Void> save(@Valid @RequestBody BookDTO dto) throws Exception {
        Book obj = service.save(this.convertToEntity(dto));

        //localhost:8080/v1/books/4
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(obj.getIdBook()).toUri();

        return ResponseEntity.created(location).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookDTO> update(@PathVariable Integer id, @Valid @RequestBody BookDTO dto) throws Exception {
        Book obj = service.update(id, this.convertToEntity(dto));

        return ResponseEntity.ok(this.convertToDto(obj));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) throws Exception {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/hateoas/{id}")
    public EntityModel<BookDTO> findByIdHateoas(@PathVariable Integer id) throws Exception {
        BookDTO dto = this.convertToDto(service.findById(id));

        EntityModel<BookDTO> entityModel = EntityModel.of(dto);
        //localhost:8080/v1/books/1
        WebMvcLinkBuilder link1 = linkTo(methodOn(BookController.class).findById(id));
        WebMvcLinkBuilder link2 = linkTo(methodOn(BookController.class).findAll());
        WebMvcLinkBuilder link3 = linkTo(methodOn(LanguageController.class).changeLanguage("ES"));

        entityModel.add(link1.withRel("book-self-info"));
        entityModel.add(link2.withRel("all-books"));
        entityModel.add(link3.withRel("change-language-ES"));

        return entityModel;
    }

    @GetMapping("/pageable")
    public ResponseEntity<Page<BookDTO>> listPageable(Pageable pageable) throws Exception {
        Page<BookDTO> page = service.listPage(pageable).map(this::convertToDto);
        return ResponseEntity.ok(page);
    }

    private Book convertToEntity(BookDTO dto) {
        return bookMapper.map(dto, Book.class);
    }

    private BookDTO convertToDto(Book book) {
        return bookMapper.map(book, BookDTO.class);
    }
}
