/**
 * Picocli {@code @Command} implementations: init, add, status, commit, log, reset, checkout, help.
 * Each delegates business rules to {@link com.gitter.repo} and {@link com.gitter.object} types;
 * mutating commands should hold {@link com.gitter.repo.RepositoryLock} while updating refs/index.
 */
package com.gitter.command.impl;
