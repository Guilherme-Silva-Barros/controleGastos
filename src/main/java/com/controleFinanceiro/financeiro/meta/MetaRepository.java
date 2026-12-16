package com.controleFinanceiro.financeiro.meta;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MetaRepository extends JpaRepository<Meta, Long> {
    List<Meta> findAllByOrderByPrazo();
}
