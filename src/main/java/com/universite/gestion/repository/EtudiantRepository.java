package com.universite.gestion.repository;

import com.universite.gestion.model.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EtudiantRepository
        extends JpaRepository<Etudiant, Long> {

    boolean existsByEmail(String email);

    Optional<Etudiant> findByEmail(String email);
}
