package presenter;

import java.util.List;
import domain.SimSale;
import application.SimShopModel;
import view.SimShopListener;
import view.SimShopView;

public final class SimShopPresenter implements SimShopListener {
    private final SimShopView view;
    private final SimShopModel shop;
    private List<SimSale> visible = List.of();

    public SimShopPresenter(SimShopView view, SimShopModel shop) {
        this.view = view;
        this.shop = shop;
    }

    @Override
    public void onAdd() {
        String[] values = view.formValues();
        String error = shop.tryAdd(values[0], values[1], values[2], values[3],
                values[4], values[5], view.formTariff());
        if (error == null) {
            view.clearError();
            onFilterChanged();
        } else {
            view.showError(error);
        }
    }

    @Override
    public void onFilterChanged() {
        visible = shop.filtered(view.filterTariff(), view.filterName());
        view.showTable(visible);
        view.showStatus(visible.size(), shop.size(), shop.revenue(visible), shop.average(visible));
        view.showUnique(shop.uniqueClients(visible));
        view.showTop3(shop.top3(visible));
        onPeriodChanged();
        onStatTariffChanged();
    }

    @Override
    public void onPeriodChanged() {
        view.showPeriodCount(shop.countPeriod(visible, view.statPeriod()));
    }

    @Override
    public void onStatTariffChanged() {
        view.showTariffRevenue(shop.revenueByTariff(visible, view.statTariff()));
    }
}
