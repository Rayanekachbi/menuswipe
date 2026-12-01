// Point d'entrée : navigation et initialisation des pages.
import * as api from './api.js';
import { $, tenter } from './commun.js';
import { demarrerNavigation } from './navigation.js';
import { initialiserMenu } from './menu.js';
import { initialiserFlux } from './flux.js';

demarrerNavigation();
initialiserMenu();
initialiserFlux();

tenter(async () => {
  const { name, version } = await api.info();
  $('#version').textContent = `${name} ${version}`;
});