package org.delcom.ifs25053springbootcashflow.framework.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

public class StatCard extends Div {
    public StatCard(String title, Span value, String valueClass) {
        addClassName("stat-card");
        Span label = new Span(title);
        label.addClassName("stat-title");
        value.addClassName("stat-value");
        if (valueClass != null) value.addClassName(valueClass);
        add(label, value);
    }
}