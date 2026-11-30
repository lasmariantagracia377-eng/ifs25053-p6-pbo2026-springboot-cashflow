package org.delcom.ifs25053springbootcashflow.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

public class ImagePreviewDialog extends AppDialog {
    private static final double MIN = 1.0;
    private static final double MAX = 1.8;
    private static final double STEP = 0.4;

    private final Image image;
    private double zoom = MIN;

    public ImagePreviewDialog(String src) {
        super("Pratinjau Gambar");
        setWidth("720px");
        image = new Image(src, "Pratinjau");
        image.setWidth("100%");
        image.addClickListener(e -> setZoom(zoom > MIN ? MIN : MAX));
        Div frame = new Div(image);
        frame.addClassName("preview-frame");
        addContent(frame);
        addActions(new Button("Perkecil", e -> setZoom(zoom - STEP)),
                new Button("Perbesar", e -> setZoom(zoom + STEP)),
                new Button("Tutup", e -> close()));
    }

    private void setZoom(double value) {
        zoom = Math.max(MIN, Math.min(MAX, value));
        image.setWidth((zoom * 100) + "%");
    }
}