package com.vulnpay.app.network;

import com.vulnpay.app.dto.AccountResponse;
import com.vulnpay.app.dto.LoginRequest;
import com.vulnpay.app.dto.LoginResponse;
import com.vulnpay.app.dto.TransactionResponse;
import com.vulnpay.app.dto.TransferRequest;
import com.vulnpay.app.dto.TransferResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface VulnPayApi {

    @POST("api/auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @GET("api/accounts")
    Call<List<AccountResponse>> getAccounts(@Header("Authorization") String token);

    @GET("api/transactions")
    Call<List<TransactionResponse>> getTransactions(@Header("Authorization") String token);

    @GET("api/transactions/{id}")
    Call<TransactionResponse> getTransactionById(@Header("Authorization") String token, @Path("id") Long id);

    @POST("api/transfer")
    Call<TransferResponse> transfer(@Header("Authorization") String token, @Body TransferRequest request);
}
