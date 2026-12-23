/*
 * Copyright 2019-2026 VMware, Inc.
 * SPDX-License-Identifier: EPL-2.0
 */
package com.vmware.vip.common.utils;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Helpers to guard file system access against path traversal when a path is
 * built from untrusted input (e.g. product name, version, component, locale).
 */
public final class SafePathUtils {

	private SafePathUtils() {
	}

	/**
	 * Normalize the given path and make sure it stays inside the base directory.
	 *
	 * @param baseDir the trusted base directory
	 * @param path    the path to check, usually built as baseDir + relative path
	 * @return the normalized absolute path, guaranteed to be under baseDir
	 * @throws IllegalArgumentException if the normalized path is outside baseDir
	 */
	public static Path ensureWithinBase(String baseDir, String path) {
		Path base = Paths.get(baseDir).toAbsolutePath().normalize();
		Path target = Paths.get(path).toAbsolutePath().normalize();
		if (!target.startsWith(base)) {
			throw new IllegalArgumentException("Invalid path, outside of base directory: " + path);
		}
		return target;
	}
}
