package com.vidaplus.app.repository;

import com.vidaplus.app.model.Unidade;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnidadeRepository extends JpaRepository<Unidade, Long> {
    // Nenhum método adicional necessário para o findById padrão
}
