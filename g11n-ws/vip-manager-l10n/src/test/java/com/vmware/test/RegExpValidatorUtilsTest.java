/*
 * Copyright 2019-2026 VMware, Inc.
 * SPDX-License-Identifier: EPL-2.0
 */
package com.vmware.test;

import java.util.Random;
import java.util.regex.Pattern;

import org.junit.Assert;
import org.junit.Test;

import com.vmware.vip.common.utils.RegExpValidatorUtils;

public class RegExpValidatorUtilsTest {

	/** The regex containsHTML() used before; kept here only to check the new code gives the same results. */
	private static final Pattern OLD_HTML_PATTERN = Pattern.compile("<(\"[^\"]*\"|'[^']*'|[^'\">])*>");

	@Test
	public void testContainsHTML() {
		Assert.assertTrue(RegExpValidatorUtils.containsHTML("<b>"));
		Assert.assertTrue(RegExpValidatorUtils.containsHTML("a<br/>b"));
		Assert.assertTrue(RegExpValidatorUtils.containsHTML("<a href=\"x>y\">"));
		Assert.assertTrue(RegExpValidatorUtils.containsHTML("<img src='a>b' onerror=alert(1)>"));
		Assert.assertTrue(RegExpValidatorUtils.containsHTML("<\"<b>"));
		Assert.assertTrue(RegExpValidatorUtils.containsHTML("1 < 2 and 3 > 2"));

		Assert.assertFalse(RegExpValidatorUtils.containsHTML(null));
		Assert.assertFalse(RegExpValidatorUtils.containsHTML(""));
		Assert.assertFalse(RegExpValidatorUtils.containsHTML("1 < 2"));
		Assert.assertFalse(RegExpValidatorUtils.containsHTML("a > b"));
		Assert.assertFalse(RegExpValidatorUtils.containsHTML("<'unclosed>"));
		Assert.assertFalse(RegExpValidatorUtils.containsHTML("Product Release Version"));
	}

	@Test
	public void testContainsHTMLSameAsOldRegex() {
		char[] alphabet = { '<', '>', '"', '\'', 'a' };
		Random random = new Random(20261223L);
		for (int n = 0; n < 20000; n++) {
			int len = random.nextInt(13);
			StringBuilder sb = new StringBuilder(len);
			for (int i = 0; i < len; i++) {
				sb.append(alphabet[random.nextInt(alphabet.length)]);
			}
			String s = sb.toString();
			Assert.assertEquals("Mismatch for input: " + s, OLD_HTML_PATTERN.matcher(s).find(),
					RegExpValidatorUtils.containsHTML(s));
		}
	}

	@Test(timeout = 2000)
	public void testContainsHTMLLinearTime() {
		Assert.assertFalse(RegExpValidatorUtils.containsHTML("<".repeat(200000)));
		Assert.assertFalse(RegExpValidatorUtils.containsHTML("<\"".repeat(100000)));
		Assert.assertFalse(RegExpValidatorUtils.containsHTML("<'".repeat(100000)));
	}
}
