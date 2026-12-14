// Page « Mon menu » (F2) : générer une proposition, la valider, consulter le menu et sa liste de courses.
import * as api from './api.js';
import { $, echapper, signalerErreur, tenter } from './commun.js';

const UTILISATEUR = api.UTILISATEUR_DEMO;
const STATUT_INTROUVABLE = 404;
const STATUT_CONFLIT = 409;
// pincée et cuillères : unités des recettes importées (F4)
const UNITES = {
  G: 'g', ML: 'ml', PIECE: '', PINCEE: 'pincée', CUILLERE_CAFE: 'c. à café', CUILLERE_SOUPE: 'c. à soupe',
};

let proposition = null;

export async function initialiserMenu() {
  $('#form-menu').addEventListener('submit', generer);
  $('#proposition').addEventListener('click', (evenement) => {
    if (evenement.target.id === 'valider') {
      valider();
    }
  });
  // F4 : une réinitialisation efface le menu validé, et l'aperçu peut citer des recettes supprimées
  document.addEventListener('reinitialisation', () => {
    proposition = null;
    $('#proposition').innerHTML = '';
    afficherMenuValide();
  });
  await tenter(async () => {
    const { nombrePersonnes } = await api.utilisateur(UTILISATEUR);
    $('#nombre-personnes').value = nombrePersonnes;
  });
  await afficherMenuValide();
}

async function generer(evenement) {
  evenement.preventDefault();
  const avecAventure = evenement.submitter?.dataset.aventure === 'oui';
  const demande = {
    nombreRepas: Number($('#nombre-repas').value),
    nombrePersonnes: Number($('#nombre-personnes').value),
    nombreRepasAventure: avecAventure ? Number($('#nombre-aventure').value) : 0,
  };
  signalerErreur();
  try {
    proposition = await api.genererApercu(UTILISATEUR, demande);
    afficherProposition();
  } catch (erreur) {
    proposition = null;
    afficherRefus(erreur);
  }
}

async function valider() {
  const menu = {
    recettes: proposition.repas.map((repas) => repas.recetteId),
    nombrePersonnes: proposition.nombrePersonnes,
  };
  const valide = await tenter(() => api.validerMenu(UTILISATEUR, menu));
  if (valide) {
    proposition = null;
    $('#proposition').innerHTML = '';
    await afficherMenuValide();
  }
}

function afficherProposition() {
  const repas = proposition.repas.map((r) => `
    <li>${echapper(r.nom)}${r.aventure ? ' <span class="badge">aventure</span>' : ''}</li>`).join('');
  $('#proposition').innerHTML = `
    <div class="carte proposition">
      <h3>Proposition</h3>
      <ol>${repas}</ol>
      <p class="discret">Score ${nombre(proposition.score)} · restes : ${nombre(proposition.restes)} paquet(s)
        entamé(s) pour ${proposition.nombrePersonnes} personne(s)</p>
      <button type="button" id="valider">Valider ce menu</button>
    </div>`;
}

/** Sous le seuil de recettes aimées, on invite à swiper plutôt que d'afficher une simple erreur. */
function afficherRefus(erreur) {
  const probleme = erreur.probleme;
  if (erreur.statut === STATUT_CONFLIT && probleme?.seuil) {
    const manquantes = probleme.seuil - probleme.nombreAimees;
    $('#proposition').innerHTML = `
      <div class="carte invitation">
        <p>${echapper(probleme.detail)}</p>
        <p>Encore ${manquantes} recette(s) à aimer. <a href="#/flux">Découvrir des recettes</a></p>
      </div>`;
    return;
  }
  $('#proposition').innerHTML = '';
  signalerErreur(erreur.message);
}

async function afficherMenuValide() {
  try {
    const menu = await api.menu(UTILISATEUR);
    $('#menu-valide').innerHTML = `
      <ol>${menu.repas.map((r) => `<li>${echapper(r.nom)}</li>`).join('')}</ol>
      <p class="discret">Pour ${menu.nombrePersonnes} personne(s), validé le
        ${new Date(menu.valideLe).toLocaleString('fr-FR')}</p>`;
    afficherListeCourses(await api.listeCourses(UTILISATEUR));
  } catch (erreur) {
    if (erreur.statut !== STATUT_INTROUVABLE) {
      signalerErreur(erreur.message);
    }
    $('#menu-valide').innerHTML = '<p class="discret">Aucun menu validé pour l\'instant.</p>';
    $('#liste-courses').innerHTML = '<p class="discret">Elle apparaîtra une fois un menu validé.</p>';
  }
}

function afficherListeCourses(liste) {
  const lignes = liste.lignes.map((l) => `
    <tr>
      <td>${echapper(l.nom)}</td>
      <td>${quantite(l.quantite, l.unite)}</td>
      <td>${l.nombrePaquets ? `${l.nombrePaquets} × ${quantite(l.taillePaquet, l.unite)}` : 'au détail'}</td>
      <td>${l.reste ? quantite(l.reste, l.unite) : '—'}</td>
    </tr>`).join('');
  $('#liste-courses').innerHTML = `
    <table>
      <thead><tr><th>Ingrédient</th><th>Il faut</th><th>À acheter</th><th>Reste</th></tr></thead>
      <tbody>${lignes}</tbody>
    </table>`;
}

const quantite = (valeur, unite) => {
  const libelle = UNITES[unite] ?? '';
  const accorde = unite === 'PINCEE' && valeur > 1 ? `${libelle}s` : libelle;
  return `${valeur} ${accorde}`.trim();
};

const nombre = (valeur) => valeur.toLocaleString('fr-FR', { maximumFractionDigits: 2 });
