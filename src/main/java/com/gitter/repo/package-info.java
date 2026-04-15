/**
 * Local repository state under {@code .gitter/}: {@link com.gitter.repo.Repository} discovery,
 * {@link com.gitter.repo.Refs} (HEAD and branch tips), {@link com.gitter.repo.Index} staging,
 * {@link com.gitter.repo.RepositoryLock} for exclusive mutation, and
 * {@link com.gitter.repo.WorkingTreeStatus} for {@code status}.
 *
 * <p>Index rows are {@link com.gitter.repo.IndexEntry} / {@link com.gitter.repo.IndexRecord}; commit
 * identity defaults come from {@link com.gitter.repo.UserIdentity}.
 */
package com.gitter.repo;
