package org.delcom.ifs25053springbootcashflow.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;

public class AppDialog extends Dialog {
    private final VerticalLayout content = new VerticalLayout();
    private final ProgressBar progress = new ProgressBar();

    public AppDialog(String title) {
        setClassName("cf-dialog");
        setHeaderTitle(title);
        setWidth("480px");
        setMaxWidth("95vw");
        setCloseOnOutsideClick(false);
        content.setPadding(false);
        progress.setIndeterminate(true);
        progress.setVisible(false);
        content.add(progress);
        add(content);
    }

    public void addContent(Component... components) {
        content.remove(progress);
        content.add(components);
        content.add(progress);
    }

    public void addActions(Component... buttons) { getFooter().add(buttons); }

    public ProgressBar progress() { return progress; }
}