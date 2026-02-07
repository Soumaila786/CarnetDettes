# 📱 Carnet de dettes numérique pour boutique de quartier

## 🏫 Université Joseph Ki-Zerbo
**UFR :** SEA  
**Matière :** Développement Mobile  
**Enseignant :** Lionel Marcus G. KABORET

---

## 👥 Membres du groupe
- LANKOANDE Soumaïla  
- FOLLIVI Folly ........................................  

---

## 🎯 Contexte et objectif du projet

Dans de nombreuses boutiques de quartier, les crédits accordés aux clients sont encore enregistrés dans des carnets papier.  
Cette méthode peut entraîner :
- des erreurs de calcul ;
- des pertes d’informations ;
- des difficultés de suivi des remboursements.

### Objectif du projet
Développer une **application mobile Android** permettant à un boutiquier de :
- gérer ses clients ;
- enregistrer les dettes et remboursements ;
- suivre les soldes des clients de manière fiable et centralisée grâce à une **base de données en ligne**.

---

## 🛠️ Technologies utilisées

### Application mobile
- Plateforme : Android  
- Langage : Java  
- IDE : Android Studio  
- Architecture : MVVM (Model – View – ViewModel)

### Backend / Base de données
- Service : Supabase  
- Base de données : PostgreSQL  
- Communication : API REST sécurisée  

> ⚠️ Aucune donnée n’est stockée uniquement en local sur le téléphone.

---

## 🧩 Fonctionnalités implémentées

### Authentification
- Connexion du boutiquier par identifiant et mot de passe  
- Accès sécurisé à l’application  

### Gestion des clients
- Ajouter, modifier, supprimer et lister des clients  
- Informations :
  - nom ;
  - numéro de téléphone ;
  - adresse (optionnelle).

### Gestion des dettes
- Enregistrement d’une dette pour un client :
  - produit ou description ;
  - montant ;
  - date de la dette.

### Gestion des paiements
- Enregistrement de paiements partiels ou totaux  
- Calcul automatique du solde restant  

### Tableau de bord
- Liste des clients avec leur solde total  
- Mise en évidence des clients les plus endettés  

### Historique
- Consultation de l’historique des dettes et paiements pour chaque client  

---

## 🌟 Fonctionnalités bonus
- Recherche de clients par nom ou numéro  
- Filtrage selon le montant de la dette  
- Affichage graphique simple  
- Simulation d’envoi de rappel  

---

## 🗄️ Modèle de base de données

### Tables principales
- `utilisateurs` : authentification  
- `clients` : informations clients  
- `dettes` : dettes enregistrées  
- `paiement` : remboursements  

### Relations
- Un client peut avoir plusieurs dettes  
- Une dette peut avoir plusieurs paiements  

---

## 🧱 Architecture de l’application


### Description
- UI : Activities / Fragments  
- ViewModel : logique métier  
- Repository : accès API  
- Base distante : stockage centralisé  

Cette architecture assure une bonne séparation des responsabilités et une maintenance facilitée.

---

## ⚙️ Installation et exécution

### Prérequis
- Android Studio installé  
- Connexion Internet active  
- Compte Supabase configuré  

### Étapes
1. Cloner le dépôt GitHub :
https://github.com/Soumaila786/CarnetDettes?search=1

2. Ouvrir le projet dans Android Studio  
3. Configurer les clés Supabase  
4. Lancer l’application sur un émulateur ou un smartphone  

---

## 🧪 Tests

- Tests fonctionnels réalisés sur :
  - l’ajout de clients ;
  - la création de dettes ;
  - les paiements partiels et totaux.
- Vérification de la synchronisation avec la base de données distante.

---

## 🧾 Conclusion générale

Ce projet a permis de concevoir une application mobile Android répondant aux besoins de gestion des dettes d’une boutique de quartier.

Il a également permis de mettre en pratique les notions de développement Android en Java, d’architecture MVVM, de communication via API REST et d’utilisation d’une base de données distante.

L’application respecte le cahier des charges et constitue une solution fiable, centralisée et évolutive.
