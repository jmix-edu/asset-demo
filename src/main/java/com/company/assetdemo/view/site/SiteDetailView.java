package com.company.assetdemo.view.site;

import com.company.assetdemo.entity.Site;
import com.company.assetdemo.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.*;

@Route(value = "sites/:id", layout = MainView.class)
@ViewController(id = "Site.detail")
@ViewDescriptor(path = "site-detail-view.xml")
@EditedEntityContainer("siteDc")
public class SiteDetailView extends StandardDetailView<Site> {
}
