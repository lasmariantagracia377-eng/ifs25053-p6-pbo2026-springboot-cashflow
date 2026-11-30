package org.delcom.ifs25053springbootcashflow.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;

public class PageCard extends Div {
    public PageCard(Component... children) {
        addClassName("page-card");
        add(children);
    }
}