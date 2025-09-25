/**
 * (c) Copyright Ascensio System SIA 2025
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.onlyoffice.integration.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlyoffice.manager.settings.SettingsManager;
import com.onlyoffice.model.documenteditor.Callback;
import com.onlyoffice.service.documenteditor.callback.CallbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@Slf4j
@CrossOrigin("*")
@Controller
public class CallbackController {
	@Autowired
	private ObjectMapper objectMapper;
	@Autowired
	private SettingsManager settingsManager;
	@Autowired
	private CallbackService callbackService;


	@PostMapping(path = "${url.track}")
	@ResponseBody
	public String track(final HttpServletRequest request,  // track file changes
	                    @RequestParam("fileId") final String fileId,
	                    @RequestBody final Callback body) {
		Callback callback;
		try {
			String bodyString = objectMapper
					.writeValueAsString(body);  // write the request body to the object mapper as a string

			if (bodyString.isEmpty()) {  // if the request body is empty, an error occurs
				throw new RuntimeException("{\"error\":1,\"message\":\"Request payload is empty\"}");
			}

			String authorizationHeader = request.getHeader(settingsManager.getSecurityHeader());
			callback = callbackService.verifyCallback(body, authorizationHeader);

			callbackService.processCallback(callback, fileId);
		} catch (Exception e) {
			String message = e.getMessage();
			if (!message.contains("\"error\":1")) {
				log.error(e.getMessage(), e);
			}
			return message;
		}

		return "{\"error\":\"0\"}";
	}

}
