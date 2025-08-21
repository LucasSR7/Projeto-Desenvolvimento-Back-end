package com.vidaplus.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.vidaplus.app.model.Exame;

@Repository
public interface ExameRepository extends JpaRepository<Exame, Long> {
    // Aqui você pode adicionar consultas personalizadas, se precisar
}
