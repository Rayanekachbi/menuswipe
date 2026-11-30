package fr.miage.menuswipe.menu.domain;

/** La référence doit elle-même respecter le contrat, sinon la comparaison ne prouverait rien. */
class ComposeurExhaustifTest extends ComposeurMenuContratTest {

    @Override
    protected ComposeurMenu composeur() {
        return new ComposeurExhaustif();
    }
}
