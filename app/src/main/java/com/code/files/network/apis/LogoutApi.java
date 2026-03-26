package com.code.files.network.apis;

import com.code.files.network.model.ResponseStatus;
import com.code.files.network.model.User;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface LogoutApi {

    @FormUrlEncoded
    @POST("logout")
    Call<User> postLogoutStatus(@Header("API-KEY") String apiKey,
                               @Field("user_id") String user_id,
                               @Field("deviceid") String deviceid);

}

