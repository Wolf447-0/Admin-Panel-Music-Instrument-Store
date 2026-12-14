package org.musicstore;

import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import org.musicstore.network_service.RetrofitClient;
import org.musicstore.network_service.dto.ProductCreateRequestDto;
import org.musicstore.network_service.dto.ProductResponseDto;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.io.File;
import java.math.BigDecimal;

public class AdminDashboardController {

    @FXML
    private TextField productName;

    @FXML
    private TextArea descriptionPrdouct;

    @FXML
    private TextField productPrice;

    @FXML
    private ComboBox<String> productCategory;

    @FXML
    private Label imageNameLabel;

    @FXML
    private ImageView previewImageView;

    @FXML
    private Label errorLabel;

    private File selectedImageFile;
    private final Gson gson = new Gson();

    @FXML
    public void initialize() {
        ObservableList<String> categories = FXCollections.observableArrayList(
                "Струнные",
                "Клавишные",
                "Ударные",
                "Духовые",
                "Электронные",
                "Народные",
                "Оркестровые",
                "Вокальное оборудование",
                "Студийное оборудование",
                "Световое оборудование"
        );
        productCategory.setItems(categories);
    }

    @FXML
    private void onChooseImageClick(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите изображение товара");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Изображения", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );

        Window owner = ((Node) event.getSource()).getScene().getWindow();
        File file = fileChooser.showOpenDialog(owner);

        if (file != null) {
            selectedImageFile = file;
            imageNameLabel.setText(file.getName());
            previewImageView.setImage(new Image(file.toURI().toString()));
        }
    }

    @FXML
    private void onAddProductClick(ActionEvent event) {
        String name = productName.getText().trim();
        String description = descriptionPrdouct.getText().trim();
        String priceText = productPrice.getText().trim().replace(',', '.');
        String category = productCategory.getValue();

        if (name.isEmpty()) {
            errorLabel.setTextFill(Color.CRIMSON);
            errorLabel.setText("Введите название товара");
            return;
        }
        if (category == null || category.isBlank()) {
            errorLabel.setTextFill(Color.CRIMSON);
            errorLabel.setText("Выберите категорию товара");
            return;
        }

        BigDecimal price;
        try {
            price = new BigDecimal(priceText);
            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                errorLabel.setTextFill(Color.CRIMSON);
                errorLabel.setText("Цена должна быть больше нуля");
                return;
            }
        } catch (NumberFormatException e) {
            errorLabel.setTextFill(Color.CRIMSON);
            errorLabel.setText("Введите корректную цену");
            return;
        }

        ProductCreateRequestDto requestDto = new ProductCreateRequestDto();
        requestDto.setName(name);
        requestDto.setDescription(description);
        requestDto.setPrice(price);
        requestDto.setCategoryName(category);

        RequestBody productPart = RequestBody.create(
                MediaType.parse("application/json; charset=utf-8"),
                gson.toJson(requestDto)
        );

        MultipartBody.Part imagePart = null;
        if (selectedImageFile != null) {
            RequestBody fileBody = RequestBody.create(
                    MediaType.parse("image/*"),
                    selectedImageFile
            );
            imagePart = MultipartBody.Part.createFormData("image", selectedImageFile.getName(), fileBody);
        }

        errorLabel.setTextFill(Color.GRAY);
        errorLabel.setText("Отправка на сервер...");

        RetrofitClient.getInstance()
                .getProductApi()
                .createProduct(productPart, imagePart)
                .enqueue(new Callback<ProductResponseDto>() {
                    @Override
                    public void onResponse(Call<ProductResponseDto> call,
                                           Response<ProductResponseDto> response) {
                        Platform.runLater(() -> {
                            if (response.isSuccessful() && response.body() != null) {
                                errorLabel.setTextFill(Color.GREEN);
                                errorLabel.setText("Товар добавлен: " + response.body().getName());
                                clearForm();
                            } else if (response.code() == 403 || response.code() == 401) {
                                errorLabel.setTextFill(Color.CRIMSON);
                                errorLabel.setText("Нет прав ADMIN или токен недействителен");
                            } else {
                                errorLabel.setTextFill(Color.CRIMSON);
                                errorLabel.setText("Ошибка сервера: код " + response.code());
                            }
                        });
                    }

                    @Override
                    public void onFailure(Call<ProductResponseDto> call, Throwable t) {
                        Platform.runLater(() -> {
                            errorLabel.setTextFill(Color.CRIMSON);
                            errorLabel.setText("Ошибка сети: " + t.getMessage());
                        });
                    }
                });
    }

    private void clearForm() {
        productName.clear();
        descriptionPrdouct.clear();
        productPrice.clear();
        productCategory.getSelectionModel().clearSelection();
        selectedImageFile = null;
        imageNameLabel.setText("Фото не выбрано");
        previewImageView.setImage(null);
    }
}