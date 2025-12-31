# MyEvent - Plateforme de Gestion d'Événements

MyEvent est une application web moderne de billetterie et de gestion d'événements. Elle permet aux organisateurs de créer et publier des événements, aux clients de réserver leurs places en ligne, et aux administrateurs de piloter l'activité globale de la plateforme via un tableau de bord complet.

## Technologies utilisées

L'application repose sur une stack technologique robuste et évolutive :

* **Frontend :** [Vaadin Flow](https://vaadin.com/) (Interface Java native sans JavaScript requis).
* **Backend :** [Spring Boot 3+](https://spring.io/projects/spring-boot).
* **Sécurité :** [Spring Security](https://spring.io/projects/spring-security) (Gestion des rôles ADMIN, ORGANIZER, CLIENT).
* **Base de données :** MySQL / PostgreSQL (via Spring Data JPA / Hibernate).
* **Design :** Lumo Utility Classes & Responsive Layouts.

## Prérequis

Avant de commencer, assurez-vous d'avoir installé :
* **Java JDK 17** ou version ultérieure.
* **Maven 3.8+**.
* **MySQL** (ou un serveur de base de données compatible).

## Configuration de la base de données

1. Créez une base de données nommée `myevent_db`.
2. Modifiez le fichier `src/main/resources/application.properties` avec vos identifiants :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/myevent_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=VOTRE_UTILISATEUR
spring.datasource.password=VOTRE_MOT_DE_PASSE

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

```

## Installation et lancement
```bash
git clone [https://github.com/votre-compte/myevent.git](https://github.com/votre-compte/myevent.git)
cd app
```

## Compiler le projet

```bash
mvn clean install
```

## Lancer l'application
```bash
mvn spring-boot:run
```

L'application sera accessible à l'adresse suivante : http://localhost:8080.

### Accès par défaut (Developpement)

Si vous utilisez un DataInitializer au lancement, voici les acces types :

* **Admin** : admin@myevent.com / Password123
* **Organisateur** : organizer@myevent.com / Password123
* **Client** : user@myevent.com / Password123

### Fonctionnalités clés

* **Dashboard Admin** : Statistiques en temps réel, gestion dynamique des utilisateurs (activation/désactivation), moderation des événements et suivi des reservations.
* **Espace Organisateur** : Creation d'evenements, suivi des ventes, modification via formulaires dedies.
* **Portail Client** : Recherche par filtres dynamiques (Categorie, Ville, Date), reservation de tickets avec generation de codes uniques.
* **Responsive Design** : Interface adaptee aux mobiles grace au Drawer menu et aux grilles fluides.

---
Copyright 2025 MyEvent Project - Developpe avec passion.