package com.lacompetencia.trackbit.ui.nav;

import com.lacompetencia.trackbit.Config;
import com.lacompetencia.trackbit.security.Session;
import com.lacompetencia.trackbit.ui.controller.ScreenFactory;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.IOException;

/** Navegación entre las escenas de la aplicación. */
public final class Navigator {
    private static Stage stage;
    private static Screen current=Screen.ACCESO;
    private Navigator(){}

    public static void install(Stage primary){stage=primary;stage.setTitle("Aula TIC · LaCompetencia");stage.setWidth(1440);stage.setHeight(900);stage.setMinWidth(1200);stage.setMinHeight(760);}

    public static void go(Screen screen){
        if(screen!=Screen.ACCESO&&!Session.isAuthenticated())screen=Screen.ACCESO;
        current=screen;
        try{
            Scene scene;
            if(screen==Screen.ACCESO){
                Parent root=FXMLLoader.load(Navigator.class.getResource("/com/lacompetencia/trackbit/view/acceso.fxml"));
                scene=new Scene(root,1440,900);
            }else{
                scene=new Scene(mainShell(screen),1440,900);
            }
            scene.getStylesheets().add(Navigator.class.getResource("/com/lacompetencia/trackbit/css/trackbit.css").toExternalForm());
            stage.setScene(scene);stage.show();
        }catch(IOException ex){throw new IllegalStateException("No se ha podido cargar la pantalla",ex);}
    }

    private static Parent mainShell(Screen screen){
        BorderPane root=new BorderPane();root.getStyleClass().add("app-shell");
        VBox sidebar=new VBox(6);sidebar.setPrefWidth(244);sidebar.getStyleClass().add("sidebar");sidebar.setPadding(new Insets(24,16,24,16));
        Label logo=new Label("Aula TIC");logo.getStyleClass().add("sidebar-logo");
        Label sub=new Label("GESTIÓN DE INVENTARIO");sub.getStyleClass().add("sidebar-subtitle");
        VBox center=new VBox(2);center.getStyleClass().add("center-card");center.setPadding(new Insets(12));
        Label centerTitle=new Label(Config.CENTRO);centerTitle.getStyleClass().add("center-name");
        center.getChildren().addAll(centerTitle,new Label(Config.CURSO));
        Label area=new Label("ÁREA DE GESTIÓN");area.getStyleClass().add("sidebar-section");
        sidebar.getChildren().addAll(logo,sub,center,area);
        addNav(sidebar,"Inventario",Screen.INVENTARIO,screen);
        addNav(sidebar,"Usuarios",Screen.USUARIOS,screen);
        addNav(sidebar,"Préstamos",Screen.PRESTAMOS,screen);
        addNav(sidebar,"Incidencias",Screen.INCIDENCIAS,screen);
        addNav(sidebar,"Informes",Screen.INFORMES,screen);
        Region spacer=new Region();VBox.setVgrow(spacer,Priority.ALWAYS);
        Label cuenta=new Label(Session.get()==null?"":Session.get().nombre()+"\nCoordinación TIC");cuenta.getStyleClass().add("account");
        Button logout=new Button("Cerrar sesión");logout.getStyleClass().add("nav-item");logout.setOnAction(e->{Session.clear();go(Screen.ACCESO);});
        sidebar.getChildren().addAll(spacer,cuenta,logout);
        root.setLeft(sidebar);
        VBox work=new VBox();work.getStyleClass().add("work-area");
        HBox top=new HBox();top.setPrefHeight(68);top.getStyleClass().add("topbar");top.setPadding(new Insets(0,36,0,36));
        Button breadcrumb=new Button("Gestión TIC");breadcrumb.getStyleClass().add("breadcrumb");breadcrumb.setOnAction(e->go(Screen.INVENTARIO));
        Label sep=new Label(" › "+nombre(screen));sep.getStyleClass().add("breadcrumb");
        Region r=new Region();HBox.setHgrow(r,Priority.ALWAYS);Label centerName=new Label("●  "+Config.CENTRO);centerName.getStyleClass().add("top-center");
        top.getChildren().addAll(breadcrumb,sep,r,centerName);work.getChildren().add(top);
        work.getChildren().add(ScreenFactory.create(screen));root.setCenter(work);
        return root;
    }

    private static void addNav(VBox sidebar,String text,Screen target,Screen active){
        Button b=new Button(text);b.getStyleClass().add("nav-item");if(target==active)b.getStyleClass().add("active");b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(e->go(target));sidebar.getChildren().add(b);
    }
    private static String nombre(Screen s){return switch(s){case INVENTARIO->"Inventario";case USUARIOS->"Usuarios";case PRESTAMOS->"Préstamos";case INCIDENCIAS->"Incidencias";case INFORMES->"Informes";default->"Acceso";};}
}
