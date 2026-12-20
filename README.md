# README.md

## Déclaration d'utilisation de l'IA

### Assets utilisés pour le frontend UI:

Species scroll : https://www.pngaaa.com/detail/2624905 \
Staff clipBoard : https://www.sprite-ai.art/gallery/minecraft-clipboard-document-interface-79b7 \
Inn, consulate and species assets : AI generated \
Dimension islands : Some hand drawn with LibreSprite, some AI generated \
Others : RPG UI PACK https://franuka.itch.io/ (AI was carefully used with this so the assets wouldn't be stolen for AI
training in the future)

### Pour le backend:

Utilisation principalement de Claude et de Chat GPT. Tout le code a ensuite été révu par un humain
pour s'assurer de sa qualité et de son respect des standards du cours.

- Aide pour le débogage (ex: Erreurs de Jersey, HK2 binder, etc.)
- Création de tickets Jira (GitLab) pour séparer les stories en plus petites issues
- Refactor, extension et délégation pour les classes SQLite (en grande partie écrites par Claude)
- Génération au complet d'un comparateur pour Inn et Consulate pour les tests de repository
- Création de squelettes de tests
- Résolution de conflits de branches
- Brainstorming d'idées de design au début d'une itération
- Revalidation des critères d'acceptation en comparant avec le code
- Ércirture de certains fichiers sans logique comme des mappers ou dto

### Pour le déploiement web:

La préparation du déploiement public (après la fin du cours) a été faite avec l'aide de Claude (Anthropic), puis
révisée et approuvée par un humain avant chaque commit.

- Audit du dépôt et choix de l'architecture d'hébergement (Vercel + Render)
- Configuration du déploiement (`render.yaml`, `web/vercel.json`, port fourni par la plateforme)
- Protections des services exposés (secret d'origine, limites de requêtes et de taille, `Cache-Control: no-store`)
  et leurs tests
- Écran de réveil des services et avis de démo partagée dans le frontend
- Compression sans perte des feuilles de sprites du grimoire
- Intégration continue GitHub Actions et documentation (`DEPLOYMENT.md`)

## Déploiement

Démo publique : frontend sur Vercel, services Java sur Render (offres gratuites). Procédure, configuration et limites :
voir [DEPLOYMENT.md](DEPLOYMENT.md).
