// Navigation entre les pages sans rechargement du document.
const PAGES = ['flux', 'menu', 'comparaison'];
const PAGE_PAR_DEFAUT = 'flux';

export function demarrerNavigation() {
  window.addEventListener('hashchange', afficherPageCourante);
  afficherPageCourante();
}

function afficherPageCourante() {
  const demandee = location.hash.replace('#/', '');

  const page = PAGES.includes(demandee)
    ? demandee
    : PAGE_PAR_DEFAUT;

  document.querySelectorAll('[data-page]').forEach((section) => {
    section.hidden = section.dataset.page !== page;
  });

  document.querySelectorAll('[data-lien]').forEach((lien) => {
    lien.classList.toggle(
      'actif',
      lien.dataset.lien === page
    );
  });
}