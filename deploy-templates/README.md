# process-history-service-persistence

![Version: 1.0.0](https://img.shields.io/badge/Version-1.0.0-informational?style=flat-square) ![Type: application](https://img.shields.io/badge/Type-application-informational?style=flat-square) ![AppVersion: 1.0.0](https://img.shields.io/badge/AppVersion-1.0.0-informational?style=flat-square)

Helm chart for Java application/service deploying

**Homepage:** <https://github.com/epam/dsdp-process-history-service-persistence>

## Maintainers

| Name | Email | Url |
| ---- | ------ | --- |
| DEV Team |  |  |

## Source Code

* <https://github.com/epam/dsdp-process-history-service-persistence>

## Values

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| certificate.issuerName | string | `""` |  |
| certificate.kafka.enabled | bool | `false` |  |
| certificate.postgres.enabled | bool | `false` |  |
| clusterName | string | `""` |  |
| config.audit.kafka.schemaRegistryUrl | string | `""` |  |
| config.data-platform.datasource.connectionTimeout | int | `4000` |  |
| config.data-platform.datasource.maxPoolSize | int | `10` |  |
| config.logging.aspect.enabled | bool | `false` |  |
| config.spring.cloud.openfeign.client.config.default.connectTimeout | int | `5000` |  |
| config.spring.cloud.openfeign.client.config.default.readTimeout | int | `30000` |  |
| config.spring.cloud.openfeign.httpclient.hc5.enabled | bool | `true` |  |
| config.spring.cloud.openfeign.httpclient.maxConnections | int | `200` |  |
| config.spring.cloud.openfeign.httpclient.maxConnectionsPerRoute | int | `50` |  |
| config.storage.externalContext.service.baseUrl | string | `"http://application-external-context:8080/v1alpha/applications"` |  |
| container.extraEnvVars | string | `""` |  |
| container.extraVolumeMounts | string | `""` |  |
| container.extraVolumes | string | `""` |  |
| container.livenessProbe | string | `"httpGet:\n  path: /actuator/health/liveness\n  port: {{ .Values.container.port }}\n  httpHeaders:\n    - name: X-B3-Sampled\n      value: \"0\"\nfailureThreshold: 1\ninitialDelaySeconds: 180\nperiodSeconds: 20\nsuccessThreshold: 1\ntimeoutSeconds: 5\n"` |  |
| container.port | int | `8080` |  |
| container.readinessProbe | string | `"httpGet:\n  path: /actuator/health/readiness\n  port: {{ .Values.container.port }}\n  httpHeaders:\n    - name: X-B3-Sampled\n      value: \"0\"\nfailureThreshold: 30\ninitialDelaySeconds: 50\nperiodSeconds: 10\nsuccessThreshold: 1\ntimeoutSeconds: 1\n"` |  |
| container.resources.limits | object | `{}` |  |
| container.resources.requests | object | `{}` |  |
| dnsWildcard | string | `""` |  |
| extraTrafficExcludeOutboundPorts | string | `""` |  |
| global.deploymentMode | string | `nil` |  |
| global.imagePullSecrets | list | `[]` |  |
| global.imageRegistry | string | `nil` |  |
| hpa.enabled | bool | `false` |  |
| hpa.maxReplicas | int | `3` |  |
| hpa.minReplicas | int | `1` |  |
| image.digest | string | `""` |  |
| image.pullPolicy | string | `"IfNotPresent"` |  |
| image.pullSecrets[0] | string | `"regcred"` |  |
| image.repository | string | `"process-history-service-persistence"` |  |
| image.tag | string | `"latest"` |  |
| istio.sidecar.enabled | bool | `true` |  |
| istio.sidecar.resources.limits | object | `{}` |  |
| istio.sidecar.resources.requests | object | `{}` |  |
| jaegerTracing.enabled | bool | `false` |  |
| kafka.bootstrapServers | string | `"kafka.example.com:9093"` |  |
| kafka.clusterName | string | `"kafka-cluster"` |  |
| kafka.consumer.concurrency | int | `1` |  |
| kafka.numPartitions | int | `15` |  |
| kafka.replicationFactor | int | `1` |  |
| kafka.schemaRegistrySecretName | string | `""` |  |
| kafka.secretName | string | `"kafka-tls-pem"` |  |
| kafka.ssl.certType | string | `"PEM"` |  |
| kafka.ssl.enabled | bool | `true` |  |
| keycloak.externalTaskUser.clientId | string | `"external-task-user"` |  |
| keycloak.externalTaskUser.secretName | string | `"keycloak-client-external-task-user-realm-admin-secret"` |  |
| keycloak.realms.admin | string | `"admin"` |  |
| keycloak.url | string | `""` |  |
| logLevel | string | `"info"` |  |
| networkPolicy.enabled | bool | `true` |  |
| networkPolicy.extraIngressFrom | list | `[]` |  |
| networkPolicy.ingressFrom | list | `[]` |  |
| otelExporter.endpoint | string | `"http://jaeger-collector.opentelemetry-operator:4318/v1/traces"` |  |
| postgres.appSecretName | string | `"postgresql-app-secrets"` |  |
| postgres.database | string | `"process_history"` |  |
| postgres.databaseOverwrite | string | `""` |  |
| postgres.host | string | `""` |  |
| postgres.integrationSecretName | string | `"postgresql-connection-details"` |  |
| postgres.port | string | `""` |  |
| postgres.ssl.caFile | string | `"cacert"` |  |
| postgres.ssl.certFile | string | `"cert"` |  |
| postgres.ssl.defaultMode | int | `288` |  |
| postgres.ssl.enabled | bool | `false` |  |
| postgres.ssl.keyFile | string | `"key_der"` |  |
| postgres.ssl.mountPath | string | `"/etc/x509/pg"` |  |
| securityContext.fsGroup | int | `1000` |  |
| securityContext.runAsGroup | int | `1000` |  |
| securityContext.runAsNonRoot | bool | `true` |  |
| securityContext.runAsUser | int | `1000` |  |
| service.port | int | `8080` |  |
| serviceAccount.create | bool | `true` |  |
| serviceMonitor.enabled | bool | `false` |  |
| serviceMonitor.interval | string | `"15s"` |  |
| serviceMonitor.kiali.enabled | bool | `false` |  |
| serviceMonitor.kiali.interval | string | `"15s"` |  |
| serviceMonitor.kiali.port | int | `15090` |  |
| serviceMonitor.kiali.scrapePath | string | `"/stats/prometheus"` |  |
| serviceMonitor.scrapePath | string | `"/actuator/prometheus"` |  |