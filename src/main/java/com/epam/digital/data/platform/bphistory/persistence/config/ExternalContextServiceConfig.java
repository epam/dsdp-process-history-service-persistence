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

package com.epam.digital.data.platform.bphistory.persistence.config;

import com.epam.digital.data.platform.integration.idm.service.IdmService;
import com.epam.digital.data.platform.storage.context.factory.ApplicationContextServiceFactory;
import com.epam.digital.data.platform.storage.context.service.ApplicationContextService;
import com.epam.digital.data.platform.client.ExternalContextService;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Enables the {@link ExternalContextService} Feign client used to read and update
 * application-step statuses in the External Context Service.
 *
 * <p>Only activated when {@code storage.externalContext.service.base-url} is configured.
 */
@Configuration
@EnableFeignClients(clients = {
    ExternalContextService.class
})
public class ExternalContextServiceConfig {

  @Bean
  public ApplicationContextService applicationContextService(ExternalContextService externalContextService,
                                                             IdmService idmService) {
    return new ApplicationContextServiceFactory()
      .applicationExternalContextService(externalContextService, idmService);
  }
}

