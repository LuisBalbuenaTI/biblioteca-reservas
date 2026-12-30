package com.mitocode.config;

import com.mitocode.model.Book;
import com.mitocode.model.Category;
import com.mitocode.model.Client;
import com.mitocode.repo.IBookRepo;
import com.mitocode.repo.ICategoryRepo;
import com.mitocode.repo.IClientRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Datos de ejemplo para probar la aplicacion; solo se cargan si no hay categorias
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final ICategoryRepo categoryRepo;
    private final IBookRepo bookRepo;
    private final IClientRepo clientRepo;

    @Override
    public void run(String... args) {
        if (categoryRepo.count() > 0) return;

        Category novel = categoryRepo.save(new Category(null, "Novela", "Narrativa de ficción", true));
        Category tech = categoryRepo.save(new Category(null, "Tecnología", "Programación e ingeniería de software", true));
        Category history = categoryRepo.save(new Category(null, "Historia", "Libros de historia", true));

        bookRepo.save(new Book(null, novel, "Cien años de soledad", "Gabriel García Márquez", "9780307474728", 1967, true));
        bookRepo.save(new Book(null, novel, "La ciudad y los perros", "Mario Vargas Llosa", "9788420471839", 1963, true));
        bookRepo.save(new Book(null, tech, "Clean Code", "Robert C. Martin", "9780132350884", 2008, true));
        bookRepo.save(new Book(null, tech, "Effective Java", "Joshua Bloch", "9780134685991", 2018, true));
        bookRepo.save(new Book(null, history, "Sapiens", "Yuval Noah Harari", "9780062316097", 2011, true));

        clientRepo.save(new Client(null, "Ana", "Torres", "12345678", "Av. Lima 123", "987654321", "ana.torres@correo.com"));
        clientRepo.save(new Client(null, "Luis", "Ramírez", "87654321", null, "912345678", "luis.ramirez@correo.com"));
    }
}
