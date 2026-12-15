package fr.miage.menuswipe.menu.adapter.out.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface MenuJpaRepository extends JpaRepository<MenuJpa, Long> {

    Optional<MenuJpa> findByUtilisateurId(long utilisateurId);

    /** Suppression en une requête : la base supprime les repas avec leur menu (ON DELETE CASCADE). */
    @Modifying(clearAutomatically = true)
    @Query("delete from MenuJpa m where m.utilisateurId = :utilisateurId")
    void supprimerParUtilisateur(@Param("utilisateurId") long utilisateurId);
}
