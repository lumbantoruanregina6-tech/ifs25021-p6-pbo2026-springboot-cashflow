package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;

/** Kartu konten halaman. */
public class PageCard extends Div {
    public PageCard(String title, Component... content) {
        getStyle().set("background", "var(--lumo-base-color)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("box-shadow", "var(--lumo-box-shadow-xs)")
                .set("padding", "var(--lumo-space-m)")
                .set("box-sizing", "border-box");
        if (title != null && !title.isBlank()) {
            H3 h = new H3(title);
            h.getStyle().set("margin", "0 0 var(--lumo-space-s) 0");
            add(h);
        }
        add(content);
    }
}
