package com.mitocode.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookDTO {

    private Integer idBook;

    // Solo el id de la categoria; bookMapper lo traslada a book.category.idCategory (y viceversa)
    @NotNull
    private Integer idCategory;

    // Solo lectura: nombre de la categoria para mostrarlo en las listas
    private String categoryName;

    @NotBlank
    @Size(max = 150)
    private String title;

    @NotBlank
    @Size(max = 100)
    private String author;

    @NotBlank
    @Size(min = 10, max = 20)
    private String isbn;

    @NotNull
    @Min(1000)
    @Max(2100)
    private Integer publicationYear;

    @NotNull
    private Boolean available;
}
