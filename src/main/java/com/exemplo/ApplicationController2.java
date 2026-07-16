package com.exemplo;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
//import java.security.Provider.Service;
import java.util.List;
import java.util.ResourceBundle;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.concurrent.Service;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class ApplicationController2 implements Initializable {

    @FXML
    private Button buttonCreate;

    @FXML
    private Button buttonDelete;

    @FXML
    private Button buttonGet;

    @FXML
    private Button buttonUpdate;

    @FXML
    private TextField email;

    @FXML
    private TextField id;

    @FXML
    private ListView<String> listView;

    @FXML
    private TextField login;

    @FXML
    private TextField nome;

    @FXML
    private TextField senha;

    private Usuario usuario;

    private List<Usuario> usuarios;

    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    ObservableList<String> usuariosObservableList = FXCollections.observableArrayList();

    Service<List<Usuario>> service;
    {
        service = new Service<>() {
            @Override
            protected Task<List<Usuario>> createTask() {
                return new Task<>() {
                    @Override
                    protected List<Usuario> call() throws Exception {
                        String API_BASE_URL = "http://localhost:8080/usuario";

                        HttpRequest request = HttpRequest.newBuilder()
                                .uri(URI.create(API_BASE_URL))
                                .GET()
                                // .header("Accept", "application/json")
                                .build();

                        HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());
                        int status = response.statusCode();
                        // System.out.println(response.body());
                        if (status == 200) {
                            return objectMapper.readValue(response.body(), new TypeReference<List<Usuario>>() {

                            });
                        } else if (status == 404) {
                            throw new RuntimeException("Usuarios Nao encontrados (404)");
                        } else {
                            throw new RuntimeException("Problema no servidor (500)");
                        }

                    }
                };
            }

        };

        service.setOnSucceeded(event -> {
            usuarios = service.getValue();
            System.out.println(usuarios);
            Platform.runLater(() -> {
                listView.getItems().clear();
                if (!usuarios.isEmpty()) {
                    usuarios.forEach(usuario -> usuariosObservableList.add(usuario.getNome()));
                    listView.setItems(usuariosObservableList);
                }
            });

        });

        service.start();

    }

    @FXML
    void create(ActionEvent event) throws IOException, InterruptedException {
        Usuario usuario = new Usuario();
        usuario.setNome(nome.getText());
        usuario.setEmail(email.getText());
        usuario.setLogin(login.getText());
        usuario.setSenha(senha.getText());

        // usuariosObservableList.add(usuario.getNome());

        String requestBody = objectMapper.writeValueAsString(usuario);

        String API_BASE_URL = "http://localhost:8080/usuario";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE_URL))
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .header("Content-Type", "application/json")
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("Status " + response.statusCode());
        System.out.println(requestBody);
        service.restart();
        cleanFields();
    }

    @FXML
    void delete(ActionEvent event) throws IOException, InterruptedException {
        String API_BASE_URL = "http://localhost:8080/usuario/";
        API_BASE_URL += id.getText();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE_URL))
                .DELETE()
                .header("Content-Type", "application/json")
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("Status " + response.statusCode());
        service.restart();
        cleanFields();
    }

    @FXML
    void get(ActionEvent event) throws IOException, InterruptedException {
        String API_BASE_URL = "http://localhost:8080/usuario/";
        API_BASE_URL += id.getText();
        // iD = id.getText());

        // 1. Criar a requisição HTTP
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE_URL))
                .GET()
                .header("Accept", "application/json")
                .build();

        // 2. Executar a requisição

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        int status = response.statusCode();
        if (status == 200) {
            // 3. Converter JSON para Objeto Usuario (Jackson)
            usuario = objectMapper.readValue(response.body(), Usuario.class);
        } else if (status == 404) {
            throw new RuntimeException("Usuario nao encontrado (404).");
        } else {
            throw new RuntimeException("Erro no servidor: " + status);
        }
        // if (nome == null) {
        //
        // int iD = 1;
        nome.setText(usuario.getNome());
        email.setText(usuario.getEmail());
        senha.setText(usuario.getSenha());
        login.setText(usuario.getLogin());
        // }
        System.out.println("clicado");
    }

    @FXML
    void update(ActionEvent event) throws IOException, InterruptedException {
        Usuario usuario = new Usuario();
        usuario.setNome(nome.getText());
        usuario.setEmail(email.getText());
        usuario.setLogin(login.getText());
        usuario.setSenha(senha.getText());

        String requestBody = objectMapper.writeValueAsString(usuario);

        String API_BASE_URL = "http://localhost:8080/usuario";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE_URL))
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .header("Content-Type", "application/json")
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("Status " + response.statusCode());
        System.out.println(requestBody);
        service.restart();
        cleanFields();
    }

    @Override
    public void initialize(URL arg0, ResourceBundle arg1) {
        listView.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<String>() {

            @Override
            public void changed(ObservableValue<? extends String> arg0, String arg1, String arg2) {
                String nomeUsuario = listView.getSelectionModel().getSelectedItem();
                for (int i = 0; i < usuarios.size(); i++) {
                    if (usuarios.get(i).getNome().equals(nomeUsuario)) {
                        nome.setText(usuarios.get(i).getNome());
                        email.setText(usuarios.get(i).getEmail());
                        senha.setText(usuarios.get(i).getSenha());
                        id.setText(String.valueOf(usuarios.get(i).getId()));
                        login.setText(usuarios.get(i).getLogin());
                    }
                }
            }

        });
    }

    void cleanFields() {
        nome.setText("");
        email.setText("");
        senha.setText(null);
        id.setText(null);
        login.setText(null);
    }

}