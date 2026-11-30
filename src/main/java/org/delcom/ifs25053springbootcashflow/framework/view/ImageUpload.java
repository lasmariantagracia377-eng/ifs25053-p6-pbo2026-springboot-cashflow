package org.delcom.ifs25053springbootcashflow.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;

public class ImageUpload extends Div {
    private byte[] data;
    private String fileName;

    public ImageUpload(String label) {
        Upload upload = new Upload(UploadHandler.inMemory((metadata, bytes) -> {
            this.data = bytes;
            this.fileName = metadata.fileName();
        }));
        upload.setMaxFiles(1);
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setUploadButton(new Button(label));
        upload.addFileRemovedListener(e -> { this.data = null; this.fileName = null; });
        upload.addFileRejectedListener(e -> Notify.error(e.getErrorMessage()));
        add(upload);
    }

    public boolean hasFile() { return data != null && fileName != null; }

    public byte[] data() { return data; }

    public String fileName() { return fileName; }
}