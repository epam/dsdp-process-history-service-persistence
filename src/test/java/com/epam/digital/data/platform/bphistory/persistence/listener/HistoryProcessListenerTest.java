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
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class HistoryProcessListenerTest {

  HistoryProcessListener listener;

  @Mock
  ProcessService service;

  @Mock
  ProcessStepStateService processStepStateService;

  @BeforeEach
  void setup() {
    listener = new HistoryProcessListener(service, processStepStateService);
  }

  @Test
  void callService() {
    var input = new HistoryProcess();

    listener.save(input);

    verify(service).create(input);
  }

  @Test
  void shouldTransitionPendingStepsToSuspendedWhenProcessIsSuspended() {
    var input = new HistoryProcess();
    input.setProcessInstanceId("proc-1");
    input.setState("SUSPENDED");

    listener.save(input);

    verify(service).create(input);
    verify(processStepStateService).updateStepsState("proc-1", ApplicationStepInfo.Status.PENDING, ApplicationStepInfo.Status.SUSPENDED);
  }

  @Test
  void shouldTransitionSuspendedStepsToPendingWhenProcessResumes() {
    var input = new HistoryProcess();
    input.setProcessInstanceId("proc-2");
    input.setState("ACTIVE");
    var existing = new BpmHistoryProcess();
    existing.setState("SUSPENDED");
    when(service.getById("proc-2")).thenReturn(Optional.of(existing));
    doAnswer(invocation -> {
      existing.setState(input.getState());
      return null;
    }).when(service).update(input, existing);

    listener.save(input);

    verify(service).update(input, existing);
    verify(processStepStateService).updateStepsState("proc-2", ApplicationStepInfo.Status.SUSPENDED, ApplicationStepInfo.Status.PENDING);
  }

  @Test
  void shouldSkipInitialAndRepeatedActiveEvents() {
    var input = new HistoryProcess();
    input.setProcessInstanceId("active-process");
    input.setState("ACTIVE");
    var existing = new BpmHistoryProcess();
    existing.setState("ACTIVE");
    when(service.getById("active-process"))
        .thenReturn(Optional.empty(), Optional.of(existing));

    listener.save(input);
    listener.save(input);

    verify(service).create(input);
    verify(service).update(input, existing);
    verifyNoInteractions(processStepStateService);
  }

  @Test
  void shouldSkipRepeatedSuspendedEvent() {
    var input = new HistoryProcess();
    input.setProcessInstanceId("suspended-process");
    input.setState("SUSPENDED");
    var existing = new BpmHistoryProcess();
    existing.setState("SUSPENDED");
    when(service.getById("suspended-process")).thenReturn(Optional.of(existing));

    listener.save(input);

    verify(service).update(input, existing);
    verifyNoInteractions(processStepStateService);
  }

  @Test
  void shouldNotUpdateStepsWhenStateIsNull() {
    var input = new HistoryProcess();
    input.setProcessInstanceId("proc-3");

    listener.save(input);

    verify(service).create(input);
    verify(processStepStateService, never()).updateStepsState(
        ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any());
  }

  @Test
  void shouldNotUpdateStepsWhenStateIsOther() {
    var input = new HistoryProcess();
    input.setProcessInstanceId("proc-4");
    input.setState("COMPLETED");

    listener.save(input);

    verify(service).create(input);
    verify(processStepStateService, never()).updateStepsState(
        ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any());
  }

  @Test
  void shouldNotPropagateExceptionFromUpdateStepStates() {
    var input = new HistoryProcess();
    input.setProcessInstanceId("proc-5");
    input.setState("SUSPENDED");

    doThrow(new RuntimeException("External context unavailable"))
        .when(processStepStateService).updateStepsState("proc-5", ApplicationStepInfo.Status.PENDING, ApplicationStepInfo.Status.SUSPENDED);

    org.junit.jupiter.api.Assertions.assertDoesNotThrow(() -> listener.save(input));
    verify(service).create(input);
    verify(processStepStateService).updateStepsState("proc-5", ApplicationStepInfo.Status.PENDING, ApplicationStepInfo.Status.SUSPENDED);
  }
}
