package org.musicstore.network_service.api_interface;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import org.musicstore.network_service.dto.ProductResponseDto;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ProductApi {

    @Multipart
    @POST("/admin/products")
    Call<ProductResponseDto> createProduct(
            @Part("product") RequestBody productJson,
            @Part MultipartBody.Part image
    );
}