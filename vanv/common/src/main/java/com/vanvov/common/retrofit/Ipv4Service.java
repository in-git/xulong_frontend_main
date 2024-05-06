package com.vanvov.common.retrofit;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/5/6
 */
public interface Ipv4Service {
    @GET("ipJson.jsp?type=0")
    Call<ResponseBody> ipv4();

    @GET("ipJson.jsp?type=1&ip={ip}")
    Call<ResponseBody> who(@Path("ip") String ip);
}
