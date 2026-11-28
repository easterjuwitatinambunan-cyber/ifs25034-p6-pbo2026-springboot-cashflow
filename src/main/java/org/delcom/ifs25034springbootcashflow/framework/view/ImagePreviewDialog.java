package org.delcom.ifs25034springbootcashflow.framework.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

/** Preview gambar: klik gambar untuk toggle zoom 1.0x <-> 1.8x; tombol Perkecil / Perbesar / Tutup. */
public class ImagePreviewDialog extends AppDialog {

    private static final double MIN_ZOOM = 1.0;
    private static final double MAX_ZOOM = 3.0;
    private static final double STEP = 0.4;
    private static final double TOGGLE_ZOOM = 1.8;

    private final Image image;
    private double zoom = MIN_ZOOM;

    public ImagePreviewDialog(String title, String url) {
        super(title, "Pratinjau");
        setWidth("760px");
        image = new Image(url, title);
        image.getStyle().set("cursor", "zoom-in").set("display", "block");
        image.addClickListener(e -> applyZoom(zoom > MIN_ZOOM ? MIN_ZOOM : TOGGLE_ZOOM));

        Div viewport = new Div(image);
        viewport.getStyle().set("overflow", "auto").set("max-height", "65vh").set("max-width", "100%");
        add(viewport);

        addAction("Perkecil", () -> applyZoom(Math.max(MIN_ZOOM, zoom - STEP)), false);
        addAction("Perbesar", () -> applyZoom(Math.min(MAX_ZOOM, zoom + STEP)), false);
        addAction("Tutup", this::close, true);
        applyZoom(MIN_ZOOM);
    }

    private void applyZoom(double value) {
        zoom = value;
        image.setWidth((int) Math.round(zoom * 100) + "%");
        image.getStyle().set("max-width", "none").set("cursor", zoom > MIN_ZOOM ? "zoom-out" : "zoom-in");
    }
}
