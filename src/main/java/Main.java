
import com.jme3.app.SimpleApplication;
import com.redechoes.menu.view.Menu;
import com.simsilica.lemur.GuiGlobals;

public class Main extends SimpleApplication {

    public static void main(String[] args) {
        Main app = new Main();
        app.start();
    }

    @Override
    public void simpleInitApp() {
        GuiGlobals.initialize(this);

        Menu menu = new Menu(guiNode, this::stop);
        menu.setPosition(100, cam.getHeight() - 100);
        menu.showMenu();
    }
}
