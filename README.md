# eiis-sre_identityopsapi
Backend Repo for IdentityOps Portal has below components : eiis-sre_identityops

**Environment Matrix** <br>
Environment Matrix is a component of eiis-sre_identityopsapi which is a collection of API endpoints that allows members to navigate across multiple environment's details for applications hosted on different platforms i.e. onprem or cloud i.e Hydra.

**Application Design:** <br>
Controller Layer: Handles HTTP requests, maps endpoints, and delegates to services.EnvironmentMatrixController exposes REST endpoints.
Service Layer: Contains business logic, data manipulation, and validation.EnvironmentMatrixService implements business logic.
Repository Layer: Manages data persistence (e.g., database CRUD operations).EnvironmentMatrixRepository interacts with the database.
Model Layer: Defines data structures (entities like Inventory, Project, Service, Environment, Zone, Cpu,Memory).

# Confluence reference
https://enterprise-confluence.aexp.com/confluence/pages/editpage.action?pageId=1629293882

**Project status:** <br> Development

**Usage:** <br>
Swagger documentation is available at https://identityopsapi-dev.aexp.com/ <br>
Try running on local check http://localhost:8080/

**Technology stack:** <br>
-Java 21 <br>
-SpringBoot<br>
-Maven<br>
-Github Actions<br>

**Pre-Requisites:** <br>
To run successfully compile & build this repository, ensure that your machine has installed:<br>
JDK 21+ <br>
Maven <br>

**Commands to building the application:** <br>
mvn clean install <br>

**Run with below mention environment variables** <br>
mvn spring-boot:run -Dspring-boot.run.jvmArguments="\
-DENV_MATRIX_DOMAIN=identityopsapi-dev.aexp.com \
-DENV_MATRIX_UI=* \
-DMONGO_DB_USERNAME= \
-DMONGO_DB_PWD= \
-DMONGO_DB_HOST= \
-DMONGO_DB_PARAMS=" <br>


**Github clone command:** <br>
git clone https://github.aexp.com/amex-eng/eiis-sre_identityopsapi.git <br>

**Script to install DB and import data:** <br>
To run the script, follow below steps:<br>
-Open terminal , navigate to the script directory<br>
-make sure the script is executable:chmod +x<br>
-Run script: ./setupDbImportData.sh<br>
Above steps will install MongoDB (if not already installed), start MongoDB service and import all JSON files from src/main/resources into database.<br>
