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

import com.onlyoffice.integration.sdk.manager.DocumentManager;
import com.onlyoffice.integration.sdk.manager.UrlManager;
import com.onlyoffice.manager.security.JwtManager;
import com.onlyoffice.manager.settings.SettingsManager;
import com.onlyoffice.model.common.User;
import com.onlyoffice.model.documenteditor.Config;
import com.onlyoffice.model.documenteditor.config.Document;
import com.onlyoffice.model.documenteditor.config.EditorConfig;
import com.onlyoffice.model.documenteditor.config.document.DocumentType;
import com.onlyoffice.model.documenteditor.config.document.Permissions;
import com.onlyoffice.model.documenteditor.config.document.Type;
import com.onlyoffice.model.documenteditor.config.editorconfig.CoEditing;
import com.onlyoffice.model.documenteditor.config.editorconfig.Mode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Locale;
import java.util.Objects;

@CrossOrigin("*")
@Controller
public class EditorController {
	@Autowired
	private JwtManager jwtManager;
	@Autowired
	private SettingsManager settingsManager;
	@Autowired
	private UrlManager urlManager;
	@Autowired
	private DocumentManager documentManager;

	@GetMapping(path = "/editor")
	public String editor(@RequestParam final String fileId,
	                     @RequestParam(required = false) String filename,
	                     @RequestParam(required = false) String fileUrl,
	                     @RequestParam(required = false) String callback,
	                     @RequestParam(defaultValue = "docx") String fileType,
	                     final Model model) {
		Config config = getConfig(fileId, fileType, filename, fileUrl, callback, true);
		model.addAttribute("model", config);

		// create the document service api URL and add it to the model
		model.addAttribute("docserviceApiUrl", urlManager.getDocumentServerApiUrl());
		return "editor.html";
	}

	@GetMapping(path = "/view")
	public String view(@RequestParam final String fileId,
	                   @RequestParam(required = false) String filename,
	                   @RequestParam(required = false) String fileUrl,
	                   @RequestParam(required = false) String callback,
	                   @RequestParam(defaultValue = "docx") String fileType,
	                   final Model model) {
		Config config = getConfig(fileId, fileType, filename, fileUrl, callback, false);
		model.addAttribute("model", config);

		// create the document service api URL and add it to the model
		model.addAttribute("docserviceApiUrl", urlManager.getDocumentServerApiUrl());
		return "editor.html";
	}

	public Config getConfig(String fileId, String fileType, String filename, String fileUrl, String callback, boolean editor) {
		Locale locale = new Locale("zh");
		Permissions permissions = Permissions.builder()
				.chat(false)
				.edit(editor)
				.build();
		Document document = Document.builder()
				.fileType(fileType)
				.key(Objects.toString(fileId))
				.title(ObjectUtils.isEmpty(filename) ? fileId : filename)
				.url(ObjectUtils.isEmpty(fileUrl) ? urlManager.getFileUrl(fileId) : fileUrl)
				.permissions(permissions)
				.build();
		EditorConfig editorConfig = EditorConfig.builder()
				.callbackUrl(ObjectUtils.isEmpty(callback) ? urlManager.getCallbackUrl(fileId) : callback)
				.mode(editor ? Mode.EDIT : Mode.VIEW)
				.build();
		Config config = Config.builder()
				.width("100%")
				.height("100%")
				.type(Type.DESKTOP)
				.documentType(ObjectUtils.isEmpty(filename) ? DocumentType.WORD : documentManager.getDocumentType(filename))
				.document(document)
				.editorConfig(editorConfig)
				.build();
		if (settingsManager.isSecurityEnabled()) {
			config.setToken(jwtManager.createToken(config));
		}

		config.getEditorConfig().setLang(locale.toLanguageTag());
		return config;
	}
}
