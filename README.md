# Pet Clinic Management System

Spring Boot 2.7 web application for Dr. Shawn's pet clinic, packaged as a WAR for Apache Tomcat 9 and
deployed through a Jenkins CI/CD pipeline on AWS EC2.

Modules: Dashboard, Owners, Pets, Veterinarians, Clinic Visits, Appointments, Search.

## Requirements
- JDK 11
- Maven 3.9.x

## Build and test
    mvn clean test
    mvn clean package        # produces target/petclinic.war

## Run locally (embedded Tomcat)
    mvn spring-boot:run      # http://localhost:8080/

## Deploy to an external Tomcat 9
Copy `target/petclinic.war` to Tomcat's `webapps/` folder and open `http://HOST:PORT/petclinic/`.

## Notes
- Database: file-based H2. Set `PETCLINIC_DB_DIR` to choose where the data files live.
- Demo data is inserted on first start only (`petclinic.seed-data=true`).
- The pipeline definition lives in the `Jenkinsfile` (added in the next project phase).
