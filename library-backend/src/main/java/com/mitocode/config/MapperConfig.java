package com.mitocode.config;

import com.mitocode.dto.BookDTO;
import com.mitocode.model.Book;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MapperConfig {

    @Bean
    public ModelMapper defaultMapper() {
        return new ModelMapper();
    }

    @Bean
    public ModelMapper bookMapper() {
        ModelMapper modelMapper = new ModelMapper();

        //ESCRITURA POST PUT
        modelMapper.createTypeMap(BookDTO.class, Book.class)
                // Mapeo profundo: el idCategory del DTO se asigna a book.category.idCategory
                .addMappings(m -> m.<Integer>map(BookDTO::getIdCategory, (dest, v) -> dest.getCategory().setIdCategory(v)));

        //LECTURA GET
        modelMapper.createTypeMap(Book.class, BookDTO.class)
                .addMapping(src -> src.getCategory().getIdCategory(), BookDTO::setIdCategory)
                .addMapping(src -> src.getCategory().getName(), BookDTO::setCategoryName);

        return modelMapper;
    }

    @Bean
    public ModelMapper reservationMapper() {
        ModelMapper modelMapper = new ModelMapper();
        // Solo coincidencias exactas de nombres: evita mapeos ambiguos en los objetos anidados
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);

        //ESCRITURA POST PUT
        modelMapper.createTypeMap(BookDTO.class, Book.class)
                .addMappings(m -> m.<Integer>map(BookDTO::getIdCategory, (dest, v) -> dest.getCategory().setIdCategory(v)));

        //LECTURA GET
        modelMapper.createTypeMap(Book.class, BookDTO.class)
                .addMapping(src -> src.getCategory().getIdCategory(), BookDTO::setIdCategory)
                .addMapping(src -> src.getCategory().getName(), BookDTO::setCategoryName);

        return modelMapper;
    }
}
