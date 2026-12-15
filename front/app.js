// Point d'entrée : navigation et initialisation des pages.
import * as api from './api.js';
import { $, tenter } from './commun.js';
import { demarrerNavigation } from './navigation.js';
import { initialiserMenu } from './menu.js';
import { initialiserFlux } from './flux.js';
import { initialiserImport } from './import.js';
import { initialiserReinitialisation } from './reinitialisation.js';
import { initialiserComparaison } from './comparaison.js';

demarrerNavigation();
initialiserMenu();
initialiserFlux();
initialiserImport();
initialiserReinitialisation();
initialiserComparaison();

tenter(async () => {
  const { name, version } = await api.info();
  $('#version').textContent = `${name} ${version}`;
});