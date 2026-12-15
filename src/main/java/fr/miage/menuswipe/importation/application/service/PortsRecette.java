package fr.miage.menuswipe.importation.application.service;

import fr.miage.menuswipe.catalogue.application.port.in.AlimenterCatalogue;
import fr.miage.menuswipe.importation.application.port.out.EtiqueteurRecette;
import fr.miage.menuswipe.importation.application.port.out.ExtracteurRecette;
import fr.miage.menuswipe.importation.application.port.out.JournalImport;
import fr.miage.menuswipe.importation.application.port.out.LecteurPage;
import java.util.Objects;

/** Ports utilisés pour traiter une recette : regroupés, ils évitent un constructeur à dix paramètres. */
public record PortsRecette(AlimenterCatalogue catalogue, LecteurPage lecteur, ExtracteurRecette extracteur,
                           EtiqueteurRecette etiqueteur, JournalImport journal) {

    public PortsRecette {
        Objects.requireNonNull(catalogue);
        Objects.requireNonNull(lecteur);
        Objects.requireNonNull(extracteur);
        Objects.requireNonNull(etiqueteur);
        Objects.requireNonNull(journal);
    }
}
