package com.thymeleaf.moviebookingapp01.repo;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.thymeleaf.moviebookingapp01.model.Movie;

@Repository
public interface MovieRepository extends JpaRepository<Movie,Long> {

}
