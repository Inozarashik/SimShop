import javax.swing.SwingUtilities;
import application.SimShopModel;
import presenter.SimShopPresenter;
import view.SimShopWindow;

public class Main {
    static {
        System.setProperty("awt.useSystemAAFontSettings", "on");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::open);
    }

    public static SimShopWindow open() {
        SimShopModel shop = new SimShopModel();
        SimShopWindow window = new SimShopWindow(shop.tariffs(), shop::idOf);
        SimShopPresenter presenter = new SimShopPresenter(window, shop);
        window.connect(presenter);
        presenter.onFilterChanged();
        window.setVisible(true);
        return window;
    }
}
