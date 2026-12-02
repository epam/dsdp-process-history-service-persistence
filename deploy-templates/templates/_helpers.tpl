{{- define "process-history-service-persistence.certificate.kafkaSecretName" -}}
{{- printf "%s-client-tls-kafka" (include "process-history-service-persistence.name" .) | trunc 63 | trimSuffix "-" -}}
{{- end }}
{{- define "process-history-service-persistence.certificate.postgresSecretName" -}}
{{- printf "%s-client-tls-postgres" (include "process-history-service-persistence.name" .) | trunc 63 | trimSuffix "-" -}}
{{- end }}
{{/*
Expand the name of the chart.
*/}}
{{- define "process-history-service-persistence.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Create chart name and version as used by the chart label.
*/}}
{{- define "process-history-service-persistence.chart" -}}
{{- printf "%s-%s" .Chart.Name .Chart.Version | replace "+" "_" | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Common labels
*/}}
{{- define "process-history-service-persistence.labels" -}}
helm.sh/chart: {{ include "process-history-service-persistence.chart" . }}
{{ include "process-history-service-persistence.selectorLabels" . }}
{{- if .Chart.AppVersion }}
app.kubernetes.io/version: {{ .Chart.AppVersion | quote }}
{{- end }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
{{- end }}

{{/*
Selector labels
*/}}
{{- define "process-history-service-persistence.selectorLabels" -}}
app.kubernetes.io/name: {{ include "process-history-service-persistence.name" . }}
app.kubernetes.io/instance: {{ .Release.Name }}
{{- end }}

{{/*
Create the name of the service account to use
*/}}
{{- define "process-history-service-persistence.serviceAccountName" -}}
{{- if .Values.serviceAccount.create }}
{{- default (include "process-history-service-persistence.name" .) .Values.serviceAccount.name }}
{{- else }}
{{- default "default" .Values.serviceAccount.name }}
{{- end }}
{{- end }}

{{- define "process-history-service-persistence.istioResources" }}
{{- if .Values.istio.sidecar.resources.limits.cpu }}
sidecar.istio.io/proxyCPULimit: {{ .Values.istio.sidecar.resources.limits.cpu | quote }}
{{- end }}
{{- if .Values.istio.sidecar.resources.limits.memory }}
sidecar.istio.io/proxyMemoryLimit: {{ .Values.istio.sidecar.resources.limits.memory | quote }}
{{- end }}
{{- if .Values.istio.sidecar.resources.requests.cpu }}
sidecar.istio.io/proxyCPU: {{ .Values.istio.sidecar.resources.requests.cpu | quote }}
{{- end }}
{{- if .Values.istio.sidecar.resources.requests.memory }}
sidecar.istio.io/proxyMemory: {{ .Values.istio.sidecar.resources.requests.memory | quote }}
{{- end }}
{{- end }}

{{- define  "database.name" -}}
{{- if .Values.postgres.databaseOverwrite -}}
{{- .Values.postgres.databaseOverwrite -}}
{{- else -}}
{{- $clusterName := .Values.clusterName | replace "-" "_" -}}
{{- $releaseNameSpace := .Release.Namespace | replace "-" "_" -}}
{{- printf "%s_%s_%s" $clusterName $releaseNameSpace .Values.postgres.database -}}
{{- end -}}
{{- end -}}

{{- define "keycloak.externalTaskUserTargetRealm" -}}
{{- printf "%s-%s" .Release.Namespace .Values.keycloak.realms.admin }}
{{- end -}}
