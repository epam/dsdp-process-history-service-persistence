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

package com.epam.digital.data.platform.bphistory.persistence.listener;

import com.epam.digital.data.platform.bphistory.model.HistoryProcess;
import com.epam.digital.data.platform.bphistory.persistence.repository.entity.BpmHistoryProcess;
import com.epam.digital.data.platform.bphistory.persistence.service.ProcessService;
import com.epam.digital.data.platform.bphistory.persistence.service.ProcessStepStateService;
import com.epam.digital.data.platform.model.ApplicationStepInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class HistoryProcessListener {

  private final Logger log = LoggerFactory.getLogger(HistoryProcessListener.class);
  private static final String ACTIVE = "ACTIVE";
  private static final String SUSPENDED = "SUSPENDED";

  private final ProcessService processService;
  private final ProcessStepStateService processStepStateService;

  public HistoryProcessListener(ProcessService processService,
                                @Autowired(required = false) ProcessStepStateService processStepStateService) {
    this.processService = processService;
    this.processStepStateService = processStepStateService;
  }

  @KafkaListener(
      topics = "\u0023{kafkaProperties.topics['bpm-history-process']}",
      groupId = "\u0023{kafkaProperties.consumer.groupId}",
      containerFactory = "concurrentKafkaListenerContainerFactory")
  public void save(HistoryProcess input) {
    log.debug("Kafka event received, processInstanceId={}", input != null ? input.getProcessInstanceId() : null);
    if (input == null) {
      log.warn("Received null process event, skipping");
      return;
    }
    log.info("Save Process with id: {}", input.getProcessInstanceId());
    var optionalExisting = processService.getById(input.getProcessInstanceId());
    if (optionalExisting.isEmpty()) {
      processService.create(input);
      updateStepStates(input, null);
    } else {
      var existing = optionalExisting.get();
      updateStepStates(input, existing);
      processService.update(input, existing);
    }
    log.info("Process created/updated with id: {}", input.getProcessInstanceId());
  }

  private void updateStepStates(HistoryProcess input, BpmHistoryProcess existing) {
    String state = input.getState();
    if (state == null || processStepStateService == null) {
      return;
    }

    var previousState = existing == null ? null : existing.getState();
    String processInstanceId = input.getProcessInstanceId();
    try {
      if (SUSPENDED.equalsIgnoreCase(state) && !SUSPENDED.equalsIgnoreCase(previousState)) {
        log.info("Process {} SUSPENDED — transitioning PENDING steps to SUSPENDED", processInstanceId);
        processStepStateService.updateStepsState(
            processInstanceId, ApplicationStepInfo.Status.PENDING, ApplicationStepInfo.Status.SUSPENDED);
      } else if (ACTIVE.equalsIgnoreCase(state) && SUSPENDED.equalsIgnoreCase(previousState)) {
        log.info("Process {} ACTIVE — transitioning SUSPENDED steps back to PENDING", processInstanceId);
        processStepStateService.updateStepsState(
            processInstanceId, ApplicationStepInfo.Status.SUSPENDED, ApplicationStepInfo.Status.PENDING);
      }
    } catch (Exception e) {
      log.error("Failed to update step states for process {} with state {}: {}",
          processInstanceId, state, e.getMessage(), e);
    }
  }
}
