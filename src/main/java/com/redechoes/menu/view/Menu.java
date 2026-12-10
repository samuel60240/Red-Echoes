package com.redechoes.menu.view;

import com.jme3.app.SimpleApplication;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import com.jme3.system.AppSettings;
import com.redechoes.menu.controller.MenuFacade;
import com.simsilica.lemur.Axis;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.GuiGlobals;
import com.simsilica.lemur.HAlignment;
import com.simsilica.lemur.Insets3f;
import com.simsilica.lemur.Label;
import com.simsilica.lemur.VAlignment;
import com.simsilica.lemur.component.QuadBackgroundComponent;
import com.simsilica.lemur.component.TbtQuadBackgroundComponent;
import com.simsilica.lemur.event.PopupState;
import com.simsilica.lemur.component.SpringGridLayout;
import com.simsilica.lemur.style.BaseStyles;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;

/**
 * Interfaccia del menu principale (jMonkeyEngine + Lemur).
 *
 * Espone solo i metodi di docs/uml/menu/architetture.puml: ogni bottone delega
 * alla {@link MenuFacade}. Il motore grafico è nascosto nella classe interna
 * {@link Engine}.
 */
public class Menu {

    private final MenuFacade facade;
    private final Engine engine;

    public Menu() {
        this.engine = new Engine();
        this.facade = new MenuFacade(this);
    }

    /** Configura la finestra e avvia l'applicazione. */
    public void showMenu() {
        // Su Wayland GLFW non disegna la barra del titolo (riduci/ingrandisci/chiudi):
        // su Linux si usa X11 (XWayland), dove la barra la disegna il sistema.
        if (System.getProperty("os.name").toLowerCase().contains("linux")) {
            GLFW.glfwInitHint(GLFW.GLFW_PLATFORM, GLFW.GLFW_PLATFORM_X11);
        }

        AppSettings settings = new AppSettings(true);
        settings.setTitle("Red Echoes");
        settings.setResolution(1280, 720);
        settings.setResizable(true);
        engine.setSettings(settings);
        engine.setShowSettings(false);
        engine.start();
    }

    /**
     * Apre un popup che avvisa che la funzione non è ancora implementata.
     * Usato dai comandi del menu.
     */
    public void showWorkInProgress(String feature) {
        engine.showWorkInProgress(feature);
    }

    /**
     * Apre un popup con una domanda e i bottoni Sì / No.
     * La risposta (true = Sì, false = No) viene passata a {@code onAnswer}.
     */
    public void askConfirmation(String question, Consumer<Boolean> onAnswer) {
        engine.askConfirmation(question, onAnswer);
    }

    /** Chiude la finestra del menu e termina il gioco. */
    public void close() {
        engine.stop();
    }

    /**
     * Motore jMonkeyEngine del menu.
     *
     * Sullo sfondo c'è una vista dall'alto della mappa, con la telecamera che ruota
     * lentamente. Per ora la mappa è un segnaposto generato da codice; la mappa reale,
     * esportata da Blender in glTF o .j3o, andrà messa in src/main/resources.
     *
     * Il menu e i popup sono disegnati per una finestra alta {@link #REFERENCE_HEIGHT}
     * pixel e vengono scalati in proporzione all'altezza reale della finestra.
     */
    private class Engine extends SimpleApplication {

        /** Centro della mappa attorno a cui ruota la telecamera. */
        private static final Vector3f MAP_CENTER = Vector3f.ZERO;
        private static final float CAMERA_RADIUS = 40f;
        private static final float CAMERA_HEIGHT = 35f;
        /** Velocità di rotazione in radianti al secondo. */
        private static final float CAMERA_SPEED = 0.05f;

        /** Altezza della finestra per cui sono pensate le dimensioni qui sotto. */
        private static final float REFERENCE_HEIGHT = 720f;

        // Aspetto del menu: pannello scuro e opaco per staccarsi dalla mappa chiara
        private static final ColorRGBA PANEL_COLOR = new ColorRGBA(0.04f, 0.04f, 0.06f, 0.9f);
        private static final ColorRGBA BUTTON_COLOR = new ColorRGBA(0.45f, 0.06f, 0.06f, 1f);
        private static final ColorRGBA TITLE_COLOR = new ColorRGBA(0.95f, 0.2f, 0.15f, 1f);
        private static final ColorRGBA MESSAGE_COLOR = new ColorRGBA(1f, 0.85f, 0.3f, 1f);
        private static final ColorRGBA POPUP_DIM_COLOR = new ColorRGBA(0f, 0f, 0f, 0.5f);
        private static final float TITLE_FONT_SIZE = 68f;
        private static final float BUTTON_FONT_SIZE = 36f;
        private static final float POPUP_TITLE_FONT_SIZE = 40f;
        private static final float POPUP_MESSAGE_FONT_SIZE = 32f;
        private static final Vector3f BUTTON_SIZE = new Vector3f(440f, 75f, 0f);
        private static final Vector3f POPUP_BUTTON_SIZE = new Vector3f(200f, 60f, 0f);

        private float cameraAngle = 0f;
        private Container menuPanel;
        private Container popup;

        /** Riscala e ricentra menu e popup quando la finestra cambia dimensione. */
        @Override
        public void reshape(int width, int height) {
            super.reshape(width, height);
            layoutGui(width, height);
        }

        @Override
        public void simpleInitApp() {
            flyCam.setEnabled(false);
            setDisplayFps(false);
            setDisplayStatView(false);
            viewPort.setBackgroundColor(new ColorRGBA(0.55f, 0.7f, 0.85f, 1f));

            rootNode.attachChild(createPlaceholderMap());
            addLights();
            updateCamera();

            initLemur();
            menuPanel = createMenuPanel();
            guiNode.attachChild(menuPanel);
            layoutGui(cam.getWidth(), cam.getHeight());
        }

        @Override
        public void simpleUpdate(float tpf) {
            cameraAngle = (cameraAngle + CAMERA_SPEED * tpf) % FastMath.TWO_PI;
            updateCamera();
        }

        private void showWorkInProgress(String feature) {
            System.out.println("[Menu] " + feature + ": lavori in corso");
            closePopup();
            popup = createWorkInProgressPopup(feature);
            getPopupState().showModalPopup(popup, POPUP_DIM_COLOR);
            layoutGui(cam.getWidth(), cam.getHeight());
        }

        private void askConfirmation(String question, Consumer<Boolean> onAnswer) {
            closePopup();
            popup = createConfirmationPopup(question, onAnswer);
            getPopupState().showModalPopup(popup, POPUP_DIM_COLOR);
            layoutGui(cam.getWidth(), cam.getHeight());
        }

        // ------------------------------------------------------------ Mappa

        /** Terreno segnaposto con qualche blocco, per rendere visibile la rotazione. */
        private Node createPlaceholderMap() {
            Node map = new Node("PlaceholderMap");

            Geometry ground = new Geometry("Ground", new Box(30f, 0.1f, 30f));
            ground.setMaterial(coloredMaterial(new ColorRGBA(0.35f, 0.55f, 0.3f, 1f)));
            ground.setLocalTranslation(0f, -0.1f, 0f);
            map.attachChild(ground);

            ColorRGBA blockColor = new ColorRGBA(0.6f, 0.55f, 0.5f, 1f);
            float[][] blocks = {
                    // x, z, larghezza, altezza, profondità
                    {-12f, -8f, 3f, 2f, 3f},
                    {10f, -14f, 4f, 3f, 2f},
                    {6f, 9f, 2f, 1.5f, 5f},
                    {-15f, 13f, 5f, 1f, 2f},
                    {0f, 0f, 1.5f, 4f, 1.5f},
            };
            for (int i = 0; i < blocks.length; i++) {
                float[] b = blocks[i];
                Geometry block = new Geometry("Block" + i, new Box(b[2], b[3], b[4]));
                block.setMaterial(coloredMaterial(blockColor));
                block.setLocalTranslation(b[0], b[3], b[1]);
                map.attachChild(block);
            }
            return map;
        }

        private Material coloredMaterial(ColorRGBA color) {
            Material mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
            mat.setBoolean("UseMaterialColors", true);
            mat.setColor("Diffuse", color);
            mat.setColor("Ambient", color);
            return mat;
        }

        private void addLights() {
            DirectionalLight sun = new DirectionalLight();
            sun.setDirection(new Vector3f(-0.5f, -1f, -0.3f).normalizeLocal());
            sun.setColor(ColorRGBA.White.mult(0.8f));
            rootNode.addLight(sun);

            AmbientLight ambient = new AmbientLight();
            ambient.setColor(ColorRGBA.White.mult(0.4f));
            rootNode.addLight(ambient);
        }

        /** Posiziona la telecamera in alto e inclinata, sull'orbita attorno al centro. */
        private void updateCamera() {
            float x = MAP_CENTER.x + CAMERA_RADIUS * FastMath.cos(cameraAngle);
            float z = MAP_CENTER.z + CAMERA_RADIUS * FastMath.sin(cameraAngle);
            cam.setLocation(new Vector3f(x, MAP_CENTER.y + CAMERA_HEIGHT, z));
            cam.lookAt(MAP_CENTER, Vector3f.UNIT_Y);
        }

        // ------------------------------------------------------------ Lemur

        private void initLemur() {
            GuiGlobals.initialize(this);
            try {
                BaseStyles.loadGlassStyle();
                GuiGlobals.getInstance().getStyles().setDefaultStyle("glass");
            } catch (Throwable e) {
                System.out.println("[Menu] Stile glass non disponibile, uso lo stile base: " + e.getMessage());
            }
        }

        private PopupState getPopupState() {
            PopupState state = stateManager.getState(PopupState.class);
            if (state == null) {
                state = new PopupState();
                stateManager.attach(state);
            }
            return state;
        }

        private Container createMenuPanel() {
            Container panel = createDarkPanel();

            Label title = panel.addChild(new Label("Red Echoes"));
            title.setFontSize(TITLE_FONT_SIZE);
            title.setColor(TITLE_COLOR);
            title.setTextHAlignment(HAlignment.Center);
            title.setInsets(new Insets3f(0f, 0f, 20f, 0f));

            addMenuButton(panel, "Nuova partita", facade::NewGameButton);
            addMenuButton(panel, "Carica partita", facade::LoadGameButton);
            addMenuButton(panel, "Continua partita", facade::ContinueGameButton);
            addMenuButton(panel, "Opzioni", facade::OptionButton);
            addMenuButton(panel, "Esci", facade::ExitButton);
            return panel;
        }

        /** Finestrella "lavori in corso" con il nome della funzione e un bottone OK. */
        private Container createWorkInProgressPopup(String feature) {
            Container box = createDarkPanel();

            Label title = box.addChild(new Label(feature));
            title.setFontSize(POPUP_TITLE_FONT_SIZE);
            title.setColor(TITLE_COLOR);
            title.setTextHAlignment(HAlignment.Center);

            Label message = box.addChild(new Label("Lavori in corso"));
            message.setFontSize(POPUP_MESSAGE_FONT_SIZE);
            message.setColor(MESSAGE_COLOR);
            message.setTextHAlignment(HAlignment.Center);
            message.setInsets(new Insets3f(20f, 0f, 25f, 0f));

            Button ok = box.addChild(new Button("OK"));
            styleButton(ok, POPUP_BUTTON_SIZE);
            ok.setInsets(new Insets3f(0f, 60f, 0f, 60f));
            ok.addClickCommands(source -> closePopup());
            return box;
        }

        /** Finestrella con una domanda e i bottoni Sì / No affiancati. */
        private Container createConfirmationPopup(String question, Consumer<Boolean> onAnswer) {
            Container box = createDarkPanel();

            Label message = box.addChild(new Label(question));
            message.setFontSize(POPUP_TITLE_FONT_SIZE);
            message.setColor(MESSAGE_COLOR);
            message.setTextHAlignment(HAlignment.Center);
            message.setInsets(new Insets3f(0f, 0f, 25f, 0f));

            Container row = box.addChild(new Container(new SpringGridLayout(Axis.X, Axis.Y)));
            row.setBackground(null);

            Button yes = row.addChild(new Button("Sì"));
            styleButton(yes, POPUP_BUTTON_SIZE);
            yes.setInsets(new Insets3f(0f, 15f, 0f, 15f));
            yes.addClickCommands(source -> {
                closePopup();
                onAnswer.accept(true);
            });

            Button no = row.addChild(new Button("No"));
            styleButton(no, POPUP_BUTTON_SIZE);
            no.setInsets(new Insets3f(0f, 15f, 0f, 15f));
            no.addClickCommands(source -> {
                closePopup();
                onAnswer.accept(false);
            });
            return box;
        }

        private void closePopup() {
            if (popup != null) {
                getPopupState().closePopup(popup);
                popup = null;
            }
        }

        private Container createDarkPanel() {
            Container panel = new Container();
            panel.setBackground(new QuadBackgroundComponent(PANEL_COLOR));
            panel.setInsets(new Insets3f(30f, 40f, 30f, 40f));
            return panel;
        }

        /** Aggiunge un bottone che al click esegue l'azione della facade. */
        private void addMenuButton(Container panel, String text, Runnable action) {
            Button button = panel.addChild(new Button(text));
            styleButton(button, BUTTON_SIZE);
            button.setInsets(new Insets3f(8f, 0f, 8f, 0f));
            button.addClickCommands(source -> action.run());
        }

        private void styleButton(Button button, Vector3f size) {
            button.setFontSize(BUTTON_FONT_SIZE);
            button.setColor(ColorRGBA.White);
            button.setPreferredSize(size.clone());
            button.setTextHAlignment(HAlignment.Center);
            button.setTextVAlignment(VAlignment.Center);
            if (button.getBackground() instanceof TbtQuadBackgroundComponent background) {
                background.setColor(BUTTON_COLOR);
            } else {
                button.setBackground(new QuadBackgroundComponent(BUTTON_COLOR));
            }
        }

        /** Scala menu e popup in proporzione all'altezza della finestra e li centra. */
        private void layoutGui(int width, int height) {
            float scale = height / REFERENCE_HEIGHT;
            if (menuPanel != null) {
                scaleAndCenter(menuPanel, scale, width, height);
            }
            if (popup != null) {
                scaleAndCenter(popup, scale, width, height);
            }
        }

        private void scaleAndCenter(Container panel, float scale, int width, int height) {
            panel.setLocalScale(scale);
            Vector3f size = panel.getPreferredSize().mult(scale);
            Vector3f position = panel.getLocalTranslation();
            panel.setLocalTranslation(
                    (width - size.x) / 2f,
                    (height + size.y) / 2f,
                    position.z);
        }
    }
}
