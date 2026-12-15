# Laya (laya-serve) pour l'étiquetage des recettes importées (F4), sur processeur.
# Le modèle « multilingual » est téléchargé depuis Hugging Face au premier démarrage, puis gardé dans un volume.
FROM python:3.11-slim

# torch d'abord, depuis l'index CPU : sinon pip installe la version CUDA, plusieurs Go inutiles ici
RUN pip install --no-cache-dir torch --index-url https://download.pytorch.org/whl/cpu \
 && pip install --no-cache-dir "laya[serve]==0.5.13"

# ne pas tourner en root ; le dossier du cache existe avant le montage du volume, avec le bon propriétaire
RUN useradd --system --create-home laya
USER laya
RUN mkdir -p /home/laya/.cache/huggingface

ENV LAYA_PORT=8000 \
    LAYA_MODELS=multilingual \
    LAYA_DEFAULT_MODEL=multilingual \
    LAYA_PRELOAD=1

EXPOSE 8000
CMD ["laya-serve"]
