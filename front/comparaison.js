import * as api from './api.js';
import { $, echapper } from './commun.js';

export function initialiserComparaison() {
  const section = $('[data-page="comparaison"]');
  const formulaire = $('#comparaison-formulaire');
  const choix = $('#comparaison-recette');
  const priorite = $('#comparaison-priorite');
  const actualiser = $('#comparaison-actualiser');
  const comparer = $('#comparaison-comparer');
  const statut = $('#comparaison-statut');
  const erreur = $('#comparaison-erreur');
  const vide = $('#comparaison-vide');
  const reference = $('#comparaison-reference');
  const resultats = $('#comparaison-resultats');

  let recettes = [];
  let moisListe = null;
  let enCours = false;
  let requete = null;

  function occupation(occupe) {
    enCours = occupe;
    section.setAttribute('aria-busy', String(occupe));
    actualiser.disabled = occupe;
    choix.disabled = occupe;
    priorite.disabled = occupe;
    comparer.disabled = occupe || recettes.length === 0;
  }

  function nettoyerResultat() {
    resultats.replaceChildren();
    erreur.textContent = '';
    statut.textContent = '';
  }

  function afficherReference(recette) {
    reference.innerHTML = recette
      ? carte(recette, 'Recette de départ')
      : '';
  }

  function afficherMois(mois) {
    const date = new Date(`${mois}-01T12:00:00Z`);

    if (Number.isNaN(date.getTime())) {
      throw new Error('Mois de comparaison invalide.');
    }

    $('#comparaison-mois').textContent =
      `Saison évaluée pour ${date.toLocaleDateString('fr-FR', {
        month: 'long',
        year: 'numeric',
        timeZone: 'Europe/Paris',
      })}.`;
  }

  async function charger() {
    requete?.abort();
    const appel = new AbortController();
    requete = appel;

    const ancienChoix = choix.value;
    recettes = [];
    choix.replaceChildren();
    formulaire.hidden = true;
    vide.hidden = true;
    reference.replaceChildren();
    $('#comparaison-mois').textContent = '';
    nettoyerResultat();
    occupation(true);
    statut.textContent = 'Chargement de tes recettes aimées…';

    try {
      const donnees = await api.recettesComparables(
        api.UTILISATEUR_DEMO,
        appel.signal
      );

      if (appel.signal.aborted) return;

      if (!Array.isArray(donnees?.recettes)) {
        throw new Error('Liste de recettes invalide.');
      }

      afficherMois(donnees.mois);
      moisListe = donnees.mois;
      recettes = donnees.recettes;

      for (const recette of recettes) {
        choix.add(new Option(recette.nom, String(recette.id)));
      }

      if (recettes.some(r => String(r.id) === ancienChoix)) {
        choix.value = ancienChoix;
      }

      formulaire.hidden = recettes.length === 0;
      vide.hidden = recettes.length !== 0;

      afficherReference(
        recettes.find(r => String(r.id) === choix.value)
      );

      statut.textContent = recettes.length
        ? `${recettes.length} recette(s) aimée(s) disponible(s).`
        : '';
    } catch (e) {
      if (appel.signal.aborted) return;

      erreur.textContent =
        e.message || 'Impossible de charger les recettes.';

      statut.textContent =
        'Tu peux réessayer avec « Actualiser mes recettes aimées ».';
    } finally {
      if (requete === appel) occupation(false);
    }
  }

  async function lancerComparaison(evenement) {
    evenement.preventDefault();
    if (enCours || !choix.value) return;

    const appel = new AbortController();
    requete = appel;
    nettoyerResultat();
    occupation(true);
    statut.textContent = 'Recherche des alternatives…';

    try {
      const donnees = await api.comparerRecettes(
        api.UTILISATEUR_DEMO,
        choix.value,
        priorite.value,
        appel.signal
      );

      if (appel.signal.aborted) return;

      if (!donnees?.reference || !Array.isArray(donnees.alternatives)) {
        throw new Error('Réponse de comparaison invalide.');
      }

      afficherMois(donnees.mois);
      afficherReference(donnees.reference);

      if (!donnees.critereDisponible) {
        statut.textContent =
          'Le critère choisi est indisponible ou non applicable pour cette recette. '
          + 'Choisis une autre priorité ou une autre recette.';
      } else if (donnees.alternatives.length === 0) {
        statut.textContent =
          'Aucune de tes autres recettes aimées n’est strictement meilleure '
          + 'sur ce critère avec les données disponibles.';
      } else {
        statut.textContent =
          `${donnees.alternatives.length} alternative(s), classée(s) selon ta priorité.`;

        resultats.innerHTML =
          '<h3>Alternatives à comparer</h3>'
          + donnees.alternatives
            .map(recette => carte(
              recette,
              recette.nom,
              donnees.reference
            ))
            .join('');
      }
    } catch (e) {
      if (appel.signal.aborted) return;

      erreur.textContent =
        e.message || 'Impossible de comparer les recettes.';

      statut.textContent = e.statut === 404
        ? 'Actualise tes recettes aimées avant de recommencer.'
        : 'Tu peux réessayer avec le bouton « Comparer ».';
    } finally {
      if (requete === appel) occupation(false);
    }
  }

  formulaire.addEventListener('submit', lancerComparaison);
  actualiser.addEventListener('click', charger);

  choix.addEventListener('change', () => {
    nettoyerResultat();
    if (moisListe) afficherMois(moisListe);

    afficherReference(
      recettes.find(r => String(r.id) === choix.value)
    );
  });

  priorite.addEventListener('change', nettoyerResultat);

  function activer() {
    if (section.hidden) {
      requete?.abort();
      requete = null;
      occupation(false);
    } else {
      void charger();
    }
  }

  window.addEventListener('hashchange', activer);
  occupation(false);
  activer();
}

const disponible = valeur =>
  typeof valeur === 'number' && Number.isFinite(valeur);

function nombre(valeur, decimales) {
  if (valeur > 0 && valeur < 10 ** -decimales) {
    return `moins de ${(10 ** -decimales).toLocaleString('fr-FR')}`;
  }

  return valeur.toLocaleString('fr-FR', {
    maximumFractionDigits: decimales,
  });
}

function tauxSaison(recette) {
  return recette.saison?.statut === 'DISPONIBLE'
    ? recette.saison.pourcentage
    : null;
}

function ecart(valeur, depart, unite, decimales) {
  if (!disponible(valeur) || !disponible(depart)) {
    return 'Écart non calculable.';
  }

  const difference = valeur - depart;

  if (difference === 0) {
    return 'Même valeur que la recette de départ.';
  }

  return `${nombre(Math.abs(difference), decimales)} ${unite} `
    + `${difference < 0 ? 'de moins' : 'de plus'} que la recette de départ.`;
}

function carte(recette, titre, depart = null) {
  const carbone = disponible(recette.carboneKgCo2eParPortion)
    ? `${nombre(recette.carboneKgCo2eParPortion, 3)} kg CO₂e / portion`
    : 'Indisponible : données manquantes';

  const taux = tauxSaison(recette);

  const saison = disponible(taux)
    ? `${nombre(taux, 1)} % (${recette.saison.ingredientsDeSaison} `
      + `sur ${recette.saison.ingredientsConcernes} ingrédients concernés)`
    : recette.saison?.statut === 'NON_APPLICABLE'
      ? 'Non applicable : aucun ingrédient concerné'
      : 'Indisponible : données manquantes';

  const differences = depart ? `
    <p class="discret">
      Carbone : ${echapper(ecart(
        recette.carboneKgCo2eParPortion,
        depart.carboneKgCo2eParPortion,
        'kg CO₂e / portion',
        3
      ))}
    </p>
    <p class="discret">
      Saison : ${echapper(ecart(
        taux,
        tauxSaison(depart),
        'point(s) de pourcentage',
        1
      ))}
    </p>` : '';

  return `
    <article class="carte">
      <h3>${echapper(titre)}</h3>
      ${depart ? '' : `<p><strong>${echapper(recette.nom)}</strong></p>`}
      <p><strong>Carbone estimé :</strong> ${echapper(carbone)}</p>
      <p><strong>Ingrédients de saison :</strong> ${echapper(saison)}</p>
      ${differences}
    </article>`;
}