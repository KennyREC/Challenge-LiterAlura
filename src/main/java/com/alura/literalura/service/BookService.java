package com.alura.literalura.service;

import com.alura.literalura.dto.GutendexBookDTO;
import com.alura.literalura.model.Author;
import com.alura.literalura.model.Book;
import com.alura.literalura.repository.AuthorRepository;
import com.alura.literalura.repository.BookRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class BookService {
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GutendexService gutendexService;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository, GutendexService gutendexService) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.gutendexService = gutendexService;
    }

    @Transactional
    public void searchAndSaveBook(String query) {
        var results = gutendexService.searchBooks(query);
        if (results.isEmpty()) {
            System.out.println("No se encontraron libros.");
            return;
        }

        var dto = results.stream()
                .filter(b -> b.title() != null && b.title().equalsIgnoreCase(query))
                .findFirst()
                .orElse(results.get(0));

        var titleToSave = dto.title().trim();

        if (bookRepository.existsByTitleIgnoreCase(titleToSave)) {
            System.out.println("⚠️ El libro '" + titleToSave + "' ya existe en la base.");
            return;
        }

        Book book = new Book();
        book.setTitle(dto.title());
        book.setLanguage(dto.languages().isEmpty() ? "Desconocido" : dto.languages().get(0));
        book.setDownloadCount(dto.downloadCount());

        var authors = dto.authors().stream()
                .map(a -> authorRepository.findByNameIgnoreCase(a.name())
                    .orElseGet(() -> {
                        var newAuthor = new Author();
                        newAuthor.setName(a.name());
                        newAuthor.setBirthYear(a.birthYear());
                        newAuthor.setDeathYear(a.deathYear());
                        return newAuthor;
                    })
        ).toList();

        book.setAuthors(authors);

        bookRepository.save(book);
        bookRepository.flush();

        System.out.println("Libro guardado: " + book.getTitle());

        System.out.println("----- LIBRO -----");
        System.out.println("Título: " + book.getTitle());
        System.out.println("Autor: " + book.getAuthors().stream()
                .map(Author::getName)
                .collect(Collectors.joining(", ")));
        System.out.println("Idioma: " + book.getLanguage());
        System.out.println("Número de descargas: " + book.getDownloadCount());
        System.out.println("-----------------");

    }

    @Transactional
    public void listAllBooks() {
        List<Book> books = bookRepository.findAllWithAuthors();

        for (Book book : books) {
            System.out.println("----- LIBRO -----");
            System.out.println("Título: " + book.getTitle());
            System.out.println("Autor(es): " + book.getAuthors().stream()
                    .map(Author::getName)
                    .collect(Collectors.joining(", ")));
            System.out.println("Idioma: " + book.getLanguage());
            System.out.println("Número de descargas: " + book.getDownloadCount());
            System.out.println("-----------------");
        }
    }

    @Transactional
    public void listAllAuthors() {
        var authors = authorRepository.findAllWithRegisteredBooks();

        for (var a : authors) {
            String titles = a.getBooks().stream()
                    .map(Book::getTitle)
                    .distinct()
                    .collect(Collectors.joining(", "));

            System.out.println("Autor: " + a.getName());
            System.out.println("Fecha de nacimiento: " + (a.getBirthYear() == null ? "?" : a.getBirthYear()));
            System.out.println("Fecha de fallecimiento: " + (a.getDeathYear() == null ? "?" : a.getDeathYear()));
            System.out.println("Libros: [" + titles + "]");
            System.out.println();
        }
    }

    @Transactional
    public void listAuthorsAliveIn(int year) {
        var authors = authorRepository.findAliveInYear(year);
        if (authors.isEmpty()) {
            System.out.println("No hay autores vivos en ese año.");
            return;
        }
        authors.forEach(a -> System.out.printf(
                "Autor: %s | Nació: %s | Murió: %s%n",
                a.getName(),
                String.valueOf(a.getBirthYear()),
                String.valueOf(a.getDeathYear())
        ));
    }

    public void listBooksByLanguage(String lang) {
        bookRepository.findByLanguageIgnoreCase(lang).forEach(System.out::println);
    }

    public void showDownloadStats() {
        var stats = bookRepository.findAll().stream()
                .map(Book::getDownloadCount)
                .filter(Objects::nonNull)
                .mapToDouble(Integer::doubleValue)
                .summaryStatistics();

        if (stats.getCount() == 0) {
            System.out.println("No hay libros con número de descargas registrado.");
            return;
        }

        System.out.println("----- ESTADÍSTICAS DE DESCARGAS -----");
        System.out.println("Cantidad de libros: " + (long) stats.getCount());
        System.out.println("Total descargas  : " + (long) stats.getSum());
        System.out.println("Promedio         : " + Math.round(stats.getAverage()));
        System.out.println("Mínimo           : " + (long) stats.getMin());
        System.out.println("Máximo           : " + (long) stats.getMax());
        System.out.println("-------------------------------------");
    }

    public void showDownloadStatsByLanguage() {
        var byLang = bookRepository.findAll().stream()
                .filter(b -> b.getLanguage() != null && b.getDownloadCount() != null)
                .collect(Collectors.groupingBy(Book::getLanguage,
                        Collectors.summingInt(Book::getDownloadCount)));

        byLang.forEach((lang, sum) -> System.out.printf("Idioma %s → total descargas: %d%n", lang, sum));
    }

    @Transactional
    public void listTop10DownloadedBooks() {
        var top = bookRepository.findTop10ByOrderByDownloadCountDesc();
        if (top.isEmpty()) {
            System.out.println("No hay libros registrados.");
            return;
        }
        System.out.println("----- TOP 10 MÁS DESCARGADOS -----");
        top.forEach(b -> {
            String authors = b.getAuthors().stream()
                    .map(Author::getName)
                    .collect(Collectors.joining(", "));
            System.out.printf("• %s | Autores: %s | Idioma: %s | Descargas: %d%n",
                    b.getTitle(), authors, b.getLanguage(),
                    b.getDownloadCount() == null ? 0 : b.getDownloadCount());
        });
        System.out.println("----------------------------------");
    }

    @Transactional
    public void searchAuthorByName(String name) {
        var authors = authorRepository.searchByNameWithBooks(name);
        if (authors.isEmpty()) {
            System.out.println("No se encontraron autores con ese nombre.");
            return;
        }
        for (var a : authors) {
            String titles = a.getBooks().isEmpty() ? "[sin libros]" :
                    a.getBooks().stream().map(Book::getTitle).distinct()
                            .collect(Collectors.joining(", "));
            System.out.println("Autor: " + a.getName());
            System.out.println("Nacimiento: " + a.getBirthYear());
            System.out.println("Fallecimiento: " + a.getDeathYear());
            System.out.println("Libros: [" + titles + "]");
            System.out.println();
        }
    }

}
