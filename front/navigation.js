// Navigation entre les pages par l'ancre de l'URL (#/flux, #/menu) : une seule page HTML, sans rechargement.

const PAGES = ['flux', 'menu'];
// tant que le flux (F1) n'existe pas, on ouvre directement le menu
const PAGE_PAR_DEFAUT = 'menu';

export function demarrerNavigation() {
  window.addEventListener('hashchange', afficherPageCourante);
  afficherPageCourante();
}

function afficherPageCourante() {
  const demandee = location.hash.replace('#/', '');
  const page = PAGES.includes(demandee) ? demandee : PAGE_PAR_DEFAUT;
  document.querySelectorAll('[data-page]').forEach((section) => {
    section.hidden = section.dataset.page !== page;
  });
  document.querySelectorAll('[data-lien]').forEach((lien) => {
    lien.classList.toggle('actif', lien.dataset.lien === page);
  });
}
