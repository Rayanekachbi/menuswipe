// F4 : import des recettes d'un site, lancé par un bouton puis suivi jusqu'à la fin.
import * as api from './api.js';

const LIBELLES = {
  MARMITON: 'Marmiton',
  SEPT_CENT_CINQUANTE_G: '750g',
  CUISINE_AZ: 'Cuisine AZ',
};

// un import dure environ une minute : un point toutes les deux secondes suffit
const INTERVALLE_SUIVI_MS = 2000;

const attendre = (millisecondes) => new Promise((fin) => setTimeout(fin, millisecondes));

// « 0 recette ajoutée », « 1 recette ajoutée », « 12 recettes ajoutées »
const ajoutees = (nombre) => (nombre > 1 ? `${nombre} recettes ajoutées` : `${nombre} recette ajoutée`);

export function initialiserImport() {
  const suivis = document.getElementById('import-suivis');

  document.querySelectorAll('[data-site]').forEach((bouton) => {
    // le logo vient du site : s'il ne se charge pas, le nom suffit
    bouton.querySelector('img')?.addEventListener('error', (evenement) => evenement.target.remove());
    bouton.addEventListener('click', () => lancer(bouton));
  });

  /** Une ligne de suivi par site : deux imports de sites différents peuvent avancer en même temps. */
  function ligneDe(site) {
    let ligne = suivis.querySelector(`[data-suivi="${site}"]`);
    if (!ligne) {
      ligne = document.createElement('p');
      ligne.className = 'discret';
      ligne.dataset.suivi = site;
      suivis.append(ligne);
    }
    return ligne;
  }

  async function lancer(bouton) {
    const site = bouton.dataset.site;
    const ligne = ligneDe(site);
    bouton.disabled = true;
    ligne.textContent = `${LIBELLES[site]} : démarrage de l’import…`;

    try {
      let suivi = await api.lancerImport(site);
      while (suivi.statut === 'EN_COURS') {
        ligne.textContent = `${LIBELLES[site]} : import en cours… ${ajoutees(suivi.importees)} pour l’instant.`;
        await attendre(INTERVALLE_SUIVI_MS);
        suivi = await api.suiviImport(suivi.id);
      }
      ligne.textContent = suivi.statut === 'TERMINE'
        ? `${LIBELLES[site]} : import terminé, ${ajoutees(suivi.importees)}.`
        : `${LIBELLES[site]} : import interrompu, ${ajoutees(suivi.importees)} avant l’arrêt. Réessaie plus tard.`;
    } catch (erreur) {
      ligne.textContent = erreur.statut === 409
        ? `${LIBELLES[site]} : un import est déjà en cours.`
        : `${LIBELLES[site]} : import impossible (${erreur.message}).`;
    } finally {
      bouton.disabled = false;
    }
  }
}
