/**
 * Git-like object model: {@link com.gitter.object.Blob}, {@link com.gitter.object.Tree},
 * {@link com.gitter.object.Commit} with canonical byte encoding, {@link com.gitter.object.Hashing}
 * for SHA-256 ids, {@link com.gitter.object.ObjectStore} for loose storage under
 * {@code .gitter/objects/}, and {@link com.gitter.object.TreeBuilder} to turn the index into trees.
 *
 * <p>{@link com.gitter.object.ObjectType} classifies kinds; {@link com.gitter.object.Person} and
 * {@link com.gitter.object.Signature} capture author metadata on commits.
 */
package com.gitter.object;
