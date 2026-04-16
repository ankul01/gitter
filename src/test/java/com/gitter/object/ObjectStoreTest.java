package com.gitter.object;

import com.gitter.error.InvalidObjectException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ObjectStoreTest {

    @Test
    void roundTripBlobTreeAndCommit(@TempDir Path tmp) {
        // given
        Path gitterDir = tmp.resolve(".gitter");
        ObjectStore store = new ObjectStore(gitterDir);

        Blob blob = new Blob("hello".getBytes(StandardCharsets.UTF_8));
        byte[] blobCanon = blob.canonicalBytes();
        String blobId = store.write(blobCanon);
        assertEquals(blob.objectId(), blobId);
        Blob decodedBlob = Blob.decode(store.read(blobId));
        assertArrayEquals(blob.content(), decodedBlob.content());

        Tree tree = new Tree(List.of(new Tree.TreeEntry("100644", "f.txt", blobId)));
        byte[] treeCanon = tree.canonicalBytes();
        String treeId = store.write(treeCanon);
        assertEquals(tree.objectId(), treeId);
        Tree decodedTree = Tree.decode(store.read(treeId));
        assertEquals(1, decodedTree.entries().size());
        assertEquals(blobId, decodedTree.entries().get(0).objectId());

        Person person = new Person("t", "t@example.com");
        Signature sig = new Signature(person, 0L, ZoneOffset.UTC);
        Commit commit = new Commit(treeId, List.of(), sig, sig, "msg");
        byte[] commitCanon = commit.canonicalBytes();
        String commitId = store.write(commitCanon);
        assertEquals(commit.objectId(), commitId);
        Commit decodedCommit = Commit.decode(store.read(commitId));
        assertEquals(treeId, decodedCommit.treeId());
        assertEquals("msg", decodedCommit.message());
    }

    @Test
    void readRejectsStoredBytesWithWrongHash(@TempDir Path tmp) throws Exception {
        Path gitterDir = tmp.resolve(".gitter");
        ObjectStore store = new ObjectStore(gitterDir);
        Blob blob = new Blob("x".getBytes(StandardCharsets.UTF_8));
        String id = store.write(blob.canonicalBytes());
        Files.write(store.pathForId(id), new byte[] {1, 2, 3});
        assertThrows(InvalidObjectException.class, () -> store.read(id));
    }
}
