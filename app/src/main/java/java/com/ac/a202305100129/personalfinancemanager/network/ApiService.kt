package com.ac.a202305100129.personalfinancemanager.network

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {

    /**
     * 获取指定基础货币的最新汇率。
     * @param baseCurrency 要查询的基础货币代码，例如 "USD", "CNY"。
     * @return 返回一个包含汇率信息的响应对象。
     */
    @GET("v4/latest/{base}")
    suspend fun getLatestRates(
        @Path("base") baseCurrency: String
    ): Response<ExchangeRateResponse>

}
