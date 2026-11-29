package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

/** Modal preview gambar: klik gambar untuk toggle zoom 1.0x / 1.8x; Perkecil/Perbesar/Tutup di footer kanan. */
public class ImagePreviewDialog extends Dialog {
    private static final double MIN = 0.5;
    private static final double MAX = 3.0;
    private final Image image;
    private double zoom = 1.0;

    public ImagePreviewDialog(String url, String title) {
        setHeaderTitle(title);
        setWidth("min(90vw, 900px)");
        image = new Image(url, title);
        image.getStyle().set("max-width", "100%").set("cursor", "zoom-in")
                .set("transition", "transform .15s ease").set("transform-origin", "center center");
        image.addClickListener(e -> setZoom(zoom == 1.0 ? 1.8 : 1.0));
        Div box = new Div(image);
        box.getStyle().set("overflow", "auto").set("max-height", "70vh").set("text-align", "center");
        add(box);

        Button out = new Button("Perkecil", e -> setZoom(Math.max(MIN, zoom - 0.2)));
        Button in = new Button("Perbesar", e -> setZoom(Math.min(MAX, zoom + 0.2)));
        Button close = new Button("Tutup", e -> close());
        getFooter().add(out, in, close);
    }

    private void setZoom(double value) {
        zoom = value;
        image.getStyle().set("transform", "scale(" + zoom + ")");
    }
}
