package com.company.assetdemo.view.site;

import com.company.assetdemo.entity.Site;
import com.company.assetdemo.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.*;

@Route(value = "sites", layout = MainView.class)
@ViewController(id = "Site.list")
@ViewDescriptor(path = "site-list-view.xml")
@LookupComponent("sitesDataGrid")
@DialogMode(width = "64em")
public class SiteListView extends StandardListView<Site> {
}
