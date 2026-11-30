import { injectGlobalWebcomponentCss } from 'Frontend/generated/jar-resources/theme-util.js';

import '@vaadin/vertical-layout/src/vaadin-vertical-layout.js';
import '@vaadin/app-layout/src/vaadin-app-layout.js';
import '@vaadin/side-nav/src/vaadin-side-nav.js';
import '@vaadin/side-nav/src/vaadin-side-nav-item.js';
import '@vaadin/tooltip/src/vaadin-tooltip.js';
import '@vaadin/icons/vaadin-iconset.js';
import '@vaadin/icon/src/vaadin-icon.js';
import '@vaadin/avatar/src/vaadin-avatar.js';
import 'Frontend/generated/jar-resources/vaadin-menu-bar/menubarConnector.ts';
import 'Frontend/generated/jar-resources/vaadin-context-menu/contextMenuConnector.ts';
import '@vaadin/menu-bar/src/vaadin-menu-bar.js';
import '@vaadin/context-menu/src/vaadin-context-menu.js';
import 'Frontend/generated/jar-resources/flow-component-renderer.js';
import 'Frontend/generated/jar-resources/flow-component-directive.js';
import 'Frontend/generated/jar-resources/vaadin-context-menu/contextMenuTargetConnector.ts';
import 'Frontend/generated/jar-resources/disableOnClickFunctions.js';
import '@vaadin/horizontal-layout/src/vaadin-horizontal-layout.js';
import '@vaadin/app-layout/src/vaadin-drawer-toggle.js';
import '@vaadin/button/src/vaadin-button.js';
import '@vaadin/text-field/src/vaadin-text-field.js';
import '@vaadin/combo-box/src/vaadin-combo-box.js';
import 'Frontend/generated/jar-resources/vaadin-combo-box/comboBoxConnector.ts';
import '@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box.js';
import '@vaadin/grid/src/vaadin-grid.js';
import '@vaadin/grid/src/vaadin-grid-column.js';
import '@vaadin/grid/src/vaadin-grid-sorter.js';
import '@vaadin/checkbox/src/vaadin-checkbox.js';
import 'Frontend/generated/jar-resources/vaadin-grid/gridConnector.ts';
import 'Frontend/generated/jar-resources/vaadin-grid/vaadin-grid-flow-selection-column.ts';
import '@vaadin/grid/src/vaadin-grid-column-group.js';
import 'Frontend/generated/jar-resources/lit-renderer.ts';
import '@vaadin/dialog/src/vaadin-dialog.js';
import '@vaadin/progress-bar/src/vaadin-progress-bar.js';
import '@vaadin/notification/src/vaadin-notification.js';
import '@vaadin/upload/src/vaadin-upload.js';
import 'Frontend/generated/jar-resources/vaadin-upload/uploadManagerConnector.ts';
import '@vaadin/text-area/src/vaadin-text-area.js';
import '@vaadin/password-field/src/vaadin-password-field.js';
import '@vaadin/common-frontend/ConnectionIndicator.js';
import 'Frontend/generated/jar-resources/ReactRouterOutletElement.tsx';

const loadOnDemand = (key) => {
  const pending = [];
  if (key === 'f5b7c4b61439fdb93dfaafdfb23327efb4e9528165e0694a65f1aaba0c9be83c') {
    pending.push(import('./chunks/chunk-de4bf0dfa691aa8a874bcf765dcf9f303b405fd877a16cabf857beaceb330f2b.js'));
  }
  if (key === '612069be76f6d06a52a8d167f706c31ee3f30fdb6280b4bc712e24f240825255') {
    pending.push(import('./chunks/chunk-de4bf0dfa691aa8a874bcf765dcf9f303b405fd877a16cabf857beaceb330f2b.js'));
  }
  if (key === 'da327217bb1599898b8bef45595fa6d72ca7dd308372b995595d377ae383e9f2') {
    pending.push(import('./chunks/chunk-de4bf0dfa691aa8a874bcf765dcf9f303b405fd877a16cabf857beaceb330f2b.js'));
  }
  if (key === 'fc3520557b18b04eebc785013d5a23580f2e4e79f724f08f11226fc6eea05381') {
    pending.push(import('./chunks/chunk-de4bf0dfa691aa8a874bcf765dcf9f303b405fd877a16cabf857beaceb330f2b.js'));
  }
  return Promise.all(pending);
}
window.Vaadin = window.Vaadin || {};
window.Vaadin.Flow = window.Vaadin.Flow || {};
window.Vaadin.Flow.loadOnDemand = loadOnDemand;
window.Vaadin.Flow.resetFocus = () => {
 let ae=document.activeElement;
 while(ae&&ae.shadowRoot) ae = ae.shadowRoot.activeElement;
 return !ae || ae.blur() || ae.focus() || true;
}