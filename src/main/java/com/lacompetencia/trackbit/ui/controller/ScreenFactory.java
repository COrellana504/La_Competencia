package com.lacompetencia.trackbit.ui.controller;

import com.lacompetencia.trackbit.Config;
import com.lacompetencia.trackbit.model.*;
import com.lacompetencia.trackbit.service.*;
import com.lacompetencia.trackbit.ui.component.MaterialSymbols;
import com.lacompetencia.trackbit.ui.nav.Navigator;
import com.lacompetencia.trackbit.ui.nav.Screen;
import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.List;

/** Construye las vistas principales de la aplicación. */
public final class ScreenFactory {
    private ScreenFactory(){}

    public static Node create(Screen screen){
        return switch(screen){
            case INVENTARIO->inventario();
            case USUARIOS->usuarios();
            case PRESTAMOS->prestamos();
            case INCIDENCIAS->incidencias();
            case INFORMES->informes();
            default->new Label("Acceso");
        };
    }

    private static Node inventario(){
        InventarioService service=new InventarioService();
        VBox page=page("GESTIÓN DEL CENTRO / 02","Inventario","Consulta y mantén el registro de los equipos informáticos del instituto.");
        Button nuevo=new Button("Nuevo equipo");nuevo.getStyleClass().add("btn-primary");MaterialSymbols.setGraphic(nuevo,"add_box","Crear equipo");nuevo.setOnAction(e->dialogEquipo(null,service,page));pageHeader(page,nuevo);
        var base=service.listar();
        HBox kpis=kpis(
                new Kpi("Equipos registrados",String.valueOf(base.size()),base.stream().map(Equipo::tipo).distinct().count()+" tipos"),
                new Kpi("Listos para usar",String.valueOf(base.stream().filter(e->e.estado().equals("Disponible")).count()),"Disponible"),
                new Kpi("Fuera del centro",String.valueOf(base.stream().filter(e->e.estado().equals("Prestado")).count()),"Prestado"),
                new Kpi("Requieren revisión",String.valueOf(base.stream().filter(e->e.estado().equals("Averiado")).count()),"Averiado"));
        page.getChildren().add(kpis);
        TextField buscar=new TextField();buscar.setPromptText("Buscar por código, equipo o ubicación");buscar.getStyleClass().add("search");
        String[] tipoSeleccionado={"Todos"};String[] estadoSeleccionado={"Todos"};
        VBox filters=new VBox(8);filters.getStyleClass().add("filter-panel");
        HBox tipoRow=new HBox(8);tipoRow.getStyleClass().add("filter-row");
        Label tipoLabel=new Label("Tipo");tipoLabel.getStyleClass().add("filter-row-label");tipoRow.getChildren().add(tipoLabel);
        HBox estadoRow=new HBox(8);estadoRow.getStyleClass().add("filter-row");
        Label estadoLabel=new Label("Estado");estadoLabel.getStyleClass().add("filter-row-label");estadoRow.getChildren().add(estadoLabel);
        filters.getChildren().addAll(searchField(buscar),tipoRow,estadoRow);
        page.getChildren().add(filters);
        TableView<Equipo> table=new TableView<>();table.getStyleClass().add("data-table");table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Equipo,String> codigo=codeColumn("Código",Equipo::codigo);TableColumn<Equipo,String> equipo=emphasizedColumn("Equipo",e->e.marca()+" "+e.modelo());
        TableColumn<Equipo,String> tp=column("Tipo",Equipo::tipo);TableColumn<Equipo,String> ub=column("Ubicación",Equipo::ubicacion);
        TableColumn<Equipo,String> est=statusColumn("Estado",Equipo::estado);TableColumn<Equipo,String> ficha=column("Ficha",e->"Ver ficha");
        table.getColumns().setAll(codigo,equipo,tp,ub,est,ficha);
        ObservableList<Equipo> data=FXCollections.observableArrayList(base);table.setItems(data);
        Runnable filter=()->{String q=buscar.getText().toLowerCase(Locale.ROOT);data.setAll(base.stream().filter(e->(tipoSeleccionado[0].equals("Todos")||e.tipo().equals(tipoSeleccionado[0]))
                &&(estadoSeleccionado[0].equals("Todos")||e.estado().equals(estadoSeleccionado[0]))
                &&(q.isBlank()||e.codigo().toLowerCase().contains(q)||e.marca().toLowerCase().contains(q)||e.modelo().toLowerCase().contains(q)||e.ubicacion().toLowerCase().contains(q))).toList());};
        addFilterButtons(tipoRow,tipoSeleccionado,new String[]{"Todos","PC","Portátil","Monitor","Impresora","Tablet","Armario de Carga","Pantalla Táctil"},filter,false);
        addFilterButtons(estadoRow,estadoSeleccionado,new String[]{"Todos","Disponible","Prestado","Averiado","De Baja"},filter,true);
        buscar.textProperty().addListener((o,a,b)->filter.run());
        table.setRowFactory(tv->{TableRow<Equipo> row=new TableRow<>();row.setOnMouseClicked(e->{if(e.getClickCount()==2&&!row.isEmpty())dialogEquipo(row.getItem(),service,page);});return row;});
        ficha.setCellFactory(c->new TableCell<>(){protected void updateItem(String s,boolean empty){super.updateItem(s,empty);if(empty)setGraphic(null);else{Button b=new Button();b.getStyleClass().add("icon-button");MaterialSymbols.setGraphic(b,"visibility","Ver ficha del equipo");b.setOnAction(e->dialogEquipo(getTableView().getItems().get(getIndex()),service,page));setGraphic(b);}}});
        page.getChildren().add(cardTable("Equipos registrados",base.size()+" equipos",table));
        return page;
    }

    private static void dialogEquipo(Equipo original,InventarioService service,Node owner){
        boolean nuevo=original==null;
        boolean baja=original!=null&&"De Baja".equals(original.estado());
        Dialog<Equipo> dialog=new Dialog<>();dialog.setTitle(nuevo?"Nuevo equipo":"Ficha de equipo");
        dialog.getDialogPane().getStylesheets().add(ScreenFactory.class.getResource("/com/lacompetencia/trackbit/css/trackbit.css").toExternalForm());
        ButtonType guardar=new ButtonType(nuevo?"Crear equipo":"Guardar cambios",ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(guardar,ButtonType.CANCEL);
        configureDialogButtons(dialog,guardar);
        GridPane form=new GridPane();form.setHgap(12);form.setVgap(8);form.setPadding(new Insets(20));
        TextField serie=new TextField(nuevo?"":original.numeroSerie());TextField marca=new TextField(nuevo?"":original.marca());TextField modelo=new TextField(nuevo?"":original.modelo());TextField ubicacion=new TextField(nuevo?"":original.ubicacion());
        ComboBox<String> tipo=new ComboBox<>(FXCollections.observableArrayList("PC","Portátil","Monitor","Impresora","Tablet","Armario de Carga","Pantalla Táctil"));
        ComboBox<String> estado=new ComboBox<>(FXCollections.observableArrayList("Disponible","Prestado","Averiado","De Baja"));
        colorizeStatusComboBox(estado);
        tipo.setValue(nuevo?"PC":original.tipo());estado.setValue(nuevo?"Disponible":original.estado());
        TextField cpu=new TextField(nuevo||original.procesador()==null?"":original.procesador());TextField ram=new TextField(nuevo||original.memoriaRam()==null?"":original.memoriaRam());TextField disco=new TextField(nuevo||original.almacenamiento()==null?"":original.almacenamiento());
        DatePicker fechaBaja=calendarPicker(new DatePicker(original!=null&&original.fechaBaja()!=null?LocalDate.parse(original.fechaBaja()) : null));
        addForm(form,0,"Número de serie",serie);addForm(form,1,"Marca",marca);addForm(form,2,"Modelo",modelo);addForm(form,3,"Ubicación",ubicacion);
        addForm(form,4,"Tipo",tipo);addForm(form,5,"Estado",estado);addForm(form,6,"Procesador",cpu);addForm(form,7,"Memoria RAM",ram);addForm(form,8,"Almacenamiento",disco);addForm(form,9,"Fecha de baja",fechaBaja);
        ScrollPane contenido=new ScrollPane(form);contenido.setFitToWidth(true);contenido.setPrefViewportHeight(480);
        dialog.getDialogPane().setContent(contenido);
        if(baja){form.getChildren().forEach(n->{if(n instanceof TextInputControl c)c.setDisable(true);if(n instanceof ComboBox<?> c)c.setDisable(true);if(n instanceof DatePicker c)c.setDisable(true);});}
        dialog.setResultConverter(bt->{if(bt!=guardar||baja)return null;String fb=fechaBaja.getValue()==null?null:fechaBaja.getValue().toString();return new Equipo(nuevo?0:original.id(),serie.getText(),tipo.getValue(),marca.getText(),modelo.getText(),ubicacion.getText(),estado.getValue(),nuevo?LocalDate.now().toString():original.fechaAlta(),fb,cpu.getText(),ram.getText(),disco.getText());});
        dialog.showAndWait().ifPresent(e->{try{service.guardar(e);Navigator.go(Screen.INVENTARIO);new Alert(Alert.AlertType.INFORMATION,"Equipo guardado").show();}catch(Exception ex){new Alert(Alert.AlertType.ERROR,ex.getMessage()).show();}});
    }

    private static Node usuarios(){
        UsuarioService service=new UsuarioService();VBox page=page("GESTIÓN DEL CENTRO / 03","Usuarios","Administra las fichas de profesores y alumnos autorizados a solicitar equipos.");
        Button nuevo=new Button("Nuevo usuario");nuevo.getStyleClass().add("btn-primary");MaterialSymbols.setGraphic(nuevo,"person_add","Crear usuario");nuevo.setOnAction(e->dialogUsuario(null,service));pageHeader(page,nuevo);
        List<Arrendatario> personas=service.listar();
        page.getChildren().add(kpis(new Kpi("Personas registradas",String.valueOf(personas.size()),"Curso actual"),
                new Kpi("Personal docente",String.valueOf(personas.stream().filter(p->p.perfil().equals("Profesor")).count()),"Profesor"),
                new Kpi("Estudiantes",String.valueOf(personas.stream().filter(p->p.perfil().equals("Alumno")).count()),"Alumno")));
        TextField buscar=new TextField();buscar.setPromptText("Buscar por nombre o correo");buscar.getStyleClass().add("search");
        String[] perfilSeleccionado={"Todos"};ToggleGroup grupoPestanas=new ToggleGroup();
        ToggleButton todos=new ToggleButton("Todos");ToggleButton profesores=new ToggleButton("Profesores");
        ToggleButton alumnos=new ToggleButton("Alumnos");
        for(ToggleButton pestaña:List.of(todos,profesores,alumnos)){
            pestaña.setToggleGroup(grupoPestanas);pestaña.getStyleClass().add("report-tab-button");
        }
        profesores.getStyleClass().add("profile-filter-teacher");
        alumnos.getStyleClass().add("profile-filter-student");
        todos.setSelected(true);
        HBox opcionesPerfil=new HBox(4,todos,profesores,alumnos);
        HBox buscarConIcono=searchField(buscar);
        HBox pestañas=new HBox(12,opcionesPerfil,buscarConIcono);pestañas.getStyleClass().add("report-tabs-bar");
        HBox.setHgrow(buscarConIcono,Priority.ALWAYS);buscarConIcono.setMaxWidth(Double.MAX_VALUE);page.getChildren().add(pestañas);
        TableView<Arrendatario> table=new TableView<>();table.getStyleClass().add("data-table");table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Arrendatario,String> nombre=emphasizedColumn("Nombre",Arrendatario::nombre);TableColumn<Arrendatario,String> correo=column("Correo institucional",Arrendatario::correo);
        TableColumn<Arrendatario,String> perfil=column("Perfil",Arrendatario::perfil);TableColumn<Arrendatario,String> detalle=column("Departamento / Grupo",Arrendatario::detalle);TableColumn<Arrendatario,String> accion=column("Acción",p->"→");
        perfil.setCellFactory(col->new TableCell<>(){
            @Override protected void updateItem(String valor,boolean empty){
                super.updateItem(valor,empty);setText(null);setGraphic(null);
                if(empty||valor==null)return;
                setGraphic(profileLabel(valor));
            }
        });
        table.getColumns().setAll(nombre,correo,perfil,detalle,accion);var data=FXCollections.observableArrayList(personas);table.setItems(data);
        accion.setCellFactory(c->new TableCell<>(){protected void updateItem(String s,boolean empty){super.updateItem(s,empty);if(empty)setGraphic(null);else{Button b=new Button();b.getStyleClass().add("icon-button");MaterialSymbols.setGraphic(b,"edit","Editar usuario");b.setOnAction(e->dialogUsuario(getTableView().getItems().get(getIndex()),service));setGraphic(b);}}});
        Runnable filtro=()->data.setAll(personas.stream().filter(p->(perfilSeleccionado[0].equals("Todos")||(perfilSeleccionado[0].equals("Profesores")&&p.perfil().equals("Profesor"))||(perfilSeleccionado[0].equals("Alumnos")&&p.perfil().equals("Alumno")))
                &&(buscar.getText().isBlank()||p.nombre().toLowerCase().contains(buscar.getText().toLowerCase())||p.correo().toLowerCase().contains(buscar.getText().toLowerCase()))).toList());
        buscar.textProperty().addListener((o,a,b)->filtro.run());
        todos.setOnAction(e->{perfilSeleccionado[0]="Todos";filtro.run();});
        profesores.setOnAction(e->{perfilSeleccionado[0]="Profesores";filtro.run();});
        alumnos.setOnAction(e->{perfilSeleccionado[0]="Alumnos";filtro.run();});
        page.getChildren().add(cardTable("Directorio de usuarios",personas.size()+" personas",table));return page;
    }

    private static void dialogUsuario(Arrendatario original,UsuarioService service){
        boolean nuevo=original==null;Dialog<Arrendatario> d=new Dialog<>();d.setTitle(nuevo?"Nuevo usuario":"Editar usuario");
        d.getDialogPane().getStylesheets().add(ScreenFactory.class.getResource("/com/lacompetencia/trackbit/css/trackbit.css").toExternalForm());
        ButtonType ok=new ButtonType(nuevo?"Crear usuario":"Guardar cambios",ButtonBar.ButtonData.OK_DONE);d.getDialogPane().getButtonTypes().addAll(ok,ButtonType.CANCEL);
        configureDialogButtons(d,ok);
        GridPane form=new GridPane();form.setHgap(12);form.setVgap(8);form.setPadding(new Insets(20));
        TextField nombre=new TextField(nuevo?"":original.nombre());TextField correo=new TextField(nuevo?"":original.correo());
        ComboBox<String> perfil=new ComboBox<>(FXCollections.observableArrayList("Profesor","Alumno"));perfil.setValue(nuevo?"Profesor":original.perfil());perfil.setDisable(!nuevo);
        ComboBox<String> departamento=new ComboBox<>(FXCollections.observableArrayList("Matemáticas","Tecnología","Lengua y Literatura","Inglés","Informática"));
        ComboBox<String> curso=new ComboBox<>(FXCollections.observableArrayList("1.º ESO","2.º ESO","3.º ESO","4.º ESO","1.º Bachillerato","2.º Bachillerato"));
        ComboBox<String> grupo=new ComboBox<>(FXCollections.observableArrayList("A","B","C"));
        if(!nuevo){
            if("Profesor".equals(original.perfil())){
                departamento.setValue(original.detalle());
            }else if(original.detalle()!=null){
                int separador=original.detalle().lastIndexOf(' ');
                if(separador>0){
                    curso.setValue(original.detalle().substring(0,separador));
                    grupo.setValue(original.detalle().substring(separador+1));
                }
            }
        }
        addForm(form,0,"Nombre y apellidos *",nombre);addForm(form,1,"Correo institucional *",correo);addForm(form,2,"Perfil *",perfil);
        addForm(form,3,"Departamento *",departamento);addForm(form,4,"Curso *",curso);addForm(form,5,"Grupo *",grupo);
        Runnable perfilUi=()->{boolean profesor=perfil.getValue().equals("Profesor");departamento.setDisable(!profesor);curso.setDisable(profesor);grupo.setDisable(profesor);};perfil.setOnAction(e->perfilUi.run());perfilUi.run();
        d.getDialogPane().setContent(form);d.setResultConverter(bt->{if(bt!=ok)return null;String detalle="Profesor".equals(perfil.getValue())?departamento.getValue():curso.getValue()+" "+grupo.getValue();return new Arrendatario(nuevo?0:original.id(),correo.getText(),nombre.getText(),perfil.getValue(),detalle);});
        d.showAndWait().ifPresent(p->{try{service.guardar(p,"Profesor".equals(p.perfil())?departamento.getValue():null,"Alumno".equals(p.perfil())&&curso.getValue()!=null&&grupo.getValue()!=null?curso.getValue()+" "+grupo.getValue():null,nuevo);Navigator.go(Screen.USUARIOS);new Alert(Alert.AlertType.INFORMATION,"Usuario guardado").show();}catch(Exception ex){new Alert(Alert.AlertType.ERROR,ex.getMessage()).show();}});
    }

    private static Node prestamos(){
        PrestamoService service=new PrestamoService();VBox page=page("GESTIÓN DEL CENTRO / 04","Préstamos","Registra entregas y devoluciones de portátiles y tablets del centro.");
        var activos=service.activos();long vencidos=activos.stream().filter(p->p.limite().compareTo(LocalDate.now().toString())<0&&p.devolucion()==null).count();
        page.getChildren().add(kpis(new Kpi("Préstamos activos",String.valueOf(activos.size()),"Activos"),new Kpi("Devoluciones hoy",String.valueOf(activos.stream().filter(p->p.limite().equals(LocalDate.now().toString())).count()),LocalDate.now().toString()),new Kpi("Fuera de plazo",String.valueOf(vencidos),"Vencido")));
        HBox zones=new HBox(24);zones.setPrefHeight(520);VBox left=new VBox(12);left.setPrefWidth(728);left.setMinWidth(0);left.setMaxWidth(Double.MAX_VALUE);
        VBox right=new VBox(12);right.setMinWidth(376);right.setPrefWidth(376);right.setMaxWidth(376);HBox.setHgrow(left,Priority.ALWAYS);
        TextField buscar=new TextField();buscar.setPromptText("Buscar por usuario o equipo");buscar.getStyleClass().addAll("search","loan-search");CheckBox solo=new CheckBox("Solo activos");solo.setSelected(true);solo.getStyleClass().add("loan-active-filter");solo.setAccessibleText("Filtrar solo préstamos activos");
        TableView<Prestamo> table=new TableView<>();table.getStyleClass().add("data-table");table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Prestamo,String> codigo=codeColumn("Código",Prestamo::codigo);
        TableColumn<Prestamo,String> usuario=column("Usuario",Prestamo::usuario);
        usuario.setCellFactory(c->new TableCell<>(){
            @Override protected void updateItem(String value,boolean empty){
                super.updateItem(value,empty);setText(null);setGraphic(null);getStyleClass().remove("loan-user-cell");
                if(!empty&&getTableRow().getItem()!=null){
                    Prestamo prestamo=getTableRow().getItem();
                    Label nombre=new Label(prestamo.usuario());nombre.getStyleClass().add("loan-primary-text");
                    Label rol=new Label(prestamo.perfil());rol.getStyleClass().add("loan-secondary-text");
                    VBox contenido=new VBox(2,nombre,rol);contenido.getStyleClass().add("loan-user-cell");setGraphic(contenido);
                }
            }
        });
        TableColumn<Prestamo,String> equipoCol=column("Equipo",Prestamo::equipo);
        equipoCol.setCellFactory(c->new TableCell<>(){
            @Override protected void updateItem(String value,boolean empty){
                super.updateItem(value,empty);setText(null);setGraphic(null);
                if(!empty&&getTableRow().getItem()!=null){
                    Prestamo prestamo=getTableRow().getItem();
                    Label codigoEquipo=new Label(prestamo.equipo());codigoEquipo.getStyleClass().add("loan-primary-text");
                    Label modelo=new Label(prestamo.modelo());modelo.getStyleClass().add("loan-team-name");
                    setGraphic(new VBox(2,codigoEquipo,modelo));
                }
            }
        });
        TableColumn<Prestamo,String> accion=column("Acción",p->"Devolver");
        table.getColumns().setAll(codigo,usuario,equipoCol,column("Salida",Prestamo::salida),column("Devolución",Prestamo::limite),accion);
        var data=FXCollections.observableArrayList(activos);table.setItems(data);        Runnable filtro=()->data.setAll(activos.stream().filter(p->buscar.getText().isBlank()||p.usuario().toLowerCase().contains(buscar.getText().toLowerCase())||p.equipo().toLowerCase().contains(buscar.getText().toLowerCase())).toList());buscar.textProperty().addListener((o,a,b)->filtro.run());
        accion.setCellFactory(c->new TableCell<>(){protected void updateItem(String s,boolean empty){super.updateItem(s,empty);if(empty)setGraphic(null);else{Button b=new Button("Devolver");b.getStyleClass().add("btn-return");MaterialSymbols.setGraphic(b,"assignment_return","Devolver préstamo");b.setOnAction(e->new Alert(Alert.AlertType.INFORMATION,"Disponible en la próxima versión").show());setGraphic(b);}}});
        HBox buscarConIcono=searchField(buscar);HBox controlesListado=new HBox(12,buscarConIcono,solo);
        HBox.setHgrow(buscarConIcono,Priority.ALWAYS);left.getChildren().addAll(controlesListado,cardTable("Préstamos activos",activos.size()+" activos",table));
        VBox form=new VBox(10);form.getStyleClass().add("card");form.setPadding(new Insets(20));form.getChildren().addAll(new Label("REGISTRO DE ENTREGA"),new Label("Selecciona a la persona y el equipo que se entregará."));
        TextField correo=new TextField();correo.setPromptText("Usuario · correo institucional");Label persona=new Label();ComboBox<Equipo> equipo=new ComboBox<>(FXCollections.observableArrayList(service.disponibles()));equipo.setPromptText("Equipo disponible");equipo.setCellFactory(v->new ListCell<>(){protected void updateItem(Equipo e,boolean empty){super.updateItem(e,empty);setText(empty||e==null?"":e.codigo()+" · "+e.marca()+" "+e.modelo());}});
        equipo.setButtonCell(equipo.getCellFactory().call(null));
        correo.textProperty().addListener((o,a,b)->{var p=new UsuarioService().buscarCorreo(b.trim());persona.setText(p==null&&(b.trim().isEmpty())?"":p==null?"No hay ninguna persona con ese correo":"✓ "+p.nombre()+" · "+p.perfil()+" · "+p.detalle());persona.getStyleClass().setAll(p==null?"field-error":"field-success");});
        DatePicker salida=calendarPicker(new DatePicker(LocalDate.now()));DatePicker limite=calendarPicker(new DatePicker(LocalDate.now().plusDays(7)));Button registrar=new Button("Registrar préstamo");registrar.getStyleClass().add("btn-primary");MaterialSymbols.setGraphic(registrar,"assignment_add","Registrar préstamo");
        final Arrendatario[] seleccion={null};correo.textProperty().addListener((o,a,b)->seleccion[0]=new UsuarioService().buscarCorreo(b.trim()));
        registrar.setOnAction(e->{try{if(seleccion[0]==null){new Alert(Alert.AlertType.ERROR,"No hay ninguna persona con ese correo").show();return;}service.registrar(equipo.getValue()==null?0:equipo.getValue().id(),seleccion[0].id(),salida.getValue(),limite.getValue());new Alert(Alert.AlertType.INFORMATION,"Préstamo registrado").show();correo.clear();equipo.setValue(null);}catch(Exception ex){new Alert(Alert.AlertType.ERROR,ex.getMessage()).show();}});
        form.getChildren().addAll(new Label("Usuario · correo institucional"),searchField(correo),persona,new Label("Equipo disponible"),equipo,new Label("Solo portátiles y tablets con estado Disponible."),new Label("Fecha de salida"),salida,new Label("Fecha de devolución"),limite,registrar);right.getChildren().add(form);zones.getChildren().addAll(left,right);page.getChildren().add(zones);return page;
    }

    private static Node incidencias(){
        IncidenciaService service=new IncidenciaService();VBox page=page("GESTIÓN DEL CENTRO / 05","Incidencias","Consulta las averías del centro, su seguimiento y las soluciones aplicadas.");
        Button nueva=new Button("Nueva incidencia");nueva.getStyleClass().add("btn-primary");MaterialSymbols.setGraphic(nueva,"warning","Nueva incidencia");
        nueva.setOnAction(e->new Alert(Alert.AlertType.INFORMATION,"Disponible en la próxima versión").show());
        pageHeader(page,nueva);
        var base=service.listar();page.getChildren().add(kpis(new Kpi("Pendientes de revisar",String.valueOf(base.stream().filter(i->i.estado().equals("Nueva")).count()),"Nueva"),new Kpi("En reparación",String.valueOf(base.stream().filter(i->i.estado().equals("Siendo Atendida")).count()),"Siendo Atendida"),new Kpi("Resueltas este curso",String.valueOf(base.stream().filter(i->i.estado().equals("Cerrada")).count()),"Cerrada")));
        TextField buscar=new TextField();buscar.setPromptText("Buscar por avería, equipo o código");buscar.getStyleClass().add("search");ComboBox<String> estado=new ComboBox<>(FXCollections.observableArrayList("Todos","Nueva","Siendo Atendida","Cerrada"));colorizeStatusComboBox(estado);estado.setValue("Todos");
        HBox buscarConIcono=searchField(buscar);HBox filtros=new HBox(12,buscarConIcono,estado);
        HBox.setHgrow(buscarConIcono,Priority.ALWAYS);page.getChildren().add(filtros);
        TableView<Incidencia> table=new TableView<>();table.getStyleClass().add("data-table");table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);var data=FXCollections.observableArrayList(base);table.setItems(data);
        TableColumn<Incidencia,String> accion=column("Acción",i->"Cerrar incidencia");
        accion.setCellFactory(col->new TableCell<>(){
            @Override protected void updateItem(String value,boolean empty){
                super.updateItem(value,empty);setText(null);setGraphic(null);
                if(empty||getTableRow().getItem()==null)return;
                Button cerrar=new Button("Cerrar incidencia");
                cerrar.getStyleClass().addAll("status-badge","status-loaned","incident-action-button");
                MaterialSymbols.setGraphic(cerrar,"check","Cerrar incidencia");
                cerrar.setOnAction(event->new Alert(Alert.AlertType.INFORMATION,
                        "Disponible en la próxima versión").show());
                setGraphic(cerrar);
            }
        });
        TableColumn<Incidencia,String> averia=column("Avería y equipo",Incidencia::descripcion);
        averia.setCellFactory(col->new TableCell<>(){
            @Override protected void updateItem(String value,boolean empty){
                super.updateItem(value,empty);setText(null);setGraphic(null);
                if(empty||getTableRow().getItem()==null)return;
                Incidencia incidencia=getTableRow().getItem();
                Label titulo=new Label(incidencia.descripcion());titulo.getStyleClass().add("emphasis-cell");
                Label equipo=new Label("EQ-"+String.format("%03d",incidencia.idEquipo())+" · "+incidencia.equipo());
                equipo.getStyleClass().add("loan-secondary-text");
                setGraphic(new VBox(2,titulo,equipo));
            }
        });
        table.getColumns().setAll(codeColumn("Código",Incidencia::codigo),averia,column("Ubicación",Incidencia::ubicacion),column("Fecha de alta",Incidencia::fechaApertura),statusColumn("Estado",Incidencia::estado),accion);
        page.getChildren().add(cardTable("Registro de averías",base.size()+" abiertas · "+base.stream().filter(i->i.estado().equals("Cerrada")).count()+" cerradas",table));return page;
    }

    private static Node informes(){
        VBox page=page("GESTIÓN DEL CENTRO / 06","Informes","Prepara listados del centro para archivo, seguimiento o impresión.");
        HBox actions=new HBox(12);Button imprimir=new Button("Imprimir");Button pdf=new Button("Exportar PDF");
        imprimir.getStyleClass().add("btn-secondary");pdf.getStyleClass().add("btn-primary");
        MaterialSymbols.setGraphic(imprimir,"print","Imprimir informe");MaterialSymbols.setGraphic(pdf,"picture_as_pdf","Exportar informe a PDF");
        imprimir.setOnAction(e->avisoProximaVersion());pdf.setOnAction(e->avisoProximaVersion());
        actions.getChildren().addAll(imprimir,pdf);pageHeader(page,actions);

        var equipos=new InventarioService().listar();
        var prestamos=new PrestamoService().activos();
        var incidencias=new IncidenciaService().listar();
        Tab inventario=reportTab("Inventario Completo","inventory_2",tablaInformeInventario(equipos),panelInventario());
        Tab prestamosActivos=reportTab("Préstamos Activos","assignment",tablaInformePrestamos(prestamos),panelPrestamos());
        Tab averias=reportTab("Averías","warning",tablaInformeIncidencias(incidencias),panelAverias());
        TabPane tabs=new TabPane(inventario,prestamosActivos,averias);tabs.getStyleClass().add("report-tabs");
        VBox.setVgrow(tabs,Priority.ALWAYS);page.getChildren().add(tabs);return page;
    }

    private static Tab reportTab(String nombre,String icono,TableView<?> tabla,Node filtros){
        Tab tab=new Tab(nombre);tab.setClosable(false);
        tab.setGraphic(MaterialSymbols.icon(icono));
        VBox preview=previewInforme(nombre,tabla);
        HBox content=new HBox(20,preview,filtros);content.getStyleClass().add("report-workspace");
        HBox.setHgrow(preview,Priority.ALWAYS);tab.setContent(content);
        return tab;
    }

    private static VBox previewInforme(String titulo,TableView<?> tabla){
        VBox preview=new VBox(16);preview.getStyleClass().addAll("card","report-preview-card");
        Label eyebrow=new Label("VISTA PREVIA · "+Config.CENTRO);eyebrow.getStyleClass().add("report-eyebrow");
        Label heading=new Label(titulo);heading.getStyleClass().add("report-title");
        Label fecha=new Label(LocalDate.now().format(DateTimeFormatter.ofPattern("d MMM yyyy",Locale.forLanguageTag("es-ES"))));
        fecha.getStyleClass().add("report-date");
        VBox title=new VBox(4,eyebrow,heading);
        HBox header=new HBox(title,new Region(),fecha);header.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(header.getChildren().get(1),Priority.ALWAYS);
        Label pagina=new Label("Vista preliminar · Página 1");pagina.getStyleClass().add("report-footer-label");
        Label filas=new Label(tabla.getItems().size()+" filas de muestra");filas.getStyleClass().add("report-sample-count");
        HBox footer=new HBox(pagina,new Region(),filas);footer.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(footer.getChildren().get(1),Priority.ALWAYS);footer.getStyleClass().add("report-footer");
        Label nota=new Label("El PDF y la impresión incluyen todos los resultados del filtro activo.");
        nota.getStyleClass().add("report-note");
        preview.getChildren().addAll(header,tabla,footer,nota);VBox.setVgrow(tabla,Priority.ALWAYS);
        return preview;
    }

    private static TableView<Equipo> tablaInformeInventario(List<Equipo> equipos){
        TableView<Equipo> tabla=tablaInforme();
        tabla.getColumns().setAll(codeColumn("Código",Equipo::codigo),
                emphasizedColumn("Equipo",e->e.marca()+" "+e.modelo()),column("Tipo",Equipo::tipo),
                column("Ubicación",Equipo::ubicacion),statusColumn("Estado",Equipo::estado));
        tabla.setItems(FXCollections.observableArrayList(equipos.stream().limit(3).toList()));
        return tabla;
    }

    private static TableView<Prestamo> tablaInformePrestamos(List<Prestamo> prestamos){
        TableView<Prestamo> tabla=tablaInforme();
        tabla.getColumns().setAll(emphasizedColumn("Usuario",Prestamo::usuario),
                column("Departamento",Prestamo::perfil),
                column("Equipo",p->p.equipo()+" · "+p.modelo()),
                column("Devolución",p->fechaVista(p.limite())));
        tabla.setItems(FXCollections.observableArrayList(prestamos.stream().limit(3).toList()));
        return tabla;
    }

    private static TableView<Incidencia> tablaInformeIncidencias(List<Incidencia> incidencias){
        TableView<Incidencia> tabla=tablaInforme();
        tabla.getColumns().setAll(codeColumn("Código",Incidencia::codigo),
                emphasizedColumn("Avería y equipo",i->i.descripcion()+" · "+i.equipo()),
                column("Ubicación",Incidencia::ubicacion),column("Fecha de alta",i->fechaVista(i.fechaApertura())),
                statusColumn("Estado",Incidencia::estado));
        tabla.setItems(FXCollections.observableArrayList(incidencias.stream().limit(3).toList()));
        return tabla;
    }

    private static <T> TableView<T> tablaInforme(){
        TableView<T> tabla=new TableView<>();tabla.getStyleClass().addAll("data-table","report-table");
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabla.setPlaceholder(new Label("No hay datos para mostrar."));
        return tabla;
    }

    private static VBox panelInventario(){
        Label detalle=new Label("Este informe muestra el inventario completo del centro.");
        detalle.getStyleClass().add("report-info");
        return panelFiltros(detalle);
    }

    private static VBox panelPrestamos(){
        ComboBox<String> colectivo=new ComboBox<>(FXCollections.observableArrayList("Todos","Profesores","Alumnos"));
        colectivo.setValue("Todos");
        ComboBox<String> departamento=new ComboBox<>(FXCollections.observableArrayList(
                "Todos","Matemáticas","Tecnología","Lengua y Literatura","Inglés","Informática"));
        departamento.setValue("Todos");departamento.setDisable(true);
        var grupos=FXCollections.<String>observableArrayList("Todos");
        for(String curso:List.of("1.º ESO","2.º ESO","3.º ESO","4.º ESO","1.º Bachillerato","2.º Bachillerato"))
            for(String grupo:List.of("A","B","C"))grupos.add(curso+" "+grupo);
        ComboBox<String> grupo=new ComboBox<>(grupos);grupo.setValue("Todos");grupo.setDisable(true);
        colectivo.valueProperty().addListener((o,anterior,valor)->{
            departamento.setDisable(!"Profesores".equals(valor));
            grupo.setDisable(!"Alumnos".equals(valor));
        });
        return panelFiltros(campoInforme("Colectivo",colectivo),
                campoInforme("Departamento · Profesores",departamento),
                campoInforme("Grupo · Alumnos",grupo),botonAplicarFiltros());
    }

    private static VBox panelAverias(){
        ComboBox<String> estado=new ComboBox<>(FXCollections.observableArrayList("Activas","Históricas"));
        estado.setValue("Activas");
        DatePicker desde=selectorFecha("Desde");
        DatePicker hasta=selectorFecha("Hasta");
        return panelFiltros(campoInforme("Estado",estado),campoInforme("Desde",desde),
                campoInforme("Hasta",hasta),botonAplicarFiltros());
    }

    private static VBox panelFiltros(Node... controles){
        VBox panel=new VBox(16);panel.getStyleClass().addAll("card","report-filter-card");
        Label titulo=new Label("Filtros del informe");titulo.getStyleClass().add("report-filter-title");
        panel.getChildren().add(titulo);panel.getChildren().addAll(controles);
        return panel;
    }

    private static VBox campoInforme(String etiqueta,Control control){
        Label label=new Label(etiqueta);label.getStyleClass().add("report-field-label");
        control.getStyleClass().add("report-filter-control");control.setMaxWidth(Double.MAX_VALUE);
        return new VBox(6,label,control);
    }

    private static Button botonAplicarFiltros(){
        Button aplicar=new Button("Aplicar filtros");aplicar.getStyleClass().add("btn-primary");
        MaterialSymbols.setGraphic(aplicar,"filter_alt","Aplicar filtros");
        aplicar.setMaxWidth(Double.MAX_VALUE);aplicar.setOnAction(e->avisoProximaVersion());
        return aplicar;
    }

    private static void avisoProximaVersion(){
        new Alert(Alert.AlertType.INFORMATION,"Disponible en la próxima versión").show();
    }

    private static DatePicker selectorFecha(String prompt){
        DatePicker picker=calendarPicker(new DatePicker());picker.setPromptText(prompt);
        DateTimeFormatter formato=DateTimeFormatter.ofPattern("dd/MM/yyyy");
        picker.setConverter(new StringConverter<>(){
            @Override public String toString(LocalDate fecha){return fecha==null?"":formato.format(fecha);}
            @Override public LocalDate fromString(String texto){return texto==null||texto.isBlank()?null:LocalDate.parse(texto,formato);}
        });
        return picker;
    }

    private static DatePicker calendarPicker(DatePicker picker){
        MaterialSymbols.setCalendarIcon(picker);
        return picker;
    }

    private static String fechaVista(String fecha){
        if(fecha==null||fecha.isBlank())return "—";
        return LocalDate.parse(fecha).format(DateTimeFormatter.ofPattern("d MMM yyyy",Locale.forLanguageTag("es-ES")));
    }

    private static VBox page(String etiqueta,String titulo,String descripcion){
        VBox p=new VBox(16);p.getStyleClass().add("page");p.setPadding(new Insets(28,36,36,36));Label e=new Label(etiqueta);e.getStyleClass().add("section-label");Label t=new Label(titulo);t.getStyleClass().add("screen-title");Label d=new Label(descripcion);d.getStyleClass().add("screen-description");VBox header=new VBox(4,e,t,d);p.getChildren().add(header);return p;
    }
    private static HBox searchField(TextField field){
        Label icon=MaterialSymbols.icon("search");icon.getStyleClass().add("material-symbol-small");
        HBox search=new HBox(8,icon,field);search.getStyleClass().add("search-field");
        HBox.setHgrow(field,Priority.ALWAYS);field.setMaxWidth(Double.MAX_VALUE);
        field.focusedProperty().addListener((observable,wasFocused,isFocused)->{
            search.getStyleClass().remove("focused");
            if(isFocused)search.getStyleClass().add("focused");
        });
        return search;
    }
    private static void pageHeader(Pane page,Node action){if(page.getChildren().get(0) instanceof VBox h){HBox row=new HBox();row.setPrefHeight(1);Region r=new Region();HBox.setHgrow(r,Priority.ALWAYS);row.getChildren().addAll(r,action);h.getChildren().add(row);} }
    private static HBox kpis(Kpi... kpis){
        HBox box=new HBox(16);box.getStyleClass().add("kpi-row");
        for(var k:kpis){
            VBox card=new VBox(8);card.getStyleClass().add("kpi-card");card.setPrefWidth(220);
            Label title=new Label(k.title());title.getStyleClass().add("kpi-title");
            Label value=new Label(k.value());value.getStyleClass().add("kpi-value");
            Label support=k.support().equals("Profesor")||k.support().equals("Alumno")
                    ?profileLabel(k.support()):statusLabel(k.support());
            support.getStyleClass().add("kpi-support");
            Region spacer=new Region();HBox.setHgrow(spacer,Priority.ALWAYS);
            HBox summary=new HBox(8,value,spacer,support);summary.setAlignment(Pos.CENTER_LEFT);
            card.getChildren().addAll(title,summary);box.getChildren().add(card);
        }
        return box;
    }
    private static VBox cardTable(String title,String count,TableView<?> table){VBox card=new VBox(8);card.getStyleClass().add("card");card.setPadding(new Insets(16));HBox h=new HBox();h.getStyleClass().add("table-header");Label t=new Label(title);Label c=new Label(count);c.getStyleClass().add("muted");Region r=new Region();HBox.setHgrow(r,Priority.ALWAYS);h.getChildren().addAll(t,r,c);table.setPrefHeight(420);card.getChildren().addAll(h,table);return card;}
    private static <T> TableColumn<T,String> column(String title,java.util.function.Function<T,String> value){TableColumn<T,String> c=new TableColumn<>(title);c.setCellValueFactory(p->new javafx.beans.property.SimpleStringProperty(value.apply(p.getValue())));return c;}
    private static <T> TableColumn<T,String> codeColumn(String title,java.util.function.Function<T,String> value){
        TableColumn<T,String> c=column(title,value);
        c.setCellFactory(col->new TableCell<>(){
            @Override protected void updateItem(String code,boolean empty){
                super.updateItem(code,empty);setText(empty?null:code);setGraphic(null);
                getStyleClass().remove("code-cell");
                if(!empty)getStyleClass().add("code-cell");
            }
        });
        return c;
    }
    private static <T> TableColumn<T,String> emphasizedColumn(String title,java.util.function.Function<T,String> value){
        TableColumn<T,String> c=column(title,value);
        c.setCellFactory(col->new TableCell<>(){
            @Override protected void updateItem(String text,boolean empty){
                super.updateItem(text,empty);setText(empty?null:text);setGraphic(null);
                getStyleClass().remove("emphasis-cell");
                if(!empty)getStyleClass().add("emphasis-cell");
            }
        });
        return c;
    }
    private static <T> TableColumn<T,String> statusColumn(String title,java.util.function.Function<T,String> value){
        TableColumn<T,String> column=column(title,value);
        column.setCellFactory(col->new TableCell<>(){
            @Override protected void updateItem(String status,boolean empty){
                super.updateItem(status,empty);
                if(empty||status==null){setText(null);setGraphic(null);return;}
                setText(null);setGraphic(statusLabel(status));
            }
        });
        return column;
    }
    private static Label statusLabel(String status){
        Label label=new Label(status);String style=statusStyle(status);
        if(!style.isEmpty()){
            label.getStyleClass().addAll("status-badge",style);
            label.setGraphic(coloredDot("status-dot",style+"-dot"));
            label.setGraphicTextGap(6);
        }
        return label;
    }
    private static Label profileLabel(String profile){
        Label label=new Label(profile);label.getStyleClass().add("profile-badge");
        if(profile.equals("Profesor"))label.getStyleClass().add("profile-teacher");
        else if(profile.equals("Alumno"))label.getStyleClass().add("profile-student");
        label.setGraphic(coloredDot("profile-dot",profile.equals("Profesor")?"profile-teacher-dot":"profile-student-dot"));
        label.setGraphicTextGap(6);
        return label;
    }
    private static Label coloredDot(String... styles){
        Label dot=new Label("●");dot.getStyleClass().addAll(styles);return dot;
    }
    private static String statusStyle(String status){
        return switch(status){
            case "Disponible","Cerrada"->"status-available";
            case "Prestado","Siendo Atendida"->"status-loaned";
            case "Averiado","Nueva"->"status-broken";
            case "De Baja"->"status-retired";
            default->"";
        };
    }
    private static void colorizeStatusComboBox(ComboBox<String> combo){
        combo.setCellFactory(list->new ListCell<>(){
            @Override protected void updateItem(String status,boolean empty){
                super.updateItem(status,empty);
                getStyleClass().removeAll("status-badge","status-available","status-loaned","status-broken","status-retired");
                if(empty||status==null){setText(null);return;}
                setText(status);String style=statusStyle(status);
                if(!style.isEmpty())getStyleClass().addAll("status-badge",style);
            }
        });
        combo.setButtonCell(new ListCell<>(){
            @Override protected void updateItem(String status,boolean empty){
                super.updateItem(status,empty);
                getStyleClass().removeAll("status-badge","status-available","status-loaned","status-broken","status-retired");
                if(empty||status==null){setText(null);return;}
                setText(status);String style=statusStyle(status);
                if(!style.isEmpty())getStyleClass().addAll("status-badge",style);
            }
        });
    }
    private static void addFilterButtons(HBox row,String[] selected,String[] values,Runnable onChange,boolean estados){
        for(String value:values){
            Button button=new Button(value);button.getStyleClass().add("filter-chip");
            if(estados&&!statusStyle(value).isEmpty())button.getStyleClass().add(statusStyle(value));
            if(value.equals(selected[0])){
                button.getStyleClass().add(selectedFilterStyle(value,estados));
                setSelectedFilterIcon(button);
            }
            button.setOnAction(event->{
                selected[0]=value;
                row.getChildren().stream().filter(Button.class::isInstance).map(Button.class::cast)
                        .forEach(chip->{
                            chip.getStyleClass().removeAll("filter-chip-selected","filter-chip-status-selected");
                            chip.setGraphic(null);
                        });
                button.getStyleClass().add(selectedFilterStyle(value,estados));
                setSelectedFilterIcon(button);
                onChange.run();
            });
            row.getChildren().add(button);
        }
    }
    private static void setSelectedFilterIcon(Button button){
        Label check=MaterialSymbols.icon("check");check.getStyleClass().add("material-symbol-small");
        button.setGraphic(check);button.setGraphicTextGap(4);
    }
    private static String selectedFilterStyle(String value,boolean estados){
        return estados&&!value.equals("Todos")?"filter-chip-status-selected":"filter-chip-selected";
    }
    private static void addForm(GridPane form,int row,String label,Control field){form.add(new Label(label),0,row);form.add(field,1,row);field.setPrefWidth(260);}
    private static void configureDialogButtons(Dialog<?> dialog,ButtonType primaryType){
        Button primary=(Button)dialog.getDialogPane().lookupButton(primaryType);
        primary.getStyleClass().add("btn-primary");
        MaterialSymbols.setGraphic(primary,"check",primaryType.getText());
        Button cancel=(Button)dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancel.getStyleClass().add("btn-secondary");
        MaterialSymbols.setGraphic(cancel,"close","Cancelar");
    }
    private record Kpi(String title,String value,String support){}
}
