package fr.miage.menuswipe.importation.domain.etiquetage;

/** Le modèle n'a pas répondu : la recette est importée sans étiquettes. */
public class EtiquetageIndisponibleException extends RuntimeException {

    public EtiquetageIndisponibleException(String message) {
        super(message);
    }

    public EtiquetageIndisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
