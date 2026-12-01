package veterinaria.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Ventana principal: menu lateral a la izquierda y un panel por seccion en el
 * centro (solo uno visible a la vez, como en SistemaConsultas).
 */
public class MainView {

    /** Numero de la seccion Citas. */
    public static final int CITAS = 0;
    /** Numero de la seccion Estadisticas. */
    public static final int ESTADISTICAS = 1;
    /** Numero de la seccion Mascotas. */
    public static final int MASCOTAS = 2;
    /** Numero de la seccion Duenos. */
    public static final int DUENIOS = 3;
    /** Numero de la seccion Veterinarios. */
    public static final int VETERINARIOS = 4;

    /** Titulo de cada seccion, en el mismo orden que las constantes. */
    private static final String[] TITULOS = {
            "Citas", "Estadísticas", "Mascotas", "Dueños", "Veterinarios"};
    /** Subtitulo de cada seccion, en el mismo orden que las constantes. */
    private static final String[] SUBTITULOS = {
            "Agenda citas y cambia su estado desde la tabla",
            "Cuántas citas hubo, por mes o por semana",
            "Mascotas registradas y sus datos",
            "Dueños de las mascotas",
            "Doctores de la red y lo que atienden"};

    /** Nodo raiz de la vista. */
    private final BorderPane root = new BorderPane();
    /** Contenedor de los paneles de cada seccion. */
    private final StackPane contenido = new StackPane();
    /** Etiqueta titulo. */
    private final Label lblTitulo = new Label();
    /** Etiqueta subtitulo. */
    private final Label lblSubtitulo = new Label();
    /** Etiqueta estado. */
    private final Label lblEstado = new Label("Listo");

    /** Boton del menu de cada seccion. */
    private final List<Button> botonesMenu = new ArrayList<>();
    /** Panel de cada seccion (solo uno visible). */
    private final List<Node> paneles = new ArrayList<>();
    /** Boton cerrar sesion. */
    private final Button btnCerrarSesion = new Button("Cerrar sesión");

    /** Dueno view. */
    private final DuenioView duenioView = new DuenioView();
    /** Mascota view. */
    private final MascotaView mascotaView = new MascotaView();
    /** Veterinario view. */
    private final VeterinarioView veterinarioView = new VeterinarioView();
    /** Cita view. */
    private final CitaView citaView = new CitaView();
    /** Estadisticas view. */
    private final EstadisticasView estadisticasView = new EstadisticasView();

    /**
     * Construye la ventana principal. El orden de los paneles debe coincidir con
     * las constantes CITAS, ESTADISTICAS, MASCOTAS, DUENIOS y VETERINARIOS.
     *
     * @param nombreVeterinario nombre del veterinario con sesion iniciada
     */
    public MainView(String nombreVeterinario) {
        paneles.add(citaView.getRoot());
        paneles.add(estadisticasView.getRoot());
        paneles.add(mascotaView.getRoot());
        paneles.add(duenioView.getRoot());
        paneles.add(veterinarioView.getRoot());
        contenido.getChildren().addAll(paneles);

        root.setLeft(crearMenu(nombreVeterinario));
        root.setCenter(crearCentro());

        lblEstado.setMaxWidth(Double.MAX_VALUE);
        lblEstado.getStyleClass().add("barra-estado");
        root.setBottom(lblEstado);
        root.getStyleClass().add("raiz");

        mostrarSeccion(CITAS);
    }

    /**
     * Crea el menu lateral con el nombre del doctor y los botones de cada seccion.
     *
     * @param nombreVeterinario nombre del veterinario con sesion iniciada
     * @return el menu lateral
     */
    private VBox crearMenu(String nombreVeterinario) {
        Label marca = new Label("Veterinaria");
        marca.getStyleClass().add("menu-marca");

        Label lblDoctor = new Label(nombreVeterinario);
        lblDoctor.getStyleClass().add("menu-doctor");
        lblDoctor.setWrapText(true);
        Label lblRol = new Label("Sesión iniciada");
        lblRol.getStyleClass().add("menu-rol");
        VBox usuario = new VBox(2, lblRol, lblDoctor);
        usuario.getStyleClass().add("menu-usuario");

        VBox menu = new VBox(4, marca, usuario);

        menu.getChildren().add(grupo("ATENCIÓN"));
        menu.getChildren().add(botonMenu(CITAS));
        menu.getChildren().add(botonMenu(ESTADISTICAS));
        menu.getChildren().add(grupo("REGISTROS"));
        menu.getChildren().add(botonMenu(MASCOTAS));
        menu.getChildren().add(botonMenu(DUENIOS));
        menu.getChildren().add(botonMenu(VETERINARIOS));

        Region espacio = new Region();
        VBox.setVgrow(espacio, Priority.ALWAYS);
        btnCerrarSesion.setMaxWidth(Double.MAX_VALUE);
        btnCerrarSesion.getStyleClass().add("menu-salir");
        menu.getChildren().addAll(espacio, btnCerrarSesion);

        menu.setPadding(new Insets(18, 12, 18, 12));
        menu.setPrefWidth(220);
        menu.getStyleClass().add("menu-lateral");
        return menu;
    }

    /**
     * Crea un titulo de grupo del menu (ATENCION, REGISTROS).
     *
     * @param texto texto
     * @return la etiqueta del grupo
     */
    private Label grupo(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add("menu-grupo");
        return etiqueta;
    }

    /**
     * Crea el boton de una seccion y lo guarda en la lista en la posicion de esa seccion.
     *
     * @param seccion numero de seccion (constantes CITAS, ESTADISTICAS...)
     * @return el boton creado
     */
    private Button botonMenu(int seccion) {
        Button boton = new Button(TITULOS[seccion]);
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setAlignment(Pos.CENTER_LEFT);
        boton.getStyleClass().add("menu-boton");
        while (botonesMenu.size() <= seccion) {
            botonesMenu.add(null);
        }
        botonesMenu.set(seccion, boton);
        return boton;
    }

    /**
     * Crea el area central: encabezado con titulo y los paneles de las secciones.
     *
     * @return el area central
     */
    private VBox crearCentro() {
        lblTitulo.getStyleClass().add("encabezado-titulo");
        lblSubtitulo.getStyleClass().add("encabezado-subtitulo");
        VBox encabezado = new VBox(2, lblTitulo, lblSubtitulo);
        encabezado.setPadding(new Insets(16, 20, 4, 20));

        VBox.setVgrow(contenido, Priority.ALWAYS);
        VBox centro = new VBox(encabezado, contenido);
        centro.getStyleClass().add("area-contenido");
        return centro;
    }

    /**
     * Muestra solo el panel de la seccion indicada y marca su boton.
     *
     * @param seccion numero de seccion (constantes CITAS, ESTADISTICAS...)
     */
    public void mostrarSeccion(int seccion) {
        for (int i = 0; i < paneles.size(); i++) {
            boolean activo = i == seccion;
            paneles.get(i).setVisible(activo);
            paneles.get(i).setManaged(activo);
            Button boton = botonesMenu.get(i);
            boton.getStyleClass().remove("menu-boton-activo");
            if (activo) {
                boton.getStyleClass().add("menu-boton-activo");
            }
        }
        lblTitulo.setText(TITULOS[seccion]);
        lblSubtitulo.setText(SUBTITULOS[seccion]);
    }

    /**
     * Asigna estado.
     *
     * @param texto texto
     */
    public void setEstado(String texto) {
        lblEstado.setText(texto);
    }

    /**
     * Devuelve el nodo raiz de la vista.
     *
     * @return el nodo raiz
     */
    public BorderPane getRoot() { return root; }

    /**
     * Devuelve la lista de botones menu que usan los combos.
     *
     * @return lista de botones menu
     */
    public List<Button> getBotonesMenu() { return botonesMenu; }

    /**
     * Devuelve el boton cerrar sesion.
     *
     * @return el boton cerrar sesion
     */
    public Button getBtnCerrarSesion() { return btnCerrarSesion; }

    /**
     * Devuelve la lista de dueno view que usan los combos.
     *
     * @return lista de dueno view
     */
    public DuenioView getDuenioView() { return duenioView; }

    /**
     * Devuelve la lista de mascota view que usan los combos.
     *
     * @return lista de mascota view
     */
    public MascotaView getMascotaView() { return mascotaView; }

    /**
     * Devuelve la lista de veterinario view que usan los combos.
     *
     * @return lista de veterinario view
     */
    public VeterinarioView getVeterinarioView() { return veterinarioView; }

    /**
     * Devuelve la lista de cita view que usan los combos.
     *
     * @return lista de cita view
     */
    public CitaView getCitaView() { return citaView; }

    /**
     * Devuelve la lista de estadisticas view que usan los combos.
     *
     * @return lista de estadisticas view
     */
    public EstadisticasView getEstadisticasView() { return estadisticasView; }
}
