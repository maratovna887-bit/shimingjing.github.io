package com.example.onlinequiz.repository;

import com.example.onlinequiz.model.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByUserEmailOrderByIdDesc(String email);
    Optional<Result> findByIdAndUserEmail(Long id, String email);
}
