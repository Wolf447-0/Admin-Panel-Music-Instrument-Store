package org.musicstore;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.musicstore.network_service.RetrofitClient;
import org.musicstore.network_service.TokenManager;
import org.musicstore.network_service.dto.AuthenticationResponseDto;
import org.musicstore.network_service.dto.LogInRequestDto;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.io.IOException;


public class LoginController {
    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void onLoginClick(ActionEvent event) throws IOException {
        String login = usernameField.getText().trim();
        String password = passwordField.getText();

        if (login.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Заполните логин и пароль");
            return;
        }

        RetrofitClient.getInstance().getAuthApi().loginUser(new LogInRequestDto(login,password)).enqueue(new Callback<AuthenticationResponseDto>() {
            @Override
            public void onResponse(Call<AuthenticationResponseDto> call, Response<AuthenticationResponseDto> response) {
                Platform.runLater(() -> {
                    if (response.isSuccessful() && response.body() != null) {
                        TokenManager.getInstance().saveTokens(response.body().getAccessToken(), response.body().getRefreshToken());
                        Parent adminRoot = null;
                        try {
                            adminRoot = FXMLLoader.load(getClass().getResource("/AdminDashboard.fxml"));
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                        Scene adminScene = new Scene(adminRoot, 900, 600);
                        stage.setScene(adminScene);
                        stage.setTitle("Админ-панель");
                        stage.centerOnScreen();
                    } else errorLabel.setText("что-то пошло не так, походу такого аккаунта нет");
                });
                }

            @Override
            public void onFailure(Call<AuthenticationResponseDto> call, Throwable t) {
                Platform.runLater(() -> errorLabel.setText("Ошибка сети: " + t.getMessage()));
            }
        });

    }
}
