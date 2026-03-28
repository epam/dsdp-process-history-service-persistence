/*
 * Copyright 2023 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.epam.digital.data.platform.bphistory.persistence.service;

import com.epam.digital.data.platform.storage.form.model.ApplicationStepInfo;
import com.epam.digital.data.platform.storage.form.service.ApplicationContextService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * Service responsible for transitioning application step statuses in the External Context Service.
 *
 * <p>Only registered when both {@code keycloak.url} and
 * {@code storage.externalContext.service.base-url} are configured.
 */
@Service
@ConditionalOnProperty(prefix = "keycloak", name = "url")
@ConditionalOnProperty(prefix = "storage.externalContext.service", name = "base-url")
@RequiredArgsConstructor
public class ProcessStepStateService {

  private final Logger log = LoggerFactory.getLogger(ProcessStepStateService.class);

  private final ApplicationContextService applicationContextService;

  /**
   * Fetches all steps for the given process instance from the External Context Service,
   * filters those currently in {@code fromStatus}, transitions them to {@code toStatus},
   * and persists each updated step back via {@code putStep}.
   *
   * <p>Only steps already in {@code fromStatus} are affected; all others are left unchanged.
   *
   * @param processInstanceId Camunda process-instance ID (used as the application ID)
   * @param fromStatus        step status to match ({@link ApplicationStepInfo.Status#PENDING} or {@link ApplicationStepInfo.Status#SUSPENDED})
   * @param toStatus          step status to transition to
   */
  public void updateStepsState(String processInstanceId, ApplicationStepInfo.Status fromStatus, ApplicationStepInfo.Status toStatus) {
    log.info("Updating steps of process {} from status {} to {}",
        processInstanceId, fromStatus, toStatus);

    var steps = applicationContextService.steps().getAll(processInstanceId);

    var matching = steps.entrySet().stream()
        .filter(e -> fromStatus.equals(((ApplicationStepInfo) e.getValue()).status()))
        .toList();

    if (matching.isEmpty()) {
      log.info("No steps in status {} found for process {}", fromStatus, processInstanceId);
      return;
    }

    matching.forEach(entry -> {
      var stepId = entry.getKey();
      var original = (ApplicationStepInfo) entry.getValue();
      var updated = new ApplicationStepInfo(
          original.id(), original.type(), toStatus, original.form(), original.details());
      applicationContextService.steps().put(processInstanceId, stepId, updated);
      log.info("Step {} of process {} transitioned {} -> {}", stepId, processInstanceId,
          fromStatus, toStatus);
    });

    log.info("Updated {} step(s) of process {} from {} to {}",
        matching.size(), processInstanceId, fromStatus, toStatus);
  }
}

