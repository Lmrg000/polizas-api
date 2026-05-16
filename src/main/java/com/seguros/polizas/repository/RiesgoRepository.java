package com.seguros.polizas.repository;

import com.seguros.polizas.model.Riesgo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RiesgoRepository extends JpaRepository<Riesgo, String> {

    List<Riesgo> findByPolizaId(String polizaId);
}
