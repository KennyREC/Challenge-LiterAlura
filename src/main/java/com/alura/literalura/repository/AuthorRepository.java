package com.alura.literalura.repository;

import com.alura.literalura.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {
    Optional<Author> findByNameIgnoreCase(String name);

    @Query("""
        SELECT DISTINCT a
        FROM Author a
        JOIN FETCH a.books b
        ORDER BY a.name
    """)
    List<Author> findAllWithRegisteredBooks();

    @Query("""
   SELECT a FROM Author a
   LEFT JOIN FETCH a.books
   WHERE UPPER(a.name) LIKE UPPER(CONCAT('%', :name, '%'))
""")
    List<Author> searchByNameWithBooks(String name);

    @Query("""
  SELECT a FROM Author a
  WHERE (a.birthYear IS NULL OR a.birthYear <= :year)
    AND (a.deathYear IS NULL OR a.deathYear >= :year)
  ORDER BY a.name
""")
    List<Author> findAliveInYear(int year);

    @Query("""
  SELECT a FROM Author a
  WHERE (a.birthYear BETWEEN :from AND :to)
     OR (a.deathYear BETWEEN :from AND :to)
  ORDER BY a.name
""")
    List<Author> findByYearRange(int from, int to);

}
