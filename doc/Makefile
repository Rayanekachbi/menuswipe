# Compile le dossier en PDF : Markdown -> HTML (pandoc) -> PDF (WeasyPrint), mise en page dans style.css
# Prérequis : pandoc et weasyprint (pip install weasyprint)
PANDOC_OPTS = --standalone --css=style.css --pdf-engine=weasyprint -V document-css=false -M lang=fr

# une araignée « part IA / part humaine » par feature : part-ia/<feature>.json -> part-ia/<feature>.svg
ARAIGNEES_FEATURES = $(patsubst %.json,%.svg,$(wildcard part-ia/*.json))

dossier.pdf: dossier.md style.css $(ARAIGNEES_FEATURES)
	pandoc dossier.md -o $@ $(PANDOC_OPTS)

part-ia/%.svg: part-ia/%.json outils/araignee.py
	python3 outils/araignee.py $< $@

# araignée du projet (moyenne des features), prévue pour la fin du projet
part-ia.svg: part-ia.json outils/araignee.py
	python3 outils/araignee.py part-ia.json $@

# guide d'utilisation du dépôt modèle, à la racine : make -C doc documentation
documentation: ../documentation.pdf

../documentation.pdf: ../documentation.md style.css documentation.css exemples/part-ia-template.svg
	cd .. && pandoc documentation.md -o documentation.pdf --standalone --css=doc/style.css \
	  --css=doc/documentation.css --pdf-engine=weasyprint -V document-css=false -M lang=fr

exemples/part-ia-template.svg: exemples/part-ia-template.json outils/araignee.py
	python3 outils/araignee.py $< $@

# page de projet (GitHub Pages) : site/ + dernière version du dossier, assemblés dans build/site
site: dossier.pdf $(ARAIGNEES_FEATURES)
	rm -rf ../build/site && mkdir -p ../build/site/part-ia
	cp -R ../site/. ../build/site/
	cp dossier.pdf ../build/site/
	cp $(ARAIGNEES_FEATURES) ../build/site/part-ia/

.PHONY: clean documentation site
clean:
	rm -f dossier.pdf part-ia.svg
