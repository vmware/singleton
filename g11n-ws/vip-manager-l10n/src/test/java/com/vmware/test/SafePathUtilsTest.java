/*
 * Copyright 2019-2026 VMware, Inc.
 * SPDX-License-Identifier: EPL-2.0
 */
package com.vmware.test;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.Assert;
import org.junit.Test;

import com.vmware.vip.common.constants.ConstantsFile;
import com.vmware.vip.common.utils.SafePathUtils;

public class SafePathUtilsTest {

	private static final String BASE = "viprepo-bundle" + File.separator;
	private static final String BUNDLES = BASE + ConstantsFile.L10N_BUNDLES_PATH;

	@Test
	public void testPathUnderBase() {
		String path = BUNDLES + "SIM" + File.separator + "1.0.0" + File.separator + "default"
				+ File.separator + "messages_zh_CN.json";
		Path result = SafePathUtils.ensureWithinBase(BUNDLES, path);
		Assert.assertEquals(Paths.get(path).toAbsolutePath().normalize(), result);
		Assert.assertTrue(result.isAbsolute());
	}

	@Test
	public void testBaseDirItself() {
		Path result = SafePathUtils.ensureWithinBase(BUNDLES, BUNDLES);
		Assert.assertEquals(Paths.get(BUNDLES).toAbsolutePath().normalize(), result);
	}

	@Test
	public void testDotDotInsideBaseIsAllowed() {
		String path = BUNDLES + "SIM" + File.separator + ".." + File.separator + "SIM2";
		Path result = SafePathUtils.ensureWithinBase(BUNDLES, path);
		Assert.assertEquals(Paths.get(BUNDLES, "SIM2").toAbsolutePath().normalize(), result);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testTraversalOutOfBase() {
		String path = BUNDLES + ".." + File.separator + ".." + File.separator + ".." + File.separator + "etc"
				+ File.separator + "passwd";
		SafePathUtils.ensureWithinBase(BUNDLES, path);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testSiblingWithSamePrefix() {
		// "bundles-evil" starts with the same characters as "bundles" but is not inside it
		String path = BASE + "l10n" + File.separator + "bundles-evil" + File.separator + "x.json";
		SafePathUtils.ensureWithinBase(BUNDLES, path);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testAbsolutePathOutsideBase() {
		SafePathUtils.ensureWithinBase(BUNDLES, File.separator + "tmp" + File.separator + "x.json");
	}
}
