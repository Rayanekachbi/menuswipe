import * as api from './api.js';

export function initialiserFlux() {
  const section = document.querySelector('[data-page="flux"]');
  const carte = document.getElementById('flux-carte');
  const nom = document.getElementById('flux-nom');
  const portions = document.getElementById('flux-portions');
  const source = document.getElementById('flux-source');
  const lien = document.getElementById('flux-lien');
  const statut = document.getElementById('flux-statut');
  const erreur = document.getElementById('flux-erreur');
  const aimer = document.getElementById('flux-aimer');
  const passer = document.getElementById('flux-passer');
  const charger = document.getElementById('flux-charger');
  const reessayer = document.getElementById('flux-reessayer');

  let proposition = null;
  let enCours = false;
  let initialise = false;
  let typeEnAttente = null;

  function actualiserBoutons() {
    carte.hidden = proposition === null;

    aimer.disabled =
      enCours || proposition === null || typeEnAttente !== null;

    passer.disabled = aimer.disabled;

    charger.hidden = proposition !== null;
    charger.disabled = enCours;

    reessayer.hidden = typeEnAttente === null;
    reessayer.disabled = enCours;

    section.setAttribute('aria-busy', String(enCours));
  }

  function afficherRecette(donnees) {
    if (!donnees?.propositionId || !donnees?.recette?.nom) {
      throw new Error(
        'La réponse du serveur ne contient pas de recette valide.'
      );
    }

    nom.textContent = donnees.recette.nom;
    portions.textContent = `${donnees.recette.portions} portion(s)`;

    source.textContent = donnees.recette.source === 'DEMO'
      ? 'Recette du jeu de démonstration'
      : `Source : ${donnees.recette.source ?? 'non précisée'}`;

    lien.hidden = true;
    lien.removeAttribute('href');

    if (donnees.recette.url) {
      try {
        const adresse = new URL(donnees.recette.url);

        if (adresse.protocol === 'https:' || adresse.protocol === 'http:') {
          lien.href = adresse.href;
          lien.hidden = false;
        }
      } catch {
        // Une adresse invalide ne doit pas empêcher l'affichage de la recette.
      }
    }

    proposition = donnees;
  }

  async function chargerProposition(message = '') {
    if (enCours || proposition !== null) return;

    enCours = true;
    erreur.textContent = '';
    statut.textContent = `${message}Chargement d'une recette…`;

    actualiserBoutons();

    try {
      const donnees = await api.proposerRecette(
        api.UTILISATEUR_DEMO
      );

      if (donnees === null) {
        statut.textContent =
          `${message}Aucune recette disponible pour le moment. Réessaie plus tard.`;
      } else {
        afficherRecette(donnees);

        statut.textContent =
          `${message}Choisis « J’aime » ou « Passer » pour continuer.`;
      }

      charger.textContent = 'Actualiser les propositions';
    } catch (e) {
      erreur.textContent =
        e.message || 'Impossible de charger une recette.';

      statut.textContent =
        'Chargement interrompu. Tu peux réessayer.';

      charger.textContent = 'Réessayer le chargement';
    } finally {
      enCours = false;
      actualiserBoutons();
    }
  }

  async function reagir(type) {
    if (enCours || proposition === null) return;

    if (typeEnAttente !== null && typeEnAttente !== type) {
      return;
    }

    typeEnAttente = type;
    enCours = true;
    erreur.textContent = '';
    statut.textContent = 'Enregistrement de ta réponse…';

    actualiserBoutons();

    try {
      await api.enregistrerReaction(
        api.UTILISATEUR_DEMO,
        proposition.propositionId,
        type
      );

      proposition = null;
      typeEnAttente = null;
    } catch (e) {
      erreur.textContent =
        e.message || 'Impossible de confirmer ta réponse.';

      if (e.statut === 404 || e.statut === 409) {
        proposition = null;
        typeEnAttente = null;

        statut.textContent =
          'Cette proposition ne peut plus recevoir cette réponse.';

        charger.textContent = 'Demander une recette';
      } else {
        statut.textContent =
          'Réponse non confirmée. Réessaie le même envoi.';

        reessayer.textContent = type === 'AIME'
          ? 'Réessayer « J’aime »'
          : 'Réessayer « Passer »';
      }

      return;
    } finally {
      enCours = false;
      actualiserBoutons();
    }

    await chargerProposition(
      type === 'AIME'
        ? '« J’aime » enregistré. '
        : '« Passer » enregistré. '
    );
  }

  aimer.addEventListener('click', () => reagir('AIME'));
  passer.addEventListener('click', () => reagir('PASSE'));

  charger.addEventListener(
    'click',
    () => chargerProposition()
  );

  reessayer.addEventListener('click', () => {
    if (typeEnAttente !== null) {
      return reagir(typeEnAttente);
    }
  });

  function activerSiVisible() {
    if (!section.hidden && !initialise) {
      initialise = true;
      void chargerProposition();
    }
  }

  actualiserBoutons();

  window.addEventListener('hashchange', activerSiVisible);
  activerSiVisible();
}