package com.nabta.app.network;

import com.google.gson.Gson;
import com.nabta.app.model.ApiError;

import java.net.SocketTimeoutException;

import retrofit2.Response;

public class ErrorUtils {

    // Extracts the backend's { "message": "..." } from a non-2xx response body
    public static String parse(Response<?> response) {
        if (response.errorBody() == null) {
            return "Something went wrong (code " + response.code() + ").";
        }
        try {
            ApiError error = new Gson().fromJson(response.errorBody().string(), ApiError.class);
            if (error != null && error.getMessage() != null) {
                return error.getMessage();
            }
        } catch (Exception ignored) {
            // The error body wasn't valid JSON (e.g. a plain-text 404 from a
            // proxy/host instead of our backend's own JSON error format) —
            // fall through to the generic message below instead of crashing.
        }
        return "Something went wrong (code " + response.code() + ").";
    }

    // Turns a raw network exception into something readable — importantly, calls
    // out Render's free-tier cold start instead of just showing "timeout".
    public static String networkMessage(Throwable t) {
        if (t instanceof SocketTimeoutException) {
            return "The server is taking a while to respond — if it's been idle, " +
                    "it can take 30-60s to wake up. Please try again in a moment.";
        }
        return "Couldn't reach the server. Check your internet connection and try again.";
    }
}
