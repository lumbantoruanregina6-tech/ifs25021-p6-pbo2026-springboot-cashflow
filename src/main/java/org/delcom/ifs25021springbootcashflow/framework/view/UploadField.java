package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import org.delcom.ifs25021springbootcashflow.adapter.storage.FileStorage;

/** Upload satu gambar ke memori; file baru disimpan ke FileStorage saat form disubmit. */
public class UploadField {
    private final Upload upload;
    private volatile String fileName;
    private volatile byte[] data;

    public UploadField() {
        upload = new Upload(UploadHandler.inMemory((metadata, bytes) -> {
            fileName = metadata.fileName();
            data = bytes;
        }));
        upload.setMaxFiles(1);
        upload.setMaxFileSize((int) FileStorage.MAX_BYTES);
        // Format file (PNG/JPG/GIF/WEBP) divalidasi di FileStorage.store(), jadi tidak perlu filter di sini.
    }

    public Upload component() {
        return upload;
    }

    public boolean hasFile() {
        return fileName != null && data != null && data.length > 0;
    }

    public String fileName() {
        return fileName;
    }

    public byte[] data() {
        return data;
    }
}