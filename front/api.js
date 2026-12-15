// Client de l'API REST : seul module du front qui connaît les URL du back.
export const API_URL = 'http://localhost:8080/api/v1';

// pas encore d'authentification : le front agit pour l'utilisateur du jeu de démonstration
export const UTILISATEUR_DEMO = 1;

async function appeler(chemin, options = {}) {
  const reponse = await fetch(`${API_URL}${chemin}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  const corps = await reponse.json().catch(() => null);
  if (!reponse.ok) {
    // erreurs au format problem+json (RFC 9457) : on garde le statut et le détail pour réagir selon le cas
    const erreur = new Error(corps?.detail ?? corps?.title ?? `Erreur HTTP ${reponse.status}`);
    erreur.statut = reponse.status;
    erreur.probleme = corps;
    throw erreur;
  }
  return corps;
}

const envoyer = (methode, chemin, corps) => appeler(chemin, { method: methode, body: JSON.stringify(corps) });

export const info = () => appeler('/info');

export const utilisateur = (id) => appeler(`/utilisateurs/${id}`);

// F2 : composition du menu
export const genererApercu = (id, demande) => envoyer('POST', `/utilisateurs/${id}/menu/apercus`, demande);
export const validerMenu = (id, menu) => envoyer('PUT', `/utilisateurs/${id}/menu`, menu);
export const menu = (id) => appeler(`/utilisateurs/${id}/menu`);
export const listeCourses = (id) => appeler(`/utilisateurs/${id}/menu/liste-courses`);

// F1 : propositions et réactions
export const proposerRecette = (id) =>
  appeler(
    `/utilisateurs/${encodeURIComponent(id)}/propositions`,
    { method: 'POST' }
  );

// F4 : étiquettes d'une recette, import des recettes d'un site et suivi de l'import
export const etiquettes = (recetteId) => appeler(`/recettes/${encodeURIComponent(recetteId)}/etiquettes`);
export const lancerImport = (site) => envoyer('POST', '/imports', { site });
export const suiviImport = (importId) => appeler(`/imports/${encodeURIComponent(importId)}`);
// F4 : repartir de zéro, pour son profil (propositions F1 et menu F2) ou pour tout le catalogue importé
export async function reinitialiserProfil(id) {
  await appeler(`/utilisateurs/${encodeURIComponent(id)}/propositions`, { method: 'DELETE' });
  await appeler(`/utilisateurs/${encodeURIComponent(id)}/menu`, { method: 'DELETE' });
}
export const supprimerRecettesImportees = () => appeler('/imports', { method: 'DELETE' });

export const enregistrerReaction = (id, propositionId, type) =>
  envoyer(
    'POST',
    `/utilisateurs/${encodeURIComponent(id)}/propositions/${encodeURIComponent(propositionId)}/reactions`,
    { type }
  );
  // F3 : consultations en lecture seule.
export const recettesComparables = (id, signal) => appeler(
  `/utilisateurs/${encodeURIComponent(id)}/comparaisons/recettes`,
  { signal, cache: 'no-store' }
);

export const comparerRecettes = (id, recetteId, priorite, signal) => appeler(
  `/utilisateurs/${encodeURIComponent(id)}/comparaisons/recettes/${encodeURIComponent(recetteId)}/alternatives?priorite=${encodeURIComponent(priorite)}`,
  { signal, cache: 'no-store' }
);