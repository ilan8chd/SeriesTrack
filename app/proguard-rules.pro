# Règles ProGuard / R8 propres au projet.
# La minification est désactivée (isMinifyEnabled = false) : aucune règle n'est nécessaire.
# Si vous l'activez pour une version release, gardez les modèles lus par Gson par réflexion :
# -keep class com.example.seriestrack.data.model.** { *; }
