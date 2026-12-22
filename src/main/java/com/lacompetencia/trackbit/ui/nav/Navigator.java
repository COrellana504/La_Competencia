package com.lacompetencia.trackbit.ui.nav;

import com.lacompetencia.trackbit.security.Session;
import com.lacompetencia.trackbit.ui.controller.MainShellController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/** Navegación entre las pantallas de la aplicación. */
public final class Navigator {
    private static Stage stage;
    private static MainShellController mainShellController;
    private Navigator(){}

    public static void install(Stage primary){stage=primary;stage.setTitle("Aula TIC · LaCompetencia");stage.setWidth(1440);stage.setHeight(900);stage.setMinWidth(1200);stage.setMinHeight(760);}

    public static void go(Screen screen){
        if(screen!=Screen.ACCESO&&!Session.isAuthenticated())screen=Screen.ACCESO;
        try{
            if(screen==Screen.ACCESO){
                Parent root=FXMLLoader.load(Navigator.class.getResource("/com/lacompetencia/trackbit/view/acceso.fxml"));
                Scene scene=new Scene(root,1440,900);
                scene.getStylesheets().add(Navigator.class.getResource("/com/lacompetencia/trackbit/css/trackbit.css").toExternalForm());
                mainShellController=null;
                stage.setScene(scene);
            }else{
                if(mainShellController==null){
                    FXMLLoader loader=new FXMLLoader(Navigator.class.getResource("/com/lacompetencia/trackbit/view/main-shell.fxml"));
                    Parent root=loader.load();
                    mainShellController=loader.getController();
                    Scene scene=new Scene(root,1440,900);
                    scene.getStylesheets().add(Navigator.class.getResource("/com/lacompetencia/trackbit/css/trackbit.css").toExternalForm());
                    stage.setScene(scene);
                }
                mainShellController.showScreen(screen);
            }
            stage.show();
        }catch(IOException ex){throw new IllegalStateException("No se ha podido cargar la pantalla",ex);}
    }
}
