package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;

/** Kartu konten halaman. */
public class PageCard extends Div {
    public PageCard(String title, Component... content) {
        getStyle().set("background", "var(--lumo-base-color)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("box-shadow", "var(--lumo-box-shadow-xs)")
                .set("padding", "var(--lumo-space-m)")
                .set("box-sizing", "border-box");
        if (title != null && !title.isBlank()) {
            H2 h = new H2(title);
            h.getStyle().set("margin", "0 0 var(--lumo-space-s) 0")
                    .set("font-size", "var(--lumo-font-size-xl)");
            add(h);
        }
        add(content);
    }
}