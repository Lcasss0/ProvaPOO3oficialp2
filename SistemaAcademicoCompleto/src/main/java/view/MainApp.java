package view;

import dao.CursoDAO;
import dao.ProfessorDAO;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Curso;
import model.Professor;
import utils.AlertUtil;
import utils.JPAUtil;

public class MainApp extends Application {

    private final CursoDAO cursoDAO = new CursoDAO();
    private final ProfessorDAO professorDAO = new ProfessorDAO();

    private ObservableList<Curso> cursos;
    private ObservableList<Professor> professores;

    @Override
    public void start(Stage stage) {
        TabPane tabPane = new TabPane();
        tabPane.getTabs().addAll(
                createCursosTab(),
                createProfessoresTab()
        );

        Scene scene = new Scene(tabPane, 900, 600);
        stage.setTitle("Sistema Acadêmico - Completo");
        stage.setScene(scene);
        stage.show();
    }

    private Tab createCursosTab() {
        Tab tab = new Tab("Cursos");
        tab.setClosable(false);

        TableView<Curso> table = new TableView<>();
        TableColumn<Curso, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(60);

        TableColumn<Curso, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNome.setPrefWidth(300);

        TableColumn<Curso, Integer> colCarga = new TableColumn<>("Carga Horária");
        colCarga.setCellValueFactory(new PropertyValueFactory<>("cargaHoraria"));
        colCarga.setPrefWidth(150);

        table.getColumns().addAll(colId, colNome, colCarga);

        cursos = FXCollections.observableArrayList(cursoDAO.findAll());
        table.setItems(cursos);

        TextField tfNome = new TextField();
        tfNome.setPromptText("Nome do curso");

        TextField tfCarga = new TextField();
        tfCarga.setPromptText("Carga horária");

        Button btnNovo = new Button("Novo");
        Button btnSalvar = new Button("Salvar Edição");
        Button btnRemover = new Button("Remover");
        Button btnAtualizar = new Button("Atualizar Lista");

        btnNovo.setOnAction(e -> {
            try {
                String nome = tfNome.getText();
                int carga = Integer.parseInt(tfCarga.getText());
                if (nome == null || nome.isBlank()) {
                    AlertUtil.error("Nome é obrigatório.");
                    return;
                }
                Curso c = new Curso();
                c.setNome(nome);
                c.setCargaHoraria(carga);
                cursoDAO.create(c);
                refreshCursos(table);
                tfNome.clear();
                tfCarga.clear();
                AlertUtil.info("Curso criado com sucesso.");
            } catch (NumberFormatException ex) {
                AlertUtil.error("Carga horária deve ser um número inteiro.");
            } catch (Exception ex) {
                AlertUtil.error("Erro ao salvar curso: " + ex.getMessage());
            }
        });

        btnSalvar.setOnAction(e -> {
            Curso selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                AlertUtil.error("Selecione um curso para editar.");
                return;
            }
            try {
                String nome = tfNome.getText();
                int carga = Integer.parseInt(tfCarga.getText());
                if (nome == null || nome.isBlank()) {
                    AlertUtil.error("Nome é obrigatório.");
                    return;
                }
                selected.setNome(nome);
                selected.setCargaHoraria(carga);
                cursoDAO.update(selected);
                refreshCursos(table);
                AlertUtil.info("Curso atualizado com sucesso.");
            } catch (NumberFormatException ex) {
                AlertUtil.error("Carga horária deve ser um número inteiro.");
            } catch (Exception ex) {
                AlertUtil.error("Erro ao atualizar curso: " + ex.getMessage());
            }
        });

        btnRemover.setOnAction(e -> {
            Curso selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                AlertUtil.error("Selecione um curso para remover.");
                return;
            }
            if (AlertUtil.confirm("Deseja realmente remover o curso selecionado?")) {
                try {
                    cursoDAO.delete(selected);
                    refreshCursos(table);
                    tfNome.clear();
                    tfCarga.clear();
                } catch (Exception ex) {
                    AlertUtil.error("Erro ao remover curso: " + ex.getMessage());
                }
            }
        });

        btnAtualizar.setOnAction(e -> refreshCursos(table));

        table.setOnMouseClicked(e -> {
            Curso selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                tfNome.setText(selected.getNome());
                tfCarga.setText(String.valueOf(selected.getCargaHoraria()));
            }
        });

        HBox form = new HBox(10, tfNome, tfCarga, btnNovo, btnSalvar, btnRemover, btnAtualizar);
        form.setPadding(new Insets(10));

        VBox root = new VBox(10, table, form);
        root.setPadding(new Insets(10));

        tab.setContent(root);
        return tab;
    }

    private Tab createProfessoresTab() {
        Tab tab = new Tab("Professores");
        tab.setClosable(false);

        TableView<Professor> table = new TableView<>();
        TableColumn<Professor, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(60);

        TableColumn<Professor, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNome.setPrefWidth(200);

        TableColumn<Professor, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colEmail.setPrefWidth(250);

        TableColumn<Professor, String> colForm = new TableColumn<>("Formação");
        colForm.setCellValueFactory(new PropertyValueFactory<>("formacao"));
        colForm.setPrefWidth(200);

        table.getColumns().addAll(colId, colNome, colEmail, colForm);

        professores = FXCollections.observableArrayList(professorDAO.findAll());
        table.setItems(professores);

        TextField tfNome = new TextField();
        tfNome.setPromptText("Nome");

        TextField tfEmail = new TextField();
        tfEmail.setPromptText("Email");

        TextField tfForm = new TextField();
        tfForm.setPromptText("Formação");

        Button btnNovo = new Button("Novo");
        Button btnSalvar = new Button("Salvar Edição");
        Button btnRemover = new Button("Remover");
        Button btnAtualizar = new Button("Atualizar Lista");

        btnNovo.setOnAction(e -> {
            try {
                String nome = tfNome.getText();
                String email = tfEmail.getText();
                String form = tfForm.getText();
                if (nome == null || nome.isBlank()) {
                    AlertUtil.error("Nome é obrigatório.");
                    return;
                }
                Professor p = new Professor();
                p.setNome(nome);
                p.setEmail(email);
                p.setFormacao(form);
                professorDAO.create(p);
                refreshProfessores(table);
                tfNome.clear();
                tfEmail.clear();
                tfForm.clear();
                AlertUtil.info("Professor criado com sucesso.");
            } catch (Exception ex) {
                AlertUtil.error("Erro ao salvar professor: " + ex.getMessage());
            }
        });

        btnSalvar.setOnAction(e -> {
            Professor selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                AlertUtil.error("Selecione um professor para editar.");
                return;
            }
            try {
                String nome = tfNome.getText();
                String email = tfEmail.getText();
                String form = tfForm.getText();
                if (nome == null || nome.isBlank()) {
                    AlertUtil.error("Nome é obrigatório.");
                    return;
                }
                selected.setNome(nome);
                selected.setEmail(email);
                selected.setFormacao(form);
                professorDAO.update(selected);
                refreshProfessores(table);
                AlertUtil.info("Professor atualizado com sucesso.");
            } catch (Exception ex) {
                AlertUtil.error("Erro ao atualizar professor: " + ex.getMessage());
            }
        });

        btnRemover.setOnAction(e -> {
            Professor selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                AlertUtil.error("Selecione um professor para remover.");
                return;
            }
            if (AlertUtil.confirm("Deseja realmente remover o professor selecionado?")) {
                try {
                    professorDAO.delete(selected);
                    refreshProfessores(table);
                    tfNome.clear();
                    tfEmail.clear();
                    tfForm.clear();
                } catch (Exception ex) {
                    AlertUtil.error("Erro ao remover professor: " + ex.getMessage());
                }
            }
        });

        btnAtualizar.setOnAction(e -> refreshProfessores(table));

        table.setOnMouseClicked(e -> {
            Professor selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                tfNome.setText(selected.getNome());
                tfEmail.setText(selected.getEmail());
                tfForm.setText(selected.getFormacao());
            }
        });

        HBox form = new HBox(10, tfNome, tfEmail, tfForm, btnNovo, btnSalvar, btnRemover, btnAtualizar);
        form.setPadding(new Insets(10));

        VBox root = new VBox(10, table, form);
        root.setPadding(new Insets(10));

        tab.setContent(root);
        return tab;
    }

    private void refreshCursos(TableView<Curso> table) {
        cursos.setAll(cursoDAO.findAll());
        table.refresh();
    }

    private void refreshProfessores(TableView<Professor> table) {
        professores.setAll(professorDAO.findAll());
        table.refresh();
    }

    @Override
    public void stop() throws Exception {
        super.stop();
        JPAUtil.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
