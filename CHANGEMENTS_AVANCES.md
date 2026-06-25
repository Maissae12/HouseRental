# Changements avances ajoutes

## Fonctionnalites ajoutees

- Tarification saisonniere configurable: ete/mer, hiver/montagne, basse saison.
- Paiement integre avec carte de transaction.
- Commission plateforme configurable et revenu net proprietaire.
- Historique paiements et revenus proprietaires dans l'espace admin.
- Codes promo et reduction client fidele.
- Favoris locataire.
- Recommandation intelligente cote service.
- Securite: hachage PBKDF2 des mots de passe, migration automatique des anciens mots de passe en clair.
- Validation de paiement et validation email normalisee.

## Notes de compatibilite

- Les anciennes tables restent conservees.
- Les migrations sont automatiques au demarrage dans `DatabaseManager`.
- Les anciens comptes demo restent utilisables: au premier login, leur mot de passe est converti en hash.
- `mvn javafx:run` reste la commande de lancement recommandee si Maven est installe.
