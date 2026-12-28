package com.zayedsarker.x1.files;

import android.content.ContentResolver;
import android.net.Uri;
import android.provider.DocumentsContract;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class TreeFileStore {
    private final ContentResolver resolver;
    private final Uri treeUri;

    public TreeFileStore(ContentResolver resolver, Uri treeUri) {
        this.resolver = resolver;
        this.treeUri = treeUri;
    }

    public Uri createFolder(String name) throws IOException {
        return create(name, DocumentsContract.Document.MIME_TYPE_DIR);
    }

    public Uri createTextFile(String name, String contents) throws IOException {
        Uri file = create(name, "text/plain");
        try (OutputStream output = resolver.openOutputStream(file, "w")) {
            if (output == null) {
                throw new IOException("The selected storage provider cannot write this file.");
            }
            output.write(contents.getBytes(StandardCharsets.UTF_8));
            output.flush();
        }
        return file;
    }

    private Uri create(String name, String mimeType) throws IOException {
        String cleanName = name == null ? "" : name.trim();
        if (cleanName.isEmpty() || cleanName.contains("/") || cleanName.contains("\\")) {
            throw new IllegalArgumentException("Enter a valid name without path separators.");
        }
        String documentId = DocumentsContract.getTreeDocumentId(treeUri);
        Uri parent = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId);
        Uri created = DocumentsContract.createDocument(resolver, parent, mimeType, cleanName);
        if (created == null) {
            throw new IOException("The selected storage provider could not create the item.");
        }
        return created;
    }
}
