package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatActivity extends AppCompatActivity {

    // =========================================================
    // GEMINI CONFIGURATION
    // =========================================================

    /*
     * TESTING ONLY
     *
     * Put your NEW Google AI Studio API key here.
     *
     * Example:
     *
     * private static final String GEMINI_API_KEY =
     *         "AIza...";
     *
     * Never share the real key publicly.
     */
    private static final String GEMINI_API_KEY =
            "YOUR_NEW_GEMINI_API_KEY";


    /*
     * Current model selected for WakeWay AI.
     *
     * Google currently recommends newer Gemini models
     * for new projects.
     *
     * We use Flash-Lite because WakeWay AI needs
     * fast text chat responses.
     */
    private static final String GEMINI_MODEL =
            "gemini-3.5-flash-lite";


    /*
     * Gemini REST endpoint.
     */
    private static final String GEMINI_API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/"
                    + GEMINI_MODEL
                    + ":generateContent";


    // =========================================================
    // UI
    // =========================================================

    private RecyclerView recyclerChat;

    private EditText etMessage;

    private TextView btnSend;

    private TextView btnChatMic;

    private TextView btnBack;

    private LinearLayout typingIndicator;


    // =========================================================
    // CHAT DATA
    // =========================================================

    private List<ChatMessage> messageList;

    private ChatAdapter chatAdapter;


    // =========================================================
    // GEMINI CONVERSATION HISTORY
    // =========================================================

    private JSONArray conversationHistory;


    // Prevent multiple simultaneous requests
    private boolean isRequestRunning = false;


    // =========================================================
    // VOICE RECOGNITION
    // =========================================================

    private final ActivityResultLauncher<Intent> voiceLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode() != RESULT_OK) {
                            return;
                        }

                        Intent data = result.getData();

                        if (data == null) {
                            return;
                        }

                        ArrayList<String> results =
                                data.getStringArrayListExtra(
                                        RecognizerIntent.EXTRA_RESULTS
                                );

                        if (results != null && !results.isEmpty()) {

                            String spokenText = results.get(0);

                            etMessage.setText(spokenText);

                            etMessage.setSelection(
                                    etMessage.length()
                            );
                        }
                    }
            );


    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_chat);

        initViews();

        setupRecyclerView();

        setupConversationHistory();

        setupClickListeners();

        addBotMessage(
                "வணக்கம்! 👋\n\n" +
                        "நான் WakeWay AI.\n" +
                        "உங்கள் Intelligent Travel Assistant. ✈️\n\n" +
                        "தமிழ், Tanglish அல்லது English-ல் கேளுங்கள்."
        );
    }


    // =========================================================
    // INITIALIZE VIEWS
    // =========================================================

    private void initViews() {

        recyclerChat =
                findViewById(R.id.recycler_chat);

        etMessage =
                findViewById(R.id.et_message);

        btnSend =
                findViewById(R.id.btn_send);

        btnChatMic =
                findViewById(R.id.btn_chat_mic);

        btnBack =
                findViewById(R.id.btn_back);

        typingIndicator =
                findViewById(R.id.typing_indicator);
    }


    // =========================================================
    // RECYCLER VIEW
    // =========================================================

    private void setupRecyclerView() {

        messageList = new ArrayList<>();

        chatAdapter =
                new ChatAdapter(
                        this,
                        messageList
                );

        LinearLayoutManager manager =
                new LinearLayoutManager(this);

        manager.setStackFromEnd(true);

        recyclerChat.setLayoutManager(manager);

        recyclerChat.setAdapter(chatAdapter);
    }


    // =========================================================
    // CONVERSATION HISTORY
    // =========================================================

    private void setupConversationHistory() {

        conversationHistory =
                new JSONArray();
    }


    // =========================================================
    // CLICK LISTENERS
    // =========================================================

    private void setupClickListeners() {

        // BACK
        btnBack.setOnClickListener(
                v -> finish()
        );


        // SEND
        btnSend.setOnClickListener(v -> {

            if (isRequestRunning) {

                Toast.makeText(
                        this,
                        "WakeWay AI is replying...",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            String message =
                    etMessage.getText()
                            .toString()
                            .trim();

            if (message.isEmpty()) {

                Toast.makeText(
                        this,
                        "Please type a message",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            etMessage.setText("");

            sendMessage(message);
        });


        // MICROPHONE
        btnChatMic.setOnClickListener(v -> {

            if (isRequestRunning) {

                Toast.makeText(
                        this,
                        "Please wait for the AI reply.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            startVoiceInput();
        });
    }


    // =========================================================
    // VOICE INPUT
    // =========================================================

    private void startVoiceInput() {

        Intent intent =
                new Intent(
                        RecognizerIntent.ACTION_RECOGNIZE_SPEECH
                );

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );

        /*
         * Tamil voice recognition.
         */
        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "ta-IN"
        );

        intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "பேசுங்கள்..."
        );

        try {

            voiceLauncher.launch(intent);

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Voice recognition is not available.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }


    // =========================================================
    // SEND MESSAGE
    // =========================================================

    private void sendMessage(String userText) {

        if (userText == null) {
            return;
        }

        userText = userText.trim();

        if (userText.isEmpty()) {
            return;
        }

        addUserMessage(userText);

        showTypingIndicator(true);

        isRequestRunning = true;

        callGeminiAPI(userText);
    }


    // =========================================================
    // GEMINI API
    // =========================================================

    private void callGeminiAPI(String userMessage) {

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {

                // =================================================
                // CHECK API KEY
                // =================================================

                if (GEMINI_API_KEY == null
                        || GEMINI_API_KEY.trim().isEmpty()
                        || GEMINI_API_KEY.equals(
                        "YOUR_NEW_GEMINI_API_KEY")) {

                    showError(
                            "Gemini API key is not configured.\n\n" +
                                    "Open ChatActivity.java and add your new " +
                                    "Google AI Studio API key."
                    );

                    return;
                }


                // =================================================
                // CREATE URL
                // =================================================

                URL url =
                        new URL(GEMINI_API_URL);

                connection =
                        (HttpURLConnection)
                                url.openConnection();


                // =================================================
                // CONNECTION SETTINGS
                // =================================================

                connection.setRequestMethod("POST");

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );

                connection.setRequestProperty(
                        "Accept",
                        "application/json"
                );

                connection.setRequestProperty(
                        "x-goog-api-key",
                        GEMINI_API_KEY
                );

                connection.setDoOutput(true);

                connection.setConnectTimeout(20000);

                connection.setReadTimeout(60000);


                // =================================================
                // SYSTEM INSTRUCTION
                // =================================================

                String systemInstruction =

                        "You are WakeWay AI, an intelligent " +
                                "travel assistant inside an Android application. " +

                                "Help travelers with destinations, routes, " +
                                "transport, buses, trains, hotels, food, " +
                                "nearby places, travel planning and safety. " +

                                "LANGUAGE RULES: " +

                                "If the user writes in Tamil, reply ONLY in Tamil. " +

                                "If the user writes in Tanglish, understand Tanglish " +
                                "and reply naturally in Tamil. " +

                                "If the user writes in English, reply in English. " +

                                "Keep answers short, friendly and useful. " +

                                "Use simple language. " +

                                "Do not claim an action was completed unless " +
                                "the Android app actually performed that action. " +

                                "Your name is WakeWay AI. " +

                                "Never say that you are Claude.";


                // =================================================
                // REQUEST BODY
                // =================================================

                JSONObject body =
                        new JSONObject();


                // =================================================
                // SYSTEM INSTRUCTION
                // =================================================

                JSONObject systemInstructionObject =
                        new JSONObject();

                JSONArray systemParts =
                        new JSONArray();

                JSONObject systemText =
                        new JSONObject();

                systemText.put(
                        "text",
                        systemInstruction
                );

                systemParts.put(systemText);

                systemInstructionObject.put(
                        "parts",
                        systemParts
                );

                body.put(
                        "system_instruction",
                        systemInstructionObject
                );


                // =================================================
                // ADD USER MESSAGE
                // =================================================

                JSONObject userContent =
                        new JSONObject();

                userContent.put(
                        "role",
                        "user"
                );

                JSONArray userParts =
                        new JSONArray();

                JSONObject userText =
                        new JSONObject();

                userText.put(
                        "text",
                        userMessage
                );

                userParts.put(userText);

                userContent.put(
                        "parts",
                        userParts
                );

                conversationHistory.put(
                        userContent
                );


                // =================================================
                // CONTENTS
                // =================================================

                body.put(
                        "contents",
                        conversationHistory
                );


                // =================================================
                // GENERATION CONFIG
                // =================================================

                JSONObject generationConfig =
                        new JSONObject();

                generationConfig.put(
                        "temperature",
                        0.7
                );

                generationConfig.put(
                        "maxOutputTokens",
                        500
                );

                body.put(
                        "generationConfig",
                        generationConfig
                );


                // =================================================
                // SEND REQUEST
                // =================================================

                try (OutputStream outputStream =
                             connection.getOutputStream()) {

                    outputStream.write(
                            body.toString()
                                    .getBytes(
                                            StandardCharsets.UTF_8
                                    )
                    );

                    outputStream.flush();
                }


                // =================================================
                // RESPONSE CODE
                // =================================================

                int responseCode =
                        connection.getResponseCode();


                // =================================================
                // READ RESPONSE
                // =================================================

                BufferedReader reader;

                if (responseCode >= 200
                        && responseCode < 300) {

                    reader =
                            new BufferedReader(
                                    new InputStreamReader(
                                            connection.getInputStream(),
                                            StandardCharsets.UTF_8
                                    )
                            );

                } else {

                    if (connection.getErrorStream() != null) {

                        reader =
                                new BufferedReader(
                                        new InputStreamReader(
                                                connection.getErrorStream(),
                                                StandardCharsets.UTF_8
                                        )
                                );

                    } else {

                        reader =
                                new BufferedReader(
                                        new InputStreamReader(
                                                connection.getInputStream(),
                                                StandardCharsets.UTF_8
                                        )
                                );
                    }
                }


                StringBuilder response =
                        new StringBuilder();

                String line;

                while ((line = reader.readLine()) != null) {

                    response.append(line);
                }

                reader.close();

                String responseText =
                        response.toString();


                // =================================================
                // SUCCESS
                // =================================================

                if (responseCode >= 200
                        && responseCode < 300) {

                    parseSuccessfulResponse(
                            responseText
                    );

                } else {

                    handleApiError(
                            responseCode,
                            responseText
                    );
                }


            } catch (UnknownHostException e) {

                showError(
                        "Internet connection unavailable.\n\n" +
                                "Please check your Wi-Fi or mobile data."
                );

            } catch (java.net.SocketTimeoutException e) {

                showError(
                        "Gemini request timed out.\n\n" +
                                "The server may be busy. Please try again."
                );

            } catch (Exception e) {

                showError(
                        "Connection error.\n\n" +
                                "Please try again.\n\n" +
                                "Details: " +
                                e.getMessage()
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }


    // =========================================================
    // PARSE SUCCESS
    // =========================================================

    private void parseSuccessfulResponse(
            String responseText) {

        try {

            JSONObject json =
                    new JSONObject(responseText);

            JSONArray candidates =
                    json.getJSONArray("candidates");

            if (candidates.length() == 0) {

                showError(
                        "Gemini returned no response."
                );

                return;
            }

            JSONObject candidate =
                    candidates.getJSONObject(0);

            JSONObject content =
                    candidate.getJSONObject("content");

            JSONArray parts =
                    content.getJSONArray("parts");

            StringBuilder reply =
                    new StringBuilder();

            for (int i = 0;
                 i < parts.length();
                 i++) {

                JSONObject part =
                        parts.getJSONObject(i);

                if (part.has("text")) {

                    reply.append(
                            part.getString("text")
                    );
                }
            }

            String finalReply =
                    reply.toString().trim();

            if (finalReply.isEmpty()) {

                showError(
                        "Gemini returned an empty response."
                );

                return;
            }


            // =================================================
            // SAVE MODEL RESPONSE TO HISTORY
            // =================================================

            JSONObject modelContent =
                    new JSONObject();

            modelContent.put(
                    "role",
                    "model"
            );

            JSONArray modelParts =
                    new JSONArray();

            JSONObject modelText =
                    new JSONObject();

            modelText.put(
                    "text",
                    finalReply
            );

            modelParts.put(modelText);

            modelContent.put(
                    "parts",
                    modelParts
            );

            conversationHistory.put(
                    modelContent
            );


            // =================================================
            // SHOW RESPONSE
            // =================================================

            runOnUiThread(() -> {

                showTypingIndicator(false);

                isRequestRunning = false;

                addBotMessage(finalReply);
            });


        } catch (Exception e) {

            showError(
                    "Could not read Gemini response.\n\n" +
                            "Please try again."
            );
        }
    }


    // =========================================================
    // API ERROR
    // =========================================================

    private void handleApiError(
            int responseCode,
            String errorResponse) {

        String googleMessage =
                extractGeminiError(errorResponse);

        String message;


        if (responseCode == 400) {

            message =
                    "Gemini rejected the request.";

        } else if (responseCode == 401) {

            message =
                    "Gemini API key authentication failed.\n\n" +
                            "Create a new Google AI Studio API key.";

        } else if (responseCode == 403) {

            message =
                    "Gemini API access was denied.\n\n" +
                            "Check that the API key belongs to the correct " +
                            "Google project and has Gemini API access.";

        } else if (responseCode == 404) {

            message =
                    "The Gemini model was not found or is not available " +
                            "for this API project.\n\n" +
                            "Current model: " +
                            GEMINI_MODEL;

        } else if (responseCode == 429) {

            message =
                    "Gemini quota or rate limit reached.\n\n" +
                            "Please wait a little and try again.";

        } else if (responseCode == 500
                || responseCode == 502
                || responseCode == 503) {

            message =
                    "Gemini server is temporarily busy.\n\n" +
                            "The app is using " +
                            GEMINI_MODEL +
                            ".\n\n" +
                            "Please try again.";

        } else {

            message =
                    "Gemini API error: " +
                            responseCode;
        }


        if (googleMessage != null
                && !googleMessage.trim().isEmpty()) {

            message +=
                    "\n\nGoogle message:\n" +
                            googleMessage;
        }


        showError(message);
    }


    // =========================================================
    // EXTRACT GOOGLE ERROR
    // =========================================================

    private String extractGeminiError(
            String response) {

        try {

            JSONObject json =
                    new JSONObject(response);

            if (json.has("error")) {

                JSONObject error =
                        json.getJSONObject("error");

                if (error.has("message")) {

                    return error.getString(
                            "message"
                    );
                }
            }

        } catch (Exception ignored) {

        }

        return "";
    }


    // =========================================================
    // SHOW ERROR
    // =========================================================

    private void showError(
            String message) {

        runOnUiThread(() -> {

            showTypingIndicator(false);

            isRequestRunning = false;

            addBotMessage(
                    "⚠️ " + message
            );
        });
    }


    // =========================================================
    // ADD USER MESSAGE
    // =========================================================

    private void addUserMessage(
            String text) {

        messageList.add(
                new ChatMessage(
                        text,
                        ChatMessage.TYPE_USER,
                        getCurrentTime()
                )
        );

        chatAdapter.notifyItemInserted(
                messageList.size() - 1
        );

        recyclerChat.scrollToPosition(
                messageList.size() - 1
        );
    }


    // =========================================================
    // ADD BOT MESSAGE
    // =========================================================

    private void addBotMessage(
            String text) {

        messageList.add(
                new ChatMessage(
                        text,
                        ChatMessage.TYPE_BOT,
                        getCurrentTime()
                )
        );

        chatAdapter.notifyItemInserted(
                messageList.size() - 1
        );

        recyclerChat.scrollToPosition(
                messageList.size() - 1
        );
    }


    // =========================================================
    // TYPING INDICATOR
    // =========================================================

    private void showTypingIndicator(
            boolean show) {

        if (typingIndicator != null) {

            typingIndicator.setVisibility(
                    show
                            ? View.VISIBLE
                            : View.GONE
            );
        }
    }


    // =========================================================
    // TIME
    // =========================================================

    private String getCurrentTime() {

        return new SimpleDateFormat(
                "hh:mm a",
                Locale.getDefault()
        ).format(new Date());
    }
}