# TP – Conteneurisation d'une architecture microservices avec Docker

## Architecture
- user-service : port 8081, API /api/users.
- product-service : port 8082, API /api/products.
- order-service : port 8083, API /api/orders.
- RestTemplate, réseau Docker microservices-net, stockage en RAM.

## Démarrage (Windows, Linux, macOS)
Installer Docker Desktop (ou Docker Engine + Compose v2), extraire le ZIP, ouvrir le terminal dans le dossier qui contient docker-compose.yml.
```bash
docker compose config
docker compose up --build -d
docker compose ps
docker compose logs -f
```
Attendre le démarrage des trois applications, puis quitter le suivi des logs avec Ctrl+C. Les Dockerfiles multi-stage compilent les JAR à l'intérieur du build : Maven n'est pas nécessaire sur la machine pour cette méthode.

## Tester les API
Utiliser Postman ou curl. Exemples Bash (sur Windows, utiliser Postman ou curl.exe).
```bash
curl -i -X POST http://localhost:8081/api/users -H 'Content-Type: application/json' -d '{"name":"Jean Dupont","email":"jean@example.com"}'
curl -i -X POST http://localhost:8082/api/products -H 'Content-Type: application/json' -d '{"name":"Ordinateur Portable","price":1200.00}'
curl -i -X POST http://localhost:8083/api/orders -H 'Content-Type: application/json' -d '{"userId":1,"productId":1}'
curl http://localhost:8083/api/orders
```
L'utilisateur et le produit doivent être créés avant la commande ; utiliser les identifiants retournés (1 pour le premier démarrage).
Résultat attendu du POST : HTTP 201 et un JSON contenant id, userId, productId et createdAt.

## Communication et simulation de panne
```bash
docker compose exec order-service printenv USER_SERVICE_URL
docker compose exec order-service printenv PRODUCT_SERVICE_URL
docker network inspect microservices-net
docker compose stop product-service
curl -i -X POST http://localhost:8083/api/orders -H 'Content-Type: application/json' -d '{"userId":1,"productId":1}'
curl -i http://localhost:8081/api/users
docker compose start product-service
```
La commande échoue avec 503 si le produit/service n'est pas accessible (404 si un identifiant est inconnu), sans enregistrer de commande. Le user-service reste disponible. Recréer le produit après son redémarrage car les données sont en RAM.

## Lancement manuel sans Compose
Arrêter l'environnement Compose avant le lancement manuel.
```bash
docker compose down
docker build -t user-service:1.0 ./user-service
docker build -t product-service:1.0 ./product-service
docker build -t order-service:1.0 ./order-service
docker network create microservices-net
docker run -d --name user-service-container --network microservices-net -p 8081:8081 user-service:1.0
docker run -d --name product-service-container --network microservices-net -p 8082:8082 product-service:1.0
docker run -d --name order-service-container --network microservices-net -p 8083:8083 -e USER_SERVICE_URL=http://user-service-container:8081 -e PRODUCT_SERVICE_URL=http://product-service-container:8082 order-service:1.0
docker ps
```
Dans un conteneur, localhost désigne ce conteneur lui-même, pas l'hôte ni les autres services. Le réseau et les noms DNS internes sont donc indispensables.

Nettoyage manuel :
```bash
docker rm -f user-service-container product-service-container order-service-container
docker network rm microservices-net
```

## Lancement local avec Maven
JDK 17+ et Maven 3.9. Lancer dans trois terminaux distincts depuis la racine :
```bash
mvn -f user-service/pom.xml spring-boot:run
mvn -f product-service/pom.xml spring-boot:run
mvn -f order-service/pom.xml spring-boot:run
```
Les URLs locales par défaut ciblent localhost:8081 et localhost:8082.

## Tests Java hors Docker
Le dossier local contient un test de la logique partagée et un serveur HTTP de test JDK, sans Spring Boot. Depuis la racine (Bash) :
```bash
mkdir -p local/classes
find user-service product-service order-service -name '*.java' | grep -E '/(model|service)/' > local/sources.txt
echo local/LocalChecks.java >> local/sources.txt
javac -d local/classes @local/sources.txt
java -cp local/classes LocalChecks
```
Les vérifications locales valident les modèles, les opérations en mémoire, la création d'une commande et le refus en cas d'erreur. Le code Spring Boot, la compilation Maven complète et le déploiement Docker ne sont pas exécutés dans l'environnement de création du ZIP.
