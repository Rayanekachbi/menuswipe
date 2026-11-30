// Point d'entrée : navigation entre les pages, puis initialisation de chaque page.
import * as api from './api.js';
import { $, tenter } from './commun.js';
import { demarrerNavigation } from './navigation.js';
import { initialiserMenu } from './menu.js';

demarrerNavigation();
initialiserMenu();

tenter(async () => {
  const { name, version } = await api.info();
  $('#version').textContent = `${name} ${version}`;
});
