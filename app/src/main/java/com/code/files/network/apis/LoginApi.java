package com.code.files.network.apis;

import com.code.files.models.home_content.Video;
import com.code.files.network.model.ResponseStatus;
import com.code.files.network.model.User;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;

import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface LoginApi {

    @FormUrlEncoded
    @POST("login")
    Call<User> postLoginStatus(@Header("API-KEY") String apiKey,
                               @Field("email") String email,
                               @Field("password") String password,
                               @Field("deviceid") String deviceid);

//    @Multipart
//    @POST("update_profile")
//    Call<ResponseStatus> updateDeviceIdByUserId(@Header("API-KEY") String apiKey,
//                                       @Part("user_id") RequestBody user_id,
//                                       @Part("device_id") RequestBody device_id);
}

