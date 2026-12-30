package com.mitocode.controller;

import com.mitocode.dto.CategoryDTO;
import com.mitocode.model.Category;
import com.mitocode.service.ICategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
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
@RequestMapping("/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final ICategoryService service;
    private final ModelMapper defaultMapper;

    @GetMapping
    public ResponseEntity<List<CategoryDTO>> findAll() throws Exception {
        List<CategoryDTO> list = service.findAll().stream().map(this::convertToDto).toList();

        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryDTO> findById(@PathVariable Integer id) throws Exception {
        Category category = service.findById(id);

        return ResponseEntity.ok(this.convertToDto(category));
    }

    @PostMapping
    public ResponseEntity<Void> save(@Valid @RequestBody CategoryDTO dto) throws Exception {
        Category obj = service.save(this.convertToEntity(dto));

        //localhost:8080/v1/categories/4
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(obj.getIdCategory()).toUri();

        return ResponseEntity.created(location).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryDTO> update(@PathVariable Integer id, @Valid @RequestBody CategoryDTO dto) throws Exception {
        Category obj = service.update(id, this.convertToEntity(dto));

        return ResponseEntity.ok(this.convertToDto(obj));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) throws Exception {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/hateoas/{id}")
    public EntityModel<CategoryDTO> findByIdHateoas(@PathVariable Integer id) throws Exception {
        CategoryDTO dto = this.convertToDto(service.findById(id));

        EntityModel<CategoryDTO> entityModel = EntityModel.of(dto);
        //localhost:8080/v1/categories/1
        WebMvcLinkBuilder link1 = linkTo(methodOn(CategoryController.class).findById(id));
        WebMvcLinkBuilder link2 = linkTo(methodOn(CategoryController.class).findAll());
        WebMvcLinkBuilder link3 = linkTo(methodOn(LanguageController.class).changeLanguage("ES"));

        entityModel.add(link1.withRel("category-self-info"));
        entityModel.add(link2.withRel("all-categories"));
        entityModel.add(link3.withRel("change-language-ES"));

        return entityModel;
    }

    @GetMapping("/pageable")
    public ResponseEntity<Page<CategoryDTO>> listPageable(Pageable pageable) throws Exception {
        Page<CategoryDTO> page = service.listPage(pageable).map(this::convertToDto);
        return ResponseEntity.ok(page);
    }

    private Category convertToEntity(CategoryDTO dto) {
        return defaultMapper.map(dto, Category.class);
    }

    private CategoryDTO convertToDto(Category category) {
        return defaultMapper.map(category, CategoryDTO.class);
    }
}
