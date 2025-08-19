package com.alura.literalura.console;

import com.alura.literalura.service.BookService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class ConsoleApp implements CommandLineRunner {
    private final BookService bookService;

    public ConsoleApp(BookService bookService) {
        this.bookService = bookService;
    }

    @Override
    public void run(String... args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("""
                1 - Buscar libro por título
                2 - Listar todos los libros
                3 - Listar autores
                4 - Listar autores vivos en un año específico
                5 - Listar libros por idioma
                6 - Top 10 libros más descargados
                7 - Estadísticas de descargas
                8 - Buscar autor por nombre
                0 - Salir
            """);

            int option = scanner.nextInt();
            scanner.nextLine(); // limpiar buffer
            switch (option) {
                case 1 -> {
                    System.out.print("Título del libro: ");
                    String title = scanner.nextLine();
                    bookService.searchAndSaveBook(title);
                }
                case 2 -> bookService.listAllBooks();
                case 3 -> bookService.listAllAuthors();
                case 4 -> {
                    System.out.print("Ingrese el año: ");
                    int year = scanner.nextInt();
                    bookService.listAuthorsAliveIn(year);
                }
                case 5 -> {
                    System.out.print("Idioma (ej: en, es, fr): ");
                    String lang = scanner.nextLine();
                    bookService.listBooksByLanguage(lang);
                }
                case 6 -> bookService.listTop10DownloadedBooks();
                case 7 -> bookService.showDownloadStats();
                case 8 -> {
                    System.out.print("Nombre (o parte): ");
                    String q = scanner.nextLine();
                    bookService.searchAuthorByName(q);
                }
                case 0 -> {
                    System.out.println("Saliendo...");
                    return;
                }
            }
        }
    }
}
