package com.alura.literalura.repository;

import com.alura.literalura.model.Book;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByTitleIgnoreCase(String title);
    boolean existsByTitleIgnoreCase(String title);
    List<Book> findByLanguageIgnoreCase(String language);
    @Query("SELECT DISTINCT b FROM Book b LEFT JOIN FETCH b.authors ORDER BY b.title")
    List<Book> findAllWithAuthors();
    //@Query("SELECT b FROM Book b ORDER BY b.downloadCount DESC")
    //List<Book> findTopByDownloads(PageRequest of);
    List<Book> findTop10ByOrderByDownloadCountDesc();
}
