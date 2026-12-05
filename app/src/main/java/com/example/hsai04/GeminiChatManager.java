package com.example.hsai04;

import android.content.Context;
import android.util.Log;

import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.FirebaseApp;
import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.java.ChatFutures;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.Content;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.GenerativeBackend;
import com.google.firebase.ai.type.Part;
import com.google.firebase.ai.type.TextPart;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * @author      Levy Albert albert.school2015@gmail.com
 * @version     1.0
 * @since       5/12/2026
 *
 * This singleton manager class provides a centralized interface for interacting
 * with the Google Gemini AI model via Firebase AI. It handles preparing and sending
 * various prompt types—including text, images, and file byte arrays—and asynchronously
 * delivers responses back to callers via callbacks.
 */
public class GeminiChatManager {
    private final String TAG = "GeminiChatManager";
    private static final String MODEL_NAME = "gemini-3.5-flash-lite";
    private static boolean appCheckInstalled = false;
    private static volatile GeminiChatManager instance;
    private final GenerativeModelFutures gemini;
    private ChatFutures chat;
    private final Executor executor;    // The thread through which the answer will arrive

    /**
     * Initializes the Gemini model and starts a chat session.
     */
    private void startChat(List<Content> history) {
        chat = gemini.startChat(history);
    }

    /**
     * Private constructor to enforce the singleton pattern.
     * Initializes Firebase App Check and sets up the GenerativeModelFutures instance.
     *
     * @param context The application or activity context.
     */
    private GeminiChatManager(Context context, String systemPrompt) {
        Context appContext = context.getApplicationContext();
        installAppCheck(appContext);

        List<Part> parts = new ArrayList<>();
        parts.add(new TextPart(systemPrompt));
        List<Content> history = new ArrayList<>();
        history.add(new Content(parts));

        GenerativeModel ai = FirebaseAI
                .getInstance(GenerativeBackend.googleAI())
                .generativeModel(MODEL_NAME);
        gemini = GenerativeModelFutures.from(ai);
        executor = ContextCompat.getMainExecutor(appContext);
        startChat(history);
    }

    /**
     * Returns the singleton instance of GeminiManager, creating it if necessary.
     *
     * @param context The application or activity context.
     * @return The singleton GeminiManager instance.
     */
    public static synchronized GeminiChatManager getInstance(Context context, String systemPrompt) {
        if (instance == null) {
            instance = new GeminiChatManager(context, systemPrompt);
        }
        return instance;
    }

    /**
     * Sends a text message to the Gemini model and receives a text response.
     *
     * @param message  The text message to send to the Gemini.
     * @param callback The callback to receive the response or error.
     */
    public void sendChatMessage(String message, GeminiCallback callback) {
        List<Part> parts = new ArrayList<>();
        parts.add(new TextPart(message));
        Content content = new Content(parts);

        // The act of sending itself takes place in the background.
        // The "Future" serves as a "commitment" regarding a response that is yet to come.
        ListenableFuture<GenerateContentResponse> response = chat.sendMessage(content);
        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                if (result == null) {
                    Log.e(TAG, "Error: Response was null");
                    callback.onFailure(new Exception("Response was null"));
                    return;
                }
                String res = result.getText();
                if (res == null || res.isEmpty()) {
                    // Build a readable error message from PromptFeedback if available
                    String reason = "Empty response";
                    if (result.getPromptFeedback() != null) {
                        reason = result.getPromptFeedback().getBlockReasonMessage();
                        if (reason == null && result.getPromptFeedback().getBlockReason() != null) {
                            reason = result.getPromptFeedback().getBlockReason().getName();
                        }
                    }
                    Log.e(TAG, "Error: " + reason);
                    // Wrap the message in a new Exception (which is a Throwable)
                    callback.onFailure(new Exception("Content blocked or empty: " + reason));
                } else {
                    Log.i(TAG, "Response arrived OK");
                    callback.onSuccess(res);
                }
            }

            @Override
            public void onFailure(Throwable error) {
                Log.e(TAG, "Gemini request failed" + error.getMessage());
                callback.onFailure(error);
            }
        }, executor);
    }

    /**
     * Initializes Firebase App Check with the debug provider factory.
     *
     * @param context The application context.
     */
    private static void installAppCheck(Context context) {
        if (appCheckInstalled) {
            return;
        }
        FirebaseApp.initializeApp(context);
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance());
        appCheckInstalled = true;
    }

//    private static GeminiChatManager instance;
//    private GenerativeModel gemini;
//    private Chat chat;
//    private final String TAG = "GeminiChatManager";
//
//    /**
//     * Initializes the Gemini model and starts a chat session.
//     */
//    private void startChat() {
//        chat = gemini.startChat(Collections.emptyList());
//    }
//
//    /**
//     * Private constructor to initialize the Gemini model with a system prompt.
//     *
//     * @param systemPrompt The system prompt to initialize the model.
//     */
//    private GeminiChatManager(String systemPrompt) {
//        List<Part> parts = new ArrayList<Part>();
//        parts.add(new TextPart(systemPrompt));
//        gemini = new GenerativeModel(
//                "gemini-2.0-flash",
//                BuildConfig.Gemini_API_Key,
//                null,
//                null,
//                new RequestOptions(),
//                null,
//                null,
//                new Content(parts)
//        );
//        startChat();
//    }
//
//    /**
//     * Returns the singleton instance of {@code GeminiChatManager}.
//     *
//     * @return The singleton instance of {@code GeminiChatManager}.
//     */
//    public static GeminiChatManager getInstance(String systemPrompt) {
//        if (instance == null) {
//            instance = new GeminiChatManager(systemPrompt);
//        }
//        return instance;
//    }
//
//    /**
//     * Sends a chat message to the Gemini model and receives a text response.
//     *
//     * @param prompt   The text prompt to send to the model.
//     * @param callback The callback to receive the response or error.
//     */
//    public void sendChatMessage(String prompt, GeminiCallback callback) {
//        chat.sendMessage(prompt,
//                new Continuation<GenerateContentResponse>() {
//                    @NonNull
//                    @Override
//                    public CoroutineContext getContext() {
//                        return EmptyCoroutineContext.INSTANCE;
//                    }
//
//                    @Override
//                    public void resumeWith(@NonNull Object result) {
//                        if (result instanceof Result.Failure) {
//                            Log.i(TAG, "Error: " + ((Result.Failure) result).exception.getMessage());
//                            callback.onFailure(((Result.Failure) result).exception);
//                        } else {
//                            Log.i(TAG, "Success: " + ((GenerateContentResponse) result).getText());
//                            callback.onSuccess(((GenerateContentResponse) result).getText());
//                        }
//                    }
//                });
//    }



}
