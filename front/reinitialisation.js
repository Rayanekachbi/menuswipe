// F4 : repartir de zéro, séparément pour son profil et pour les recettes importées.
import * as api from './api.js';

const STATUT_CONFLIT = 409;

export function initialiserReinitialisation() {
  const message = document.getElementById('reinitialisation-message');

  brancher(
    'reinitialiser-profil',
    'Effacer tes « J’aime », tes « Passer » et ton menu ? Les recettes restent au catalogue.',
    () => api.reinitialiserProfil(api.UTILISATEUR_DEMO),
    'Profil réinitialisé : les propositions repartent de zéro.'
  );
  brancher(
    'supprimer-importees',
    'Supprimer toutes les recettes importées ? Les profils et les menus de tous les utilisateurs seront effacés.',
    api.supprimerRecettesImportees,
    'Recettes importées supprimées : importe de nouvelles recettes pour continuer.'
  );

  function brancher(id, question, action, succes) {
    const bouton = document.getElementById(id);
    bouton.addEventListener('click', async () => {
      if (!window.confirm(question)) return;
      bouton.disabled = true;
      message.textContent = '';
      try {
        await action();
        message.textContent = succes;
        // le flux et le menu rechargent ce qu'ils affichent
        document.dispatchEvent(new CustomEvent('reinitialisation'));
      } catch (erreur) {
        message.textContent = erreur.statut === STATUT_CONFLIT
          ? `${erreur.message} Attends sa fin, puis recommence.`
          : `Échec : ${erreur.message}`;
      } finally {
        bouton.disabled = false;
      }
    });
  }
}
