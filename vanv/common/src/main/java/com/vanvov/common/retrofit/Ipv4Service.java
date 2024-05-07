package com.vanvov.common.retrofit;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/5/6
 */
public interface Ipv4Service {
    @GET("ipJson.jsp")
    Call<ResponseBody> ipv4(@Query("type") String type);

    @GET("ipJson.jsp")
    Call<ResponseBody> who(@Query("type") String type, @Query("ip") String ip);
}
