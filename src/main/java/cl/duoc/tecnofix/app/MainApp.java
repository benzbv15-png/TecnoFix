package cl.duoc.tecnofix.app;

import cl.duoc.tecnofix.controller.PrincipalController;
import cl.duoc.tecnofix.dao.ClienteDAO;
import cl.duoc.tecnofix.dao.ClienteDAOMySQL;
import cl.duoc.tecnofix.dao.DispositivoDAO;
import cl.duoc.tecnofix.dao.DispositivoDAOMySQL;
import cl.duoc.tecnofix.repository.DispositivoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase de inicio de la aplicación JavaFX TecnoFix (EA2 - IE 2.1.1).
 * Inyecta las implementaciones DAO concretas en el Repository y carga la vista principal.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        DispositivoDAO dispositivoDAO = new DispositivoDAOMySQL();
        ClienteDAO clienteDAO = new ClienteDAOMySQL();
        DispositivoRepository repository = new DispositivoRepository(dispositivoDAO, clienteDAO);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/tecnofix/view/principal.fxml"));
        Parent root = loader.load();

        PrincipalController controller = loader.getController();
        controller.setRepository(repository);

        Scene scene = new Scene(root, 1040, 660);
        scene.getStylesheets().add(
                getClass().getResource("/cl/duoc/tecnofix/css/estilos.css").toExternalForm());

        primaryStage.setTitle("TecnoFix - Gestión de Servicio Técnico");
        primaryStage.setMinWidth(920);
        primaryStage.setMinHeight(580);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
