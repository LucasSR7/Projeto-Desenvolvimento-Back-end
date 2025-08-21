package com.vidaplus.app.repository;

import com.vidaplus.app.model.Suprimento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SuprimentoRepository extends JpaRepository<Suprimento, Long> {
}
