# process-history-service-persistence

![Version: 1.0.0](https://img.shields.io/badge/Version-1.0.0-informational?style=flat-square) ![Type: application](https://img.shields.io/badge/Type-application-informational?style=flat-square) ![AppVersion: 1.0.0](https://img.shields.io/badge/AppVersion-1.0.0-informational?style=flat-square)

Helm chart for Java application/service deploying

**Homepage:** <https://www.epam.com>

## Maintainers

| Name | Email | Url |
| ---- | ------ | --- |
| DevOps |  |  |

## Source Code

* <https://github.com>

## Values

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| auditchecker.enabled | bool | `true` |  |
| auditchecker.image.pullPolicy | string | `"IfNotPresent"` |  |
| auditchecker.image.repository | string | `"busybox"` |  |
| auditchecker.image.tag | float | `1.32` |  |
| auditchecker.securityContext.allowPrivilegeEscalation | bool | `false` |  |
| auditchecker.securityContext.runAsGroup | int | `1000` |  |
| auditchecker.securityContext.runAsNonRoot | bool | `true` |  |
| auditchecker.securityContext.runAsUser | int | `1000` |  |
| clusterName | string | `""` |  |
| config.audit.kafka.schemaRegistryUrl | string | `""` |  |
| config.data-platform.datasource.connectionTimeout | int | `4000` |  |
| config.data-platform.datasource.maxPoolSize | int | `10` |  |
| config.logging.aspect.enabled | bool | `false` |  |
| config.springOpenfeign.default.connectTimeout | int | `10000` |  |
| config.springOpenfeign.default.readTimeout | int | `60000` |  |
| config.storage.externalContext.service.baseUrl | string | `"http://application-external-context:8080/v1alpha/applications"` |  |
| container.extraEnvVars | string | `""` |  |
| container.extraVolumeMounts | string | `""` |  |
| container.extraVolumes | string | `""` |  |
| container.livenessProbe | string | `"httpGet:\n  path: /actuator/health/liveness\n  port: {{ .Values.container.port }}\n  httpHeaders:\n    - name: X-B3-Sampled\n      value: \"0\"\nfailureThreshold: 1\ninitialDelaySeconds: 180\nperiodSeconds: 20\nsuccessThreshold: 1\ntimeoutSeconds: 5\n"` |  |
| container.port | int | `8080` |  |
| container.readinessProbe | string | `"httpGet:\n  path: /actuator/health/readiness\n  port: {{ .Values.container.port }}\n  httpHeaders:\n    - name: X-B3-Sampled\n      value: \"0\"\nfailureThreshold: 30\ninitialDelaySeconds: 50\nperiodSeconds: 10\nsuccessThreshold: 1\ntimeoutSeconds: 1\n"` |  |
| container.resources.limits | object | `{}` |  |
| container.resources.requests | object | `{}` |  |
| dbchecker.enabled | bool | `true` |  |
| dbchecker.image.pullPolicy | string | `"IfNotPresent"` |  |
| dbchecker.image.repository | string | `"busybox"` |  |
| dbchecker.image.tag | float | `1.32` |  |
| dbchecker.securityContext.allowPrivilegeEscalation | bool | `false` |  |
| dbchecker.securityContext.runAsGroup | int | `1000` |  |
| dbchecker.securityContext.runAsNonRoot | bool | `true` |  |
| dbchecker.securityContext.runAsUser | int | `1000` |  |
| dnsWildcard | string | `""` |  |
| extraTrafficExcludeOutboundPorts | string | `"9093,5432,9092"` |  |
| global.deploymentMode | string | `nil` |  |
| global.imagePullSecrets | list | `[]` |  |
| global.imageRegistry | string | `nil` |  |
| hpa.enabled | bool | `false` |  |
| hpa.maxReplicas | int | `3` |  |
| hpa.minReplicas | int | `1` |  |
| image.pullPolicy | string | `"IfNotPresent"` |  |
| image.pullSecrets[0] | string | `"regcred"` |  |
| image.repository | string | `"process-history-service-persistence"` |  |
| image.tag | string | `"latest"` |  |
| istio.sidecar.enabled | bool | `true` |  |
| istio.sidecar.resources.limits | object | `{}` |  |
| istio.sidecar.resources.requests | object | `{}` |  |
| kafka.bootstrapServers | string | `"kafka.example.com:9093"` |  |
| kafka.clusterName | string | `"kafka-cluster"` |  |
| kafka.numPartitions | int | `15` |  |
| kafka.replicationFactor | int | `1` |  |
| kafka.schemaRegistrySecretName | string | `""` |  |
| kafka.secretName | string | `"kafka-tls-pem"` |  |
| kafka.ssl.certType | string | `"PEM"` |  |
| kafka.ssl.enabled | bool | `true` |  |
| kafkachecker.enabled | bool | `true` |  |
| kafkachecker.image.pullPolicy | string | `"IfNotPresent"` |  |
| kafkachecker.image.repository | string | `"busybox"` |  |
| kafkachecker.image.tag | float | `1.32` |  |
| kafkachecker.securityContext.allowPrivilegeEscalation | bool | `false` |  |
| kafkachecker.securityContext.runAsGroup | int | `1000` |  |
| kafkachecker.securityContext.runAsNonRoot | bool | `true` |  |
| kafkachecker.securityContext.runAsUser | int | `1000` |  |
| keycloak.externalTaskUser.clientId | string | `"external-task-user"` |  |
| keycloak.externalTaskUser.secretName | string | `"keycloak-client-external-task-user-realm-admin-secret"` |  |
| keycloak.realms.admin | string | `"admin"` |  |
| keycloak.url | string | `""` |  |
| otelExporter.endpoint | string | `"http://jaeger-collector.opentelemetry-operator:4318/v1/traces"` |  |
| postgres.appSecretName | string | `"postgresql-app-secrets"` |  |
| postgres.database | string | `"process_history"` |  |
| postgres.databaseOverwrite | string | `""` |  |
| postgres.host | string | `""` |  |
| postgres.integrationSecretName | string | `"postgresql-connection-details"` |  |
| postgres.port | string | `""` |  |
| service.port | int | `8080` |  |
| serviceAccount.create | bool | `true` |  |
| serviceMonitor.enabled | bool | `false` |  |
| serviceMonitor.interval | string | `"15s"` |  |
| serviceMonitor.scrapePath | string | `"/actuator/prometheus"` |  |