/*
 * Copyright 2019-2026 VMware, Inc.
 * SPDX-License-Identifier: EPL-2.0
 */
package com.vmware.vip.i18n.api.base;

import jakarta.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.RestController;

import com.vmware.vip.common.constants.ConstantsKeys;
import com.vmware.vip.common.i18n.dto.response.APIResponseDTO;
import com.vmware.vip.common.utils.KeyUtils;
import com.vmware.vip.core.messages.exception.L3APIException;
import com.vmware.vip.i18n.api.v1.translation.TranslationProductComponentKeyAPI;

/**
 * Provide RESTful API for product to get translation by String base.
 *
 */
@RestController
public class TranslationSourceAction extends BaseAction {
	@Autowired
	private ApplicationContext context;

	public APIResponseDTO getTranslationBySource(String productName, String component,
			String version, String locale, String source, String sourceFormat,
			String collectSource, String pseudo, HttpServletRequest request)
			throws L3APIException {
		String key = KeyUtils.generateKey(component, null, source);
		request.setAttribute("version", version);
		request.setAttribute("source", source);
		request.setAttribute("locale", locale);
		request.setAttribute("sourceFormat", sourceFormat);
		request.setAttribute("pseudo", pseudo);
		// key is used by the source collection interceptor
		request.setAttribute(ConstantsKeys.KEY, key);
		// call the key based translation handler directly instead of forwarding the request
		// to a URI built from user input
		return context.getBean(TranslationProductComponentKeyAPI.class)
				.getTransByGet(productName, version, locale, component, key, source, sourceFormat, pseudo);
	}

	public APIResponseDTO createSource(String productName, String component,
			String version, String locale, String source, String sourceFormat,
			String collectSource, String pseudo, HttpServletRequest request)
			throws L3APIException {
		String key = KeyUtils.generateKey(component, null, source.toString());
		request.setAttribute(ConstantsKeys.KEY, key);
		// put source to attribute for source collection
		if (!StringUtils.isEmpty(source)) {
			request.setAttribute(ConstantsKeys.SOURCE, source);
		}
		return context.getBean(TranslationProductComponentKeyAPI.class)
				.getStringBasedTranslation(productName, version, component,
						locale, key, source, pseudo, "false", sourceFormat, "false");
	}
}
