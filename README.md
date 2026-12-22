# process-history-service-persistence

This service interacts with the database of business process history (tasks and processes).

## Related components:

* `ddm-bpm-history-event-handler` - `bpms` plugin that pushes history events related to business
  processes and tasks to Kafka topic
* Kafka for receiving messages pushed by `ddm-bpm-history-event-handler`
* PostgreSQL database for data persistence

## Local development:

### Installing on Docker

#### Prerequisites:

1. Installed [Java OpenJDK 25](https://openjdk.org/install/), [Maven](https://maven.apache.org/)
   and [Docker](https://www.docker.com/).
2. Maven is configured to use Nexus repository with all needed dependencies.

#### Configuration:

* Configuration can be changed
  here [application-local.yaml](src/main/resources/application-local.yaml).
* Any jvm attributes can be added to JAVA_OPTS environment variable in
  process-history-service-persistence in [docker-compose.yml](docker-compose.yml).

#### Quick installation

1. Build the service
    ```shell
    mvn package
    ```
2. Run Docker-compose
    ```shell
    docker-compose up -d
    ```
3. In case if you need to rebuild the service you also need to remove service docker image:
   ```shell
   docker rmi process-history-service-persistence -f
   ```
4. Go to http://localhost:3030 to open Kafka UI

### Installing on Minikube

#### Prerequisites

1. Installed [Java OpenJDK 25](https://openjdk.org/install/), [Maven](https://maven.apache.org/)
   and [Minikube](https://minikube.sigs.k8s.io/docs/start/).
2. Maven is configured to use Nexus repository with all needed dependencies.
3. On the running minikube cluster installed:
   1. Business-process-management-service (BPMS)
   2. [Kafka-schema-registry](#kafka-schema-registry-installation)
   3. [History database](#history-database-installation)

#### Kafka-Schema-Registry installation
```shell
kubectl apply -f ./minikube-local/kafka-schema-registry.yml
```

#### History database installation
```shell
kubectl apply -f ./minikube-local/process-history-database.yml
```

#### Building and deploying service

1. Build the service
    ```shell
    mvn package
    ```
2. Build Docker image:
   ```shell
   minikube image build -t process-history-service-persistence:latest .
   ```
   You can check if image is built and exists in Minikube by:
   ```shell
   minikube image ls --format=table
   ```
3. Install process-history-service-persistence using Helm:
   ```shell
   helm install process-history-service-persistence-local deploy-templates -f ./minikube-local/values.yaml
   ```
   Or if process-history-service-persistence-local already installed:
   ```shell
   helm upgrade process-history-service-persistence-local deploy-templates -f ./minikube-local/values.yaml
   ```
   In order to uninstall process-history-service-persistence-local use:
   ```shell
   helm uninstall process-history-service-persistence-local
   ```
   If process-history-service-persistence-local is installed and process-history-service-persistence image is rebuilt 
   just delete process-history-service-persistence pod.
4. Deployment health and service logs can be found in Minikube Dashboard:
   ```shell
   minikube dashboard
   ```
   Deleting pods can also be performed here.

### License

The process-history-service-persistence is Open Source software released under the Apache 2.0
license.
