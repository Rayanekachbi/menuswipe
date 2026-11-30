package fr.miage.menuswipe.menu.adapter.out.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface MenuJpaRepository extends JpaRepository<MenuJpa, Long> {

    Optional<MenuJpa> findByUtilisateurId(long utilisateurId);
}
