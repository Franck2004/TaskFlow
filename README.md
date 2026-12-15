# TaskFlow

Application Android native en Kotlin + Jetpack Compose, alignée écran par écran sur la maquette TPE-TaskFlow (14 pages).

## Ouvrir dans Android Studio

1. Décompresser le dossier `TaskFlow` si vous avez reçu l'archive.
2. Dans Android Studio, choisir **Open** puis sélectionner ce dossier.
3. Laisser Gradle synchroniser le projet, puis lancer la configuration **app** sur un émulateur ou un appareil Android (API 26 minimum).

## Fonctions incluses

- Inscription et connexion locales, formulaire de récupération de mot de passe et session mémorisée.
- Tableau de bord, recherche et filtres des tâches, création, modification, changement de statut et suppression avec confirmation.
- Catégories, priorités, échéances, rappels, vues calendrier et notifications dans l'application.
- Profil (notifications activables, préférences, édition du compte) et déconnexion avec confirmation.
- Bandeau « Hors connexion · synchronisation en attente » détecté automatiquement.
- Données sauvegardées localement sur l'appareil, disponibles hors connexion.

Au premier lancement, créez un compte depuis l'écran **Inscription**. Le mot de passe est enregistré sous forme de condensat local. Les comptes de cette version sont locaux à l'appareil. Aucun serveur, envoi d'e-mail, connexion Google, ni synchronisation entre appareils n'est configuré. Les rappels apparaissent dans la boîte Notifications de l'application; une notification Android en arrière-plan nécessiterait un service de rappels dédié.
