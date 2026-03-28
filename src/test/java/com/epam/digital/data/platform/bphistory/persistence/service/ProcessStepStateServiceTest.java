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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.epam.digital.data.platform.storage.form.model.ApplicationStepInfo;
import com.epam.digital.data.platform.storage.form.repository.ApplicationContextRepository;
import com.epam.digital.data.platform.storage.form.service.ApplicationContextService;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ProcessStepStateServiceTest {

  private static final String PROCESS_ID = "process-id";

  ProcessStepStateService instance;

  @Mock
  ApplicationContextService applicationContextService;
  @Mock
  ApplicationContextRepository applicationContextRepository;

  ArgumentCaptor<ApplicationStepInfo> stepCaptor = ArgumentCaptor.forClass(ApplicationStepInfo.class);

  @BeforeEach
  void setup() {
    instance = new ProcessStepStateService(applicationContextService);
    when(applicationContextService.steps()).thenReturn(new ApplicationContextService.Service(applicationContextRepository));
  }

  @Test
  void shouldTransitionMatchingStepsToNewState() {
    var pendingStep = new ApplicationStepInfo("step-1", null, ApplicationStepInfo.Status.PENDING, null, null);
    when(applicationContextRepository.getAll(PROCESS_ID))
        .thenReturn(Map.of("step-1", pendingStep));

    instance.updateStepsState(PROCESS_ID, ApplicationStepInfo.Status.PENDING, ApplicationStepInfo.Status.SUSPENDED);

    verify(applicationContextRepository)
        .put(eq(PROCESS_ID), eq("step-1"), stepCaptor.capture());
    assertThat(stepCaptor.getValue().status()).isEqualTo(ApplicationStepInfo.Status.SUSPENDED);
  }

  @Test
  void shouldSkipStepsNotMatchingFromStatus() {
    var successStep = new ApplicationStepInfo("step-2", null, ApplicationStepInfo.Status.SUCCESS, null, null);
    when(applicationContextRepository.getAll(PROCESS_ID))
        .thenReturn(Map.of("step-2", successStep));

    instance.updateStepsState(PROCESS_ID, ApplicationStepInfo.Status.PENDING, ApplicationStepInfo.Status.SUSPENDED);

    verify(applicationContextRepository, never()).put(any(), any(), any());
  }

  @Test
  void shouldDoNothingWhenNoStepsExist() {
    when(applicationContextRepository.getAll(PROCESS_ID)).thenReturn(Map.of());

    instance.updateStepsState(PROCESS_ID, ApplicationStepInfo.Status.PENDING, ApplicationStepInfo.Status.SUSPENDED);

    verify(applicationContextRepository, never()).put(any(), any(), any());
  }
}
